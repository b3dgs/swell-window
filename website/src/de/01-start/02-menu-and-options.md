---
title: Menü und Optionen
description: Die Knöpfe des Menüs, die Einheiten, die Ritt-Ansicht, die beiden Schwierigkeiten und das Speichern.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/screen/QuickScreen.java, game/src/main/java/com/b3dgs/swellwindow/sound/SoundMusic.java -->

# Menü und Optionen

<img src="/shots/menu.png" alt="Das Menü über dem Strand: Fortsetzen, Neues Spiel, Schnelle Session, Optionen, Beenden">

| Knopf | Was er tut |
|---|---|
| Fortsetzen | Öffnet deinen Spielstand im Kalender. Er ist grau, wenn es keinen gibt |
| Neues Spiel | Beginnt wieder am ersten Tag. Gibt es schon ein Spiel, kommt erst eine Frage, denn es geht verloren |
| Schnelle Session | Sofort eine Session, außerhalb deines Spiels, unter den Bedingungen, die du einstellst |
| Optionen | Ton, Sprache, Ritt-Ansicht, Timing, Paddeln, Schwierigkeit und Einheiten |
| Beenden | Verlässt das Spiel, wie hier auch <kbd>Esc</kbd> |

## Die schnelle Session

<img src="/shots/quick-session.png" alt="Die schnelle Session: je eine Zeile für Zeit, Himmel, Tide, Wasser, Board, Niveau, Dünung und Wind, und die Knöpfe Menü, Standard, Zufall und Surfen gehen">

Stell die Session ein, die du willst, und drücke auf **Surfen gehen**. Zuerst steht dort ein schöner Vormittag, gut zum
Üben: Drücke gleich, um ihn zu spielen.

| Zeile | Auswahl |
|---|---|
| Zeit | Früh, Vormittag, Nachmittag, Abend |
| Himmel | Klar, Nebel, Dunst oder Regen |
| Tide | Hochwasser, fallend, Niedrigwasser oder steigend |
| Wasser | Von 12º bis 22º. Der richtige Anzug kommt mit |
| Board | Eines der neun |
| Niveau | 10, 30, 50 oder 70%: jedes Können auf diesem Stand; ab 50% kannst du jedes Manöver versuchen |
| Dünung | Ihre Höhe, ihre Periode und ihre Richtung |
| Wind | Seine Stärke und seine Richtung |

**Zufall** lost jede Zeile aus, immer mit Wellen, die du erreichst. **Standard** geht zur ersten Auswahl zurück. Würde
deine Dünung weiter draußen brechen, als du kannst, sagt es eine rote Zeile: Nimm weniger Höhe oder eine höhere Tide.

Die schnelle Session zählt in keinem Spiel: kein Logbuch, kein Geld, keine Müdigkeit am Tag danach. Deine Auswahl bleibt,
bis du das Spiel schließt.

In einer Schnellsession lernst du nichts: Dein Können ändert sich nicht.

## Optionen

<img src="/shots/options.png" alt="Die Optionen in zwei Spalten: Ton, Sprache, Ritt-Ansicht, Timing und Paddeln, dann Schwierigkeit, Wind, Höhen, Temperaturen und ein Beispiel (Text auf Englisch)">

| Zeile | Auswahl |
|---|---|
| Ton | 100, 75, 50, 25 %, Aus |
| Sprache | Wie das System, dann English, Français, Español, Deutsch, Português, Italiano |
| Ritt-Ansicht | Von oben, Von vorn |
| Timing | Normal, Weit, Weit, Duckdive automatisch |
| Paddeln | Tippen, Halten |
| Schwierigkeit | Arcade, Real |
| Wind | Knoten, km/h, Beaufort |
| Höhen | Meter, Fuß |
| Temperaturen | Celsius, Fahrenheit |

Mit der ersten Auswahl jeder Zeile fängst du an. Eine Zeile unten zeigt ein Beispiel in deinen Einheiten. Deine Auswahl bleibt beim nächsten Start erhalten.

**Ton** regelt alles, was du hörst: die Musik des Menüs und der Bildschirme und die Geräusche des Strandes. Die Musik hört auf, wenn eine Session beginnt: am Strand und im Wasser, auch in der Pause, hörst du nur den Ort. Mit der Bilanz der Session kommt sie zurück.

Mit **Weit** ist das Grüne der Anzeigen doppelt so breit, und der Zeiger läuft beim Aufstehen und bei den Manövern langsamer. **Weit, Duckdive automatisch** lässt dich außerdem ohne Druck unter einer gebrochenen Welle durch, aber nicht so gut wie mit einem guten Druck; bei einer zu starken Welle musst du selbst drücken, um das Brett wegzuwerfen. Mit **Halten** hältst du die Paddeltaste gedrückt, statt zu tippen.

## Arcade oder Real

Die Wellen, das Wetter und das Tempo der Anzeigen sind gleich. Was sich ändert, ist dein Körper:

| | Arcade | Real |
|---|---|---|
| Paddeln und Sprint | Schneller | Langsamer |
| Ausdauer, Schnellkraft und Atem | Kosten weniger, kommen schneller zurück | Kosten mehr, kommen langsamer zurück |

Ein neuer Spieler beginnt mit Arcade. Die Auswahl gilt ab Beginn der nächsten Session, und das Logbuch merkt sich, was du
gespielt hast.

## Das Speichern

Es gibt ein laufendes Spiel, das von selbst gespeichert wird: nach einer Session, nach einem neuen Tag, einem Wechsel der
Ausrüstung oder einem Urlaubstag. Einen Knopf zum Speichern gibt es nicht. Eine laufende Session wird nicht gespeichert:
Schließt du das Spiel mittendrin, landest du wieder im Kalender desselben Tages, vor der Session.
