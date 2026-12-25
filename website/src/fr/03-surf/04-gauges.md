---
title: Les jauges
description: L'endurance, l'énergie rapide, le souffle, leurs repères blancs et la barre de confort.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/hud/HudPainter.java -->

# Les jauges

Elles sont en haut à gauche dès que tu es dans l'eau.

<img src="/shots/gauges.png" alt="Les jauges au départ : l'endurance avec un cœur, l'énergie rapide avec un éclair, le souffle avec des bulles et le confort en dessous, tous au mieux">

| Jauge | Signe | Ce que c'est |
|---|---|---|
| Endurance | Un cœur, la barre épaisse | Toute ta session. Vide, c'est fini |
| Énergie rapide | Un éclair, la fine barre jaune | Sprint, vague, lever, manœuvres |
| Souffle | Des bulles, la barre bleu pâle | Ce qui te reste après du temps dans la mousse |
| Confort | Un thermomètre | Le froid à gauche, le chaud à droite |

## L'endurance

Elle paie presque tout : ramer, passer les mousses, les chutes, surfer. Elle revient quand tu te reposes : doucement
quand tu flottes, bien plus vite sur le sable.

- Après une vague cassée, ce qu'elle t'a coûté clignote un instant.
- Quand il en reste peu, la barre devient **rouge**.

<img src="/shots/gauges-low.png" alt="Peu d'endurance : la barre est rouge, et la partie au-delà du repère blanc est hors service">

## L'énergie rapide

Chaque coup de sprint en prend un peu, comme ramer pour une vague, te lever et chaque [manœuvre](./03-riding.md#les-manœuvres).
Les cinq petites marques sous la barre montrent à quelle vitesse tu tapotes.

<img src="/shots/gauges-sprint.png" alt="En plein sprint : la barre à l'éclair est à moitié vide et les cinq marques sont allumées">

Vide, la barre devient rouge et le sprint ne fait plus rien pendant quelques secondes. Rame doucement ou flotte : elle revient
vite. Elle devient rouge aussi sous une manœuvre qui coûte plus que ce qui reste.

<img src="/shots/gauges-out-of-breath.png" alt="Plus d'énergie rapide : la barre à l'éclair est rouge et presque vide">

## Le souffle

La mousse te prend ton souffle : un canard raté, un take-off raté, une chute ou une vague qui ferme. Lâcher ta planche aussi,
un peu. Un bon canard le garde. Il revient à la surface, plus vite au repos.

| Barre du souffle | Ce que ça veut dire |
|---|---|
| Bleu pâle | Tout va bien |
| Orange | Il baisse : passe sous les vagues, ou repose-toi hors de l'écume |
| Rouge, clignotante | Danger : ton endurance chute. Sors de l'écume et flotte |

<img src="/shots/breath-danger.png" alt="À bout de souffle dans la mousse : la barre à bulles est rouge et une ligne dit de sortir et de flotter (texte en anglais)">

## Les repères blancs

Le cœur et l'éclair ont un repère blanc : le repos ne remplit pas la barre au-delà. Les repères descendent avec le temps et
l'effort, un peu à chaque coup de rame et davantage dans une chute, et ils ne remontent pas avant la session suivante. La
partie terne après le repère est hors service. Le souffle n'a pas de repère.

Une session a donc une fin naturelle. Quand le repère du cœur est bas, il est temps de choisir ta dernière vague.

## Le confort

Le curseur doit rester dans le **vert**. La température de l'eau et [ta combinaison](../02-prepare/02-equipment.md)
décident où il va ; ramer te réchauffe, flotter te refroidit.

| Curseur | Ce que ça fait |
|---|---|
| Dans le vert | Rien : tout va bien |
| Dans le bleu, trop froid | Ton endurance se vide, et le repos ne la ramène pas |
| Dans l'orange, trop chaud | Ramer coûte plus d'endurance |

<div class="shots">
<figure><img src="/shots/gauges-cold.png" alt="Trop froid : le curseur est au bout bleu, qui clignote"><figcaption>Trop froid : sors de l'eau, ou continue de ramer</figcaption></figure>
<figure><img src="/shots/gauges-hot.png" alt="Trop chaud : le curseur est au bout orange, qui clignote"><figcaption>Trop chaud : laisse-toi flotter un moment</figcaption></figure>
</div>

Avec la combinaison conseillée, le curseur reste dans le vert quoi que tu fasses.

## Plus d'endurance

<img src="/shots/gauges-exhausted.png" alt="Plus d'endurance : la barre du cœur est vide">

À vide, tu ne peux plus faire de canard, ni sprinter, ni prendre de vague, et te reposer n'y change rien. Reviens sur le
sable : la session y prend fin. Si tu mets trop longtemps, elle se termine toute seule.
