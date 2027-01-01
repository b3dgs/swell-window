# Memory use and minimum requirements

What the game takes on each platform, and the least a device needs. Sizes are in MB of 1024 x 1024 bytes. "Live" is what the game
keeps after a garbage collection, "resident" is all the memory the system gives the process, its peak included.

## Requirements

The values are `PROPOSED`, from the measures below. They are about memory only: neither the processor nor the graphics card is
measured here.

| Platform | Minimum | Recommended | Why |
| --- | --- | --- | --- |
| Desktop | 2 GB of memory | 4 GB | the packages take 490 MB at the peak, beside the system |
| Android | Android 8.0, 2 GB of memory, a large heap of 256 MB | 3 GB | 160 to 172 MB of Java heap and 283 MB resident |
| Web | 1 GB free for the browser | 4 GB of memory in all | 550 to 650 MB for the tab and 250 MB for the graphics process, at the peak |

Below the minimum:

- Desktop: with 176 MB of Java heap or less, a session in the front view stops with an `OutOfMemoryError`. With 192 MB it plays.
- Android: a session in the front view plays with 192 MB of Java heap, with 20 MB left at the lookout. Nothing less was tried. The
  manifest asks for the large heap (`android:largeHeap`), since many phones give 192 MB or less without it.

## Desktop

The packages limit the Java heap to 320 MB (`-Xmx320m` in `scripts/package-desktop.py`, `PROPOSED`). Without a limit Java takes a quarter of
the memory of the computer and collects late, so the game takes more than it needs. In the front view, on Java 25:

| Limit of the heap | Resident, at the peak | Time in the collector | Longest pause |
| --- | --- | --- | --- |
| none, on a computer of 16 GB | 866 MB | 0.2 % | 13 ms |
| 384 MB | 549 MB | 0.3 % | 10 ms |
| 320 MB, the packages | 490 MB | 0.2 % | 13 ms |
| 288 MB | 451 MB | 0.2 % | 9 ms |
| 256 MB | 429 MB | 0.3 % | 9 ms |
| 192 MB | 355 MB | 1 % | 22 ms |

320 MB is 1.7 times the least that plays, and costs no smoothness. In a window of 3840 x 2160 the game takes 472 MB with it. The default
collector of Java (G1) stays: with the same limit, the serial and the parallel ones pause up to 67 ms, and ZGC and Shenandoah take as much
memory. The jar alone takes no option by itself: `java -Xmx320m -jar swell-window.jar` gives the same as a package.

Live, in the same game:

| Where | Live |
| --- | --- |
| Menu and calendar | 131 to 136 MB |
| Session, on foot or in the water | 142 to 171 MB |
| Lookout | 180 MB |
| Ride in the front view | 147 to 157 MB |

Images take the most, 72 MB in a session with the front view. The sheets of the surfers and of the boards are cut to what each cell draws,
and the front view is loaded only when its option is on. A new beach takes the place of the last one before it loads its own images, and the
lookout gives its picture back once closed. Then come the frames of the software renderer (18 MB) and the depths of the beach (7 MB).
Sounds take 3 MB.

## Web

In Chrome, at 1280 x 720, where a session is at its most, at the lookout:

| Build | Live, menu | Live, session | Live, front view | Tab, at the peak | Graphics process, at the peak |
| --- | --- | --- | --- | --- | --- |
| WebAssembly | 121 MB | 142 MB | 160 MB | 553 MB | 243 MB |
| JavaScript | 147 MB | 183 MB | 206 MB | 651 MB | 253 MB |

The peak of the tab is at the start of a second session, and depends on when the browser collects: it changes from one run to the next by
some 50 MB. A page cannot limit it. The other processes of the browser take 230 MB more, with or without the game.

## Android

On the emulator (API 26), with the images at the size of the game:

| Where | Java heap | Resident |
| --- | --- | --- |
| Menu | 121 MB | 227 MB at the peak |
| Calendar | 127 MB | 243 MB at the peak |
| Session, front view off | 127 to 136 MB | 257 MB at the peak |
| Session, front view on | 154 to 160 MB, 172 MB at the lookout | 283 MB at the peak |

With 192 MB for the default and the large heap, three sessions in a row with the front view on play, the lookout included.

## Leaks

The game keeps nothing it should release:

- Desktop: 82 sessions in 7 hours of game, with the menus, the screens and restarts between them: live grows by 2 MB between the third
  session and the last ones. In 6 sessions of the packaged application, threads and open files stay at 30 and 13.
- Desktop, 480 short sessions: between the 98th and the 477th, no object of the game accumulates. Only the tables of the images of
  the software renderer of the engine (`AwtTextures`) grow, by 0.6 MB: a released image frees its pixels, but its number is not used
  again. It takes some 20000 sessions to lose 32 MB in one run, so nothing is done about it.
- Desktop, in one session: three sessions of 1.9 to 3.2 hours, live without a trend.
- Web: 12 sessions in WebAssembly, live stays the same after each. 4 sessions in JavaScript, the same.
- Android: live comes back to 127 MB after each of a few short sessions. No long play was made there.

## How it is measured

- A robot leads the real desktop game (window, renderer and sounds) with random settings, 4 to 20 times faster than a player, so the
  collector works more than it does in play. The limits come from `-Xmx`, the same seed plays under each.
  The peaks are those of the log of the collector (`-Xlog:gc*`) and of `VmHWM` in `/proc`.
- Web: Chromium led by Playwright, `Runtime.getHeapUsage` after `HeapProfiler.collectGarbage`, and `VmHWM` of each process.
- Android: `dumpsys meminfo` after a collection, and `VmHWM`. The limits come from `dalvik.vm.heapgrowthlimit` and `dalvik.vm.heapsize`.

Not measured: Windows, macOS, a real phone, a browser other than Chrome, a real graphics card (all is drawn by software here, which
adds to the browser), and a ride in the front view on Android and in the web page, where its images were loaded without a wave ridden.
The sounds go to a device that plays nothing.
