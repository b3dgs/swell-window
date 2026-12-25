---
title: Os indicadores
description: A resistência, a energia rápida, o fôlego, as suas marcas brancas e a barra de conforto.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/hud/HudPainter.java -->

# Os indicadores

Estão em cima à esquerda assim que entras na água.

<img src="/shots/gauges.png" alt="Os indicadores no início: a resistência com um coração, a energia rápida com um raio, o fôlego com bolhas e o conforto por baixo, todos no melhor">

| Indicador | Sinal | O que é |
|---|---|---|
| Resistência | Um coração, a barra grossa | A tua sessão inteira. Vazia, acabou |
| Energia rápida | Um raio, a barra fina amarela | Sprint, onda, levantar, manobras |
| Fôlego | Bolhas, a barra azul-clara | O que te resta depois de tempo na espuma |
| Conforto | Um termómetro | Frio à esquerda, calor à direita |

## A resistência

Paga quase tudo: remar, passar as ondas rebentadas, as quedas, surfar. Volta quando descansas: devagar a flutuar, muito mais
depressa na areia.

- Depois de uma onda rebentada, o que ela te custou pisca por um instante.
- Quando resta pouca, a barra fica **vermelha**.

<img src="/shots/gauges-low.png" alt="Pouca resistência: a barra está vermelha, e a parte para lá da marca branca está fora de uso">

## A energia rápida

Cada toque do sprint gasta um pouco, tal como remar para uma onda, levantares-te e cada [manobra](./03-riding.md#as-manobras).
As cinco marcas pequenas por baixo da barra mostram a rapidez com que carregas.

<img src="/shots/gauges-sprint.png" alt="Em pleno sprint: a barra do raio está meio vazia e as cinco marcas estão acesas">

Vazia, a barra fica vermelha e o sprint não faz nada durante alguns segundos. Rema devagar ou flutua: volta depressa. Também
fica vermelha sob uma manobra que custa mais do que o que resta.

<img src="/shots/gauges-out-of-breath.png" alt="Sem energia rápida: a barra do raio está vermelha e quase vazia">

## O fôlego

A espuma tira-te o fôlego: um bico de pato falhado, um take-off falhado, uma queda ou uma onda que fecha. Largar a prancha
também, um pouco. Um bom bico de pato poupa-o. Volta à superfície, mais depressa em repouso.

| Barra do fôlego | O que quer dizer |
|---|---|
| Azul-clara | Está tudo bem |
| Laranja | Está a baixar: mergulha sob as ondas ou descansa fora da espuma |
| Vermelha, a piscar | Perigo: a tua resistência cai depressa. Sai da espuma e flutua |

<img src="/shots/breath-danger.png" alt="Sem fôlego no meio da espuma: a barra das bolhas está vermelha e uma linha diz para sair e flutuar (texto em inglês)">

## As marcas brancas

O coração e o raio têm uma marca branca: o descanso não enche a barra para lá dela. As marcas descem com o tempo e o
esforço, um pouco a cada braçada e mais numa queda, e só voltam a subir na sessão seguinte. A parte baça depois da marca está
fora de uso. O fôlego não tem marca.

Uma sessão tem por isso um fim natural. Quando a marca do coração está baixa, é altura de escolheres a tua última onda.

## O conforto

O cursor deve ficar no **verde**. A temperatura da água e [o teu fato](../02-prepare/02-equipment.md) decidem para onde vai;
remar aquece-te, flutuar arrefece-te.

| Cursor | O que faz |
|---|---|
| No verde | Nada: está tudo bem |
| No azul, frio demais | A tua resistência esvazia-se e descansar não a devolve |
| No laranja, calor demais | Remar gasta mais resistência |

<div class="shots">
<figure><img src="/shots/gauges-cold.png" alt="Frio demais: o cursor está na ponta azul, que pisca"><figcaption>Frio demais: sai da água, ou continua a remar</figcaption></figure>
<figure><img src="/shots/gauges-hot.png" alt="Calor demais: o cursor está na ponta laranja, que pisca"><figcaption>Calor demais: flutua um bocado</figcaption></figure>
</div>

Com o fato aconselhado, o cursor fica no verde faças o que fizeres.

## Sem resistência

<img src="/shots/gauges-exhausted.png" alt="Sem resistência: a barra do coração está vazia">

Vazia, já não podes fazer o bico de pato, nem sprints, nem apanhar ondas, e descansar não muda nada. Volta para a areia: a
sessão acaba aí. Se demorares demais, acaba sozinha.
