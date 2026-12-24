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
| Revenir, terminer la session, quitter le jeu depuis le menu | <kbd>Échap</kbd> |

## Souris

Clique sur les boutons et les onglets. En session, garde le bouton gauche enfoncé : le surfeur va vers l'endroit que tu
montres et s'y arrête. Sur une vague, l'endroit montré donne la ligne à suivre. Le pointeur
est caché pendant la session et revient avec les menus. Le clavier reste utile pour les jauges.

## Écran tactile

<img src="/shots/touch.png" alt="Les deux boutons de l'écran tactile, en bas à droite : agir, puis ramer">

- Garde un doigt posé sur l'image : le surfeur y va.
- Dans l'eau, deux gros boutons apparaissent en bas à droite. Celui de gauche sert à **agir**, et son dessin dit ce qu'il
  va faire : le canard, lâcher la planche, se lever, ou la manœuvre proposée. Celui de droite sert à **ramer** : tapote-le
  vite.
- Un pouce dirige pendant que l'autre appuie.
- Sur une vague, le bouton de la rame change la vue, de dessus ou de face.
- Le bouton Retour d'Android fait la même chose que <kbd>Échap</kbd>.

Avec un clavier branché, les deux boutons disparaissent et les touches fonctionnent.

## Ce que fait chaque direction

| Où | Haut | Bas | Gauche et droite |
|---|---|---|---|
| Sur le sable | Vers la mer | Vers la dune | Le long de la plage |
| Dans l'eau | Vers le large | Vers la plage | Le long de la plage |
| Sur une vague | Monter vers la lèvre | Descendre, pour la vitesse | Filer le long de la vague, ou freiner |

::: info Manette
Sur Android, le jeu accepte une manette : le stick ou la croix pour se déplacer, A pour agir, X pour ramer, Y pour la vue.
Sur ordinateur, les manettes ne fonctionnent pas encore.
:::
