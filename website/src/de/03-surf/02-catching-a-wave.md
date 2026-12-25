---
title: Eine Welle nehmen
description: Der gelbe Ring, der Moment zum Paddeln, das Tempo und das Aufstehen.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json -->

# Eine Welle nehmen

Du bist hinter den gebrochenen Wellen. Halte an, und dein Surfer setzt sich aufs Board. Jetzt musst du am richtigen Ort sein
und dann zur richtigen Zeit paddeln.

## 1. Paddle zum gelben Ring

Der Ring auf dem Wasser ist der Platz, um auf die nächste gute Welle zu warten. Die Pfeile daneben zeigen, zu welcher Seite
sie sich öffnet. Kein Pfeil heißt: Die Welle macht sofort zu.

Der Ring ist dick und bevorzugt eine Welle, die sich öffnet: Macht die nächste sofort zu, geht er zu einer, die sich öffnet und bald kommt, auch wenn sie etwas kleiner ist.

<img src="/shots/lineup.png" alt="Der gelbe Ring auf dem Wasser mit zwei Pfeilen nach links und dem Hinweis, der ihn erklärt">

Der Ring verblasst, wenn du darin bist, und wandert mit jeder neuen Welle. Liegt er außerhalb des Bildes, zeigt eine kleine
Tafel am Rand Richtung und Entfernung.

<img src="/shots/way-on-the-side.png" alt="Die Tafel am Bildrand: ein Pfeil nach rechts und 185 m">

## 2. Paddle, wenn das Spiel es sagt

Eine Welle kommt, und **Jetzt paddeln!** erscheint mit seiner Taste. Dreh dich zum Strand, halte runter gedrückt und tippe schnell auf <kbd>F</kbd>, bis dich die Welle anhebt.

<img src="/shots/paddle-now.png" alt="Der Surfer auf dem Board, die Welle dahinter und der Ruf zu paddeln mit der Taste F (Text auf Englisch)">

Eine Tafel mit zwei Balken öffnet sich, sie heißt **Paddeln!**, solange du tippen musst. Der dünne ist dein **Tempo**: Er muss über die weiße Marke kommen und wird von Orange zu Grün, wenn du schnell genug bist. Oben zeigt eine Zeile die Taste.

<img src="/shots/pace.png" alt="Die Tafel zum Paddeln: Das Tempo ist noch orange, unter seiner weißen Marke (Text auf Englisch)">

Doch nicht? Bewege dich aufs Meer hinaus, und du lässt die Welle ziehen.

## 3. Steh auf

Wenn die Welle dein Board anhebt, steht auf der Tafel **Aufstehen**, und der Zeiger läuft über den oberen Balken. Drücke im Grünen die <kbd>Leertaste</kbd> und paddle bis dahin weiter. Hältst du in diesem Moment eine Seite gedrückt, fährst du dorthin; sonst nimmst du die Seite, die sich öffnet.

<img src="/shots/stand-up.png" alt="Das Tempo ist grün, und der Zeiger nähert sich dem grünen Teil: Zeit zum Aufstehen">

## Im Weißwasser surfen

Auch eine schon gebrochene Welle lässt sich surfen, so wie ein Anfänger es tut.

1. Warte auf der Strandseite der Brechzone, wo das Weißwasser läuft, und dreh dich zum Strand.
2. Wenn das Weißwasser kommt und **Jetzt paddeln!** erscheint, tippe auf <kbd>F</kbd>. Derselbe Druck legt die Anzeige zum Durchtauchen dieses Weißwassers beiseite.
3. Drücke im Grünen die <kbd>Leertaste</kbd> zum Aufstehen. Das ist leichter als auf einer Welle, und du brauchst weniger Tempo.

<div class="shots">
<figure><img src="/shots/foam-front.png" alt="Ein Ritt im Weißwasser von vorn: nur Schaum und der Surfer an seinem Fuß"><figcaption>Von vorn: nur Weißwasser</figcaption></figure>
<figure><img src="/shots/foam-above.png" alt="Ein Ritt im Weißwasser von oben: der Surfer auf dem Schaum, Richtung Strand"><figcaption>Von oben: geradeaus zum Strand</figcaption></figure>
</div>

- **Nicht zu groß.** Das Weißwasser darf dort, wo du bist, höchstens 1,2 m hoch sein. Sonst sagt das Spiel **Schaum zu groß!**: Du kannst noch durchtauchen. Weißwasser verliert unterwegs an Höhe: Warte näher am Strand.
- **Lang genug.** Das Weißwasser muss noch einige Sekunden weiterlaufen. Über tieferem Wasser hinter einer Sandbank tut ein kleines das oft nicht.
- **Geradeaus zum Strand.** Links und rechts bringen dich zur Seite. Kein Manöver wird angeboten, und hoch und runter bewirken nichts.
- **Wenn es misslingt.** Zu langsam oder kein Druck im Grünen: Das Weißwasser rollt über dich und kostet halb so viel Ausdauer wie ein Sturz.

Bricht die Welle, für die du paddelst, auf dir und ist ihr Weißwasser klein genug, reitest du dieses Weißwasser.

## Wenn es schiefgeht

| Das Spiel sagt | Warum | Beim nächsten Mal |
|---|---|---|
| Zu langsam! | Dein Tempo lag unter der weißen Marke: Sie lief unter dir durch | Tippe schneller, bis das Tempo grün ist |
| Hier zu flach! | Sie ist dort nicht steil genug, zu weit draußen oder zu weit vom Peak: Sie lief unter dir durch | Warte etwas näher am Peak |
| Bricht hier schon! | Das Weißwasser ist dort zu groß zum Surfen: Du fällst hinein | Warte etwas weiter draußen |
| Welle verpasst | Du hast außerhalb des grünen Bereichs gedrückt oder gar nicht: Sie lief unter dir durch | Drücke, wenn der Zeiger im grünen Bereich ist |
| Zu spät! | Du hast nicht im grünen Bereich gedrückt, und sie brach auf dir, mit zu großem Weißwasser: Du fällst hinein | Steh früher auf |

Zufall ist nicht im Spiel: Ein Druck im grünen Bereich scheitert nur aus einem der ersten drei Gründe.

Leichter Landwind und ausgeruhte Arme machen alles einfacher. Ist deine Ausdauer leer, kannst du keine Wellen mehr nehmen.
