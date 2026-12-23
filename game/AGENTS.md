# Shared game
Keep Java free of Android, AWT and backend types. Use the platform and renderer contracts.
Allocate persistent state once, update in fixed steps, then submit a cleared command buffer.
Exercise both launchers after changing the loop. Keep each game rule covered by a headless test here.
Put a new class in the package of what it is about, listed in [the packages](../docs/game.md#packages), with its
test in the same package. One `package-info.java` for each package.
