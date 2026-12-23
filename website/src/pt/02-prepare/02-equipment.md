---
title: Equipamento
description: As pranchas, os quatro fatos de surf, a loja de surf e qual vestir conforme a temperatura da água.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/screen/EquipmentScreen.java, game/src/main/java/com/b3dgs/swellwindow/screen/ShopScreen.java -->

# Equipamento

<img src="/shots/equipment.png" alt="O equipamento: nove pranchas, das quais uma é tua, quatro fatos, dos quais dois são teus, o conselho para a água do dia e o botão da loja de surf">

O que é teu tem cantos dourados, e o que levas tem um visto. O resto está esbatido: a loja de surf vende-o.

## A tua prancha

Começas com uma prancha, a **Funboard**. Rema mais depressa do que uma prancha pequena, o que ajuda a sair para o largo e a apanhar
ondas. Em troca flutua mais, por isso o bico de pato é mais difícil: a parte verde do indicador é mais pequena. As duas
coisas estão escritas por baixo das pranchas: *remada x1,18, esforço do bico de pato x1,50*.

As outras pranchas são a Shortboard, a Fish, a Híbrida, a Egg, a Longboard, a Gun, a Softboard e a Retro. A loja de surf
vende-as. A Shortboard é a mais lenta a remar e a mais fácil de afundar sob uma onda; a Longboard é a mais rápida e a mais
difícil.

## Os teus fatos

Começas com o 3/2 e o 4/3, e a loja de surf vende os outros dois. Quanto mais fria a água, mais grosso o fato:

| Água | Fato |
|---|---|
| 20º ou mais | 2/2 mm |
| De 16º a 20º | 3/2 mm |
| De 13º a 16º | 4/3 mm |
| Menos de 13º | 5/4 mm |

Em cada novo dia, o jogo prepara-te o fato certo, ou o mais próximo que tenhas. Podes escolher outro, e o ecrã diz-te o que isso custa:

<img src="/shots/suit-too-thin.png" alt="Um fato 2/2 para uma água a 14 graus: o ecrã avisa que o frio te vai tirar resistência">

- **Demasiado fino**: ficas com frio. A tua resistência esvazia-se e descansar deixa de ajudar.
- **Demasiado grosso**: ficas com calor ao remar e cada braçada cansa-te mais.

Na água, a [barra de conforto](../03-surf/04-gauges.md#o-conforto) mostra para que lado estás a ir.

## A loja de surf

<img src="/shots/shop.png" alt="A loja de surf: as pranchas e os fatos com os seus preços, uma prancha escolhida, o seu preço e o dinheiro que fica, e o botão para comprar">

Carrega em **Loja de surf** no equipamento.

1. Escolhe uma prancha ou um fato. O ecrã diz o que vale na água, o seu preço e o dinheiro com que ficas.
2. Carrega em **Comprar**. É teu para sempre e fica logo guardado. Uma prancha nova é a da tua próxima sessão.

Um preço a vermelho está acima do teu dinheiro, que está em cima à direita: cada dia de trabalho dá 80. <kbd>Esc</kbd>
volta ao equipamento.
