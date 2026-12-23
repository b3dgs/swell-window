---
title: Ausrüstung
description: Die Boards, die vier Neoprenanzüge, der Surfshop und welcher zu welcher Wassertemperatur passt.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/screen/EquipmentScreen.java, game/src/main/java/com/b3dgs/swellwindow/screen/ShopScreen.java -->

# Ausrüstung

<img src="/shots/equipment.png" alt="Die Ausrüstung: neun Boards, von denen dir eines gehört, vier Neoprenanzüge, von denen dir zwei gehören, der Rat für das Wasser des Tages und der Knopf zum Surfshop">

Was dir gehört, hat goldene Ecken, und was du mitnimmst, hat einen Haken. Der Rest ist blass: Den verkauft der
Surfshop.

## Dein Board

Du beginnst mit einem Board, dem **Funboard**. Es paddelt schneller als ein kleines Board, und das hilft beim Rauspaddeln und beim
Wellennehmen. Dafür hat es mehr Auftrieb, also ist der Duckdive schwerer: Der grüne Teil der Anzeige ist kleiner. Beides
steht unter den Boards: *Paddeln x1,18, Aufwand beim Duckdive x1,50*.

Die anderen Boards sind Shortboard, Fish, Hybrid, Egg, Longboard, Gun, Softboard und Retro. Der Surfshop verkauft sie. Das
Shortboard paddelt am langsamsten und lässt sich am leichtesten unter eine Welle drücken; das Longboard ist das schnellste
und das schwerste.

## Deine Neoprenanzüge

Du beginnst mit dem 3/2 und dem 4/3, die beiden anderen verkauft der Surfshop. Je kälter das Wasser, desto dicker der Anzug:

| Wasser | Neoprenanzug |
|---|---|
| 20º und mehr | 2/2 mm |
| 16º bis 20º | 3/2 mm |
| 13º bis 16º | 4/3 mm |
| Unter 13º | 5/4 mm |

Jeden neuen Tag legt dir das Spiel den richtigen heraus, oder den nächstbesten, der dir gehört. Du kannst einen anderen wählen, und der Bildschirm sagt dir, was
das kostet:

<img src="/shots/suit-too-thin.png" alt="Ein 2/2-Anzug bei 14 Grad Wassertemperatur: Der Bildschirm warnt, dass die Kälte dir Ausdauer raubt">

- **Zu dünn**: Dir wird kalt. Deine Ausdauer läuft aus, und Ausruhen hilft nicht mehr.
- **Zu dick**: Dir wird beim Paddeln warm, und jeder Zug strengt dich mehr an.

Im Wasser zeigt der [Komfortbalken](../03-surf/04-gauges.md#der-komfort), in welche Richtung es geht.

## Der Surfshop

<img src="/shots/shop.png" alt="Der Surfshop: die Boards und die Neoprenanzüge mit ihren Preisen, ein gewähltes Board, sein Preis und das Geld, das bleibt, und der Knopf zum Kaufen">

Drücke in der Ausrüstung auf **Surfshop**.

1. Wähle ein Board oder einen Anzug. Der Bildschirm sagt, was es im Wasser bringt, was es kostet und wie viel Geld dir
   bleibt.
2. Drücke auf **Kaufen**. Es gehört dir für immer und wird sofort gespeichert. Ein neues Board ist das deiner nächsten
   Session.

Ein roter Preis ist höher als dein Geld, das oben rechts steht: Jeder Arbeitstag bringt 80. <kbd>Esc</kbd> führt zurück
zur Ausrüstung.
