---
title: Équipement
description: Les planches, les quatre combinaisons, et laquelle porter selon la température de l'eau.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/screen/EquipmentScreen.java -->

# Équipement

<img src="/shots/equipment.png" alt="L'équipement : neuf planches dont une seule à toi, quatre combinaisons, et le conseil pour l'eau du jour">

Ce que tu possèdes a des coins dorés, et ce que tu emportes est coché. Le reste est pâle : on peut le regarder, pas encore
s'en servir.

## Ta planche

Tu as une planche, le **Funboard**. Il rame plus vite qu'une petite planche, ce qui aide à sortir au large et à prendre
les vagues. En échange il flotte plus, donc le canard est plus dur : la partie verte de la jauge est plus petite. Les deux
sont écrits sous les planches : *rame x1,18, effort du canard x1,50*.

Les autres planches de l'image sont le Shortboard, le Fish, l'Hybride, l'Egg, le Longboard, le Gun, la Planche en mousse
et la Rétro. Il n'y a pas de boutique dans le jeu aujourd'hui, tu ne peux donc pas les obtenir.

## Tes combinaisons

Tu possèdes les quatre. Plus l'eau est froide, plus la combinaison est épaisse :

| Eau | Combinaison |
|---|---|
| 20º et plus | 2/2 mm |
| De 16º à 20º | 3/2 mm |
| De 13º à 16º | 4/3 mm |
| Moins de 13º | 5/4 mm |

Chaque nouveau jour, le jeu te sort la bonne. Tu peux en choisir une autre, et l'écran te dit ce que ça coûte :

<img src="/shots/suit-too-thin.png" alt="Une combinaison 2/2 pour une eau à 14 degrés : l'écran prévient que le froid videra ton endurance">

- **Trop fine** : tu prends froid. Ton endurance se vide, et le repos n'aide plus.
- **Trop épaisse** : tu as chaud en ramant, et chaque coup de rame te fatigue plus.

Dans l'eau, la [barre de confort](../03-surf/04-gauges.md#le-confort) montre de quel côté tu vas.
