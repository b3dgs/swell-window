---
title: L'écran et les jauges
description: "Les heures, la boussole, les conditions et les quatre jauges rondes : endurance, énergie rapide, souffle et confort."
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/hud/HudPainter.java, game/src/main/java/com/b3dgs/swellwindow/hud/HudRingPainter.java, game/src/main/java/com/b3dgs/swellwindow/hud/HudCompass.java -->

# L'écran et les jauges

Pendant une session, l'écran te donne l'heure, le vent, les vagues et l'état de ton corps. La boussole, les heures et, sur ordinateur, les conditions s'affichent aussi sur le sable. Les jauges apparaissent dès que tu es dans l'eau.

## Où est quoi

<img src="/shots/interface.png" alt="L'écran dans l'eau sur ordinateur : deux heures en haut à gauche, un conseil en haut, la boussole en haut à droite, quatre jauges rondes en bas à gauche et les conditions en bas à droite (texte en anglais)">

| Endroit | Ce qu'il y a |
|---|---|
| En haut à gauche | Deux temps |
| En haut au milieu | Un conseil, ou le résultat de ton dernier ride |
| En haut à droite | La boussole. Le bouton de pause est à sa gauche quand il s'affiche |
| En bas à gauche | Les quatre jauges rondes |
| Sous ton surfeur | La jauge d'un appui : canard, lever, manœuvre |
| En bas à droite | Sur ordinateur, les conditions. Sur écran tactile, tes deux boutons |
| Sur les côtés | La direction et la distance des autres pics |

Sur un écran tactile, il n'y a pas le panneau des conditions : les deux boutons prennent son coin.

<img src="/shots/interface-touch.png" alt="Le même moment sur un écran tactile : les deux grands boutons en bas à droite, à la place des conditions (texte en anglais)">

## Les deux temps

- En haut, avec une horloge : l'heure de ton appareil, sur 24 heures. Elle avance aussi pendant la pause, pour savoir quand arrêter de jouer.
- En dessous, avec un chronomètre : depuis combien de temps tu es dans cette session. Il part de zéro et s'arrête pendant la pause.

## La boussole

La plage est sur la côte ouest de la France : l'océan est à l'ouest, en haut de l'écran, la dune à l'est, en bas, le nord à droite et le sud à gauche.

- La **flèche** suit le vent : elle pointe là où il va. Sa queue est du côté d'où il vient.
- Les **crêtes** hors du cadran sont du côté d'où viennent les vagues, et avancent avec elles.
- L'**anneau** donne le côté du vent. Il n'est pas allumé, et la flèche est pâle, quand il n'y a presque pas de vent.

<div class="shots">
<figure><img src="/shots/compass-offshore.png" alt="La boussole avec un anneau vert en bas : le vent vient de la terre"><figcaption><strong>Vert</strong> : vent de terre (offshore). Le meilleur</figcaption></figure>
<figure><img src="/shots/compass-cross-shore.png" alt="La boussole avec un anneau jaune des deux côtés : le vent souffle le long de la plage"><figcaption><strong>Jaune</strong> : de travers (cross-shore), le long de la plage</figcaption></figure>
<figure><img src="/shots/compass-onshore.png" alt="La boussole avec un anneau rouge en haut : le vent vient de l'océan"><figcaption><strong>Rouge</strong> : de mer (onshore), de l'océan</figcaption></figure>
</div>

## Les conditions

