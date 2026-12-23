---
title: Menu et options
description: Les boutons du menu, les unités, la vue du ride, les deux difficultés et la sauvegarde.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json -->

# Menu et options

<img src="/shots/menu.png" alt="Le menu au-dessus de la plage : Continuer, Nouvelle partie, Session rapide, Options, Quitter">

| Bouton | Ce qu'il fait |
|---|---|
| Continuer | Ouvre ta partie sauvegardée sur son calendrier. Il est gris quand il n'y en a pas |
| Nouvelle partie | Recommence au premier jour. S'il existe une partie, le jeu demande d'abord, car elle sera perdue |
| Session rapide | Une session tout de suite, toujours sur la même plage, en dehors de ta partie |
| Options | Les unités, la vue du ride et la difficulté |
| Quitter | Ferme le jeu, comme <kbd>Échap</kbd> ici |

## Options

<img src="/shots/options.png" alt="Les options : vent, hauteurs, températures, vue du ride, difficulté, et un exemple dans les unités choisies">

| Ligne | Choix |
|---|---|
| Vent | Nœuds, km/h, Beaufort |
| Hauteurs | Mètres, Pieds |
| Températures | Celsius, Fahrenheit |
| Vue du ride | De dessus, De face |
| Difficulté | Arcade, Réel |

Le premier choix de chaque ligne est celui du départ. Une ligne en bas montre un exemple dans tes unités. Tes choix sont
gardés d'une fois sur l'autre.

## Arcade ou Réel

Les vagues, la météo et le rythme des jauges sont les mêmes. Ce qui change, c'est ton corps :

| | Arcade | Réel |
|---|---|---|
| Rame et sprint | Plus rapides | Plus lents |
| Endurance et souffle | Coûtent moins, reviennent plus vite | Coûtent plus, reviennent moins vite |

Un nouveau joueur commence en Arcade. Le choix compte à partir de la session suivante, et le carnet retient lequel tu as
joué.

## La sauvegarde

Il y a une seule partie en cours, sauvegardée toute seule : après une session, un changement de jour, de matériel ou un
congé. Il n'y a pas de bouton pour sauvegarder. Une session en cours, elle, n'est pas sauvegardée : si tu fermes le jeu au
milieu, tu retrouves le calendrier du même jour, avant elle.
