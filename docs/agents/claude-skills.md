# Claude Code: which skill to use

## Skills

- **`kotlin-toolchain`** before writing or debugging a `module.yaml`/`project.yaml`, adding a dependency, or wiring a module; **`ktorfit`** for Ktorfit API interfaces. Both carry a `references/` cache of their official docs — read the relevant page rather than answering from memory, since both move faster than memory does.
- **`openapi-spec-first`** before adding or changing a REST endpoint, in either stack. It owns the shape of the work:
  the document is split with redocly under `<module>/openapi/` and bundled to `api-docs.yaml` *before* the build reads
  it, a Spring Boot API is `stx-spring-boot` with a `@RestController` implementing the **generated** `@HttpExchange`
  interface, a Ktor API is `stx-ktor` with `client: None` and hand-written routes, and both lay out as
  repository → service → controller. A spec then drives the application through the very interfaces its
  controllers implement. Its two `references/` pages are hand-written, not fetched — read
  `spring-api.md` before writing a controller or its spec. `plugins/openapi/README.md` is what each
  `client` needs on the classpath; `docs/openapi-support.md` is what the generator makes of a document.
- **`compose-multiplatform`** before touching `libs/ui/stx-material` or `examples/material-demo`, and **`material3-compose`** before theming or extending a Material 3 component. The first records what this host actually verifies — `./kotlin build` skips the Apple targets on Linux, so a green local build proves nothing about them, while `./kotlin publish` cross-compiles both and writes real klibs — and the second is generated from the resolved jar, because `$compose.material3` sits on its own alpha version line and the androidx docs describe a different artifact.
- **Check Material 3 before writing a `libs/ui/stx-material` component.** M3 already has `Button`,
  `IconButton`, `ButtonGroup`, `Card`, the chips, `Badge`, `ListItem`, `Text`, `Icon`, `Surface`
  and the dividers — reuse and customise through its `*Defaults`/`*Colors` parameters rather than
  rebuilding from `Row` and `Modifier.background`, which throws away the ripple, the touch target
  and the semantics. `material3-compose`'s `references/components.md` is the list. `compose-components.md`'s
  *Building a component* has the rule and the shape of a wrapper — including that a claim about
  pixels is measured in pixels: `ImageComposeScene` renders a composable headlessly in
  milliseconds, and `libs/ui/stx-material/test@jvm/` holds the rendering specs, two of which caught what the eye
  did not.
- **`styles`** is the pattern for what Material 3 cannot express, not background reading: a component's look is a `Style` in its own file, its interaction states are `pressed`/`hovered`/`disabled` blocks with `animate` inside them, and its signature carries one `style: Style = Style` instead of colour and shape parameters. `compose-components.md` has the rules. **`adaptive`** and **`edge-to-edge`** come from the same catalogue and describe *Jetpack* Compose — check any API they name against `material3-compose`'s `references/components.md`, and read the two ways that search goes wrong before concluding something is missing.
- **`skill-from-docs`** to add a skill for another library or tool, or to refresh a cached one. It owns the token budget rules that every skill here follows. To pull one from Google's catalogue instead, `android skills add <name> --project=. --agent=common` — the `--agent=common` is what puts it in `.agents/skills/` rather than in your home directory. `skills.md`, *Finding and installing a skill*, has the three sources.
- **`stx-material-components`** before adding, restyling or reviewing a `libs/ui/stx-material` component. It is the order of work (M3 first, wrap through `*Defaults`, a `Style` for the rest, Expressive vocabulary, quality bar) and the proof (pixel spec, semantics spec, story, docs, changeset); `references/worked-example.md` is a complete component.
- **`compose-accessibility`** when a composable is interactive or carries meaning: roles, labels, state, 48 dp targets, contrast, font scale, keyboard focus, reduced motion, and the `runComposeUiTest` specs that prove them.
- **`compose-motion`** before adding any animation: `StxMotion` spatial against effects, Style `animate`, shape morph, `Transitions`, the `AnimatedVisibility(visible = true)` trap, and what not to animate.
- **`jetpack-compose-performance`** when a screen janks or a lazy list recomposes too much; it is Jetpack-oriented; read `compose-multiplatform`'s `references/performance-notes.md` for what does not apply here.
- **`large-feature-branch-workflow`** when a feature needs more than one PR — it owns the two-level shape: an integration branch off `develop`, a slice PR'd into it per step, then one PR from the integration branch to `develop`.