Sur ordinateur, le panneau en bas à droite donne la force du vent, la hauteur des vagues, la marée avec une flèche qui dit si elle monte ou descend, et la période de la houle. Il utilise les [unités des options](../01-start/02-menu-and-options.md#options). Les vagues sont souvent plus hautes là où elles cassent. Sur un téléphone, regarde le [calendrier](../02-prepare/01-forecast.md) avant de partir.

## Les jauges

Quatre jauges rondes sont en bas à gauche. Chaque anneau se remplit dans le sens des aiguilles autour de son signe. Un panneau d'alerte au bas d'un anneau demande ton attention.

<img src="/shots/gauges.png" alt="Les quatre jauges rondes au mieux : un cœur pour l'endurance, un éclair pour l'énergie rapide, des bulles pour le souffle et un thermomètre pour le confort">

| Jauge | Signe | Ce que c'est |
|---|---|---|
| Endurance | Un cœur | Toute ta session. Vide, c'est fini |
| Énergie rapide | Un éclair, un anneau jaune | Sprint, vague, lever, manœuvres |
| Souffle | Des bulles, un anneau bleu pâle | Ce qui te reste après du temps dans la mousse |
| Confort | Un thermomètre | Le froid dans le bleu, le chaud dans l'orange, bien dans le vert |

## L'endurance

Elle paie presque tout : ramer, passer les mousses, les chutes, surfer. Elle revient quand tu te reposes : doucement
quand tu flottes, bien plus vite sur le sable.

- Après une vague cassée, ce qu'elle t'a coûté clignote un instant.
- Quand il en reste peu, l'anneau devient **rouge** et affiche le panneau d'alerte.

<img src="/shots/gauges-low.png" alt="Peu d'endurance : l'anneau du cœur est rouge, avec un panneau d'alerte, et la partie au-delà de l'encoche blanche est hors service">

## L'énergie rapide

Chaque coup de sprint en prend un peu, comme ramer pour une vague, te lever et chaque [manœuvre](./03-riding.md#les-manœuvres).
Pendant que tu rames, cinq petites marques dans l'anneau montrent à quelle vitesse tu tapotes.

<img src="/shots/gauges-sprint.png" alt="En plein sprint : les cinq marques dans l'anneau de l'éclair sont allumées">

Vide, l'anneau devient rouge et le sprint ne fait plus rien pendant quelques secondes. Rame doucement ou flotte : elle revient
vite. Il devient rouge aussi sous une manœuvre qui coûte plus que ce qui reste.

<img src="/shots/gauges-out-of-breath.png" alt="Plus d'énergie rapide : l'anneau de l'éclair est vide et rouge">

## Le souffle

La mousse te prend ton souffle : un canard raté, un take-off raté, une chute ou une vague qui ferme. Lâcher ta planche aussi,
un peu. Un bon canard le garde. Il revient à la surface, plus vite au repos.

| Anneau du souffle | Ce que ça veut dire |
|---|---|
| Bleu pâle | Tout va bien |
| Orange | Il baisse : passe sous les vagues, ou repose-toi hors de l'écume |
| Rouge, clignotant | Danger : ton endurance chute. Sors de l'écume et flotte |

<img src="/shots/breath-danger.png" alt="À bout de souffle dans la mousse : l'anneau des bulles est rouge et une ligne dit de sortir et de flotter (texte en anglais)">

## Les encoches blanches

Le cœur et l'éclair ont une encoche blanche : le repos ne remplit pas l'anneau au-delà. Les encoches descendent avec le temps et
l'effort, un peu à chaque coup de rame et davantage dans une chute, et elles ne remontent pas avant la session suivante. La
partie terne après l'encoche est hors service. Le souffle n'a pas d'encoche.

Une session a donc une fin naturelle. Quand l'encoche du cœur est basse, il est temps de choisir ta dernière vague.

## Le confort

Le curseur doit rester dans le **vert**, en haut de l'anneau. La température de l'eau et
[ta combinaison](../02-prepare/02-equipment.md) décident où il va ; ramer te réchauffe, flotter te refroidit.

| Curseur | Ce que ça fait |
|---|---|
| Dans le vert | Rien : tout va bien |
| Dans le bleu, trop froid | Ton endurance se vide, et le repos ne la ramène pas |
| Dans l'orange, trop chaud | Ramer coûte plus d'endurance |

<div class="shots">
<figure><img src="/shots/gauges-cold.png" alt="Trop froid : le curseur est au bout bleu de l'anneau, avec un panneau d'alerte"><figcaption>Trop froid : sors de l'eau, ou continue de ramer</figcaption></figure>
<figure><img src="/shots/gauges-hot.png" alt="Trop chaud : le curseur est au bout orange de l'anneau, avec un panneau d'alerte"><figcaption>Trop chaud : laisse-toi flotter un moment</figcaption></figure>
</div>

Avec la combinaison conseillée, le curseur reste dans le vert quoi que tu fasses.

## Plus d'endurance

<img src="/shots/gauges-exhausted.png" alt="Plus d'endurance : l'anneau du cœur est vide">

À vide, tu ne peux plus faire de canard, ni sprinter, ni prendre de vague, et te reposer n'y change rien. Reviens sur le
sable : la session y prend fin. Si tu mets trop longtemps, elle se termine toute seule.
