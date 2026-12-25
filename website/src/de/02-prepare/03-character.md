---
title: Dein Charakter
description: Surfniveau, Ausdauer und Form deines Surfers und was sie im Wasser ändern.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/body/Character.java -->

# Dein Charakter

<img src="/shots/character.png" alt="Die Figur: Größe, Gewicht, Surfniveau mit einer Marke für jedes noch zu öffnende Manöver, Ausdauer, Form heute und ob der Tag frei ist (Text auf Englisch)">

| Zeile | Was sie ändert |
|---|---|
| Größe, Gewicht | Im Wasser bisher nichts |
| Surfniveau | Welche Manöver dir angeboten werden und wie leicht sie sind |
| Ausdauer | Wie groß dein Ausdauerbalken ist |
| Form heute | Wie voll Ausdauer und Puste sind, wenn du ins Wasser gehst |
| Heute | Freier Tag, Urlaub, Arbeitstag, oder etwas kommt dazwischen |

## Bleib in Form

Die Form ist die einzige Zeile, die sich von Tag zu Tag ändert. Eine Session senkt sie, umso mehr, je müder sie dich gemacht
hat. Ein Tag ohne Surfen bringt sie zurück. Nach drei langen Sessions in Folge beginnst du die vierte mit Balken, von denen
ein Teil schon wegfällt.

::: tip
Ein flacher Tag ist ein guter Tag zum Ausruhen.
:::

## Niveau und Ausdauer

Dein Surfniveau steigt mit jeder gerittenen Welle und jedem Manöver, deine Ausdauer mit der Zeit im Wasser. Nur Sessions, die zählen, bringen das, und je höher beide sind, desto langsamer steigen sie. Der Bildschirm sagt, was als Nächstes kommt: **Floater**, dann **Tube**, dann **Aerial** werden nacheinander mit deinem Niveau frei. Eine Marke auf dem Balken zeigt jedes.

Nach 7 Tagen ohne Session sinken beide langsam, nie unter die Werte eines neuen Spiels. Der Bildschirm sagt es.

## Geld und Urlaub

Oben rechts stehen dein Geld und deine Urlaubstage. Jeder Arbeitstag bringt Geld, und der
[Surfshop](./02-equipment.md) verkauft Bretter und alles, was dazugehört. Urlaubstage machen dich von der Arbeit frei, und am 1. Januar bekommst du wieder zehn.
