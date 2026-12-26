---
title: Ton personnage
description: Le niveau de surf, l'endurance et la forme de ton surfeur, et ce qu'ils changent dans l'eau.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/body/Character.java, game/src/main/java/com/b3dgs/swellwindow/body/Skill.java -->

# Ton personnage

<img src="/shots/character.png" alt="Le personnage : taille, poids, niveau de surf avec une marque pour chaque manœuvre à ouvrir, endurance, forme du jour et journée libre ou non (texte en anglais)">

| Ligne | Ce qu'elle change |
|---|---|
| Taille, Poids | Rien dans l'eau pour l'instant |
| Niveau de surf | Les manœuvres proposées, et leur facilité |
| Endurance | L'endurance dont tu disposes en session |
| Forme du jour | Le remplissage de ton endurance et de ton énergie rapide quand tu entres dans l'eau |
| Aujourd'hui | Jour libre, en congé, jour de travail, ou bloqué par un imprévu |

## Garde la forme

La forme est la seule ligne qui bouge d'un jour à l'autre. Une session la fait baisser, d'autant plus qu'elle t'a fatigué.
Un jour sans surf la fait remonter. Après trois longues sessions de suite, tu commences la quatrième avec une partie de tes
jauges déjà hors service.

::: tip
Un jour plat est un bon jour pour se reposer.
:::

## Les compétences

Ton surfeur apprend en faisant, domaine par domaine. Chaque essai fait monter son domaine, même raté, mais moins. Un domaine
monte moins vite quand tu es déjà bon. Une session se joue avec les compétences avec lesquelles tu es venu : ce que tu
apprends compte à partir de la suivante. Une session rapide n'apprend rien.

<img src="/shots/skills.png" alt="Le panneau des compétences : une case par domaine et une pour le niveau, avec sa valeur, ce que la session a donné, sa jauge et ce qu'elle donne (texte en anglais)">

| Compétence | Ce qui la fait monter | Ce qu'elle donne en la maîtrisant |
|---|---|---|
| Take-off | Chaque vague tentée | Un vert plus large qui attend la vague, moins d'énergie rapide |
| Glisse | Le temps debout, dans la mousse et sur la houle aussi | Plus de vitesse sur la vague, plus vite de côté |
| Rame | Le temps à ramer, le double au sprint | Plus vite, moins d'endurance, une vague prise plus facilement |
| Canard | Chaque vague cassée | Un vert plus large, un canard moyen prend moins de souffle |
| Endurance | Chaque effort | Une plus grande réserve pour toute la session |
| Souffle | Le temps sous les vagues | Plus de temps dans la mousse avant de manquer de souffle |
| Bottom turn, cutback, carve, snap | Chaque essai | Un vert plus large, un plus grand virage, moins d'énergie rapide |
| Floater, tube, aérien | Chaque essai, une fois ouverts | La même chose |

Ouvre le panneau avec **Compétences** : sur l'onglet Personnage, sur le calendrier après une session, et dans la pause. La fin
d'une session nomme les compétences qui ont le plus monté. Après 7 jours sans surfer, elles baissent doucement, jamais sous
celles d'une nouvelle partie.

## Le niveau et l'endurance

Ton niveau de surf vient de tes compétences : ton take-off, ta glisse et tes deux meilleurs virages. Il ouvre le **Floater**
à 20%, le **Tube** à 30% et l'**Aérien** à 50%. Une marque sur la jauge montre chacun. Ton endurance est ce que contient ta jauge
au cœur : chaque effort dans l'eau l'augmente. Les deux baissent doucement sans surfer.

## L'argent et les congés

En haut à droite se trouvent ton argent et tes jours de congé. Chaque jour de travail te rapporte, et le
[magasin de surf](./02-equipment.md) vend des planches et tout ce qui va avec. Les congés te libèrent du travail, et tu en retrouves dix le 1er
janvier.
