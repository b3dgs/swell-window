---
title: Menu e opções
description: Os botões do menu, as unidades, a vista da onda, as duas dificuldades e a gravação do jogo.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/screen/QuickScreen.java -->

# Menu e opções

<img src="/shots/menu.png" alt="O menu sobre a praia: Continuar, Novo jogo, Sessão rápida, Opções, Sair">

| Botão | O que faz |
|---|---|
| Continuar | Abre o teu jogo guardado no calendário. Está cinzento quando não há nenhum |
| Novo jogo | Recomeça no primeiro dia. Se já houver um jogo, primeiro vem uma pergunta, porque se vai perder |
| Sessão rápida | Uma sessão de imediato, fora do teu jogo, nas condições que definires |
| Opções | As unidades, a vista da onda e a dificuldade |
| Sair | Fecha o jogo, tal como <kbd>Esc</kbd> aqui |

## A sessão rápida

<img src="/shots/quick-session.png" alt="A sessão rápida: uma linha para o momento, o céu, a maré, a água, a prancha, a ondulação e o vento, e os botões para o menu, o predefinido, o acaso e ir surfar">

Define a sessão que queres e carrega em **Ir surfar**. As primeiras escolhas são uma bela manhã, boa para treinar: carrega
logo para a jogar.

| Linha | Escolhas |
|---|---|
| Momento | Amanhecer, Manhã, Tarde, Anoitecer |
| Céu | Limpo, nevoeiro, névoa ou chuva |
| Maré | Cheia, a vazar, baixa ou a encher |
| Água | De 12º a 22º. Vem com o fato certo |
| Prancha | Qualquer uma das nove |
| Ondulação | A sua altura, o seu período e a sua direção |
| Vento | A sua força e a sua direção |

**Ao acaso** sorteia todas as linhas, sempre com ondas ao teu alcance. **Predefinido** volta às primeiras escolhas. Quando a
tua ondulação rebentaria mais longe do que podes ir, uma linha vermelha di-lo: baixa a altura ou escolhe uma maré mais alta.

A sessão rápida não conta em nenhum jogo: nem diário, nem dinheiro, nem cansaço no dia seguinte. As tuas escolhas ficam até
fechares o jogo.

## Opções

<img src="/shots/options.png" alt="As opções: vento, alturas, temperaturas, vista da onda, dificuldade e um exemplo nas unidades escolhidas">

| Linha | Escolhas |
|---|---|
| Vento | Nós, km/h, Beaufort |
| Alturas | Metros, Pés |
| Temperaturas | Celsius, Fahrenheit |
| Vista da onda | De cima, De frente |
| Dificuldade | Arcade, Real |

A primeira escolha de cada linha é a inicial. Uma linha em baixo mostra um exemplo nas tuas unidades. As tuas escolhas
mantêm-se de uma vez para a outra.

## Arcade ou Real

As ondas, o tempo e o ritmo dos indicadores são os mesmos. O que muda é o teu corpo:

| | Arcade | Real |
|---|---|---|
| Remada e sprint | Mais rápidos | Mais lentos |
| Resistência e fôlego | Gastam-se menos, voltam mais depressa | Gastam-se mais, voltam mais devagar |

Um jogador novo começa em Arcade. A escolha conta a partir do início da sessão seguinte, e o diário lembra-se de qual
jogaste.

## A gravação

Há um só jogo em curso, guardado sozinho: depois de uma sessão, de uma mudança de dia ou de material, ou de umas férias. Não
há botão para guardar. Uma sessão a meio não é guardada: se fechares o jogo durante a sessão, voltas ao calendário do mesmo
dia, antes dela.
