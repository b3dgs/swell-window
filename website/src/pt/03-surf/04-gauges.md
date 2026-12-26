---
title: O ecrã e os indicadores
description: "Os tempos, a bússola, as condições e os quatro indicadores redondos: resistência, energia rápida, fôlego e conforto."
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/hud/HudPainter.java, game/src/main/java/com/b3dgs/swellwindow/hud/HudRingPainter.java, game/src/main/java/com/b3dgs/swellwindow/hud/HudCompass.java -->

# O ecrã e os indicadores

Durante uma sessão, o ecrã diz-te as horas, o vento, as ondas e o estado do teu corpo. A bússola, os tempos e, no computador, as condições também aparecem na areia. Os indicadores aparecem assim que estás na água.

## O que está onde

<img src="/shots/interface.png" alt="O ecrã na água no computador: dois tempos em cima à esquerda, uma dica em cima, a bússola em cima à direita, quatro indicadores redondos em baixo à esquerda e as condições em baixo à direita (texto em inglês)">

| Sítio | O que lá está |
|---|---|
| Em cima à esquerda | Dois tempos |
| Em cima ao centro | Uma dica, ou o resultado da tua última onda |
| Em cima à direita | A bússola. O botão de pausa fica à sua esquerda quando aparece |
| Em baixo à esquerda | Os quatro indicadores redondos |
| Por baixo do teu surfista | O indicador de um toque: bico de pato, levantar, manobra |
| Em baixo à direita | No computador, as condições. Num ecrã tátil, os teus dois botões |
| Nos lados | A direção e a distância dos outros picos |

Num ecrã tátil não há o painel das condições: os dois botões ficam no seu canto.

<img src="/shots/interface-touch.png" alt="O mesmo momento num ecrã tátil: os dois botões grandes em baixo à direita, no lugar das condições (texto em inglês)">

## Os dois tempos

- Em cima, com um relógio: a hora do teu aparelho, em 24 horas. Continua durante a pausa, para saberes quando parar de jogar.
- Em baixo, com um cronómetro: há quanto tempo estás nesta sessão. Começa em zero e para durante a pausa.

## A bússola

A praia fica na costa oeste de França: o oceano está a oeste, em cima do ecrã, a duna a leste, em baixo, o norte à direita e o sul à esquerda.

- A **seta** segue o vento: aponta para onde ele vai. A cauda fica do lado de onde vem.
- As **cristas** fora do mostrador estão do lado de onde vêm as ondas, e avançam com elas.
- O **anel** diz o lado do vento. Não acende, e a seta fica pálida, quando quase não há vento.

<div class="shots">
<figure><img src="/shots/compass-offshore.png" alt="A bússola com um anel verde em baixo: o vento vem de terra"><figcaption><strong>Verde</strong>: vento de terra (offshore). O melhor</figcaption></figure>
<figure><img src="/shots/compass-cross-shore.png" alt="A bússola com um anel amarelo dos dois lados: o vento sopra ao longo da praia"><figcaption><strong>Amarelo</strong>: de lado (cross-shore), ao longo da praia</figcaption></figure>
<figure><img src="/shots/compass-onshore.png" alt="A bússola com um anel vermelho em cima: o vento vem do oceano"><figcaption><strong>Vermelho</strong>: de mar (onshore), do oceano</figcaption></figure>
</div>

## As condições

