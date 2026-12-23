---
title: Equipment
description: The boards, the four wetsuits, the surf shop, and which one to wear for the temperature of the water.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/screen/EquipmentScreen.java, game/src/main/java/com/b3dgs/swellwindow/screen/ShopScreen.java -->

# Equipment

<img src="/shots/equipment.png" alt="The equipment: nine boards of which one is owned, four wetsuits of which two are owned, the advice for the water of the day, and the button of the surf shop">

What you own has gold corners, and what you take has a tick. The rest is faded: the surf shop sells it.

## Your board

You start with one board, the **Funboard**. It paddles faster than a small board, and that helps to get out and to catch waves.
In return it floats more, so the duck dive is harder: the green part of the gauge is smaller. Both are written under the
boards: *paddling x1.18, duck dive effort x1.50*.

The other boards are the Shortboard, the Fish, the Hybrid, the Egg, the Longboard, the Gun, the Soft top and the Retro. The
surf shop sells them. The Shortboard is the slowest to paddle and the easiest to push under a wave; the Longboard is the
fastest and the hardest.

## Your wetsuits

You start with the 3/2 and the 4/3, and the surf shop sells the two others. The colder the water, the thicker the suit:

| Water | Wetsuit |
|---|---|
| 20º and more | 2/2 mm |
| From 16º to 20º | 3/2 mm |
| From 13º to 16º | 4/3 mm |
| Under 13º | 5/4 mm |

Each new day, the game puts out the right one for you, or the nearest you own. You can choose another, and the screen tells you what it costs:

<img src="/shots/suit-too-thin.png" alt="A 2/2 wetsuit for a water of 14 degrees: the screen warns that the cold will drain your endurance">

- **Too thin**: you get cold. Your endurance drains, and rest no longer helps.
- **Too thick**: you get hot when you paddle, and each stroke tires you more.

In the water, the [comfort bar](../03-surf/04-gauges.md#comfort) shows which way you are going.

## The surf shop

<img src="/shots/shop.png" alt="The surf shop: the boards and the wetsuits with their prices, a board chosen, its price and the money left, and the button Buy">

Press **Surf shop** on the equipment.

1. Choose a board or a wetsuit. The screen tells what it does in the water, its price, and the money you will have left.
2. Press **Buy**. It is yours for good, and saved at once. A new board is the one of your next session.

A price in red is over your money, which is at the top right: each work day pays 80. <kbd>Escape</kbd> goes back to the
equipment.
