---
title: Équipement
description: Les planches, les quatre combinaisons, le magasin de surf, et laquelle porter selon la température de l'eau.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/screen/EquipmentScreen.java, game/src/main/java/com/b3dgs/swellwindow/screen/ShopScreen.java -->

# Équipement

<img src="/shots/equipment.png" alt="L'équipement : neuf planches dont une à toi, quatre combinaisons dont deux à toi, le conseil pour l'eau du jour, et le bouton du magasin de surf">

Ce que tu possèdes a des coins dorés, et ce que tu emportes est coché. Le reste est pâle : le magasin
de surf le vend.

## Ta planche

Tu commences avec une planche, le **Funboard**. Il rame plus vite qu'une petite planche, ce qui aide à sortir au large et à prendre
les vagues. En échange il flotte plus, donc le canard est plus dur : la partie verte de la jauge est plus petite. Les deux
sont écrits sous les planches : *rame x1,18, effort du canard x1,50*.

Les autres planches sont le Shortboard, le Fish, l'Hybride, l'Egg, le Longboard, le Gun, la Planche en mousse et la Rétro.
Le magasin de surf les vend. Le Shortboard est le plus lent à la rame et le plus facile à enfoncer sous une vague ; le
Longboard est le plus rapide et le plus dur.

## Tes combinaisons

Tu commences avec la 3/2 et la 4/3, et le magasin de surf vend les deux autres. Plus l'eau est froide, plus la combinaison est épaisse :

| Eau | Combinaison |
|---|---|
| 20º et plus | 2/2 mm |
| De 16º à 20º | 3/2 mm |
| De 13º à 16º | 4/3 mm |
| Moins de 13º | 5/4 mm |

Chaque nouveau jour, le jeu te sort la bonne, ou la plus proche que tu possèdes. Tu peux en choisir une autre, et l'écran te dit ce que ça coûte :

<img src="/shots/suit-too-thin.png" alt="Une combinaison 2/2 pour une eau à 14 degrés : l'écran prévient que le froid videra ton endurance">

- **Trop fine** : tu prends froid. Ton endurance se vide, et le repos n'aide plus.
- **Trop épaisse** : tu as chaud en ramant, et chaque coup de rame te fatigue plus.

Dans l'eau, la [barre de confort](../03-surf/04-gauges.md#le-confort) montre de quel côté tu vas.

## Le magasin de surf

<img src="/shots/shop.png" alt="Le magasin de surf : les planches et les combinaisons avec leurs prix, une planche choisie, son prix et l'argent qui restera, et le bouton pour acheter">

Appuie sur **Magasin de surf** dans l'équipement.

1. Choisis une planche ou une combinaison. L'écran dit ce qu'elle vaut dans l'eau, son prix, et l'argent qu'il te restera.
2. Appuie sur **Acheter**. Elle est à toi pour toujours, et sauvegardée aussitôt. Une nouvelle planche est celle de ta
   prochaine session.

Un prix en rouge dépasse ton argent, affiché en haut à droite : chaque jour de travail rapporte 80. <kbd>Échap</kbd>
ramène à l'équipement.
