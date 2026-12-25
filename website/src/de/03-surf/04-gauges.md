---
title: Die Anzeigen
description: Ausdauer, Schnellkraft, Atem, ihre weißen Marken und der Komfortbalken.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/hud/HudPainter.java -->

# Die Anzeigen

Sie stehen oben links, sobald du im Wasser bist.

<img src="/shots/gauges.png" alt="Die Anzeigen am Anfang: die Ausdauer mit einem Herz, die Schnellkraft mit einem Blitz, der Atem mit Blasen und darunter der Komfort, alle in bestem Zustand">

| Anzeige | Zeichen | Was sie ist |
|---|---|---|
| Ausdauer | Ein Herz, der dicke Balken | Deine ganze Session. Ist sie leer, ist Schluss |
| Schnellkraft | Ein Blitz, der dünne gelbe Balken | Sprint, Welle, Aufstehen, Manöver |
| Atem | Blasen, der hellblaue Balken | Was dir nach der Zeit im Schaum bleibt |
| Komfort | Ein Thermometer | Links kalt, rechts warm |

## Die Ausdauer

Sie bezahlt fast alles: Paddeln, gebrochene Wellen, Stürze, Surfen. Sie kommt zurück, wenn du dich ausruhst: langsam beim
Treiben, viel schneller auf dem Sand.

- Nach einer gebrochenen Welle blinkt kurz, was sie gekostet hat.
- Ist nur noch wenig übrig, wird der Balken **rot**.

<img src="/shots/gauges-low.png" alt="Wenig Ausdauer: Der Balken ist rot, und der Teil hinter der weißen Marke fällt weg">

## Die Schnellkraft

Jedes Tippen im Sprint kostet etwas davon, ebenso das Paddeln für eine Welle, das Aufstehen und jedes [Manöver](./03-riding.md#die-manover).
Die fünf kleinen Striche unter dem Balken zeigen, wie schnell du tippst.

<img src="/shots/gauges-sprint.png" alt="Mitten im Sprint: Der Blitzbalken ist halb leer, und alle fünf Striche leuchten">

Ist sie leer, wird der Balken rot, und der Sprint bewirkt einige Sekunden lang nichts. Paddle langsam oder lass dich treiben:
Sie kommt schnell zurück. Rot wird er auch unter einem Manöver, das mehr kostet, als noch da ist.

<img src="/shots/gauges-out-of-breath.png" alt="Keine Schnellkraft mehr: Der Blitzbalken ist rot und fast leer">

## Der Atem

Der Schaum nimmt dir den Atem: ein verpasster Duckdive, ein verpasster Take-off, ein Sturz oder eine Welle, die zumacht. Ein
weggeworfenes Brett auch ein wenig. Ein guter Duckdive erhält ihn. Er kommt an der Oberfläche zurück, in Ruhe schneller.

| Atembalken | Was er bedeutet |
|---|---|
| Hellblau | Alles in Ordnung |
| Orange | Er wird knapp: Tauch unter den Wellen durch oder ruh dich aus dem Schaum heraus aus |
| Rot, blinkend | Gefahr: Deine Ausdauer fällt schnell. Raus aus dem Schaum und treiben |

<img src="/shots/breath-danger.png" alt="Außer Atem im Schaum: Der Blasenbalken ist rot, und eine Zeile sagt, rauszugehen und zu treiben (Text auf Englisch)">

## Die weißen Marken

Herz und Blitz haben eine weiße Marke: Weiter füllt das Ausruhen den Balken nicht. Die Marken sinken mit der Zeit und der
Anstrengung, ein wenig bei jedem Zug und mehr bei einem Sturz, und sie steigen erst zur nächsten Session wieder. Der matte
Teil hinter der Marke fällt weg. Der Atem hat keine Marke.

So hat eine Session ein natürliches Ende. Wenn die Marke des Herzens tief steht, ist es Zeit für deine letzte Welle.

## Der Komfort

Der Zeiger sollte im **Grünen** bleiben. Die Wassertemperatur und [dein Anzug](../02-prepare/02-equipment.md) entscheiden,
wohin er wandert; Paddeln wärmt dich, Treiben kühlt dich ab.

| Zeiger | Was er bewirkt |
|---|---|
| Im Grünen | Nichts: Alles in Ordnung |
| Im Blauen, zu kalt | Deine Ausdauer läuft aus, und Ausruhen bringt sie nicht zurück |
| Im Orangen, zu warm | Paddeln kostet mehr Ausdauer |

<div class="shots">
<figure><img src="/shots/gauges-cold.png" alt="Zu kalt: Der Zeiger ist am blauen Ende, das blinkt"><figcaption>Zu kalt: Geh raus, oder paddle weiter</figcaption></figure>
<figure><img src="/shots/gauges-hot.png" alt="Zu warm: Der Zeiger ist am orangen Ende, das blinkt"><figcaption>Zu warm: Lass dich eine Weile treiben</figcaption></figure>
</div>

Mit dem empfohlenen Anzug bleibt der Zeiger im Grünen, egal was du tust.

## Keine Ausdauer mehr

<img src="/shots/gauges-exhausted.png" alt="Keine Ausdauer mehr: Der Balken mit dem Herz ist leer">

Ist sie leer, kannst du weder tauchen noch sprinten noch Wellen nehmen, und Ausruhen ändert daran nichts. Geh zurück auf den
Sand: Dort endet die Session. Brauchst du zu lange, endet sie von selbst.
