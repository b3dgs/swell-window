---
title: Équipement
description: "La planche, ses dérives, le leash, la wax, la combinaison et la housse : quoi emporter, ce qui s'use, l'inventaire et le magasin de surf."
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/screen/EquipmentScreen.java, game/src/main/java/com/b3dgs/swellwindow/screen/InventoryScreen.java, game/src/main/java/com/b3dgs/swellwindow/screen/ShopScreen.java, game/src/main/java/com/b3dgs/swellwindow/gear/GearTuning.java -->

# Équipement

L'onglet **Équipement** a trois feuilles : ce que tu emportes à la **Prochaine session**, l'**Inventaire** de tout ce que tu
possèdes, et le **Magasin de surf**.

## Ce que tu emportes

<img src="/shots/equipment.png" alt="La feuille de la prochaine session : une ligne pour la planche, les dérives, le leash, la wax, la combinaison et la housse, ce que la planche change, et que tout convient à l'eau">

Chaque ligne est un choix parmi ce que tu possèdes : les flèches passent d'une pièce à la suivante. Tes choix restent d'une
session à l'autre. À droite, l'écran dit ce que la pièce change dans l'eau : *rame x1,18* est plus rapide que *x1,00*.

| Pièce | Ce qu'elle fait | Sans elle |
|---|---|---|
| Planche | Rame et tourne plus ou moins bien, et s'enfonce plus ou moins facilement sous une vague | Pas de session |
| Dérives | Tiennent la planche sur la vague et la font tourner | La planche tient à peine sa ligne |
| Leash | Garde la planche avec toi quand tu tombes | Chaque chute envoie la planche au bord : nage pour la reprendre |
| Wax | Garde tes pieds sur la planche | Tes pieds n'accrochent pas : la partie verte des jauges est bien plus petite |
| Combinaison | Te tient chaud | Jamais : tu en portes toujours une |
| Housse | Prend l'essentiel des chocs du trajet vers la plage | La planche s'use un peu en route |

Tu commences avec le **Funboard**, trois dérives, un leash standard, deux pains de wax et deux combinaisons. Le Shortboard est
la planche la plus lente à la rame et la plus facile à enfoncer sous une vague ; le Longboard est la plus rapide et la plus dure.

### Courte ou longue

Chaque planche montre sa vraie longueur sur l'eau : du Fish, le plus court, au Longboard, bien plus long. Ton surfeur s'allonge les pieds à l'arrière.

<img src="/shots/boards-paddling.png" alt="Les neuf planches avec un surfeur allongé sur chacune, de la plus courte à gauche au longboard à droite">

|  | Planche courte | Planche longue |
|---|---|---|
| Prendre une vague | Il faut tapoter plus vite, sur une vague plus raide | Plus facile et plus tôt |
| Passer une vague cassée | Un canard, facile | À partir du funboard, une tortue : difficile, et seulement sous des vagues plus petites |
| Virages et manœuvres | Vifs et larges | Lents, plus étroits et un peu plus difficiles |

### Les dérives

| Dérives | Sur une vague |
|---|---|
| Une dérive | Une ligne stable, lente à tourner |
| Deux dérives | Tournent vite, tiennent moins dans les grosses vagues |
| Trois dérives | Font tout |
| Quatre dérives | Les plus rapides et la meilleure tenue, un peu plus lentes à tourner |

### Ce qui ne convient pas

<img src="/shots/suit-too-thin.png" alt="Les avertissements de l'écran : une combinaison trop fine et pas de leash, pour une eau à 14 degrés">

Un signe apparaît sur la ligne d'une pièce qui manque, qui est usée, ou qui est faite pour une autre eau, et l'écran dit ce que
ça te coûte. Tu peux aller surfer quand même, sauf s'il ne te reste aucune planche. La ligne en bas des autres onglets dit
alors *Vérifie ton équipement.*

## Pour l'eau du jour

