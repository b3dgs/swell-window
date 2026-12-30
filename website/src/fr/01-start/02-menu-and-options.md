---
title: Menu et options
description: Les boutons du menu, les unités, la vue du ride, les deux difficultés et la sauvegarde.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/screen/QuickScreen.java, game/src/main/java/com/b3dgs/swellwindow/sound/SoundMusic.java -->

# Menu et options

<img src="/shots/menu.png" alt="Le menu au-dessus de la plage : Continuer, Nouvelle partie, Session rapide, Options, Quitter">

| Bouton | Ce qu'il fait |
|---|---|
| Continuer | Ouvre ta partie sauvegardée sur son calendrier. Il est gris quand il n'y en a pas |
| Nouvelle partie | Recommence au premier jour. S'il existe une partie, le jeu demande d'abord, car elle sera perdue |
| Session rapide | Une session tout de suite, en dehors de ta partie, dans les conditions que tu règles |
| Options | Le son, la langue, la vue du ride, le timing, la rame, la difficulté et les unités |
| Quitter | Ferme le jeu, comme <kbd>Échap</kbd> ici |

## La session rapide

<img src="/shots/quick-session.png" alt="La session rapide : une ligne pour le moment, le ciel, la marée, l'eau, la planche, le niveau, la houle et le vent, et les boutons pour le menu, les choix par défaut, le hasard et aller surfer">

Règle la session que tu veux, puis appuie sur **Aller surfer**. Les premiers choix sont une belle matinée, parfaite pour
s'entraîner : appuie tout de suite pour la jouer.

| Ligne | Choix |
|---|---|
| Moment | Aube, Matin, Après-midi, Soir |
| Ciel | Dégagé, brouillard, brume ou pluie |
| Marée | Haute, descendante, basse ou montante |
| Eau | De 12º à 22º. La bonne combinaison vient avec |
| Planche | N'importe laquelle des neuf |
| Niveau | 10, 30, 50 ou 70% : chaque compétence à ce niveau ; dès 50%, toutes les manœuvres peuvent être tentées |
| Houle | Sa hauteur, sa période et sa direction |
| Vent | Sa force et sa direction |

**Au hasard** tire toutes les lignes au sort, avec des vagues toujours à ta portée. **Par défaut** revient aux premiers
choix. Quand ta houle casserait plus loin que tu ne peux aller, une ligne rouge le dit : baisse la hauteur, ou prends une
marée plus haute.

La session rapide ne compte dans aucune partie : ni carnet, ni argent, ni fatigue le lendemain. Tes choix restent jusqu'à
la fermeture du jeu.

Rien n'est appris en session rapide : tes compétences ne changent pas.

## Options

<img src="/shots/options.png" alt="Les options sur deux colonnes : son, langue, vue du ride, timing et rame, puis difficulté, vent, hauteurs, températures et un exemple (texte en anglais)">

| Ligne | Choix |
|---|---|
| Son | 100, 75, 50, 25 %, Coupé |
| Langue | Comme le système, puis English, Français, Español, Deutsch, Português, Italiano |
| Vue du ride | De dessus, De face |
| Timing | Normal, Large, Large, canard automatique |
| Rame | Tapoter, Maintenir |
| Difficulté | Arcade, Réel |
| Vent | Nœuds, km/h, Beaufort |
| Hauteurs | Mètres, Pieds |
| Températures | Celsius, Fahrenheit |

Le premier choix de chaque ligne est celui du départ. Une ligne en bas montre un exemple dans tes unités. Tes choix sont gardés d'une fois sur l'autre.

**Son** règle tout ce que tu entends : la musique du menu et des écrans, et les sons de la plage. La musique s'arrête quand une session commence : sur la plage et dans l'eau, pause comprise, tu n'entends que le lieu. Elle revient avec le bilan de la session.

Avec **Large**, la partie verte des jauges est deux fois plus large, et le repère va moins vite pour se lever et pour les manœuvres. **Large, canard automatique** ajoute que tu passes sous une vague cassée sans appuyer, moins bien qu'avec un bon appui ; une vague trop forte demande toujours ton appui pour lâcher la planche. Avec **Maintenir**, tu gardes la touche de rame enfoncée au lieu de tapoter.

## Arcade ou Réel

Les vagues, la météo et le rythme des jauges sont les mêmes. Ce qui change, c'est ton corps :

| | Arcade | Réel |
|---|---|---|
| Rame et sprint | Plus rapides | Plus lents |
| Endurance, énergie rapide et souffle | Coûtent moins, reviennent plus vite | Coûtent plus, reviennent moins vite |

Un nouveau joueur commence en Arcade. Le choix compte à partir de la session suivante, et le carnet retient lequel tu as
joué.

## La sauvegarde

Il y a une seule partie en cours, sauvegardée toute seule : après une session, un changement de jour, de matériel ou un
congé. Il n'y a pas de bouton pour sauvegarder. Une session en cours, elle, n'est pas sauvegardée : si tu fermes le jeu au
milieu, tu retrouves le calendrier du même jour, avant elle.
