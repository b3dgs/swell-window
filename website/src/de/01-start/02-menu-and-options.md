---
title: Menü und Optionen
description: Die Knöpfe des Menüs, die Einheiten, die Ritt-Ansicht, die beiden Schwierigkeiten und das Speichern.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json -->

# Menü und Optionen

<img src="/shots/menu.png" alt="Das Menü über dem Strand: Fortsetzen, Neues Spiel, Schnelle Session, Optionen, Beenden">

| Knopf | Was er tut |
|---|---|
| Fortsetzen | Öffnet deinen Spielstand im Kalender. Er ist grau, wenn es keinen gibt |
| Neues Spiel | Beginnt wieder am ersten Tag. Gibt es schon ein Spiel, kommt erst eine Frage, denn es geht verloren |
| Schnelle Session | Sofort eine Session, immer am selben Strand, außerhalb deines Spiels |
| Optionen | Die Einheiten, die Ritt-Ansicht und die Schwierigkeit |
| Beenden | Verlässt das Spiel, wie hier auch <kbd>Esc</kbd> |

## Optionen

<img src="/shots/options.png" alt="Die Optionen: Wind, Höhen, Temperaturen, Ritt-Ansicht, Schwierigkeit und ein Beispiel in den gewählten Einheiten">

| Zeile | Auswahl |
|---|---|
| Wind | Knoten, km/h, Beaufort |
| Höhen | Meter, Fuß |
| Temperaturen | Celsius, Fahrenheit |
| Ritt-Ansicht | Von oben, Von vorn |
| Schwierigkeit | Arcade, Real |

Mit der ersten Auswahl jeder Zeile fängst du an. Eine Zeile unten zeigt ein Beispiel in deinen Einheiten. Deine Auswahl
bleibt beim nächsten Start erhalten.

## Arcade oder Real

Die Wellen, das Wetter und das Tempo der Anzeigen sind gleich. Was sich ändert, ist dein Körper:

| | Arcade | Real |
|---|---|---|
| Paddeln und Sprint | Schneller | Langsamer |
| Ausdauer und Puste | Kosten weniger, kommen schneller zurück | Kosten mehr, kommen langsamer zurück |

Ein neuer Spieler beginnt mit Arcade. Die Auswahl gilt ab Beginn der nächsten Session, und das Logbuch merkt sich, was du
gespielt hast.

## Das Speichern

Es gibt ein laufendes Spiel, das von selbst gespeichert wird: nach einer Session, nach einem neuen Tag, einem Wechsel der
Ausrüstung oder einem Urlaubstag. Einen Knopf zum Speichern gibt es nicht. Eine laufende Session wird nicht gespeichert:
Schließt du das Spiel mittendrin, landest du wieder im Kalender desselben Tages, vor der Session.
