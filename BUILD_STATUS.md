# Build status

This is an experimental LSPosed/Xposed module prototype, not a universal Android game-speed booster. It hooks selected Java clock APIs only. Native game engines, custom clocks, server-authoritative timers, animations, physics, and other timing systems may be unaffected or malfunction.

The GitHub Actions workflow builds a debug APK for compile validation. A successful build proves only that Gradle produced an APK; it does not prove LSPosed compatibility, successful activation, or 10x speed in any game. Test only on a disposable rooted BlueStacks instance and keep a recovery path.

No claim is made that this prototype is crash-free or achieves 10x in arbitrary games.
