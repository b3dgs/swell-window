---
title: Apanhar uma onda
description: O círculo amarelo, o momento de remar, o ritmo e pôr-se de pé.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json -->

# Apanhar uma onda

Passaste as ondas rebentadas. Para, e o teu surfista senta-se na prancha. Agora é preciso estar no sítio certo, e depois
remar no momento certo.

## 1. Vai até ao círculo amarelo

O círculo na água é o sítio onde esperar pela próxima onda boa. As setas ao lado mostram para que lado ela vai abrir. Sem
seta, a onda vai fechar de uma vez.

<img src="/shots/lineup.png" alt="O círculo amarelo na água, com duas setas para a esquerda, e a dica que o explica">

O círculo desaparece quando estás dentro dele e muda de sítio a cada nova onda. Quando está fora da imagem, um pequeno
painel na borda dá a direção e a distância.

<img src="/shots/way-on-the-side.png" alt="O painel na borda da imagem: uma seta para a direita e 185 m">

## 2. Rema quando o jogo te disser

Vem uma onda, e aparece **Rema agora!**. Vira-te para a praia, mantém para baixo e carrega depressa em <kbd>F</kbd>.

<img src="/shots/paddle-now.png" alt="O surfista no círculo, a onda que vem por trás e o sinal para remar">

Abre-se um painel com duas barras. A fina é o teu **ritmo**: tem de passar a marca branca, e muda de laranja para verde
quando vais depressa que chegue.

<img src="/shots/pace.png" alt="O painel para te levantares: o ritmo ainda está laranja, abaixo da marca branca">

Mudaste de ideias? Vai para o largo e deixas passar a onda.

## 3. Levanta-te

Quando a onda levanta a tua prancha, o cursor corre na barra de cima. Carrega em <kbd>Espaço</kbd> no verde. Se mantiveres um lado
nesse momento, vais para esse lado; se não, vais para o que abre.

<img src="/shots/stand-up.png" alt="O ritmo está verde e o cursor aproxima-se da parte verde: é a altura de te levantares">

## Se correr mal

| O jogo diz | Porquê | Da próxima vez |
|---|---|---|
| Lento demais! | O teu ritmo estava abaixo da marca branca: passou por baixo | Carrega mais depressa, até o ritmo ficar verde |
| Lisa demais aqui! | Não é inclinada que chegue onde estás, longe demais da praia ou do pico: passou por baixo | Espera um pouco mais perto do pico |
| Já rebenta aqui! | A espuma já lá está: cais nela | Espera um pouco mais ao largo |
| Onda perdida | Carregaste fora do verde, ou não carregaste: passou por baixo | Carrega quando o cursor estiver no verde |
| Tarde demais! | Não carregaste no verde e rebentou em cima de ti: cais na espuma | Levanta-te antes |

A sorte não conta: carregar no verde só falha por uma das três primeiras razões.

Um vento fraco de terra e uns braços descansados tornam tudo mais fácil. Com a resistência vazia, já não podes apanhar
ondas.
