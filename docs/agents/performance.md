# Performance

## Performance

- **One client per configuration, not per call.** A Lettuce connection multiplexes and is
  thread-safe, a `KafkaProducer` batches across callers and holds connections to the whole cluster,
  and an AMQP connection carries any number of channels on one socket. Two of any of them halves the
  batching and doubles the sockets. What *does* need one each is the thing whose state is
  per-conversation: an AMQP channel per publisher and per consumer, because delivery tags and
  confirm sequence numbers mean nothing anywhere else.
- **Batch by enqueueing in order and awaiting together.** `sendAll` and `publishAll` hand the whole
  collection to the client and then await the acknowledgements, rather than launching a coroutine
  per record. One coroutine each gives up the ordering these APIs promise and buys nothing, since
  the client batches either way — this was a bug before it was a rule.
- **Backpressure is a default, not an option.** Both consumers bound what may sit between the broker
  and the handler — `SubscriberOptions.prefetch` at 64, `ConsumerOptions.prefetch` at 32 — because
  the protocols' own default is *everything*: one consumer holding a queue's worth of messages in
  memory while its peers hold none. In Kafka the loop also keeps polling while paused, since not
  polling is what gets a consumer evicted mid-batch.
- **Say what a query loads. Entity associations are `LAZY`, and what a caller needs is fetched.**
  Hibernate Reactive has no transparent lazy loading — there is no thread to block on the second
  select — so an unfetched `LAZY` association throws when it is read, inside the session as readily
  as after it, and the tempting fix of leaving associations `EAGER` is the N+1 wearing a different
  hat: three rows pointing at three different owners cost three secondary fetches with JPA's
  `@ManyToOne` default and none with `fetch(…)`. `FetchJoinTest` counts both off Hibernate's own
  `entityFetchCount`, which is the counter to reach for — `prepareStatementCount` reads zero,
  because there is no JDBC under the Vert.x pool. So: annotate every association `LAZY`, name what
  the query needs with `fetch` / `fetchEach`, and where the caller only reads a few columns, project
  instead and load no entity at all — Hibernate packages any result class with a matching
  constructor, so `query<Summary>("select a, b from …")` needs no constructor expression. Where there
  is no query to join on — `find` and a stateless `get` —
  the answer is an entity graph:
  `session.entityGraph<Purchase>().add(…)` is a fetch plan that is also a value, so a `find` and a
  query cannot disagree about what they load. `docs/jpa-criteria.md` has the rules for both,
  including the one trap left: `limit` and `offset` silently truncate whenever a query loads a
  collection, whether by `fetchEach` or by a graph naming one. Only `findPage` enforces it — it throws
  `IllegalArgumentException` naming the collection it was asked to fetch; `select(...).limit(...)` and
  a graph on a query still say nothing, so the caller pages owners and collections separately.
- **Keep the fast tests fast and the slow ones optional.** Timing claims — a full buffer pausing, a
  strategy committing when it says it does, partitions running concurrently — belong on Kafka's own
  `MockConsumer`/`MockProducer` and run in about two seconds. A real server is for behaviour that
  *is* the server's: an acknowledgement removing a message, a TTL expiring one. Those specs skip
  when the server is unreachable, so a machine without it reports skipped rather than red.
- **Watch what the machine is carrying.** These containers do not all fit at once on a 16 GiB
  laptop: the three-broker Kafka cluster alone is around 1.9 GiB, and starting it alongside
  everything else once drove one into the OOM killer, which chose the running IDE rather than
  anything of ours. Check `docker ps` first, stop what you started, and prefer the specs that need
  nothing running.
