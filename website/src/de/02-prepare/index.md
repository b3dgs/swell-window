---
title: Der Kalender
description: Die vier Zeiten des Tages, die Symbole des Kalenders, Arbeitstage und Urlaub.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/screen/CalendarScreen.java -->

# Der Kalender

Hier fängt alles an: Gibt es heute einen guten Moment, und hast du frei?

<img src="/shots/calendar.png" alt="Der Kalender: oben Datum und Tiden, dann die vier Zeiten von heute, die elf Tage darunter und die Bedingungen in Worten">

## Die oberste Zeile

Das Datum, die Uhrzeiten von Hochwasser und Niedrigwasser und der Koeffizient der Tide: Je größer er ist, desto mehr steigt
und fällt das Meer.

## Die vier Zeiten

Früh, Vormittag, Nachmittag und Abend, mit denselben Spalten. Zeige auf das Symbol einer Spalte, um ihren Namen zu lesen.

| Spalte | So liest du sie |
|---|---|
| Höhe der Dünung | Draußen auf dem Meer. Beim Brechen sind die Wellen oft höher |
| Periode | Die Sekunden zwischen zwei Wellen. Eine lange Periode bringt kräftigere Wellen |
| Richtung | Ein Pfeil: wohin die Dünung läuft |
| Wind | Seine Stärke, Richtung, Seite und sein Tempo |
| Luft- und Wassertemperatur | Das Wasser entscheidet über den Anzug |
| Tide | Steigend oder fallend, und ihre Höhe |
| Session | Ein Board: Du kannst surfen. Ein Verbotsschild: Du kannst nicht |
| Bewertung | Null bis fünf gelbe Punkte, nur nach Dünung und Wind |

Das kleine Bild der Windseite ist am wichtigsten:

- **Weißer Pfeil, zum Meer**: Der Wind kommt vom Land. Er macht die Wellen sauber.
- **Roter Pfeil, zum Sand**: Er kommt vom Meer. Er verdirbt sie.
- **Gelber Pfeil, zur Seite**: Er weht quer. Etwas dazwischen.

::: warning Die Bewertung kennt den Sand nicht
Sie sagt nichts über die Sandbänke. Eine schlechte Bewertung heißt fast immer: schlechte Session. Eine gute ist nur ein
Versprechen: Am Strand weißt du es.
:::

Unter den Tagen beschreibt eine Zeile die gewählte Zeit in Worten: die Dünung, den Wind und den
[Himmel](../04-world/01-sky.md), wenn es Nebel, Dunst oder Regen gibt. Die Zeile darunter erinnert an Zeit und Material, bittet
dich, deine [Ausrüstung](./02-equipment.md) zu prüfen, wenn ein Teil fehlt oder abgenutzt ist, oder
sagt, warum du nicht surfen kannst.

## Arbeitstage und Urlaub

| Tag | Kopfzeile | Was es bedeutet |
|---|---|---|
| Freier Tag | Grün, ein Board | Du kannst surfen |
| Arbeitstag | Rot, eine Aktentasche | Du arbeitest und wirst bezahlt |
| Blockiert | Ein Verbotsschild | Etwas kommt dazwischen |

Du arbeitest von Montag bis Freitag. Ab und zu macht eine Überraschung einen Arbeitstag frei oder nimmt dir einen Tag vom
Wochenende. An einem Arbeitstag macht **Urlaub nehmen** den Tag sofort frei. Du hast zehn Urlaubstage im Jahr: Die Zahl
steht oben rechts neben deinem Geld.

<img src="/shots/calendar-work-day.png" alt="Ein Arbeitstag: die Knöpfe für Urlaub und den nächsten Tag und die Zeile, die sagt, dass du heute arbeitest">

Du kannst einmal am Tag surfen. Nach der Session nimmst du **Nächster Tag**: Eine Uhr läuft in zwei Sekunden durch Tag
und Nacht, dann kommt der Kalender des neuen Tages. Drücke <kbd>Leertaste</kbd> oder tippe auf den Bildschirm, um sie zu
überspringen.

<img src="/shots/clock.png" alt="Die Uhr in der Nacht: Ihre Zeiger drehen sich über dem Strand, der Mond zieht um sie herum, und darunter steht das Datum">
