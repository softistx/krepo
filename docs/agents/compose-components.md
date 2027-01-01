# Compose components and styling

## Building a component

**Check Material 3 first, and reuse it.** A component here is a thin layer that gives an M3
component this repo's vocabulary — it is not a reimplementation. Rebuilding one from `Row`,
`Column` and `Modifier.background` throws away its ripple, its minimum touch target, its
semantics, its RTL handling and its expressive shape morphing, and every one of those has to be
re-earned by hand and will be got wrong.

`material3-compose`'s `references/components.md` is the list to check — it is generated from the
resolved jar, so it says what actually compiles here rather than what the androidx docs describe.
Material 3 already has `Button`, `IconButton`, `ButtonGroup`, `Card` / `ElevatedCard` /
`OutlinedCard`, `FilterChip` / `AssistChip` / `InputChip`, `Badge`, `ListItem`, `Text`, `Icon`,
`Surface` and the dividers.

The shape of a wrapper:

- **Colour, shape, elevation, padding and border go through M3's own parameters** —
  `ButtonDefaults.buttonColors(…)`, `CardDefaults.cardColors(…)`, `shape = shapes.large`. Our
  tokens compute the argument; M3 does the painting. That is what keeps a plain M3 component and
  one of ours identical inside the same theme.
- **What M3 does not express stays a `Style`** applied on the outer `Modifier` — a press scale, a
  hover tint beyond the ripple, an alpha. A `Style` that sets `background` or `shape` on top of an
  M3 component is painting twice; that is the sign the value belonged in a `*Colors` instead.
- **Build from primitives only when M3 has nothing.** `Alert`, `EmptyState`, `Skeleton` and
  `ResponsiveButton` are ours because Material 3 has no equivalent, and each says so in its KDoc.

A claim about **pixels is measured in pixels.** `ImageComposeScene` renders a composable into a
bitmap with no window, in milliseconds, on a headless host, and `sendPointerEvent` drives hover and
press. `libs/ui/stx-material/test@jvm/` holds the rendering specs (eleven `*RenderTest` files, one per group of components, and a few single-component specs beside them); the two that were written
because something looked right and was not are a hover state that was invisible on *selected* chips
because they already wear the focus layer, and a collapsed `ResponsiveButton` that kept the padding
its label had left behind. Rendering specs are jvm-only — skiko's native library comes from
`$compose.desktop.currentOs` under `test-dependencies@jvm`.

## Styling a component

What is left after M3 has taken colour, shape and padding is dressed with the **Compose Styles
API**
(`androidx.compose.foundation.style`), not with colour parameters and `Modifier` chains. It ships
in Compose Multiplatform 1.11.1 — experimental, in `foundation` rather than `material3` — and the
module opts in once:

```yaml
settings:
  kotlin:
    optIns: [ androidx.compose.foundation.style.ExperimentalFoundationStyleApi ]
```

The shape a component takes:

- **Its look is a `Style`, in its own file** — `components/button/ButtonStyles.kt` holds an internal `buttonStyle` and
  `buttonColors(variant, color)`, and `components/button/Button.kt` holds no colours at all. A style reaches theme tokens through the
  `StyleScope` extensions in `foundation/style/StyleTokens.kt` (`colors`, `scheme`, `shapes`, `spacing`,
  `motion`), which read the `CompositionLocal`s at resolve time rather than closing over whatever
  was in scope when the style was built.
- **Interaction states are declared, not wired.** `pressed { }`, `hovered { }`, `focused { }`,
  `disabled { }` sit inside the style, and `animate { }` inside those makes the transitions free.
  This replaces `animateColorAsState`/`animateFloatAsState` at the call site — a `Modifier.pressScale`
  helper was written here and deleted the same day the API landed, because the style block does it
  better and in one place.
- **The signature carries no styling parameters.** No `backgroundColor`, no `shape`, no
  `contentPadding`. Instead one `style: Style = Style` parameter, defaulting to exactly `Style`
  (the companion, which is the empty style), the last parameter (or the last before a trailing lambda), and applied *last* so a caller's override wins:
  `Modifier.styledBy(style, enabled, base, interactionSource)`.
- **Presentation state belongs to the component.** `styledBy` (or `pressable` for a part that is a
  press target only when clickable, with `pressBase` for the base alone) remembers the style state
  and gives pressed, hovered and focused for nothing; the caller passes business state and never
  remembers a boolean for a visual. Nothing writes `rememberUpdatedStyleState` + `styleable` inline,
  and the 0.99 and 0.97 presses are the shared `rowPress` and `compactPress`.
- **Every curve comes from Material 3's `MotionScheme`.** `StxMotion` holds the scheme
  `StxTheme` installed, and offers M3's two axes — `spatial(speed)` for anything that moves,
  which is a spring and may overshoot, and `effects(speed)` for colour and alpha, which must land
  exactly. Nothing writes `tween(300)` or names an easing. Giving a fade and a slide one curve is
  the mistake this replaced: the combined transition finishes in two stages. It is *held* rather
  than read from the composition because a `Style` block runs at apply time, not in a composable
  scope.
- **Every default has a name in `StxStyles`**, reached as `StxTheme.styles.card`.
  It is a plain `object` behind an extension property, not a `CompositionLocal` — a `Style` reads
  its tokens when it is applied, not when it is written — and it lives in `src/components/StxStyles.kt`
  (`com.softistx.material.components`) so `foundation` keeps knowing nothing about the components. The `xStyle` vals
  behind it are `internal`: `StxStyles.x` is the only public name. Restating a default before editing it is what stops a
  one-off drifting away from the rest of the screen.

The `styles` skill has the full vocabulary, the state-animation guide and the migration workflow.
Three things it does not say, all established here:

- The API is in `foundation`, so grepping `material3` for it finds nothing.
- `styleable` is a **function**, so it compiles into `StyleModifierKt` and grepping class names for
  it also finds nothing. Either empty grep reads as proof of absence and is not.
- **`then` needs its own import.** `styleA then styleB` is a top-level infix extension in
  `androidx.compose.foundation.style`, not a member — without `import
  androidx.compose.foundation.style.then` the only candidate in scope is `Comparator.then`, and the
  compiler reports a return-type mismatch against `Comparator` rather than a missing import. The
  variadic `Style(a, b, c)` factory and `Modifier.styleable(state, vararg styles)` compose without
  it.
