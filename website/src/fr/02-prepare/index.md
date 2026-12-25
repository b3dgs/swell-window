---
title: Le calendrier
description: Les quatre créneaux de la journée, les icônes du calendrier, les jours de travail et les congés.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/screen/CalendarScreen.java -->

# Le calendrier

Tout commence ici : y a-t-il un bon moment aujourd'hui, et es-tu libre ?

<img src="/shots/calendar.png" alt="Le calendrier : la date et les marées en haut, les quatre créneaux du jour, les onze jours en dessous, puis les conditions en mots">

## La ligne du haut

La date, les heures de pleine mer et de basse mer, et le coefficient de marée : plus il est grand, plus la mer monte et
descend.

## Les quatre créneaux

Aube, Matin, Après-midi et Soir, avec les mêmes colonnes. Pointe l'icône d'une colonne pour lire son nom.

| Colonne | Comment la lire |
|---|---|
| Hauteur de la houle | Au large. Les vagues sont souvent plus hautes quand elles cassent |
| Période | Les secondes entre deux vagues. Une longue période donne des vagues plus puissantes |
| Direction | Une flèche : où va la houle |
| Vent | Sa force, sa direction, son côté et sa vitesse |
| Température de l'air et de l'eau | Celle de l'eau décide de la combinaison |
| Marée | Montante ou descendante, et sa hauteur |
| Session | Une planche : tu peux surfer. Un sens interdit : tu ne peux pas |
| Note | De zéro à cinq points jaunes, d'après la houle et le vent seulement. Un panneau d'alerte à la place : les vagues casseraient hors de ta portée |

La petite image du côté du vent est la plus importante :

- **Flèche blanche, vers la mer** : le vent vient de la terre. Il lisse les vagues.
- **Flèche rouge, vers le sable** : il vient de la mer. Il les abîme.
- **Flèche jaune, sur le côté** : il souffle de travers. Entre les deux.

::: warning La note ne connaît pas le sable
Elle ne dit rien des bancs de sable. Une mauvaise note, c'est presque toujours une mauvaise session. Une bonne note n'est
qu'une promesse : tu sauras sur la plage.
:::

Le calendrier s'ouvre sur le meilleur créneau du jour encore ouvert : d'abord un créneau aux vagues à ta portée, puis le plus de points, puis le vent le plus léger. Un panneau d'alerte sur un créneau ou un jour veut dire **Trop gros pour toi : les vagues cassent trop loin.** Tu peux quand même y aller.

Au-dessus des jours, une ligne donne les heures où la brise de mer devrait se lever : **Brise de mer entre 10 et 13 h**, pour le jour affiché.

Sous les jours, une ligne décrit le créneau en mots : la houle, le vent, et le [ciel](../04-world/01-sky.md) s'il y a du
brouillard, de la brume ou de la pluie. La ligne d'en dessous rappelle le créneau et le matériel, te demande de
vérifier ton [équipement](./02-equipment.md) quand une pièce manque ou est usée, ou dit pourquoi tu ne
peux pas surfer.

## Jours de travail et congés

| Jour | En-tête | Ce que ça veut dire |
|---|---|---|
| Jour libre | Vert, une planche | Tu peux surfer |
| Jour de travail | Rouge, une mallette | Tu travailles, et tu es payé |
| Bloqué | Un sens interdit | Un imprévu occupe ta journée |

Tu travailles du lundi au vendredi. De temps en temps, un imprévu libère un jour de travail ou prend un jour de ton week-end, et le calendrier dit lequel : un repas de famille, un ami qui déménage, une fuite à la maison ou un gros rhume bloquent une journée ; un travail fermé, une panne ou ton patron t'en offrent une. Un jour de travail, **Poser un congé** le libère aussitôt. Tu as dix jours de congé par an : le nombre est en haut à droite, à côté de ton argent.

<img src="/shots/calendar-work-day.png" alt="Un jour de travail : les boutons pour poser un congé et passer au jour suivant, et la ligne qui dit que tu travailles aujourd'hui">

Tu peux surfer une fois par jour. Après la session, utilise **Jour suivant** : une horloge parcourt le jour et la nuit en
deux secondes, puis vient le calendrier du nouveau jour. Appuie sur <kbd>Espace</kbd>, ou touche l'écran, pour la passer.

<img src="/shots/clock.png" alt="L'horloge, la nuit : ses aiguilles tournent au-dessus de la plage, la lune en fait le tour, et la date est dessous">

Après une session, le bouton **Compétences** du calendrier montre ce que tu as appris.
