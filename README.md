# ProjetoCubo3D

Visualização 3D interativa do **cubo unitário da LPA3v**, escrita em Java (Swing). O programa desenha o cubo e um ponto definido pelos parâmetros λ, ε, μ e δ. Você pode girar o cubo com o mouse, animar o ponto e exportar a imagem para PNG ou EPS.

## Requisitos

- JDK 17 ou mais recente
- [Apache Ant](https://ant.apache.org/) 1.10 ou mais recente (ou o NetBeans, que já traz o Ant)

## Compilar

```bash
ant clean jar
```

O arquivo gerado fica em `dist/ProjetoCubo3D.jar`.

No NetBeans, basta abrir a pasta do projeto e usar *Clean and Build*.

## Executar

```bash
java -jar dist/ProjetoCubo3D.jar
# ou
ant run
```

## Uso

- **Arrastar com o mouse:** gira o cubo.
- **λ, ε, μ, δ:** campos com os parâmetros do ponto desenhado.
- **Rachura, Eixos, Pontos, Rotulos:** mostram ou escondem esses elementos no desenho.
- **Roda / Varia_E:** escolhem o que muda durante a animação (rotação do cubo e variação de ε).
- **Anima / Finaliza:** iniciam e param a animação.
- **Pos_0:** volta o cubo para a posição inicial.
- **Projecao:** mostra a vista em projeção.
- **Salva Png:** grava a imagem em `salva.png`, na pasta de onde o programa foi executado.
- **Salva Eps:** grava a imagem em `cubo.eps`, na mesma pasta.

## Estrutura

- `src/projetocubo3d/`: aplicação (`Main.java`, com o modelo 3D e a interface, e `Matrix3D.java`, com as transformações).
- `src/epsgraphics/`: biblioteca EpsGraphics2D, usada para exportar EPS.
- `nbproject/` e `build.xml`: projeto NetBeans/Ant.

## Licença

Distribuído sob a **GNU General Public License, versão 2 ou posterior**. Veja o arquivo [LICENSE](LICENSE).

O pacote `epsgraphics` é derivado do EpsGraphics2D, de Paul James Mutton (2001–2006) e Arnaud Blouin (2007), também distribuído sob a GPL.
