---
title: Steuerung
description: Die Tasten, die Maus und der Touchscreen, auf dem Sand, im Wasser und auf einer Welle.
---

<!-- Sources: game/src/main/resources/com/b3dgs/swellwindow/input/controls.json, docs/game.md, README.md -->

# Steuerung

Drei Dinge genügen zum Spielen: dich **bewegen**, im richtigen Moment **handeln** und durch schnelles Tippen **paddeln**.

## Tastatur

| Aktion | Tasten |
|---|---|
| Bewegen | <kbd>←</kbd> <kbd>↑</kbd> <kbd>↓</kbd> <kbd>→</kbd> oder <kbd>W</kbd> <kbd>A</kbd> <kbd>S</kbd> <kbd>D</kbd> |
| Handeln: Duckdive, Brett wegwerfen, aufstehen, ein Manöver fahren, bestätigen | <kbd>Leertaste</kbd> oder <kbd>Eingabe</kbd> |
| Schnell paddeln, im Wasser: immer wieder tippen | <kbd>F</kbd> oder rechte <kbd>Strg</kbd> |
| Den Ritt von vorn sehen, oder wieder von oben | <kbd>V</kbd> |
| Weit hinaussehen / zurück, im Wasser | <kbd>C</kbd> oder <kbd>-</kbd> auf dem Ziffernblock; <kbd>X</kbd> oder <kbd>+</kbd> auf dem Ziffernblock |
| Den Spot vom Sand aus sehen / zurück | <kbd>V</kbd> oder <kbd>C</kbd> |
| Pause, zurück, das Spiel vom Menü aus verlassen | <kbd>Esc</kbd> |

## Maus

Du kannst das ganze Spiel allein mit der Maus spielen.

| Aktion | Maus |
|---|---|
| Einen Knopf oder Reiter wählen | Linke Taste |
| Gehen, paddeln, lenken | Halte die linke Taste gedrückt: Der Surfer geht zu der Stelle, auf die du zeigst, und bleibt dort stehen. Auf einer Welle gibt diese Stelle die Linie vor |
| Duckdive, aufstehen, Manöver | Rechte Taste |
| Schnell paddeln | Mausradtaste, immer wieder |
| Ritt-Ansicht wechseln | Mausradtaste, während eines Ritts |
| Weit hinaussehen / zurück, im Wasser | Rad zu dir drehen; in die andere Richtung drehen |
| Den Spot vom Sand aus sehen / zurück | Radtaste oder Rad zu dir drehen (andersherum zurück); oder der Knopf mit dem Auge neben der Pause |
| Pause | Der Knopf neben dem Kompass |

Der Mauszeiger ist beim Surfen unsichtbar. Nach einem Klick erscheint er für einige Sekunden, und mit den Menüs kommt er zurück.

## Touchscreen

<img src="/shots/touch.png" alt="Die beiden Knöpfe des Touchscreens unten rechts: handeln, dann paddeln">

- Ziehe einen Daumen irgendwo, auch auf den schwarzen Rändern neben dem Bild: Der Surfer geht in diese Richtung, ohne deinen
  Finger darüber. Eine blasse Scheibe zeigt, wo dein Daumen aufgesetzt hat.
- Im Wasser gibt es unten rechts zwei große Knöpfe. Der linke **handelt**, und sein Bild zeigt, was er tut: Duckdive, Brett
  wegwerfen, aufstehen oder das angebotene Manöver. Der rechte **paddelt**: Tippe schnell darauf.
- Ein Daumen lenkt, während der andere drückt.
- Auf einer Welle wechselt der Paddelknopf die Ansicht, von oben oder von vorn.
- Im Wasser ziehst du zwei Finger auf dem Meer zusammen, um weit hinauszusehen, und spreizt sie, um zurückzukommen. Bewege beide Finger, abseits der beiden Knöpfe.
- Am Strand zeigt der Knopf mit dem Auge neben der Pause [den Spot vom Sand aus](../03-surf/index.md#den-spot-vom-sand-aus-sehen); drück ihn noch einmal, um zurückzukommen.
- Die Zurück-Taste von Android macht dasselbe wie <kbd>Esc</kbd>.

Ist eine Tastatur angeschlossen, verschwinden die beiden Knöpfe, und die Tasten funktionieren.

## Die Pause

<img src="/shots/pause.png" alt="Die Pause: Weitersurfen, Können, Tasten, Optionen, die Zeile, dass du nur einmal am Tag surfst, und Session beenden (Text auf Englisch)">

<kbd>Esc</kbd>, die Zurück-Taste von Android, B auf einem Gamepad oder der Knopf neben dem Kompass öffnen die Pause. Das Spiel pausiert auch von selbst, wenn sein Fenster den Fokus verliert oder du die App verlässt.

| Knopf | Was er tut |
|---|---|
| Weitersurfen | Es geht weiter. Zurückgehen tut dasselbe |
| Können | Dein [Können](../02-prepare/03-character.md#können), mit dem, was dir diese Session bisher beigebracht hat |
| Tasten | Die Tasten der Tastatur und der Maus. Bei reinem Touchscreen nicht da |
| Optionen | Die [Optionen](./02-menu-and-options.md#optionen), ohne die Schwierigkeit. Eine Änderung zählt sofort |
| Session beenden | Beendet sie. Der Satz über dem Knopf sagt, was das kostet |

## Was eine Richtung bewirkt

| Wo | Hoch | Runter | Links und rechts |
|---|---|---|---|
| Auf dem Sand | Zum Meer | Zur Düne | Am Strand entlang |
| Im Wasser | Aufs Meer hinaus | Zum Strand | Am Strand entlang |
| Auf einer Welle | Hinauf zur Lippe | Hinunter; beides in schnellem Rhythmus gibt Tempo | Zum Weißwasser hin: bremsen |

Gehst du zur Düne hinunter, am unteren Bildrand, oder in der Stadt geradewegs gegen die Mauer der Strandpromenade, [endet die Session](../03-surf/05-end-and-log.md#über-die-düne-gehen) ebenfalls.

::: info Gamepad
Unter Android unterstützt das Spiel ein Gamepad: Stick oder Steuerkreuz zum Bewegen, A zum Handeln, B zum Zurückgehen oder Pausieren, X zum Paddeln, Y für die Ansicht, die linke Schultertaste zum weit Hinaussehen und die rechte zurück.
Am Strand zeigen Y oder die linke Schultertaste den Spot.
Am Computer funktionieren Gamepads noch nicht.
:::
