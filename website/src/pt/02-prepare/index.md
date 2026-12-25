---
title: O calendário
description: Os quatro períodos do dia, os ícones do calendário, os dias de trabalho e as férias.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/screen/CalendarScreen.java -->

# O calendário

Tudo começa aqui: há um bom momento hoje, e estás livre?

<img src="/shots/calendar.png" alt="O calendário: a data e as marés em cima, os quatro períodos de hoje, os onze dias por baixo e as condições em palavras">

## A linha de cima

A data, as horas da maré alta e da maré baixa, e o coeficiente da maré: quanto maior, mais o mar sobe e desce.

## Os quatro períodos

Amanhecer, Manhã, Tarde e Anoitecer, com as mesmas colunas. Aponta para o ícone de uma coluna para leres o nome.

| Coluna | Como a ler |
|---|---|
| Altura da ondulação | Ao largo. As ondas são muitas vezes mais altas quando rebentam |
| Período da ondulação | Os segundos entre duas ondas. Um período longo dá ondas mais fortes |
| Direção | Uma seta: para onde vai a ondulação |
| Vento | A força, a direção, o lado e a velocidade |
| Temperatura do ar e da água | A da água decide o fato |
| Maré | A encher ou a vazar, e a sua altura |
| Sessão | Uma prancha: podes surfar. Um sinal de proibido: não podes |
| Nota | De zero a cinco pontos amarelos, só pela ondulação e pelo vento. No lugar, um sinal de aviso: as ondas rebentariam fora do teu alcance |

A pequena imagem do lado do vento é a mais importante:

- **Seta branca, para o mar**: o vento vem de terra. Limpa as ondas.
- **Seta vermelha, para a areia**: vem do mar. Estraga-as.
- **Seta amarela, de lado**: sopra de través. Fica no meio.

::: warning A nota não conhece a areia
Não diz nada sobre os bancos de areia. Uma nota má é quase sempre uma sessão má. Uma nota boa é só uma promessa: na praia
ficas a saber.
:::

O calendário abre no melhor período do dia que ainda resta: primeiro um com ondas ao teu alcance, depois o de mais pontos, depois o de vento mais fraco. Um sinal de aviso num período ou num dia quer dizer **Grande demais para ti: as ondas rebentam muito longe.** Podes ir na mesma.

Por cima dos dias, uma linha indica as horas a que a brisa deve começar: **Brisa do mar entre 10 e 13 h**, para o dia mostrado.

Por baixo dos dias, uma linha descreve o período em palavras: a ondulação, o vento e o [céu](../04-world/01-sky.md) se
houver nevoeiro, névoa ou chuva. A linha seguinte lembra o período e o material, pede-te para
verificares o teu [equipamento](./02-equipment.md) quando uma peça falta ou está gasta, ou diz porque não podes surfar.

## Dias de trabalho e férias

| Dia | Cabeçalho | O que significa |
|---|---|---|
| Dia livre | Verde, uma prancha | Podes surfar |
| Dia de trabalho | Vermelho, uma pasta | Trabalhas, e pagam-te |
| Bloqueado | Um sinal de proibido | Um imprevisto ocupa o teu dia |

Trabalhas de segunda a sexta. De vez em quando, um imprevisto liberta um dia de trabalho ou leva um dia do teu fim de semana, e o calendário diz qual: um almoço de família, um amigo que muda de casa, uma fuga de água ou uma constipação bloqueiam o dia; o trabalho fechado, uma falha de luz ou o teu chefe dão-te um. Num dia de trabalho, **Tirar férias** liberta-o logo. Tens dez dias de férias por ano: o número está em cima à direita, ao lado do teu dinheiro.

<img src="/shots/calendar-work-day.png" alt="Um dia de trabalho: os botões para tirar férias e passar ao dia seguinte, e a linha que diz que hoje trabalhas">

Podes surfar uma vez por dia. Depois da sessão, usa **Dia seguinte**: um relógio percorre o dia e a noite em dois
segundos, e depois vem o calendário do novo dia. Carrega em <kbd>Espaço</kbd>, ou toca no ecrã, para o saltar.

<img src="/shots/clock.png" alt="O relógio à noite: os ponteiros giram sobre a praia, a lua dá a volta ao relógio e a data está por baixo">

Depois de uma sessão, o botão **Competências** do calendário mostra o que aprendeste.
