---
title: Controlos
description: As teclas, o rato e o ecrã tátil, na areia, na água e numa onda.
---

<!-- Sources: game/src/main/resources/com/b3dgs/swellwindow/input/controls.json, docs/game.md, README.md -->

# Controlos

Três coisas chegam para jogar: **mover-te**, **agir** no momento certo e **remar** carregando depressa.

## Teclado

| Ação | Teclas |
|---|---|
| Mover | <kbd>←</kbd> <kbd>↑</kbd> <kbd>↓</kbd> <kbd>→</kbd> ou <kbd>W</kbd> <kbd>A</kbd> <kbd>S</kbd> <kbd>D</kbd> |
| Agir: fazer o bico de pato, largar a prancha, levantar-te, fazer uma manobra, confirmar | <kbd>Espaço</kbd> ou <kbd>Enter</kbd> |
| Remar depressa, na água: carrega várias vezes seguidas | <kbd>F</kbd> ou <kbd>Ctrl</kbd> direito |
| Ver a onda de frente, ou de novo de cima | <kbd>V</kbd> |
| Ver ao largo / voltar, na água | <kbd>C</kbd> ou <kbd>-</kbd> do teclado numérico; <kbd>X</kbd> ou <kbd>+</kbd> do teclado numérico |
| Ver o spot a partir da areia / voltar | <kbd>V</kbd> ou <kbd>C</kbd> |
| Pôr em pausa, voltar, sair do jogo a partir do menu | <kbd>Esc</kbd> |

## Rato

Podes jogar o jogo todo só com o rato.

| Ação | Rato |
|---|---|
| Escolher um botão ou um separador | Botão esquerdo |
| Andar, remar, dirigir | Mantém o botão esquerdo premido: o surfista vai para o sítio que apontas e para aí. Numa onda, esse sítio dá a linha a seguir |
| Mergulho, de pé, manobra | Botão direito |
| Remar depressa | Botão da roda, várias vezes seguidas |
| Mudar a vista da onda | Botão da roda, durante uma onda |
| Ver ao largo / voltar, na água | Gira a roda para ti; gira-a no sentido oposto |
| Ver o spot a partir da areia / voltar | Botão da roda, ou gira a roda para ti (no sentido oposto para voltar); ou o botão com o olho ao lado da pausa |
| Pausa | O botão ao lado da bússola |

O ponteiro fica escondido enquanto surfas. Aparece durante alguns segundos depois de um clique e volta com os menus.

## Ecrã tátil

<img src="/shots/touch.png" alt="Os dois botões do ecrã tátil, em baixo à direita: agir e remar">

- Desliza um polegar em qualquer sítio, também nas margens pretas ao lado da imagem: o surfista vai nessa direção, sem o teu dedo
  por cima. Um disco ténue mostra onde o polegar pousou.
- Na água, há dois botões grandes em baixo à direita. O da esquerda **age**, e o desenho diz o que vai fazer: o bico de
  pato, largar a prancha, levantar-te ou a manobra oferecida. O da direita **rema**: carrega nele depressa.
- Um polegar dirige enquanto o outro carrega.
- Numa onda, o botão de remar muda a vista, de cima ou de frente.
- Na água, junta dois dedos sobre o mar para ver ao largo e afasta-os para voltar. Mexe os dois dedos, fora dos dois botões.
- Na areia, o botão com o olho ao lado da pausa mostra [o spot a partir da areia](../03-surf/index.md#ver-o-spot-a-partir-da-areia); carrega de novo para voltar.
- O botão Voltar do Android faz o mesmo que <kbd>Esc</kbd>.

Com um teclado ligado, os dois botões desaparecem e as teclas funcionam.

## A pausa

<img src="/shots/pause.png" alt="A pausa: Continuar, Competências, Teclas, Opções, a frase que diz que só surfas uma vez por dia e Terminar a sessão (texto em inglês)">

<kbd>Esc</kbd>, o botão Voltar do Android, B num comando ou o botão ao lado da bússola abrem a pausa. O jogo também fica em pausa sozinho quando a sua janela perde o foco, ou quando sais da aplicação.

| Botão | O que faz |
|---|---|
| Continuar | Segue. Voltar atrás faz o mesmo |
| Competências | As tuas [competências](../02-prepare/03-character.md#as-competencias), com o que esta sessão te ensinou até agora |
| Teclas | As teclas do teclado e do rato. Não existe num ecrã tátil sozinho |
| Opções | As [opções](./02-menu-and-options.md#opcoes), sem a dificuldade. Uma mudança conta logo |
| Terminar a sessão | Termina-a. A frase por cima do botão diz o que custa |

## O que faz cada direção

| Onde | Cima | Baixo | Esquerda e direita |
|---|---|---|---|
| Na areia | Para o mar | Para a duna | Ao longo da praia |
| Na água | Para o largo | Para a praia | Ao longo da praia |
| Numa onda | Subir até ao lábio | Descer; os dois, a um ritmo rápido, dão velocidade | Para a espuma: abrandar |

Descer até à duna, no fundo do ecrã, ou na cidade caminhar de frente contra o muro da marginal, também [termina a sessão](../03-surf/05-end-and-log.md#sair-pela-duna).

::: info Comando
No Android o jogo aceita um comando: o manípulo ou a cruzeta para andar, A para agir, B para voltar ou pausar, X para remar, Y para a vista, o botão de ombro esquerdo para ver ao largo e o direito para voltar.
Na areia, Y ou o botão de ombro esquerdo mostram o spot.
No computador, os comandos ainda não funcionam.
:::