No computador, o painel em baixo à direita dá a força do vento, a altura das ondas, a maré com uma seta que diz se sobe ou desce, e o período da ondulação. Usa as [unidades das opções](../01-start/02-menu-and-options.md#options). As ondas costumam ser mais altas onde rebentam. Num telefone, vê o [calendário](../02-prepare/01-forecast.md) antes de sair.

## Os indicadores

Quatro indicadores redondos ficam em baixo à esquerda. Cada anel enche no sentido dos ponteiros à volta do seu sinal. Um sinal de aviso no fundo de um anel pede a tua atenção.

<img src="/shots/gauges.png" alt="Os quatro indicadores redondos no máximo: um coração para a resistência, um raio para a energia rápida, bolhas para o fôlego e um termómetro para o conforto">

| Indicador | Sinal | O que é |
|---|---|---|
| Resistência | Um coração | Toda a tua sessão. Vazio, acabou |
| Energia rápida | Um raio, um anel amarelo | Sprint, onda, levantar, manobras |
| Fôlego | Bolhas, um anel azul claro | O que te resta depois de um tempo na espuma |
| Conforto | Um termómetro | Frio no azul, calor no laranja, bem no verde |

## A resistência

Paga quase tudo: remar, passar as espumas, andar às voltas, surfar. Volta quando descansas: devagar
quando flutuas, muito mais depressa na areia.

- Depois de uma onda partida, o que te custou pisca por um instante.
- Quando resta pouca, o anel fica **vermelho** e mostra o sinal de aviso.

<img src="/shots/gauges-low.png" alt="Pouca resistência: o anel do coração está vermelho, com um sinal de aviso, e a parte para lá do entalhe branco está fora de uso">

## A energia rápida

Cada toque do sprint gasta um pouco, tal como remar para uma onda, levantar e cada [manobra](./03-riding.md#as-manobras).
Enquanto remas, cinco pequenas marcas dentro do anel mostram a rapidez com que carregas.

<img src="/shots/gauges-sprint.png" alt="Num sprint: as cinco marcas dentro do anel do raio estão acesas">

Vazio, o anel fica vermelho e o sprint não faz nada durante uns segundos. Rema devagar ou flutua: volta depressa.
Sob uma manobra que custa mais do que resta, também fica vermelho.

<img src="/shots/gauges-out-of-breath.png" alt="Sem energia rápida: o anel do raio está vazio e vermelho">

## O fôlego

A espuma tira-te o fôlego: um bico de pato falhado, um take-off falhado, uma queda ou uma onda que fecha. Largar a prancha também,
um pouco. Um bom bico de pato guarda-o. Volta à superfície, mais depressa em repouso.

| Anel do fôlego | O que significa |
|---|---|
| Azul claro | Está tudo bem |
| Laranja | A encurtar: passa por baixo das ondas, ou descansa fora da espuma |
| Vermelho, a piscar | Perigo: a tua resistência cai depressa. Sai da espuma e flutua |

<img src="/shots/breath-danger.png" alt="Sem fôlego na espuma: o anel das bolhas está vermelho e uma linha diz para sair e flutuar (texto em inglês)">

## Os entalhes brancos

O coração e o raio têm um entalhe branco: o repouso não enche o anel para lá dele. Os entalhes descem com o tempo e o
esforço, um pouco a cada braçada e mais quando andas às voltas, e não sobem antes da sessão seguinte. A parte baça para
lá do entalhe está fora de uso. O fôlego não tem entalhe.

Assim, uma sessão tem um fim natural. Quando o entalhe do coração está baixo, está na hora de escolher a tua última onda.

## O conforto

O cursor deve ficar no **verde**, em cima do anel. A temperatura da água e
[o teu fato](../02-prepare/02-equipment.md) decidem para onde vai; remar aquece-te, flutuar arrefece-te.

| Cursor | O que faz |
|---|---|
| No verde | Nada: estás bem |
| No azul, demasiado frio | A tua resistência esgota-se, e o repouso não a devolve |
| No laranja, demasiado calor | Remar custa mais resistência |

<div class="shots">
<figure><img src="/shots/gauges-cold.png" alt="Demasiado frio: o cursor está na ponta azul do anel, com um sinal de aviso"><figcaption>Demasiado frio: sai, ou continua a remar</figcaption></figure>
<figure><img src="/shots/gauges-hot.png" alt="Demasiado calor: o cursor está na ponta laranja do anel, com um sinal de aviso"><figcaption>Demasiado calor: flutua um bocado</figcaption></figure>
</div>

Com o fato aconselhado, o cursor fica no verde faças o que fizeres.

## Sem resistência

<img src="/shots/gauges-exhausted.png" alt="Sem resistência: o anel do coração está vazio">

Vazio, já não podes fazer o bico de pato, nem sprintar, nem apanhar ondas, e descansar não muda nada. Volta à areia: aí a
sessão termina. Se demorares demasiado, termina sozinha.
