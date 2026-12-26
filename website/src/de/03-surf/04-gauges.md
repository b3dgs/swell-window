---
title: Der Bildschirm und die Anzeigen
description: "Die Zeiten, der Kompass, die Bedingungen und die vier runden Anzeigen: Ausdauer, Schnellkraft, Atem und Komfort."
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/hud/HudPainter.java, game/src/main/java/com/b3dgs/swellwindow/hud/HudRingPainter.java, game/src/main/java/com/b3dgs/swellwindow/hud/HudCompass.java -->

# Der Bildschirm und die Anzeigen

Während einer Session zeigt dir der Bildschirm die Uhrzeit, den Wind, die Wellen und den Zustand deines Körpers. Kompass, Zeiten und am Computer die Bedingungen sind auch auf dem Sand zu sehen. Die Anzeigen erscheinen, sobald du im Wasser bist.

## Was wo ist

<img src="/shots/interface.png" alt="Der Bildschirm im Wasser am Computer: zwei Zeiten oben links, ein Hinweis oben, der Kompass oben rechts, vier runde Anzeigen unten links und die Bedingungen unten rechts (Text auf Englisch)">

| Stelle | Was dort ist |
|---|---|
| Oben links | Zwei Zeiten |
| Oben in der Mitte | Ein Hinweis oder das Ergebnis deines letzten Ritts |
| Oben rechts | Der Kompass. Der Pauseknopf steht links davon, wenn er zu sehen ist |
| Unten links | Die vier runden Anzeigen |
| Unter deinem Surfer | Die Anzeige eines Drucks: Duckdive, Aufstehen, Manöver |
| Unten rechts | Am Computer die Bedingungen. Am Touchscreen deine zwei Knöpfe |
| An den Seiten | Richtung und Entfernung der anderen Peaks |

Am Touchscreen gibt es kein Feld der Bedingungen: Die zwei Knöpfe nehmen seine Ecke ein.

<img src="/shots/interface-touch.png" alt="Derselbe Moment am Touchscreen: die zwei großen Knöpfe unten rechts anstelle der Bedingungen (Text auf Englisch)">

## Die zwei Zeiten

- Oben, mit einer Uhr: die Uhrzeit deines Geräts, im 24-Stunden-Format. Sie läuft auch in der Pause, damit du weißt, wann du aufhören solltest.
- Darunter, mit einer Stoppuhr: wie lange du in dieser Session bist. Sie beginnt bei null und steht in der Pause.

## Der Kompass

Der Strand liegt an der Westküste Frankreichs: Der Ozean ist im Westen, oben im Bild, die Düne im Osten, unten, Norden rechts und Süden links.

- Der **Pfeil** geht mit dem Wind: Er zeigt dorthin, wohin der Wind weht. Sein Ende liegt auf der Seite, von der er kommt.
- Die **Kämme** außerhalb des Zifferblatts liegen auf der Seite, von der die Wellen kommen, und bewegen sich mit ihnen.
- Der **Ring** nennt die Seite des Windes. Er leuchtet nicht, und der Pfeil ist blass, wenn kaum Wind weht.

<div class="shots">
<figure><img src="/shots/compass-offshore.png" alt="Der Kompass mit grünem Ring unten: Der Wind kommt vom Land"><figcaption><strong>Grün</strong>: offshore, vom Land. Am besten</figcaption></figure>
<figure><img src="/shots/compass-cross-shore.png" alt="Der Kompass mit gelbem Ring auf beiden Seiten: Der Wind weht am Strand entlang"><figcaption><strong>Gelb</strong>: cross-shore, am Strand entlang</figcaption></figure>
<figure><img src="/shots/compass-onshore.png" alt="Der Kompass mit rotem Ring oben: Der Wind kommt vom Meer"><figcaption><strong>Rot</strong>: onshore, vom Ozean</figcaption></figure>
</div>

## Die Bedingungen

