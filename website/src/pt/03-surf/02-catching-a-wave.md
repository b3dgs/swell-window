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

O círculo é grosso e prefere uma onda que abre: quando a próxima vai fechar, vai para uma que abre e chega em breve, mesmo um pouco mais pequena.

<img src="/shots/lineup.png" alt="O círculo amarelo na água, com duas setas para a esquerda, e a dica que o explica">

O círculo desaparece quando estás dentro dele e muda de sítio a cada nova onda. Quando está fora da imagem, um pequeno
painel na borda dá a direção e a distância.

<img src="/shots/way-on-the-side.png" alt="O painel na borda da imagem: uma seta para a direita e 185 m">

## 2. Rema quando o jogo te disser

Vem uma onda, e aparece **Rema agora!** com a tecla. Vira-te para a praia, mantém para baixo e carrega depressa em <kbd>F</kbd> até a onda te levantar.

<img src="/shots/paddle-now.png" alt="O surfista na prancha, a onda que chega por trás e a ordem de remar com a tecla F (texto em inglês)">

Abre-se um painel com duas barras, chamado **Rema!** enquanto tens de carregar. A fina é o teu **ritmo**: tem de passar a marca branca, e muda de laranja para verde quando vais depressa que chegue. Uma linha em cima mostra a tecla.

<img src="/shots/pace.png" alt="O painel da remada: o ritmo ainda está laranja, abaixo da marca branca (texto em inglês)">

Mudaste de ideias? Vai para o largo e deixas passar a onda.

## 3. Levanta-te

Quando a onda levanta a tua prancha, o painel diz **De pé** e o cursor corre na barra de cima. Carrega em <kbd>Espaço</kbd> no verde e continua a remar até lá. Se mantiveres um lado nesse momento, vais para esse lado; se não, vais para o que abre.

<img src="/shots/stand-up.png" alt="O ritmo está verde e o cursor aproxima-se da parte verde: é a altura de te levantares">

## Surfar a espuma

Uma onda que já rebentou também se surfa, como faz um principiante.

1. Espera do lado da praia em relação à rebentação, onde corre a espuma, e vira-te para a praia.
2. Quando a espuma chegar e aparecer **Rema agora!**, carrega em <kbd>F</kbd>. Esse mesmo toque põe de lado o indicador do pato dessa espuma.
3. Carrega em <kbd>Espaço</kbd> no verde para te levantares. É mais fácil do que numa onda, e precisas de menos ritmo.

<div class="shots">
<figure><img src="/shots/foam-front.png" alt="Uma onda na espuma vista de frente: só espuma, e o surfista na base"><figcaption>De frente: só espuma</figcaption></figure>
<figure><img src="/shots/foam-above.png" alt="Uma onda na espuma vista de cima: o surfista sobre a espuma, rumo à praia"><figcaption>De cima: em frente até à praia</figcaption></figure>
</div>

- **Não grande demais.** A espuma tem de ter 1,2 m no máximo onde estás. Se não, o jogo diz **Espuma enorme!**: ainda podes mergulhar por baixo. Uma espuma perde altura pelo caminho: espera mais perto da praia.
- **Longa que chegue.** A espuma tem de correr mais uns segundos. Em água mais funda atrás de um banco, uma pequena muitas vezes não o faz.
- **Em frente até à praia.** Esquerda e direita levam-te para o lado. Não há manobras, e cima e baixo não fazem nada.
- **Se falhar.** Lento demais, ou sem carregar no verde: a espuma passa-te por cima e custa metade da resistência de uma queda.

Se a onda para a qual remas rebentar em cima de ti e a espuma for pequena que chegue, surfas essa espuma.

## Se correr mal

| O jogo diz | Porquê | Da próxima vez |
|---|---|---|
| Lento demais! | O teu ritmo estava abaixo da marca branca: passou por baixo | Carrega mais depressa, até o ritmo ficar verde |
| Lisa demais aqui! | Não é inclinada que chegue onde estás, longe demais da praia ou do pico: passou por baixo | Espera um pouco mais perto do pico |
| Já rebenta aqui! | A espuma aí é grande demais para surfar: cais nela | Espera um pouco mais ao largo |
| Onda perdida | Carregaste fora do verde, ou não carregaste: passou por baixo | Carrega quando o cursor estiver no verde |
| Tarde demais! | Não carregaste no verde e rebentou em cima de ti, com uma espuma grande demais: cais nela | Levanta-te antes |

A sorte não conta: carregar no verde só falha por uma das três primeiras razões.

Um vento fraco de terra e uns braços descansados tornam tudo mais fácil. Com a resistência vazia, já não podes apanhar
ondas.
