---
title: Rauspaddeln
description: Mit Duckdive, weggeworfenem Brett und Sprint an den gebrochenen Wellen vorbei.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json -->

# Rauspaddeln

Geh zu Fuß ins Meer. Ist das Wasser tief genug, legst du dich aufs Board, das Bild rückt näher, und die
[Anzeigen](./04-gauges.md) erscheinen. Ab jetzt hältst du eine Richtung gedrückt, um zu paddeln.

## Der Duckdive

Wenn eine gebrochene Welle auf dich zukommt, öffnet sich unter dir eine Anzeige. Der Zeiger läuft zum grünen Teil und
erreicht die gelbe Linie genau dann, wenn der Schaum da ist. Drücke im Grünen die <kbd>Leertaste</kbd>.

Ab der Länge des Funboards (Funboard, Soft Top, Gun, Longboard) drückt niemand das Board unter die Welle: Die Anzeige heißt **Turtle Roll**, und du drückst genauso. Ohne Board heißt sie **Tauch ab!**

<img src="/shots/duck-dive.png" alt="Eine gebrochene Welle kommt: Die Anzeige Turtle Roll ist offen, mit grünem Teil und gelbem Strich (Text auf Englisch)">

| Das Spiel sagt | Was passiert ist |
|---|---|
| Gut! | Du bist unter der Welle durch und hast fast nichts verloren |
| Etwas früh, Etwas spät | Du bist durch, aber es hat mehr gekostet |
| Zu früh!, Verpasst! | Die Welle nimmt dich mit: Du wirst im Schaum Richtung Strand gewirbelt |

<div class="shots">
<figure><img src="/shots/duck-dive-good.png" alt="Ein guter Duckdive: Der Surfer ist unter dem Schaum"><figcaption>Gut: Du bist unter dem Schaum</figcaption></figure>
<figure><img src="/shots/tumble.png" alt="Ein verpasster Duckdive: Der Surfer wirbelt im Schaum"><figcaption>Verpasst: Der Schaum trägt dich Richtung Strand</figcaption></figure>
</div>

Du hast nur einen Druck pro Welle: Tippe nicht wild herum. Der grüne Teil ist kleiner bei einer stärkeren Welle, mit einem
größeren Board und wenn du müde bist.

Ein guter Duckdive erhält deinen [Atem](./04-gauges.md#der-atem); ein schwacher oder verpasster kostet etwas davon.

## Das Brett wegwerfen

Manche Wellen sind zu stark für einen Duckdive. Dann ist die Anzeige **orange** und von Anfang an offen: Drücke irgendwann,
bevor die Welle trifft. Du wirfst dein Brett weg und tauchst ohne es durch. Das klappt immer, kostet aber Ausdauer und
Strecke, und danach steigst du wieder auf.

<img src="/shots/throw-the-board.png" alt="Eine zu starke Welle: die orange Anzeige zum Wegwerfen des Bretts">

## Der Sprint

Tippe schnell <kbd>F</kbd>, um bis doppelt so schnell zu paddeln. Der Sprint kostet Schnellkraft, die in ein paar Sekunden leer ist
und ein paar Sekunden später wiederkommt. Spare sie für den richtigen Moment:

- zwischen zwei Wellen, um durch die Zone zu kommen, in der sie brechen;
- um eine Rinne zu erreichen;
- nie die ganze Strecke: ohne Schnellkraft paddelst du nur noch.

## Die Dünung unter deinem Board

Paddelst du über eine noch nicht gebrochene Welle, siehst du sie: Das Board hebt sich auf dem Kamm und sinkt im Tal, über dunklerem
Wasser mit zwei Ringen darum. Die anderen Surfer treiben ebenso. Das ist nur fürs Auge: Dein Platz für die Spielregeln ändert sich
nicht.

## Wie weit du kommst

Du kannst weit über die Brandung hinaus paddeln und lange am Strand entlang. Hinter der Grenze zum offenen Meer treibt dich eine
Strömung zurück: keine Wand, du wirst langsamer und kommst zurück, wenn du loslässt. Das Spiel sagt **Das offene Meer treibt
dich zurück**, oder dass die Wellen weiter draußen brechen, als du kannst. An beiden Enden der Küste heißt es **Hier endet der
Strand**: Kehr um, es gibt andere Peaks.

## Rauspaddeln, kurz gesagt

1. Warte auf dem Sand das Ende eines Sets ab.
2. Geh durch das dunkle Wasser einer Rinne hinein.
3. Paddle in deinem Tempo und tauche unter allem durch, was kommt.
4. Sprinte durch die letzte Schaumlinie.
5. Ruh dich draußen aus: Lass die Tasten los und treibe.

::: warning Große Tage
Wenn eine Zeile sagt, dass die Wellen weiter draußen brechen, als du kannst, ist das Meer zu groß: Du kommst nicht durch.
Komm an einem anderen Tag wieder.
:::