Am Computer zeigt das Feld unten rechts die Windstärke, die Höhe der Wellen, die Tide mit einem Pfeil, ob sie steigt oder fällt, und die Periode der Dünung. Es nutzt die [Einheiten der Optionen](../01-start/02-menu-and-options.md#options). Wo die Wellen brechen, sind sie oft höher. Am Telefon schaust du in den [Kalender](../02-prepare/01-forecast.md), bevor du losziehst.

## Die Anzeigen

Vier runde Anzeigen stehen unten links. Jeder Ring füllt sich im Uhrzeigersinn um sein Zeichen. Ein Warnzeichen unten an einem Ring will deine Aufmerksamkeit.

<img src="/shots/gauges.png" alt="Die vier runden Anzeigen in Bestform: ein Herz für die Ausdauer, ein Blitz für die Schnellkraft, Blasen für den Atem und ein Thermometer für den Komfort">

| Anzeige | Zeichen | Was sie ist |
|---|---|---|
| Ausdauer | Ein Herz | Deine ganze Session. Leer, ist es vorbei |
| Schnellkraft | Ein Blitz, ein gelber Ring | Sprint, Welle, Aufstehen, Manöver |
| Atem | Blasen, ein blassblauer Ring | Was dir nach Zeit im Weißwasser bleibt |
| Komfort | Ein Thermometer | Kälte im Blauen, Hitze im Orangen, gut im Grünen |

## Die Ausdauer

Sie bezahlt fast alles: Paddeln, gebrochene Wellen passieren, Stürze, Surfen. Sie kommt zurück, wenn du ruhst: langsam,
wenn du treibst, viel schneller auf dem Sand.

- Nach einer gebrochenen Welle blinkt kurz, was sie dich gekostet hat.
- Ist wenig übrig, wird der Ring **rot** und zeigt das Warnzeichen.

<img src="/shots/gauges-low.png" alt="Wenig Ausdauer: Der Herzring ist rot, mit Warnzeichen, und der Teil hinter der weißen Kerbe ist außer Betrieb">

## Die Schnellkraft

Jeder Tastendruck im Sprint nimmt etwas davon, ebenso das Anpaddeln einer Welle, das Aufstehen und jedes [Manöver](./03-riding.md#die-manöver).
Beim Paddeln zeigen fünf kleine Marken im Ring, wie schnell du tippst.

<img src="/shots/gauges-sprint.png" alt="Im Sprint: Die fünf Marken im Blitzring leuchten">

Ist er leer, wird der Ring rot, und der Sprint tut ein paar Sekunden nichts. Paddle langsam oder treibe: Er füllt sich bald wieder.
Unter einem Manöver, das mehr kostet, als übrig ist, wird er auch rot.

<img src="/shots/gauges-out-of-breath.png" alt="Keine Schnellkraft mehr: Der Blitzring ist leer und rot">

## Der Atem

Das Weißwasser raubt dir den Atem: ein verpatzter Duckdive, ein verpatzter Take-off, ein Sturz oder eine Welle, die auf einmal zumacht. Auch ein
weggeworfenes Board kostet ein wenig. Ein guter Duckdive bewahrt ihn. Er kommt an der Oberfläche zurück, schneller in Ruhe.

| Atemring | Was er bedeutet |
|---|---|
| Blassblau | Alles gut |
| Orange | Wird knapp: Tauch unter den Wellen durch oder ruh dich außerhalb des Schaums aus |
| Rot, blinkend | Gefahr: Deine Ausdauer fällt schnell. Raus aus dem Schaum und treiben lassen |

<img src="/shots/breath-danger.png" alt="Außer Atem im Weißwasser: Der Blasenring ist rot, und eine Zeile sagt, du sollst raus und dich treiben lassen (Text auf Englisch)">

## Die weißen Kerben

Herz und Blitz haben eine weiße Kerbe: Ruhe füllt den Ring nicht darüber hinaus. Die Kerben sinken mit Zeit und Anstrengung,
ein wenig bei jedem Paddelzug und mehr bei einem Sturz, und steigen erst in der nächsten Session wieder. Der matte Teil hinter
der Kerbe ist außer Betrieb. Der Atem hat keine Kerbe.

So hat eine Session ein natürliches Ende. Steht die Herzkerbe tief, ist es Zeit, deine letzte Welle zu wählen.

## Der Komfort

Der Zeiger sollte im **Grünen** bleiben, oben am Ring. Die Wassertemperatur und
[dein Anzug](../02-prepare/02-equipment.md) entscheiden, wohin er geht; Paddeln wärmt dich, Treiben kühlt dich.

| Zeiger | Was er bewirkt |
|---|---|
| Im Grünen | Nichts: Dir geht es gut |
| Im Blauen, zu kalt | Deine Ausdauer schwindet, und Ruhe bringt sie nicht zurück |
| Im Orangen, zu heiß | Paddeln kostet mehr Ausdauer |

<div class="shots">
<figure><img src="/shots/gauges-cold.png" alt="Zu kalt: Der Zeiger steht am blauen Ende des Rings, mit Warnzeichen"><figcaption>Zu kalt: raus, oder paddle weiter</figcaption></figure>
<figure><img src="/shots/gauges-hot.png" alt="Zu heiß: Der Zeiger steht am orangen Ende des Rings, mit Warnzeichen"><figcaption>Zu heiß: treibe eine Weile</figcaption></figure>
</div>

Mit dem empfohlenen Anzug bleibt der Zeiger im Grünen, was du auch tust.

## Keine Ausdauer mehr

<img src="/shots/gauges-exhausted.png" alt="Keine Ausdauer mehr: Der Herzring ist leer">

Ist er leer, kannst du weder tauchen noch sprinten noch Wellen nehmen, und Ausruhen ändert das nicht. Geh zurück auf den Sand: Dort
endet die Session. Brauchst du zu lange, endet sie von selbst.
