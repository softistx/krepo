# Coroutine-first Kotlin

## Coroutine-first Kotlin

Every library here wraps a blocking, callback-driven Java client. The shape that keeps working is
the same each time, and the mistakes are the same each time too.

- **Blocking calls go on `Dispatchers.IO`, and everything in these clients blocks.** A declare, a
  poll, a send, a `basicPublish` — each is a round trip however small it looks. A blocking call left
  on a caller's dispatcher is a thread the rest of the application needed.
- **Prove the client's threading rule before designing around it.** Two of these libraries were
  built on a guess that turned out to be wrong. `KafkaConsumer` was assumed to be thread-*affine*
  and was given a dedicated thread; `ConsumerConfinementTest` showed it wants *exclusion during a
  call*, so `Dispatchers.IO.limitedParallelism(1)` does the job and the thread went. `AmqpPublisher`
  carried a `@Volatile` between two callbacks; `ConfirmThreadsTest` showed both arrive on one
  connection thread, so it was insuring against nothing. Both specs need no server and run in
  milliseconds. Write the spec, then design.
- **The one deliberate block on a client's delivery thread: `AmqpConsumer`'s `trySendBlocking`.**
  `DeliveryThreadsTest` asked the RabbitMQ client: deliveries arrive on the connection's shared
  pool, work is serialised per channel, and a parked callback delays only its own channel — until
  as many are parked as the pool has threads, when every other consumer on the connection starves.
  So `ConsumerOptions` refuses a prefetch above `MAX_PREFETCH` (64; the flow's buffer is twice that)
  and `0`, with a message giving the limit and no silent clamp. Within it the buffer never fills —
  the 2x headroom is for connection recovery, when redelivered messages sit beside stale buffered
  ones — so the block is bounded backpressure that returns at once. An auto-ack consumer
  (`OnDelivery`, no prefetch) uses a non-blocking `trySend` and fails the flow with
  `AmqpBufferFullException` when full, so it never blocks. Everywhere else, never block a client's thread.
- **A callback that cannot suspend gets a `Mailbox`, never `runBlocking`.** There is no other
  correct bridge: a `Mutex` may suspend and a callback may not, and `runBlocking` on a client's own
  I/O thread parks the thread it needs for heartbeats and deliveries. See *Shared code* in `AGENTS.md`
  for which of the three concurrency types fits which caller.
- **Prefer a single owner to a lock.** One coroutine draining a mailbox owns everything the messages
  touch, so the state under it is plain `var`s and plain maps — no `@Volatile`, no concurrent
  collection. It also buys what no pair of guarded flags can: two facts that must be applied in
  order *are*, because a channel is FIFO. Reach for a concurrent collection only after establishing
  that a single owner will not do.
- **Never hold a lock across suspending work.** A mutex held while a loader runs turns *n*
  concurrent loads of *n* different keys into one queue. `CoroutineSafeMap.getOrPut` takes a value
  rather than a loader for exactly this reason; `KeyedMutex` is the type for when the work suspends.
- **When a foreign API forces a real thread, make it virtual.** Coroutines first, as everywhere
  else here — but `Runtime.addShutdownHook` takes a `Thread` and there is nothing to negotiate.
  Then it is `Thread.ofVirtual()`, never `Thread(…)`: a few hundred bytes against a megabyte of
  committed stack, and blocking parks a continuation instead of an OS thread. On the JDK 25 this
  repo runs, JEP 491 removed the `synchronized` pinning that used to be the argument against them.
  Mind which half of the API you take — `Thread.startVirtualThread` starts on the spot, so a hook
  built with it is registered already-dead (never runs) or refused as still-alive (and then the
  whole holder fails to initialise), and **both outcomes are swallowed without a word**. The form
  that works is `Thread.ofVirtual().unstarted { … }`. `ContainerService` carries the scar and the
  spec that would have caught it.
- **A loop that never suspends starves its own dispatcher.** `KafkaSubscriber`'s poll loop owns its
  dispatcher for the whole poll timeout and has no suspension point between turns, so anything that
  tried to `withContext(thatDispatcher)` waited forever — a real deadlock, found by a spec that hung
  for ten minutes. Work reaches such a loop as a message it applies on its next turn, never as a
  call that waits to be scheduled.
