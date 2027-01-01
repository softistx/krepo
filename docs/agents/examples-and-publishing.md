# Examples consume published artifacts

### The examples and the servers consume published artifacts, not modules

**No module under `examples/` or `server/` may name a `//libs/...` dependency.** Each applies
`//stx-artifacts.module-template.yaml`, which adds `mavenLocal` on top of the default repositories,
and names each library through a `$libs.stx.*` catalog alias — `io.github.softistx:stx-jpa:<version>` and not
`//libs/data/stx-jpa/stx-jpa`.

That is the whole point of having examples. A module reference proves the sources compile together,
which the libraries' own specs already prove. A **published coordinate** proves the thing no other
spec here can: that the POM names what a consumer needs, at the scope a consumer needs it. Both
times a published artifact was wrong in this repo, an example is what found it —
`kotlinx-coroutines-reactor` had to become `exported` because `spring-orders` could not compile an
inline function without it, and the split of the two hubs into per-library integration modules left
`stx-spring-boot` exporting `Messages` the *type* while the auto-configuration that builds one had
moved to `io.github.softistx:stx-i18n-spring`, so `spring-orders` started failing its context refresh with
*"required a bean of type 'com.softistx.i18n.Messages' that could not be found"*. On module
references that defect is invisible, because a module reference carries the whole `libs/` graph.

**The cost is a step in the loop: publish to `mavenLocal` in the same change that touches a
library.** Not before a release, not when a consumer happens to fail — every change under `libs/`,
as soon as its own specs are green.

```bash
./kotlin publish mavenLocal -m <library> --non-transitive
./kotlin build -m <example-or-server>
```

Do it even when no consumer is being built in this session. `~/.m2` is what the IDE resolves, what
the next `./kotlin run -m oauth` reads, and what every other checkout on the same machine sees — so
skipping the publish leaves everyone but this session looking at the previous version of a library
that has already been merged. That gap is silent: the build stays green against the stale jar and
reports a signature nobody has written for hours.

A green `./kotlin build -m <consumer>` says nothing about the change unless the publish preceded it.
Saying "the example still builds" after editing a library and not publishing is reporting a stale
result as a verification; state which of the two you actually ran.

A stale artifact is exactly the failure this arrangement exists to expose, and it will expose it —
as a compile error against code you just wrote. Read the publish-cache notes in `docs/releasing.md` before
concluding the library is at fault.
