# PASSO — ECO

Jogo de plataforma 3D em Java e LibGDX. Grava até seis segundos de movimento e usa uma cópia do personagem para sustentar a ponte durante a travessia. Há três desafios com animação procedural e shaders GLSL.

## Executar a partir do Git

Usa JDK 17, Gradle 8 e OpenGL 3.3. Na raiz do projeto, executa gradle run. A primeira execução baixa as dependências do Maven Central. Mantém shape.frag e world.glsl na raiz.

Para simular as três travessias sem abrir a janela, executa gradle echoTest.

## Jogar

Pressiona E, anda até a placa verde e pressiona E outra vez. O eco repete o trajeto e mantém a última pose. Alinha a câmera com Q e atravessa a ponte. Usa WASD para mover, Shift para correr, Espaço para saltar e Enter para avançar.

O lançador Passo.cmd e o LEIA-ME.txt são da distribuição portátil. Os binários locais e o Java embarcado ficam fora do Git.
