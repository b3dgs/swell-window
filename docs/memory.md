# Memory use and minimum requirements

What the game takes on each platform, and the least a device needs. Sizes are in MB of 1024 x 1024 bytes. "Live" is what the game
keeps after a garbage collection, "resident" is all the memory the system gives the process, its peak included.

## Requirements

The values are `PROPOSED`, from the measures below. They are about memory only: neither the processor nor the graphics card is
measured here.

| Platform | Minimum | Recommended | Why |
| --- | --- | --- | --- |
| Desktop | 2 GB of memory | 4 GB | the game takes 440 MB at the least and 690 MB at the peak on 2 GB, beside the system |
| Android | Android 8.0, 2 GB of memory, a large heap of 256 MB | 3 GB | 200 to 215 MB of Java heap and 330 MB resident |
| Web | 1 GB free for the browser | 4 GB of memory in all | 610 MB for the tab and 270 MB for the graphics process, at the peak |

Below the minimum:

- Desktop: with 192 MB of Java heap or less, a session in the front view may stop with an `OutOfMemoryError`. Java takes a quarter of the
  memory for the heap, so a computer of 1 GB gives 256 MB: the game plays there, but with little left for the system.
- Android: with less than 200 MB of Java heap, a session in the front view stops. The manifest asks for the large heap
  (`android:largeHeap`), since many phones give 192 MB or less without it.

## Desktop

The game, on Java 25 as the packages, takes the memory it finds: Java sets the limit of its heap from the memory of the computer, and collects
late when there is room. What the game needs does not change.

| Memory of the computer | Limit of the heap | Heap used, at the peak | Resident, at the peak | Longest pause |
| --- | --- | --- | --- | --- |
| 1 GB | 256 MB | 247 MB | 440 MB | 205 ms |
| 2 GB | 512 MB | 511 MB | 690 MB | 45 ms |
| 4 GB | 1 GB | 1016 MB | 1190 MB | 41 ms |
| 8 GB | 2 GB | 1037 MB | 1240 MB | 49 ms |

With the heap limited to 384 MB (`-Xmx384m`), the game takes 585 MB at the peak on any computer, with pauses of 22 ms at most and 0.1 %
of the time in the collector. The packages set no limit: whether they should is open.

Live, in the same game:

| Where | Live |
| --- | --- |
| Menu and calendar | 100 to 145 MB |
| Session, on foot or in the water | 100 to 190 MB, 245 MB while images change |
| Lookout | 170 to 230 MB |
| Ride in the front view | 165 to 235 MB |

Images take the most, 99 MB of 166 MB in a session with the front view: 16 MB for the interface, 14 MB for the beach, and 35 MB for the front
view alone, loaded only when its option is on. Then come the frames of the software renderer (18 MB) and the depths of the beach (7 MB).
Sounds take 3 MB.

## Web

In Chrome, at 1280 x 720:

| Build | Live, menu | Live, session | Live, front view | Tab, at the peak | Graphics process, at the peak |
| --- | --- | --- | --- | --- | --- |
| WebAssembly | 131 MB | 148 MB | 201 MB | 602 MB | 268 MB |
| JavaScript | 157 MB | 190 MB | 234 MB | 577 MB | 270 MB |

The other processes of the browser take 230 MB more, with or without the game.

## Android

On the emulator (API 26), with the images at the size of the game:

| Where | Java heap | Resident |
| --- | --- | --- |
| Menu | 131 MB | 236 MB at the peak |
| Calendar | 136 MB | 253 MB at the peak |
| Session, front view on | 182 to 212 MB | 330 MB at the peak |

With the 192 MB that many phones give by default, a session with the front view on stopped at its start. With the large heap it plays, also
with the limits of a small phone (128 MB by default, 256 MB for the large heap).

## Leaks

The game keeps nothing it should release:

- Desktop: 82 sessions in 7 hours of game, with the menus, the screens and restarts between them: live is 100 MB after the third
  session and 102 MB after the last ones. In 6 sessions of the packaged application, threads and open files stay at 30 and 13.
- Desktop, 480 short sessions: between the 98th and the 477th, no object of the game accumulates. Only the tables of the images of
  the software renderer of the engine (`AwtTextures`) grow, by 0.6 MB: a released image frees its pixels, but its number is not used
  again. It takes some 20000 sessions to lose 32 MB in one run, so nothing is done about it.
- Desktop, in one session: three sessions of 1.9 to 3.2 hours, live between 147 and 190 MB without a trend.
- Web: 12 sessions in WebAssembly, live at 135 MB after each. 4 sessions in JavaScript, live at 168 MB after each.
- Android: live comes back to 137 MB after a few short sessions. No long play was made there.

## How it is measured

- A robot leads the real desktop game (window, renderer and sounds) with random settings, 4 to 20 times faster than a player, so the
  collector works more than it does in play. The limits of the first table come from `-XX:MaxRAM`, with the serial collector for
  1 GB, which Java chooses there. The peaks are those of the log of the collector (`-Xlog:gc*`) and of `VmHWM` in `/proc`.
- Web: Chromium led by Playwright, `Runtime.getHeapUsage` after `HeapProfiler.collectGarbage`, and `VmHWM` of each process.
- Android: `dumpsys meminfo` after a collection, and `VmHWM`. The limits come from `dalvik.vm.heapgrowthlimit` and `dalvik.vm.heapsize`.

Not measured: Windows, macOS, a real phone, a browser other than Chrome, a real graphics card (all is drawn by software here, which
adds to the browser), and a ride in the front view on Android and in the web page, where its images were loaded without a wave ridden.
The sounds go to a device that plays nothing.
