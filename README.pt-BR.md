# Lírio Azul 🌺

Uma cena noturna animada de um campo de lírios-aranha, com um lírio azul brilhante, lua cheia e um palácio iluminado por fogo. Ela é desenhada inteiramente em Java e **não usa nenhum arquivo de imagem**: a cena fica guardada como arte ASCII dentro do código-fonte e é animada ao vivo.

![Prévia](preview.gif)

## Recursos

- **Sem imagens.** A arte está embutida no `LirioAzul.java` como 60 × 192 caracteres, com um código de cor para cada um e uma paleta de 64 cores.
- **Três estilos de renderização,** trocados ao vivo com uma tecla:
  - **Areia:** cerca de 1,1 milhão de grãos minúsculos, cuja densidade segue o brilho da cena.
  - **Pontos:** pontilhismo clássico, com cada célula desenhada como alguns pontos coloridos.
  - **ASCII:** caracteres coloridos com um brilho suave (bloom).
- **Animação:**
  - As flores balançam em ondas de vento.
  - O lírio azul pulsa e solta faíscas que sobem.
  - As janelas e o fogo do palácio tremulam, e brasas sobem.
  - Pétalas caem girando pela tela.
- **Loop contínuo de 10 segundos.**
- **Só a biblioteca padrão.** Java puro (Swing/AWT), sem dependências.

## Requisitos

- Java 11 ou mais recente

## Como rodar

```bash
javac LirioAzul.java
java LirioAzul
```

## Controles

| Tecla | Ação                                      |
|-------|-------------------------------------------|
| `P`   | Troca o estilo: areia → pontos → ASCII    |
| `F`   | Liga/desliga a tela cheia                 |
| `ESC` | Sai                                       |

## Modos extras

```bash
java LirioAzul --teste    # salva um quadro como teste_ascii.png
java LirioAzul --video | ffmpeg -f rawvideo -pix_fmt rgb24 -s 1920x1080 -r 30 -i - lirio_azul.mp4
```

`--video` envia quadros RGB brutos para a saída padrão, para que a animação possa ser codificada com o ffmpeg.

## Ajustes

| Constante | Padrão      | O que faz                                                            |
|-----------|-------------|----------------------------------------------------------------------|
| `GRAINS`  | `1_100_000` | Quantidade de grãos de areia. Diminua se o estilo areia ficar lento. |
| `DOTS`    | `3`         | Pontos por célula no estilo pontos. Use `2` para ganhar desempenho.  |
| `T`       | `10.0`      | Duração do loop em segundos.                                         |

Também dá para ajustar a intensidade do brilho pelos valores de transparência (`0.9f`, `0.55f`) em `paintGrid`.

## Como funciona

1. **`ARTE`, `CORES` e `PALETA`** guardam a cena como caracteres, índices de cor por caractere e cores RGB.
2. **A cada quadro, `update(t)`**:
   - desloca os caracteres em ondas para criar o vento;
   - clareia e troca caracteres para o pulso do lírio e as luzes tremulando;
   - adiciona as partículas (faíscas, brasas e pétalas).
3. **`paintGrid`** desenha o quadro no estilo escolhido. Depois aplica o brilho reduzindo o quadro várias vezes e ampliando de volta por trás da camada nítida