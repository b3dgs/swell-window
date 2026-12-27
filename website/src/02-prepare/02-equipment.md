---
title: Equipment
description: "The board, its fins, the leash, the wax, the wetsuit and the cover: what to take, what wears, the inventory and the surf shop."
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/screen/EquipmentScreen.java, game/src/main/java/com/b3dgs/swellwindow/screen/InventoryScreen.java, game/src/main/java/com/b3dgs/swellwindow/screen/ShopScreen.java, game/src/main/java/com/b3dgs/swellwindow/gear/GearTuning.java -->

# Equipment

The tab **Equipment** has three sheets: what you take to the **Next session**, the **Inventory** of all you own, and the
**Surf shop**.

## What you take

<img src="/shots/equipment.png" alt="The sheet of the next session: a line for the board, the fins, the leash, the wax, the wetsuit and the cover, what the board changes, and that everything suits the water">

Each line is a choice among what you own: the arrows go from a piece to the next. Your choices stay from a session to the
next. On the right, the screen tells what the piece changes in the water: *paddling x1.18* is faster than *x1.00*.

| Piece | What it does | Without it |
|---|---|---|
| Board | Paddles and turns more or less, and is more or less hard to push under a wave | No session |
| Fins | Hold the board on the wave and turn it | The board barely holds its line |
| Leash | Keeps the board with you when you fall | Each fall sends the board to the shore: swim in to get it |
| Wax | Keeps your feet on the board | Your feet do not grip: the green part of the gauges is much smaller |
| Wetsuit | Keeps you warm | Never: you always wear one |
| Cover | Takes most of the knocks of the way to the beach | The board wears a little on the way |

You start with the **Funboard**, three fins, a standard leash, two bars of wax and two wetsuits. The Shortboard is the
slowest board to paddle and the easiest to push under a wave; the Longboard is the fastest and the hardest.

### Short or long

Each board shows its true length on the water: from the Fish, the shortest, to the Longboard, far longer. Your surfer lies with the feet at the tail.

<img src="/shots/boards-paddling.png" alt="The nine boards with a surfer lying on each, from the shortest on the left to the longboard on the right">

|  | Short board | Long board |
|---|---|---|
| Catching a wave | You have to tap faster, on a steeper wave | Easier and earlier |
| Passing a broken wave | A duck dive, easy | From the funboard up, a turtle roll: hard, and only under smaller waves |
| Turns and manoeuvres | Quick and wide | Slow, narrower and a little harder |

### The fins

| Fins | On a wave |
|---|---|
| Single fin | A steady line, slow to turn |
| Twin fins | Turn fast, hold less in big waves |
| Thruster | Do everything |
| Quad | The fastest and the best hold, a little slower to turn |

### What does not fit

<img src="/shots/suit-too-thin.png" alt="The warnings of the screen: a wetsuit too thin and no leash, for a water of 14 degrees">

A sign shows on the line of a piece that is missing, worn, or made for another water, and the screen tells what it costs you.
You can go surfing all the same, unless you have no board left. The line at the bottom of the other tabs then says
*Check your equipment.*

## For the water of the day

| Water | Wetsuit |
|---|---|
| 20º and more | 2/2 mm |
| From 16º to 20º | 3/2 mm |
| From 13º to 16º | 4/3 mm |
| Under 13º | 5/4 mm |

| Water | Wax |
|---|---|
| Under 14º | Cold water wax |
| From 13º to 18º | Cool water wax |
| From 17º to 21º | Warm water wax |
| From 20º up | Tropical wax |

- **Suit too thin**: you get cold. Your endurance drains, and rest no longer helps.
- **Suit too thick**: you get hot when you paddle, and each stroke tires you more.
- **Wrong wax**: your feet grip less, the farther the water is from the right one.

In the water, the [comfort gauge](../03-surf/04-gauges.md#comfort) shows which way you are going.

## What wears

The bar of a piece is its state: full when it is new.

| Piece | What wears it | In the end |
|---|---|---|
| Board | Falls in big waves, and where the water is shallow | Slower, then broken: the session is over |
| Fins | Falls, on the sand above all | A fin is lost, then another |
| Leash | Falls | It snaps, and the board goes to the shore |
| Wax | Each session in the water | Used up |
| Wetsuit | The time in the water | Lets the cold in |

In a session, a line tells what happens to your equipment, and the picture follows: a surfer who has lost the board swims
without it. The board shows its shape, its length, its color and its material; the wetsuit and the fins have the colors you chose.

## The inventory

<img src="/shots/inventory.png" alt="The inventory: a box for each piece, a tick on what goes to the next session, the state of the chosen funboard, and the buttons Repair and Sell">

There is a box for each piece you own; the same ones share a box, with their number. A tick marks what goes to the next
session. Press a box to know what it is worth, then **Take it** or **Leave it**. A second press on the box does the same.

**Repair** brings a board or a wetsuit under 90% back to 90%, for half of the price of what it gives back. A leash, a lost fin or used wax cannot be repaired. **Sell** pays 40% of the price of a piece, times its state; the shop asks first. You cannot sell your last board or your last wetsuit.

## The surf shop

<img src="/shots/shop.png" alt="The surf shop, on the shelf of the boards: nine boards with their prices, a warning sign on those over your money, four materials, six colors and what the board changes">

1. Choose a shelf, then a piece, its material and its color. The screen tells what it changes in the water, its price, and
   the money you will have left.
2. Press **Buy**. It is saved at once, and goes to your next session, unless it is a wetsuit or a wax for another water.

You can buy the same piece many times: keep some bars of wax ahead.

| Material | Boards and fins |
|---|---|
| Plastic | The cheapest and the slowest; a board takes the least damage, but a fin is lost more easily |
| Fiber glass | The usual one |
| Wood | A little faster on a wave, slower to turn |
| Carbon fiber | The dearest: fast and quick to turn, and its fins are the hardest to lose |

The color changes nothing but the look. A price with a warning sign is over your money, which is at the top right: each work day pays 80. <kbd>Escape</kbd> goes back to the next session.