| Eau | Combinaison |
|---|---|
| 20º et plus | 2/2 mm |
| De 16º à 20º | 3/2 mm |
| De 13º à 16º | 4/3 mm |
| Moins de 13º | 5/4 mm |

| Eau | Wax |
|---|---|
| Moins de 14º | Wax eau froide |
| De 13º à 18º | Wax eau fraîche |
| De 17º à 21º | Wax eau tiède |
| 20º et plus | Wax eau chaude |

- **Combinaison trop fine** : tu prends froid. Ton endurance se vide, et le repos n'aide plus.
- **Combinaison trop épaisse** : tu as chaud en ramant, et chaque coup de rame te fatigue plus.
- **Mauvaise wax** : tes pieds accrochent moins, d'autant moins que l'eau est loin de la bonne.

Dans l'eau, la [barre de confort](../03-surf/04-gauges.md#le-confort) montre de quel côté tu vas.

## Ce qui s'use

La barre d'une pièce est son état : pleine quand elle est neuve.

| Pièce | Ce qui l'use | À la fin |
|---|---|---|
| Planche | Les chutes dans les grosses vagues, et là où il y a peu d'eau | Plus lente, puis cassée : la session est finie |
| Dérives | Les chutes, surtout sur le sable | Une dérive est perdue, puis une autre |
| Leash | Les chutes | Il casse, et la planche part au bord |
| Wax | Chaque session dans l'eau | Finie |
| Combinaison | Le temps passé dans l'eau | Laisse passer le froid |

Pendant une session, une ligne dit ce qui arrive à ton équipement, et l'image suit : un surfeur qui a perdu sa planche nage sans
elle. La planche montre sa forme, sa longueur, sa couleur et sa matière ; la combinaison et les dérives ont les couleurs que tu as choisies.

## L'inventaire

<img src="/shots/inventory.png" alt="L'inventaire : une case par pièce, une coche sur ce qui part à la prochaine session, l'état de la soft top choisie et les boutons pour réparer et vendre (texte en anglais)">

Il y a une case pour chaque pièce que tu possèdes ; les mêmes partagent une case, avec leur nombre. Ce qui va à la prochaine
session est coché. Appuie sur une case pour savoir ce que la pièce vaut, puis sur **Prendre** ou **Laisser**. Appuyer une
seconde fois sur la case fait la même chose.

**Réparer** ramène une planche ou une combinaison sous 90 % à 90 %, pour la moitié du prix de ce qui est rendu. Un leash, une dérive perdue ou un wax usé ne se réparent pas. **Vendre** paie 40 % du prix d'une pièce, multiplié par son état ; la boutique demande d'abord. Tu ne peux pas vendre ta dernière planche ni ta dernière combinaison.

## Le magasin de surf

<img src="/shots/shop.png" alt="La boutique, rayon des planches : neuf planches avec leur prix, un panneau sur celles qui dépassent ton argent, quatre matériaux, six couleurs et ce que la planche change (texte en anglais)">

1. Choisis un rayon, puis une pièce, sa matière et sa couleur. L'écran dit ce qu'elle change dans l'eau, son prix, et l'argent
   qu'il te restera.
2. Appuie sur **Acheter**. Elle est sauvegardée aussitôt, et va à ta prochaine session, sauf une combinaison ou une wax faite
   pour une autre eau.

Tu peux acheter plusieurs fois la même pièce : garde quelques pains de wax d'avance.

| Matière | Planches et dérives |
|---|---|
| Plastique | La moins chère et la plus lente ; une planche s'abîme le moins, mais une dérive se perd plus facilement |
| Fibre de verre | L'habituelle |
| Bois | Un peu plus rapide sur une vague, plus lent à tourner |
| Fibre de carbone | La plus chère : rapide et vive, et ses dérives sont les plus dures à perdre |

La couleur ne change que l'allure. Un prix avec un panneau d'alerte dépasse ton argent, affiché en haut à droite : chaque jour de travail rapporte 80. <kbd>Échap</kbd> revient à la prochaine session.
