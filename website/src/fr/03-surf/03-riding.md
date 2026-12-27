---
title: Surfer
description: Se diriger sur la vague, les manœuvres, les deux vues, et les façons dont un ride se termine.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/ride/ManoeuvreSection.java -->

# Surfer

Tu es debout, et la vague casse derrière toi. Une seule règle : **reste devant la mousse, mais pas trop loin**.

<img src="/shots/ride-front.png" alt="Un ride vu de face : la mousse arrive de la droite, le surfeur file vers la gauche en bas de la vague">

Vu de face, le ride commence par ton [take-off](./02-catching-a-wave.md#_3-leve-toi).

## Tiens ta ligne

| Direction | Ce que ça fait |
|---|---|
| Haut et bas, vite | Tu pompes : tu prends de la vitesse et tu files devant la mousse |
| Vers la mousse | Tu freines, et la mousse te rattrape |
| En s'éloignant de la mousse | Rien : seul le pompage accélère |
| Haut | Tu montes vers la lèvre, et tu perds de la vitesse |
| Bas | Tu descends la vague, et tu prends de la vitesse |
| Rien | Tu gardes ta hauteur, et la vague te tient juste devant la mousse |

Tu ne recules jamais en te dirigeant : tu peux seulement freiner. Seul un **cutback** te ramène vers la mousse.

La puissance est dans la poche, juste devant la mousse. Loin sur l'épaule, la vague est plate : tu ralentis, et elle part
sans toi.

### Le pompage

Passe de haut en bas et retour environ deux fois par seconde, sur une bonne partie de la vague. Chaque bonne poussée
s'entend, donne de la vitesse et de l'avance sur la mousse, et coûte un peu d'énergie rapide. Pompe pour passer une section qui
casse vite, ou pour avoir la place d'un cutback, puis lâche : tu reviens près de la mousse. Pompe tout le temps, et tu finis
sur l'épaule plate.

La vitesse gagnée s'estompe en quelques secondes. En Arcade chaque poussée coûte moins, et l'option **Timing** sur Large
rend le rythme plus facile. Un ride sur la mousse, ou sur une houle qui n'a pas cassé, ne se pompe pas.

## Les manœuvres

Quand la vague et ta ligne s'y prêtent, un nom et une jauge apparaissent. Appuie sur <kbd>Espace</kbd> dans le vert, ou laisse
passer : il ne t'arrive rien. Un appui juste à côté du vert coûte de la vitesse. Très loin du vert, tu tombes.

<div class="shots">
<figure><img src="/shots/bottom-turn.png" alt="Un bottom turn, en bas de la vague"><figcaption><strong>Bottom turn</strong> : en bas de la vague, avec un peu de vitesse</figcaption></figure>
<figure><img src="/shots/cutback.png" alt="Un cutback, loin sur l'épaule"><figcaption><strong>Cutback</strong> : loin sur l'épaule, pour revenir vers la mousse</figcaption></figure>
<figure><img src="/shots/carve.png" alt="Un carve au milieu de la vague, avec sa gerbe"><figcaption><strong>Carve</strong> : au milieu de la vague, avec beaucoup de vitesse</figcaption></figure>
<figure><img src="/shots/snap.png" alt="Un snap en haut de la vague, à l'aube"><figcaption><strong>Snap</strong> : tout en haut d'une vague raide</figcaption></figure>
</div>

Le jeu ne propose jamais deux fois de suite la même : change de ligne, descends, puis remonte.

Trois autres s'ouvrent à mesure que ton [niveau de surf](../02-prepare/03-character.md#le-niveau-et-l-endurance) monte : le **Floater**, puis le **Tube**, puis l'**Aérien**.

Les manœuvres dessinent de larges courbes que tu as le temps de voir. Un cutback monte à la lèvre, redescend vers la mousse, tourne et repart avec la vague. Une planche plus longue les fait plus étroites et un peu plus difficiles. Dans la mousse, il n'y en a aucune.

Chaque manœuvre prend de l'**énergie rapide**, l'éclair : le bottom turn le moins, l'aérien le plus. S'il t'en reste trop peu,
la manœuvre est faite mais plus faible : elle va moins loin et te laisse plus lent. Quand l'anneau de l'éclair devient rouge
sous une offre, tu ne peux pas la payer en entier : laisse-la passer, l'énergie revient.

<img src="/shots/manoeuvre-short.png" alt="Un bottom turn proposé alors que l'anneau de l'éclair est rouge et vide (texte en anglais)">

## Deux vues

Appuie sur <kbd>V</kbd> pendant un ride pour le voir de dessus ou de face. C'est le même ride, avec les mêmes touches : la droite
est à droite, le haut mène à la lèvre. Le jeu garde la dernière vue utilisée. Tu peux aussi la choisir dans les
[options](../01-start/02-menu-and-options.md#options).

<img src="/shots/ride-above.png" alt="Le même ride vu de dessus : le surfeur devant la mousse, avec la jauge d'un cutback">

Dans la mousse, la vue de face ne montre rien de la vague, seulement sa mousse.

## Comment un ride se termine

**Ça ferme !** te prévient que la vague va tomber d'un coup devant toi. Profite de ce qui reste, ou sors.

<img src="/shots/closing-out.png" alt="L'avertissement que la vague ferme, sous le surfeur, en haut de la vague">

| Le jeu dit | Ce qui s'est passé |
|---|---|
| Belle sortie de vague | Tu es sorti par le haut : à la lèvre, loin de la mousse, relâche haut, puis garde-le de nouveau |
| La vague s'est éteinte | Elle est arrivée en eau profonde ou au bord |
| La vague est partie seule | Tu étais trop lent, ou trop loin sur l'épaule |
| La vague a fermé | Elle est tombée d'un coup, avec toi dedans |
| Repris par la mousse | La mousse t'a rattrapé : une chute |
| Chute sur une manœuvre | Tu as appuyé beaucoup trop tôt ou trop tard |
| Collision avec un surfeur | Tu as percuté le surfeur qui t'a grillé : une chute |
| La houle est devenue trop faible | Un ride sur la houle : plus rien ne poussait |
| La houle est devenue trop lente | Un ride sur la houle : elle a trop ralenti |
| Lâchée avant qu'elle casse | Un ride sur la houle : elle allait casser |

Une ligne donne ensuite la longueur, la durée, la hauteur de la vague et le nombre de manœuvres. Repars au large, ou
reviens sur le sable.

Un ride qui mène dans les rochers d'un épi se termine sans chute.

<img src="/shots/ride-result.png" alt="La fin d'un ride : la vague a fermé, 142 m en 17 s, vague de 2,4 m, 3 manœuvres (texte en anglais)">
