# PASSO — ECO

Jogo de plataforma 3D em Java e LibGDX. Grava até seis segundos de movimento e usa uma cópia do personagem para sustentar a ponte durante a travessia. Há seis desafios com animação procedural e shaders GLSL.

## Executar a partir do Git

Usa JDK 17, Gradle 8 e OpenGL 3.3. Na raiz do projeto, executa gradle run. A primeira execução baixa as dependências do Maven Central. Mantém shape.frag, world.glsl, sky.png e atlas.png na raiz.

Para simular as seis travessias sem abrir a janela, executa gradle echoTest.

## Jogar

Pressiona E, anda até a placa verde e pressiona E outra vez. O eco repete o trajeto e mantém a última pose. Alinha a câmera com Q e atravessa a ponte. Usa WASD para mover, Shift para correr, Espaço para saltar e Enter para avançar.

O lançador Passo.cmd e o LEIA-ME.txt são da distribuição portátil. Os binários locais e o Java embarcado ficam fora do Git.

## Fases 4 a 6

Usa as teclas de 1 a 6 para abrir uma fase diretamente. Enter avança após a vitória. R reinicia a fase e Q alinha a câmera com a ponte.

- 04 · Memória — Durante a gravação, pisa no losango dourado antes de parar no círculo verde. Encerra com E. Só a reprodução do trajeto carrega o losango.
- 05 · Revezamento — Deixa o eco no círculo. Atravessa até a ilha e pisa na estrela violeta para erguer o trecho final.
- 06 · Convergência — Combina as duas regras. Salta antes de cada vão e volta ao centro depois da estrela. Uma queda preserva o eco e a estrela ativada. Uma gravação nova limpa ambos.

## Horizonte

M silencia ou reativa a música. A trilha original tem 32 compassos a 120 BPM. A versão portátil inclui Horizonte.wav. Ao executar a partir do código, House.java sintetiza o mesmo loop em segundo plano. O jogo continua sem som se o driver de áudio estiver indisponível.

Os céus são pinturas panorâmicas geradas para o jogo e projetadas pelo shader. As lajes, cascatas da plataforma, placas, personagens e luzes são calculados em tempo real. As fases 4 e 5 compartilham o Jardim Suspenso. Depois da sexta travessia, aguarda alguns segundos antes de reiniciar para assistir ao encontro no portal.
