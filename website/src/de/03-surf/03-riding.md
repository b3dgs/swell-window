---
title: Surfen
description: Auf der Welle lenken, die Manöver, die beiden Ansichten und wie ein Ritt endet.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/ride/ManoeuvreSection.java -->

# Surfen

Du stehst, und hinter dir bricht die Welle. Es gibt eine Regel: **Bleib vor dem Weißwasser, aber nicht zu weit davor**.

<img src="/shots/ride-front.png" alt="Ein Ritt von vorn: Das Weißwasser kommt von rechts, der Surfer fährt unten an der Welle nach links">

Von vorn gesehen beginnt der Ritt mit deinem [Take-off](./02-catching-a-wave.md#_3-steh-auf).

## Halte deine Linie

| Richtung | Was sie bewirkt |
|---|---|
| Schnell hoch und runter | Du pumpst: Du gewinnst Tempo und fährst dem Weißwasser davon |
| Zum Weißwasser hin | Du bremst, und das Weißwasser holt auf |
| Weg vom Weißwasser | Nichts: Nur Pumpen macht dich schneller |
| Hoch | Du fährst zur Lippe hinauf und verlierst Tempo |
| Runter | Du fährst die Welle hinunter und gewinnst Tempo |
| Nichts | Du hältst deine Höhe, und die Welle hält dich knapp vor dem Weißwasser |

Durch Lenken fährst du nie rückwärts: Mehr als Bremsen geht nicht. Nur ein **Cutback** bringt dich zurück zum Weißwasser.

Die Kraft sitzt in der Tasche, direkt vor dem Weißwasser. Weit draußen auf der Schulter ist die Welle flach: Du wirst
langsamer, und sie läuft ohne dich weiter.

### Pumpen

Wechsle etwa zweimal pro Sekunde von oben nach unten und zurück, über ein gutes Stück der Welle. Jeder gute Stoß ist zu
hören, gibt Tempo und Vorsprung vor dem Weißwasser und kostet etwas schnelle Energie. Pumpe, um einen schnell brechenden
Abschnitt zu passieren oder Platz für einen Cutback zu schaffen, und lass dann los: Du kommst zurück zum Weißwasser. Pumpst du
dauernd, landest du auf der flachen Schulter.

Das gewonnene Tempo klingt nach ein paar Sekunden ab. In Arcade kostet jeder Stoß weniger, und die Option **Timing** auf Weit
macht den Rhythmus leichter. Ein Ritt auf dem Weißwasser oder auf einer noch nicht gebrochenen Dünung kennt kein Pumpen.

## Die Manöver

Wenn Welle und Linie es erlauben, erscheinen ein Name und eine Anzeige. Drücke im Grünen die <kbd>Leertaste</kbd>, oder lass es: Es
passiert nichts Schlimmes. Knapp neben dem Grünen kostet dich das Tempo. Weit daneben stürzt du.

<div class="shots">
<figure><img src="/shots/bottom-turn.png" alt="Ein Bottom turn unten an der Welle"><figcaption><strong>Bottom turn</strong>: unten an der Welle, mit etwas Tempo</figcaption></figure>
<figure><img src="/shots/cutback.png" alt="Ein Cutback weit auf der Schulter"><figcaption><strong>Cutback</strong>: weit auf der Schulter, zurück zum Weißwasser</figcaption></figure>
<figure><img src="/shots/carve.png" alt="Ein Carve in der Mitte der Welle, mit Gischt"><figcaption><strong>Carve</strong>: in der Mitte der Welle, mit viel Tempo</figcaption></figure>
<figure><img src="/shots/snap.png" alt="Ein Snap oben an der Welle, am frühen Morgen"><figcaption><strong>Snap</strong>: hoch oben an einer steilen Welle</figcaption></figure>
</div>

Das Spiel bietet nie zweimal hintereinander dasselbe an: Ändere deine Linie, fahr hinunter und wieder hinauf.

Drei weitere werden frei, wenn dein [Surfniveau](../02-prepare/03-character.md#niveau-und-ausdauer) steigt: **Floater**, dann **Tube**, dann **Aerial**.

Die Manöver ziehen weite Linien, die du in Ruhe verfolgen kannst. Ein Cutback steigt zur Lippe, fährt zurück hinunter zum Weißwasser, dreht und läuft wieder mit der Welle. Ein längeres Board zieht sie enger und findet sie etwas schwerer. Im Weißwasser gibt es keine.

Jedes Manöver kostet **Schnellkraft**, den Blitz: der Bottom turn am wenigsten, der Aerial am meisten. Hast du zu wenig, gelingt es
schwächer: Es reicht weniger weit und lässt dich langsamer. Wird der Blitzring unter einem Angebot rot, kannst du es nicht
voll bezahlen: Lass es aus, die Kraft kommt wieder.

<img src="/shots/manoeuvre-short.png" alt="Ein angebotener Bottom turn, während der Blitzring rot und leer ist (Text auf Englisch)">

## Zwei Ansichten

Drücke im Ritt <kbd>V</kbd>, um ihn von oben oder von vorn zu sehen. Es ist derselbe Ritt mit denselben Tasten: Rechts ist rechts,
hoch geht es zur Lippe. Das Spiel merkt sich die letzte Ansicht. Du kannst sie auch in den
[Optionen](../01-start/02-menu-and-options.md#optionen) wählen.

<img src="/shots/ride-above.png" alt="Derselbe Ritt von oben: der Surfer vor dem Weißwasser, mit der Anzeige für einen Cutback">

Im Weißwasser zeigt die Ansicht von vorn von der Welle nur den Schaum.

## Wie ein Ritt endet

**Macht zu!** warnt dich, dass die Welle vor dir gleich auf einmal fällt. Nutze, was übrig ist, oder steig aus.

<img src="/shots/closing-out.png" alt="Die Warnung, dass die Welle zumacht, unter dem Surfer oben an der Welle">

| Das Spiel sagt | Was passiert ist |
|---|---|
| Sauber ausgestiegen | Du bist oben hinaus: Lass an der Lippe, weg vom Weißwasser, hoch los und halte es dann wieder gedrückt |
| Die Welle lief aus | Sie kam in tiefes Wasser oder ans Ufer |
| Die Welle lief davon | Du warst zu langsam oder zu weit auf der Schulter |
| Die Welle machte zu | Sie fiel auf einmal, mit dir mittendrin |
| Vom Weißwasser erwischt | Das Weißwasser hat dich eingeholt: ein Sturz |
| Sturz bei einem Manöver | Du hast viel zu früh oder zu spät gedrückt |
| Mit einem Surfer kollidiert | Du bist in den Surfer gefahren, der dir die Welle nahm: ein Sturz |
| Die Dünung wurde zu schwach | Ritt auf der Dünung: Nichts schob mehr |
| Die Dünung wurde zu langsam | Ritt auf der Dünung: Sie wurde zu langsam |
| Vor dem Brechen losgelassen | Ritt auf der Dünung: Sie war kurz vor dem Brechen |

Danach nennt eine Zeile die Länge, die Zeit, die Höhe der Welle und die Zahl der Manöver. Paddle wieder hinaus, oder geh
zurück auf den Sand.

Ein Ritt, der in die Felsen einer Buhne führt, endet ohne Sturz.

<img src="/shots/ride-result.png" alt="Das Ende eines Ritts: Die Welle machte zu, 142 m in 17 s, Welle 2,4 m, 3 Manöver (Text auf Englisch)">
