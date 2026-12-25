---
title: The calendar
description: The four slots of the day, the icons of the calendar, work days and leave.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/screen/CalendarScreen.java -->

# The calendar

Everything starts here: is there a good moment today, and are you free?

<img src="/shots/calendar.png" alt="The calendar: the date and the tides at the top, the four slots of today, the eleven days below, then the conditions in words">

## The top line

The date, the hours of high tide and of low tide, and the tide coefficient: the larger it is, the more the sea rises and
falls.

## The four slots

Dawn, Morning, Afternoon and Evening, with the same columns. Point at the icon of a column to read its name.

| Column | How to read it |
|---|---|
| Height of the swell | Out at sea. The waves are often taller when they break |
| Period | The seconds between two waves. A long period makes stronger waves |
| Direction | An arrow: where the swell goes |
| Wind | Its strength, its direction, its side and its speed |
| Air and water temperature | The water decides the wetsuit |
| Tide | Rising or falling, and its height |
| Session | A board: you can surf. A forbidden sign: you cannot |
| Rating | From zero to five yellow dots, from the swell and the wind only. A warning sign instead: the waves would break out of your reach |

The small picture of the side of the wind matters most:

- **White arrow, toward the sea**: the wind comes from the land (offshore). It cleans the waves.
- **Red arrow, toward the sand**: it comes from the sea (onshore). It spoils them.
- **Yellow arrow, sideways**: it blows across (cross-shore). In between.

::: warning The rating does not know the sand
It says nothing of the sandbanks. A bad rating nearly always means a bad session. A good rating is only a promise: you
will know on the beach.
:::

The calendar opens on the best slot of the day still open: one with waves within reach first, then the most dots, then the lighter wind. A warning sign on a slot, or on a day, means **Too big for you: the waves break too far out.** You can still go.

Over the days, a line gives the hours when the sea breeze should start: **Sea breeze between 10 and 13 h**, for the day shown.

Under the days, a line tells the slot in words: the swell, the wind, and the [sky](../04-world/01-sky.md) if there is
fog, haze or rain. The line below reminds you of the slot and the gear, asks you to check your
[equipment](./02-equipment.md) when a piece is missing or worn, or tells why you cannot surf.

## Work days and leave

| Day | Header | What it means |
|---|---|---|
| Free day | Green, a board | You can surf |
| Work day | Red, a briefcase | You work, and you are paid |
| Blocked | A forbidden sign | Something unexpected takes your day |

You work from Monday to Friday. Now and then a surprise frees a work day, or takes a day of your weekend, and the calendar says which: a family lunch, a friend who moves, a leak at home or a bad cold block a day; a closed work place, a power cut or your boss give you one. On a work day, **Take leave** frees it at once. You have ten days of leave a year: the number is at the top right, beside your money.

<img src="/shots/calendar-work-day.png" alt="A work day: the buttons Take leave and Next day, and the line that says you work today">

You can surf once a day. After the session, use **Next day**: a clock goes through the day and the night in two seconds, then
the calendar of the new day comes. Press <kbd>Space</kbd>, or touch the screen, to skip the clock.

<img src="/shots/clock.png" alt="The clock at night: its hands turn over the beach, the moon goes around it, and the date is under it">

After a session, the **Skills** button of the calendar shows what you have learned.
