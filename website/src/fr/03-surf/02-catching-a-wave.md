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

Le cercle est épais et préfère une vague qui s'ouvre : quand la prochaine va fermer, il va sur une vague qui s'ouvre et arrive bientôt, même un peu plus petite.

<img src="/shots/lineup.png" alt="Le cercle jaune sur l'eau, avec deux flèches vers la gauche, et le conseil qui l'explique">

Le cercle s'efface quand tu y es, et il bouge à chaque nouvelle vague. Quand il est hors de l'image, un petit panneau sur le
bord donne sa direction et sa distance.

<img src="/shots/way-on-the-side.png" alt="Le panneau au bord de l'image : une flèche vers la droite et 185 m">

Le cercle vif est celui de ton banc : il annonce la vague qui vient. Les cercles pâles sont les autres pics. Une fois les mousses
passées, de petits panneaux aux deux bords de l'image donnent la direction et la distance des pics les plus proches hors de
vue.

<img src="/shots/peaks-in-water.png" alt="Au-delà des mousses : le cercle vif à côté du surfeur, et un panneau avec une distance à chaque bord de l'image (texte en anglais)">

### Voir au large

Les vagues arrivent par séries. Pour les voir venir de plus loin, regarde au large : tourne la molette vers toi, appuie sur
<kbd>C</kbd> ou, sur un écran tactile, rapproche deux doigts sur la mer. Pendant quelques secondes, l'image montre deux fois
plus loin, puis revient toute seule. Tourne la molette dans l'autre sens, appuie sur <kbd>X</kbd> ou écarte les doigts pour
revenir plus tôt. La vue se referme aussitôt quand une vague cassée vient vers toi, quand tu rames pour une vague et pendant
un ride. Sur le sable, la même commande ouvre plutôt [le spot depuis le sable](./index.md#voir-le-spot-depuis-le-sable).

<div class="shots">
<figure><img src="/shots/far-near.png" alt="L'attente au-delà des vagues, vue comme d'habitude : le surfeur et les prochaines lignes de houle"><figcaption>Comme d'habitude</figcaption></figure>
<figure><img src="/shots/far-wide.png" alt="La même attente vue de loin : le surfeur est plus petit et on voit plus de lignes de houle vers le large"><figcaption>Au large : plus de mer devant toi</figcaption></figure>
</div>

## 2. Rame quand le jeu te le dit

Une vague arrive, et **Rame !** s'affiche avec sa touche. Tourne-toi vers la plage, garde la flèche vers le bas et tapote <kbd>F</kbd> vite jusqu'à ce que la vague te soulève.

<img src="/shots/paddle-now.png" alt="Le surfeur sur sa planche, la vague qui arrive derrière et l'ordre de ramer avec la touche F (texte en anglais)">

Un panneau à deux barres s'ouvre, nommé **Rame !** tant que tu dois tapoter. La fine est ton **rythme** : il doit passer la marque blanche et passe d'orange à vert quand tu vas assez vite. Une ligne en haut montre la touche.

<img src="/shots/pace.png" alt="Le panneau de la rame : le rythme est encore orange, sous sa marque blanche (texte en anglais)">

Tu changes d'avis ? Va vers le large et tu laisses filer la vague.

D'autres surfeurs attendent peut-être avec toi. Si l'appel dit **Pas ta vague !**, une flèche rouge montre à qui elle est : laisse-la. Voir [Les autres surfeurs](./06-others.md#a-qui-est-la-vague).

## 3. Lève-toi

Quand la vague soulève ta planche, le panneau dit **Debout** et le repère court sur la barre du haut. Appuie sur <kbd>Espace</kbd> dans le vert, et continue de ramer jusque-là. Si tu tiens un côté à ce moment-là, tu pars de ce côté ; sinon tu prends celui qui s'ouvre.

<img src="/shots/stand-up.png" alt="L'allure est verte et le curseur approche de la partie verte : c'est le moment de se lever">

Vu de face, un take-off réussi est montré avant le ride : les derniers coups de rame, la poussée sur les bras, les pieds qui
passent sous toi, puis tu es debout. Il dure un peu plus d'une seconde, sur la planche que tu as prise. Tu peux diriger tout
de suite. C'est pareil dans la mousse et sur la houle.

<img src="/shots/take-off-front.png" alt="Le take-off vu de face, en trois images : la rame, la poussée sur les bras, debout">

## Surfer la mousse

Une vague qui a déjà cassé se surfe aussi, comme le fait un débutant.

1. Attends en deçà de l'endroit où ça casse, là où court la mousse, et tourne-toi vers la plage.
2. Quand la mousse arrive et que **Rame !** s'affiche, tapote <kbd>F</kbd>. Ce même appui écarte la jauge du canard de cette mousse.
3. Appuie sur <kbd>Espace</kbd> dans le vert pour te lever. C'est plus facile que sur une vague, et il te faut moins d'allure.

<div class="shots">
<figure><img src="/shots/foam-front.png" alt="Un ride dans la mousse vu de face : seulement de la mousse, et le surfeur à son pied"><figcaption>De face : seulement la mousse</figcaption></figure>
<figure><img src="/shots/foam-above.png" alt="Un ride dans la mousse vu de dessus : le surfeur sur la mousse, vers la plage"><figcaption>De dessus : tout droit vers la plage</figcaption></figure>
</div>

- **Pas trop grosse.** La mousse doit faire 1,2 m au plus là où tu es. Sinon le jeu dit **Mousse énorme !** : tu peux encore plonger dessous. Une mousse perd de la hauteur en avançant : attends plus près de la plage.
- **Assez longue.** La mousse doit courir encore quelques secondes. En eau plus profonde derrière un banc, une petite s'arrête souvent avant.
- **Tout droit vers la plage.** Gauche et droite te décalent sur le côté. Aucune manœuvre n'est proposée, et haut et bas ne font rien.
- **Si ça rate.** Trop lent, ou pas d'appui dans le vert : la mousse te roule dessus, et coûte deux fois moins d'endurance qu'une chute.

Si la vague pour laquelle tu rames casse sur toi et que sa mousse est assez petite, tu surfes cette mousse.

## Surfer une houle qui ne casse pas

Avec une planche qui flotte assez, le **Longboard** ou la **Planche en mousse**, tu peux prendre une houle qui ne casse pas.
Tourne-toi vers la plage, rame quand **Rame !** s'affiche, sprinte fort, puis appuie sur <kbd>Espace</kbd> dans le vert.

- Tu glisses avec la houle, vers la gauche ou la droite. Aucune manœuvre n'est proposée, et haut et bas ne font rien.
- Elle se termine seule, sans chute : quand la houle devient trop faible ou trop lente, ou avant qu'elle casse.
- Elle compte comme une vague prise.
- Avec une autre planche, la houle passe dessous : **Planche courte !**

<img src="/shots/swell-front.png" alt="Un ride sur la houle vu de face : une vague basse et lisse sans mousse, et le surfeur sur un longboard">

## Si ça tourne mal

| Le jeu dit | Pourquoi | La prochaine fois |
|---|---|---|
| Trop lent ! | Ton allure était sous le repère blanc : elle est passée dessous | Tapote plus vite, jusqu'à ce que l'allure soit verte |
| Trop plate ici ! | Elle n'est pas assez raide là où tu es, trop au large ou trop loin du pic : elle est passée dessous | Attends un peu plus près du pic |
| Elle casse déjà ! | La mousse y est trop grosse pour être surfée : tu tombes dedans | Attends un peu plus au large |
| Vague ratée | Tu as appuyé hors du vert, ou pas du tout : elle est passée dessous | Appuie quand le curseur est dans le vert |
| Trop tard ! | Tu n'as pas appuyé dans le vert et elle a cassé sur toi, avec une mousse trop grosse : tu tombes dedans | Lève-toi plus tôt |
| Planche courte ! | Cette houle n'a pas encore cassé, seul un longboard ou une planche en mousse la surfe | Prends une de ces planches, ou attends dans un cercle |

Le hasard n'y est pour rien : un appui dans le vert n'échoue que pour l'une des trois premières raisons.

Un léger vent de terre et des bras reposés rendent tout plus facile. Quand ton endurance est vide, tu ne peux plus prendre
de vagues.
