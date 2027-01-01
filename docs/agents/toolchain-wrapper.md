# Toolchain wrapper

### Toolchain wrapper

`./kotlin` and `kotlin.bat` are committed wrappers pinning the toolchain to the `kotlin_cli_version` at the top of the script (0.14.1). **Use `./kotlin <command>`, not a bare `kotlin`**, so everyone builds with the same version regardless of what is on `PATH`. Regenerate with `kotlin update -c` (add `--target-version=<v>` to move the pin).

**On macOS, `./kotlin build` needs the full Xcode selected, not the Command Line Tools.**
`stx-material` declares two Apple targets, and on a Mac whose `xcode-select -p` answers
`/Library/Developer/CommandLineTools` the build fails even with `Xcode.app` installed. Measured on
both versions: 0.12.2 compiled the iOS klibs and then failed linking the iOS test binary, on
`xcrun: unable to find utility "xcodebuild"`; 0.13.0 and 0.14.1 check first and fail in the
`xcodeEnvironment` task with *"Xcode installation is not detected"*. Either
`sudo xcode-select --switch /Applications/Xcode.app` once, or prefix the command with
`DEVELOPER_DIR=/Applications/Xcode.app/Contents/Developer`, which needs no root. A Linux host
skips the Apple targets in `build`, which is where CI and the release run.
