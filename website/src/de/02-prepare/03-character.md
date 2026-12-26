---
title: Dein Charakter
description: Surfniveau, Ausdauer und Form deines Surfers und was sie im Wasser ändern.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/body/Character.java, game/src/main/java/com/b3dgs/swellwindow/body/Skill.java -->

# Dein Charakter

<img src="/shots/character.png" alt="Die Figur: Größe, Gewicht, Surfniveau mit einer Marke für jedes noch zu öffnende Manöver, Ausdauer, Form heute und ob der Tag frei ist (Text auf Englisch)">

| Zeile | Was sie ändert |
|---|---|
| Größe, Gewicht | Im Wasser bisher nichts |
| Surfniveau | Welche Manöver dir angeboten werden und wie leicht sie sind |
| Ausdauer | Wie viel Ausdauer du in einer Session hast |
| Form heute | Wie voll Ausdauer und Schnellkraft sind, wenn du ins Wasser gehst |
| Heute | Freier Tag, Urlaub, Arbeitstag, oder etwas kommt dazwischen |

## Bleib in Form

Die Form ist die einzige Zeile, die sich von Tag zu Tag ändert. Eine Session senkt sie, umso mehr, je müder sie dich gemacht
hat. Ein Tag ohne Surfen bringt sie zurück. Nach drei langen Sessions in Folge beginnst du die vierte mit Anzeigen, von denen
ein Teil schon wegfällt.

::: tip
Ein flacher Tag ist ein guter Tag zum Ausruhen.
:::

## Dein Können

Dein Surfer lernt beim Tun, Feld für Feld. Jeder Versuch steigert sein Feld, auch ein verpasster, nur weniger. Je besser du
bist, desto langsamer steigt ein Feld. Eine Session spielst du mit dem Können, mit dem du gekommen bist: Gelerntes zählt ab
der nächsten. Eine Schnellsession lehrt nichts.

<img src="/shots/skills.png" alt="Die Tafel des Könnens: ein Feld für jeden Bereich und eines für das Niveau, mit Wert, Zuwachs der Session, Balken und Wirkung (Text auf Englisch)">

| Können | Wodurch es steigt | Was es bringt, wenn du es beherrschst |
|---|---|---|
| Take-off | Jede angepaddelte Welle | Ein breiteres Grün, das auf die Welle wartet, weniger Schnellkraft |
| Wellenreiten | Die Zeit auf den Füßen, auch im Schaum und auf der Dünung | Mehr Tempo auf der Welle, schneller zur Seite |
| Paddeln | Die Zeit beim Paddeln, im Sprint doppelt | Schneller, weniger Ausdauer, eine Welle leichter |
| Duckdive | Jede gebrochene Welle | Ein breiteres Grün, ein schwacher Duckdive kostet weniger Atem |
| Ausdauer | Jede Anstrengung | Eine größere Reserve für die ganze Session |
| Atem | Die Zeit unter den Wellen | Mehr Zeit im Schaum, bevor dir der Atem ausgeht |
| Bottom turn, cutback, carve, snap | Jeder Versuch | Ein breiteres Grün, ein größerer Turn, weniger Schnellkraft |
| Floater, tube, aerial | Jeder Versuch, sobald frei | Dasselbe |

Die Tafel öffnest du mit **Können**: im Tab Charakter, im Kalender nach einer Session und in der Pause. Das Ende einer
Session nennt das Können, das am meisten gestiegen ist. Nach 7 Tagen ohne Surfen sinkt es langsam, nie unter die Werte eines
neuen Spiels.

## Niveau und Ausdauer

Dein Surfniveau ergibt sich aus deinem Können: Take-off, Wellenreiten und deine zwei besten Turns. Es schaltet den
**Floater** bei 20%, die **Tube** bei 30% und den **Aerial** bei 50% frei. Eine Marke auf dem Balken zeigt jedes. Deine
Ausdauer ist, was deine Herzanzeige fasst: Jede Anstrengung im Wasser steigert sie. Beide sinken langsam ohne Surfen.

## Geld und Urlaub

Oben rechts stehen dein Geld und deine Urlaubstage. Jeder Arbeitstag bringt Geld, und der
[Surfshop](./02-equipment.md) verkauft Bretter und alles, was dazugehört. Urlaubstage machen dich von der Arbeit frei, und am 1. Januar bekommst du wieder zehn.
