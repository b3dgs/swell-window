---
title: Commandes
description: Les touches du clavier, la souris et l'écran tactile, sur le sable, dans l'eau et sur une vague.
---

<!-- Sources: game/src/main/resources/com/b3dgs/swellwindow/input/controls.json, docs/game.md, README.md -->

# Commandes

Trois gestes suffisent pour jouer : **se déplacer**, **agir** au bon moment, et **ramer** en tapotant vite.

## Clavier

| Action | Touches |
|---|---|
| Se déplacer | <kbd>←</kbd> <kbd>↑</kbd> <kbd>↓</kbd> <kbd>→</kbd> ou <kbd>W</kbd> <kbd>A</kbd> <kbd>S</kbd> <kbd>D</kbd> |
| Agir : faire un canard, lâcher la planche, se lever, faire une manœuvre, valider | <kbd>Espace</kbd> ou <kbd>Entrée</kbd> |
| Ramer vite, dans l'eau : tapoter encore et encore | <kbd>F</kbd> ou <kbd>Ctrl</kbd> droit |
| Voir le ride de face, ou de nouveau de dessus | <kbd>V</kbd> |
| Voir au large / revenir, dans l'eau | <kbd>C</kbd> ou <kbd>-</kbd> du pavé numérique ; <kbd>X</kbd> ou <kbd>+</kbd> du pavé numérique |
| Voir le spot depuis le sable / revenir | <kbd>V</kbd> ou <kbd>C</kbd> |
| Mettre en pause, revenir, quitter le jeu depuis le menu | <kbd>Échap</kbd> |

## Souris

Tu peux jouer à tout le jeu à la souris seule.

| Action | Souris |
|---|---|
| Choisir un bouton ou un onglet | Bouton gauche |
| Marcher, ramer, diriger | Garde le bouton gauche enfoncé : le surfeur va vers l'endroit que tu montres et s'y arrête. Sur une vague, cet endroit donne la ligne à suivre |
| Canard, debout, manœuvre | Bouton droit |
| Ramer vite | Bouton de la molette, encore et encore |
| Changer la vue du ride | Bouton de la molette, pendant un ride |
| Voir au large / revenir, dans l'eau | Tourne la molette vers toi ; tourne-la à l'opposé |
| Voir le spot depuis le sable / revenir | Bouton de la molette, ou molette vers toi (à l'opposé pour revenir) ; ou le bouton à l'œil à côté de la pause |
| Mettre en pause | Le bouton à côté de la boussole |

Le pointeur est caché pendant la session. Il apparaît quelques secondes après un clic et revient avec les menus.

## Écran tactile

<img src="/shots/touch.png" alt="Les deux boutons de l'écran tactile, en bas à droite : agir, puis ramer">

- Glisse un pouce n'importe où, même sur les bords noirs à côté de l'image : le surfeur va par là, sans ton doigt dessus. Un
  disque discret montre où ton pouce s'est posé.
- Dans l'eau, deux gros boutons apparaissent en bas à droite. Celui de gauche sert à **agir**, et son dessin dit ce qu'il
  va faire : le canard, lâcher la planche, se lever, ou la manœuvre proposée. Celui de droite sert à **ramer** : tapote-le
  vite.
- Un pouce dirige pendant que l'autre appuie.
- Sur une vague, le bouton de la rame change la vue, de dessus ou de face.
- Dans l'eau, rapproche deux doigts sur la mer pour voir au large, et écarte-les pour revenir. Bouge les deux doigts, hors des deux boutons.
- Sur le sable, le bouton à l'œil à côté de la pause montre [le spot depuis le sable](../03-surf/index.md#voir-le-spot-depuis-le-sable) ; appuie de nouveau pour revenir.
- Le bouton Retour d'Android fait la même chose que <kbd>Échap</kbd>.

Avec un clavier branché, les deux boutons disparaissent et les touches fonctionnent.

## La pause

<img src="/shots/pause.png" alt="La pause : Continuer, Compétences, Touches, Options, la phrase qui dit que tu ne surfes qu'une fois par jour et Terminer la session (texte en anglais)">

<kbd>Échap</kbd>, le bouton Retour d'Android, B sur une manette ou le bouton à côté de la boussole ouvrent la pause. Le jeu se met aussi en pause tout seul quand sa fenêtre perd le focus, ou quand tu quittes l'application.

| Bouton | Ce qu'il fait |
|---|---|
| Continuer | Reprend. Revenir en arrière fait pareil |
| Compétences | Tes [compétences](../02-prepare/03-character.md#les-competences), avec ce que la session t'a appris jusqu'ici |
| Touches | Les touches du clavier et de la souris. Absent sur un écran tactile seul |
| Options | Les [options](./02-menu-and-options.md#options), sans la difficulté. Un changement compte tout de suite |
| Terminer la session | La termine. La phrase au-dessus du bouton dit ce que cela coûte |

## Ce que fait chaque direction

| Où | Haut | Bas | Gauche et droite |
|---|---|---|---|
| Sur le sable | Vers la mer | Vers la dune | Le long de la plage |
| Dans l'eau | Vers le large | Vers la plage | Le long de la plage |
| Sur une vague | Monter vers la lèvre | Descendre ; les deux, à un rythme rapide, donnent de la vitesse | Vers la mousse : freiner |

Descendre jusqu'à la dune, en bas de l'écran, ou en ville marcher droit sur le mur du front de mer, [termine aussi la session](../03-surf/05-end-and-log.md#partir-par-la-dune).

::: info Manette
Sur Android, le jeu accepte une manette : le stick ou la croix pour se déplacer, A pour agir, B pour revenir ou mettre en pause, X pour ramer, Y pour la vue, la gâchette haute gauche pour voir au large et la droite pour revenir.
Sur le sable, Y ou la gâchette haute gauche montre le spot.
Sur ordinateur, les manettes ne fonctionnent pas encore.
:::
