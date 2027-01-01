# Changesets, branches and releases

- **A pull request that changes a library carries a changeset, and the changeset names the
  family.** `bun changeset`, pick the families, pick patch/minor/major, write one sentence a
  *reader* of the release notes will see — not a restatement of the commit subject — and commit the
  `.changeset/*.md`. CI fails the PR without one, **naming the families you changed and did not
  declare**, because it is the only step of the release circuit nobody can automate — and because a
  changeset for the wrong family is worse than none: it releases a library nobody touched and leaves
  the touched one behind. `bun changeset --empty` is the explicit "nothing published changes" and
  satisfies the guard. A name that is not one of the families is refused. A `major` whose
  dependents are not named **fails**, naming them and printing the lines to paste: Changesets only
  ever gives a dependent a `patch`, and the POM pins an exact version, so a consumer would take the
  break on a patch. The escape hatch is an `unaffected: <names>` line in the changeset's prose, for
  a break that genuinely cannot reach that dependent's own consumers; a name on it that depends on
  no `major` in the changeset is refused as the typo it is. `.changeset/README.md` has the rest.
- **`develop` is where work lands and every PR targets it.** Branch off `develop`, open the
  pull request against `develop`, and merge it there. Nothing is merged directly into `main`, however
  small and however green — a PR opened against `main` has the wrong base and wants recreating, not
  merging.

  One exception, and only one: the slices of a feature too large for a single PR target that
  feature's own integration branch, and that branch is what targets `develop`. See
  `large-feature-branch-workflow`, which owns the shape. Everything else is one branch, one PR,
  base `develop`.
- **`main` is fast-forwarded to `develop` right after every merge into `develop`.** Aligning is not
  part of writing a feature, but it follows each merge at once, as in the other repositories. It is
  `git checkout main && git merge --ff-only develop` (or `git push origin develop:main`) — fast-forward
  only: never merging a feature branch into `main`, never cherry-picking across, never forcing.

  If `develop` is *behind* `main`, someone has written to `main` directly and that is the thing to fix
  first: merge `main` into `develop`, then align `main` from the result. No history is rewritten
  either way.

  The failure this prevents is quiet: merging features into `main` while `develop` sits behind works
  perfectly until `develop` carries real work of its own, and then the two have genuinely diverged
  with no single branch holding everything. It has already happened once here — three PRs landed on
  `main` while `develop` was nine commits behind, and it was harmless only because `develop`'s three
  extra commits were merges carrying no file changes at all.
