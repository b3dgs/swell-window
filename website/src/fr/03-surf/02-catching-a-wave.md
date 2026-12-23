---
title: Prendre une vague
description: Le cercle jaune, le moment de ramer, l'allure, et se lever.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json -->

# Prendre une vague

Tu es derrière les vagues. Arrête-toi, et ton surfeur s'assoit sur sa planche. Il s'agit maintenant d'être au bon endroit,
puis de ramer au bon moment.

## 1. Va au cercle jaune

Le cercle sur l'eau est l'endroit où attendre la prochaine bonne vague. Les flèches à côté montrent le côté où elle va
s'ouvrir. Pas de flèche : la vague va fermer d'un coup.

<img src="/shots/lineup.png" alt="Le cercle jaune sur l'eau, avec deux flèches vers la gauche, et le conseil qui l'explique">

Le cercle s'efface quand tu y es, et il bouge à chaque nouvelle vague. Quand il est hors de l'image, un petit panneau sur le
bord donne sa direction et sa distance.

<img src="/shots/way-on-the-side.png" alt="Le panneau au bord de l'image : une flèche vers la droite et 185 m">

## 2. Rame quand le jeu te le dit

Une vague arrive, et **Rame !** s'affiche. Tourne-toi vers la plage, garde bas enfoncé et tapote vite <kbd>F</kbd>.

<img src="/shots/paddle-now.png" alt="Le surfeur dans le cercle, la vague qui arrive derrière, et le signal pour ramer">

Un panneau s'ouvre avec deux barres. La fine est ton **allure** : elle doit dépasser le repère blanc, et passe de l'orange
au vert quand tu vas assez vite.

<img src="/shots/pace.png" alt="Le panneau pour se lever : l'allure est encore orange, sous son repère blanc">

Tu changes d'avis ? Va vers le large et tu laisses filer la vague.

## 3. Lève-toi

Quand la vague soulève ta planche, le curseur court sur la barre du haut. Appuie sur <kbd>Espace</kbd> dans le vert. Si tu gardes
un côté à ce moment-là, tu pars de ce côté ; sinon, tu prends celui qui s'ouvre.

<img src="/shots/stand-up.png" alt="L'allure est verte et le curseur approche de la partie verte : c'est le moment de se lever">

## Si ça tourne mal

| Le jeu dit | Pourquoi | La prochaine fois |
|---|---|---|
| Trop lent ! | Ton allure était sous le repère blanc : elle est passée dessous | Tapote plus vite, jusqu'à ce que l'allure soit verte |
| Trop plate ici ! | Elle n'est pas assez raide là où tu es, trop au large ou trop loin du pic : elle est passée dessous | Attends un peu plus près du pic |
| Elle casse déjà ! | La mousse est déjà là : tu tombes dedans | Attends un peu plus au large |
| Vague ratée | Tu as appuyé hors du vert, ou pas du tout : elle est passée dessous | Appuie quand le curseur est dans le vert |
| Trop tard ! | Tu n'as pas appuyé dans le vert et elle a cassé sur toi : tu tombes dans la mousse | Lève-toi plus tôt |

Le hasard n'y est pour rien : un appui dans le vert n'échoue que pour l'une des trois premières raisons.

Un léger vent de terre et des bras reposés rendent tout plus facile. Quand ton endurance est vide, tu ne peux plus prendre
de vagues.
