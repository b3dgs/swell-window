---
title: Die Anzeigen
description: Ausdauer, Puste, ihre weißen Marken und der Komfortbalken.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/hud/HudPainter.java -->

# Die Anzeigen

Sie stehen oben links, sobald du im Wasser bist.

<img src="/shots/gauges.png" alt="Die Anzeigen am Anfang: die Ausdauer mit einem Herz, die Puste mit einem Blitz und darunter der Komfort, alle in bestem Zustand">

| Anzeige | Zeichen | Was sie ist |
|---|---|---|
| Ausdauer | Ein Herz, der dicke Balken | Deine ganze Session. Ist sie leer, ist Schluss |
| Puste | Ein Blitz, der dünne gelbe Balken | Einige Sekunden Sprint |
| Komfort | Ein Thermometer | Links kalt, rechts warm |

## Die Ausdauer

Sie bezahlt fast alles: Paddeln, gebrochene Wellen, Stürze, Surfen. Sie kommt zurück, wenn du dich ausruhst: langsam beim
Treiben, viel schneller auf dem Sand.

- Nach einer gebrochenen Welle blinkt kurz, was sie gekostet hat.
- Ist nur noch wenig übrig, wird der Balken **rot**.

<img src="/shots/gauges-low.png" alt="Wenig Ausdauer: Der Balken ist rot, und der Teil hinter der weißen Marke fällt weg">

## Die Puste

Jedes Tippen im Sprint kostet etwas davon, das Paddeln für eine Welle auch. Die fünf kleinen Striche unter dem Balken
zeigen, wie schnell du tippst.

<img src="/shots/gauges-sprint.png" alt="Mitten im Sprint: Die Puste ist halb leer, und alle fünf Striche leuchten">

Ist sie leer, wird der Balken rot, und der Sprint bewirkt einige Sekunden lang nichts. Paddle langsam oder lass dich
treiben: Sie kommt schnell zurück. Sonst verlierst du nichts.

<img src="/shots/gauges-out-of-breath.png" alt="Aus der Puste: Der dünne Balken ist rot und fast leer">

## Die weißen Marken

Jeder der beiden Balken hat eine weiße Marke: Weiter füllt ihn das Ausruhen nicht. Die Marken sinken mit der Zeit und der
Anstrengung, ein wenig bei jedem Zug und mehr bei einem Sturz, und sie steigen erst zur nächsten Session wieder. Der matte
Teil hinter der Marke fällt weg.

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
