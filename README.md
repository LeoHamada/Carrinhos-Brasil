# Carrinhos-Brasil



## Nome - RA - Usuário do Github



Leonardo Tetsuo Moura Hamada - RA267396 - LeoHamada

Felipe de Souza Araújo - RA282583 - FelipeSAraujo-fsa

Luis Gustavo Gene de Almeida - RA258480 - Guninja

Julio Marcos Tomaz Gomes Prudêncio - RA278476 - julio-marcos





## Execuções de Build

Abrir a pasta do projeto, abrir terminal na pasta

Executar seguintes comandos



./gradlew clean build javadoc

./gradlew run





## Visão Geral dos Pacotes

O projeto é organizado em diferentes pacotes, cada um responsável por uma parte específica do funcionamento do jogo. O pacote veiculos reúne as classes responsáveis pela representação dos automóveis e de seus componentes, incluindo carroceria, motor, rodas e suspensão, além das funcionalidades de melhoria e manutenção. O pacote jogadores contém as classes relacionadas aos pilotos e ao gerenciamento do jogador, como dinheiro, experiência, inventário e componentes adquiridos.



O pacote corridas concentra a lógica das modalidades de competição, incluindo corridas de campeonato e treino, além da representação das pistas, dos terrenos e dos níveis de dificuldade. Já o pacote inteligenciaArtificial é responsável pelos adversários controlados pelo computador, implementando diferentes estratégias de comportamento, como as de um piloto agressivo ou cauteloso.



O pacote loja gerencia a comercialização de componentes automotivos, incluindo o catálogo, o estoque e as operações de compra e venda. O pacote interfaceGrafica reúne as classes responsáveis pela interação entre o jogador e o sistema, organizando as diferentes telas do jogo, como o menu principal, a garagem, a loja de autopeças, a seleção de mapas, as configurações e a tela de corrida.



Por sua vez, o pacote persistencia é responsável pelo armazenamento e recuperação dos dados do jogo, permitindo salvar e carregar o progresso do jogador e suas configurações. Por fim, o pacote excecoes reúne as exceções personalizadas utilizadas para tratar situações específicas do sistema, como erros em operações de compra, problemas com componentes e falhas no armazenamento de dados.



Essa divisão permite organizar o código de acordo com as responsabilidades de cada parte do sistema, facilitando sua implementação, manutenção e evolução.

Ajustes em relação ao UML
---



Pista



Getter getComprimentoVolta().

Métodos privados definirParametrosDoTerreno() e gerarWaypoints().



Corrida



Atributos: jogador, velocidades, proximoWaypoint, voltasCompletas, comandoAcelerar, comandoFrear e comandoDirecao.

Método obterComando(), para os bots entrarem sem a Corrida depender deles.

Getters isEmAndamento(), getPosicoesX(), getPosicoesY() e getAngulos(), para a tela desenhar.

throws PecaQuebradaException no iniciarCorrida().



CorridaTreino



Não sobrescreve iniciarCorrida(), usa o da Corrida.



CorridaCampeonato



Os bots são criados no construtor, com a quantidade limitada entre 2 e 5.

Métodos privados criarVeiculoBot() e progresso().

O XP é calculado dentro do finalizarCorrida().

O que depende dos outros

