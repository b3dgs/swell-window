---
title: Ton personnage
description: Le niveau de surf, l'endurance et la forme de ton surfeur, et ce qu'ils changent dans l'eau.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/body/Character.java -->

# Ton personnage

<img src="/shots/character.png" alt="Le personnage : taille, poids, niveau de surf, endurance, forme du jour, et si la journée est libre">

| Ligne | Ce qu'elle change |
|---|---|
| Taille, Poids | Rien dans l'eau pour l'instant |
| Niveau de surf | Les manœuvres proposées, et leur facilité |
| Endurance | La taille de ta barre d'endurance |
| Forme du jour | Le remplissage de ton endurance et de ton souffle quand tu entres dans l'eau |
| Aujourd'hui | Jour libre, en congé, jour de travail, ou bloqué par un imprévu |

## Garde la forme

La forme est la seule ligne qui bouge d'un jour à l'autre. Une session la fait baisser, d'autant plus qu'elle t'a fatigué.
Un jour sans surf la fait remonter. Après trois longues sessions de suite, tu commences la quatrième avec une partie de tes
barres déjà hors service.

::: tip
Un jour plat est un bon jour pour se reposer.
:::

## L'argent et les congés

En haut à droite se trouvent ton argent et tes jours de congé. Chaque jour de travail te rapporte, et le
[magasin de surf](./02-equipment.md) vend des planches et tout ce qui va avec. Les congés te libèrent du travail, et tu en retrouves dix le 1er
janvier.
