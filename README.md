# Carrinhos Brasil

Projeto final da disciplina **MC322 — Programação Orientada a Objetos** (Instituto de Computação — UNICAMP).  
**Carrinhos Brasil** é um jogo de corrida 2D com visão superior (*top-down*), gestão econômica, customização de veículos brasileiros icônicos (Fusca, Gol Quadrado, Brasília, Uno com Escada, Gurgel, Opala Diplomata e Troller T4) e competições contra bots guiados pelo padrão *Strategy*.

---

## Integrantes (Nome — RA — GitHub)

- **Leonardo Tetsuo Moura Hamada** — RA 267396 — `@LeoHamada`
- **Felipe de Souza Araújo** — RA 282583 — `@FelipeSAraujo-fsa`
- **Luis Gustavo Gene de Almeida** — RA 258480 — `@Guninja`
- **Julio Marcos Tomaz Gomes Prudêncio** — RA 278476 — `@julio-marcos`

---

## Execução, Build, Testes e Javadoc

Pré-requisito: **Java (JDK 17+)** instalado no sistema. O projeto utiliza o **Gradle Wrapper**, não exigindo instalação prévia do Gradle.

No diretório raiz do projeto, execute:

```bash
# Limpar, compilar, executar os 104 testes JUnit 5 e gerar a documentação Javadoc
./gradlew clean build javadoc

# Executar o jogo (abre automaticamente o navegador no servidor HTTP local)
./gradlew run

# Gerar pacote distribuível (.zip) em build/distributions/
./gradlew distZip
```

*(No Windows PowerShell, substitua `./gradlew` por `.\gradlew`.)*

- **Relatório dos testes:** `build/reports/tests/test/index.html`
- **Documentação Javadoc:** `build/docs/javadoc/index.html`

---

## Funcionalidades Principais

- **Perfis e Persistência Híbrida:** criação e carregamento de múltiplos perfis em **XML** (`saves/<nome>.xml`) e salvamento de preferências globais (áudio, HUD e mapeamento de teclas) em **arquivo binário serializado** (`saves/config.dat`).
- **Garagem e Customização:** visualização dos atributos consolidados do veículo (velocidade máxima, aceleração, dirigibilidade, aderência, estabilidade e peso), troca de peças do inventário e reparo proporcional à durabilidade perdida.
- **Loja de Auto-Peças:** catálogo com carrocerias brasileiras, motores, rodas e suspensões com validação de nível mínimo, saldo em moedas e bloqueio de compras duplicadas, além de melhorias progressivas (até nível 5).
- **Modalidades de Corrida:**
  - **Campeonato:** disputa contra 2 a 5 bots (`FACIL`, `MEDIO` ou `DIFICIL`) alternando estratégias `BotAgressivo` e `BotCauteloso`, com desgaste de peças, encerramento ao término das voltas e premiação em moedas e XP por classificação. Exige peças íntegras (`PecaQuebradaException`).
  - **Treino (Contra-Tempo):** corrida individual sem desgaste de peças, com registro de recordes por pista, bônus de XP e ajuda de custo em moedas para evitar *softlock* caso o veículo quebre sem saldo.
- **Pistas e Física Top-Down com Máscara Binarizada:** circuitos **Unicamp** (`URBANO`) e **Amazônia** (`FLORESTA`) com traçados alinhados (`Tracados`) e binarização automática da área trafegável (`MascaraPista` via limiarização de cor, BFS de maior componente conectado e fechamento morfológico) garantindo colisão e deslizamento nas bordas da pista.

---

## Visão Geral dos Pacotes

O código-fonte está organizado sob `src/main/java/br/unicamp/ic/mc322/`:

| Pacote | Responsabilidade | Classes / Interfaces / Enums |
| :--- | :--- | :--- |
| `br.unicamp.ic.mc322` | Ponto de entrada da aplicação. | `Main` |
| `br.unicamp.ic.mc322.model` | Domínio de veículos, peças, pilotos, progresso do jogador e configurações. | `Veiculo`, `Componente`, `Carroceria`, `Motor`, `Roda`, `Suspensao`, `Compravel`, `Reparavel`, `Piloto`, `Jogador`, `Configuracao` |
| `br.unicamp.ic.mc322.service` | Regras de negócio da loja de peças e tabela de melhorias. | `LojaAutoPecas` |
| `br.unicamp.ic.mc322.race` | Física 2D, modalidades de corrida, pistas, traçados, máscaras de colisão e bots. | `Corrida`, `CorridaCampeonato`, `CorridaTreino`, `Pista`, `MascaraPista`, `Tracados`, `Bot`, `TipoTerreno`, `DificuldadeBot` |
| `br.unicamp.ic.mc322.strategy` | Padrão *Strategy* para estilos de pilotagem da IA. | `EstrategiaIA`, `BotAgressivo`, `BotCauteloso` |
| `br.unicamp.ic.mc322.persistence` | Persistência de perfis (XML) e configurações (binário). | `GerenciadorSave` |
| `br.unicamp.ic.mc322.ui` | Interface gráfica web servida via `HttpServer` local com canvas HTML5 e sprites. | `ControladorTelas`, `TelaMenuPrincipal`, `TelaSelecaoMapa`, `TelaGaragem`, `TelaAutoPecas`, `TelaConfiguracoes`, `TelaCorrida` |
| `br.unicamp.ic.mc322.exception` | Exceções personalizadas de domínio e persistência. | `PecaQuebradaException`, `SaldoInsuficienteException`, `PersistenciaException` |

---

## Escopo, Limitações e Suíte de Testes (JUnit 5)

### Persistência: Dados Salvos vs. Memória
- **Persistidos em XML (`saves/<perfil>.xml`):** nome do piloto, moedas, XP, nível, veículo ativo com seus 4 componentes (incluindo nível de melhoria e durabilidade atual), inventário completo de peças reserva e mapa de recordes por pista.
- **Persistidos em binário (`saves/config.dat`):** volumes de música e efeitos, exibição do velocímetro e mapeamento personalizado das 4 teclas de direção.
- **Mantidos apenas em memória:** estado transitório de uma corrida em andamento (coordenadas, ângulos, velocidades, cronômetro e voltas parciais) e a máscara binarizada gerada dinamicamente ao carregar a pista.

### Suíte de Testes Automatizados (16 classes — 104 testes)
Todos os testes executam de forma independente e automatizada em `src/test/java/` com JUnit 5:

- **Veículos e Peças (31 testes):** `CarroceriaTest`, `MotorTest`, `RodaTest`, `SuspensaoTest`, `ComponenteTest`, `VeiculoTest` — criação, validações, fator de peso, desgaste, reparo, melhorias e contratos de `Compravel`/`Reparavel`.
- **Jogador, Economia, Configurações e Persistência (24 testes):** `ConfiguracaoTest`, `JogadorLojaTest`, `GerenciadorSaveTest` — limites de volume e teclas sem conflito, moedas/XP/nível, compras, trava contra peças duplicadas, upgrades até nível máximo, persistência XML e binária isolada via `@TempDir` e tratamento de `SaldoInsuficienteException` e `PersistenciaException`.
- **Corridas, Pistas, Bots, Strategy e Máscaras (49 testes):** `TipoTerrenoTest`, `PistaTest`, `PecaQuebradaExceptionTest`, `CorridaTreinoTest`, `CorridaCampeonatoTest`, `BotEstrategiaTest`, `MascaraTracadoCorridaTest` — modificadores de terreno, traçados reais (`UNICAMP` e `AMAZONIA`), binarização e colisão de `MascaraPista`, largada com peça quebrada, encerramento de prova por voltas, escalonamento de velocidade por dificuldade e troca dinâmica de `EstrategiaIA` (`BotAgressivo` / `BotCauteloso`).

---

## Ajustes em Relação ao UML Inicial

Durante a implementação e integração dos módulos, foram realizados os seguintes refinamentos em relação ao diagrama de classes inicial (já refletidos em `UML_Completo_CarrinhosBrasil_MC322_Final.drawio`):

- **Novas classes:**
  - `Main` (pacote raiz): ponto de entrada que inicializa `ControladorTelas`.
  - `Tracados` (`race`): classe utilitária com as coordenadas alinhadas dos circuitos `UNICAMP` e `AMAZONIA`.
  - `MascaraPista` (`race`): binarização automática das imagens de pista (limiarização de cor, BFS e morfologia), verificação de área trafegável (`estaNaPista`) e geração do overlay PNG.
- **Pacote `model`:**
  - `Componente`, `Veiculo` e `Piloto` passaram a implementar `Serializable` (com `Jogador` herdando a serialização diretamente de `Piloto`).
  - `Carroceria`, `Motor`, `Roda` e `Suspensao` ganharam construtores sobrecarregados para personalização de aerodinâmica, torque, peso e altura do solo.
  - `Componente` expôs getters dos atributos de desempenho, `getDurabilidadeMaxima()` e os métodos protegidos `configurarDesempenho(...)` e `aplicarMelhoriaBase()`.
  - `Veiculo` adicionou `possuiComponente(Componente)`, `getPesoTotal()` e getters das 4 peças equipadas.
  - `Jogador` adicionou `restaurarProgresso(moedas, xp, nivel)` para reconstrução segura a partir do XML.
- **Pacote `service`:**
  - `LojaAutoPecas.comprarComponente(...)` passou a impedir a compra de componentes duplicados já presentes no inventário (`IllegalStateException`).
- **Pacote `race`:**
  - `Pista` ganhou construtor sobrecarregado recebendo `double[][] tracado`, getter `getComprimentoVolta()` e integração com `MascaraPista` (`carregarMascara`, `estaNaPista`, `temMascaraAtiva`, `getMascara`, `getOverlayMascaraPng`).
  - `Corrida` adicionou os campos protegidos `jogador`, `velocidades`, `proximoWaypoint`, `voltasCompletas`, `tempoPreso` e comandos do jogador; método protegido `obterComando(Piloto)` (desacoplando a superclasse de `Bot`); `throws PecaQuebradaException` em `iniciarCorrida()`; getters de estado (`isEmAndamento`, `getPosicoesX/Y`, `getAngulos`, `getVelocidades`, `getVoltasCompletas`); balanceamento de velocidade por dificuldade (`fatorVelocidadeBot`) e encerramento ao completar o número de voltas.
  - `CorridaTreino` não sobrescreve `iniciarCorrida()`, herdando o comportamento da superclasse para permitir treino com peça quebrada.
  - `CorridaCampeonato` instancia os bots no construtor (limitados entre 2 e 5), sobrescreve `obterComando(Piloto)` e utiliza métodos auxiliares privados `criarVeiculoBot(int)` e `progresso(Piloto)`.
  - `Bot` marcou `estrategia` como `transient` e adicionou a sobrecarga `decidirMovimento(pista, x, y, ang, indiceAlvo)` sincronizada com a corrida.
- **Pacote `ui`:**
  - `ControladorTelas` utiliza `com.sun.net.httpserver.HttpServer` local para servir a interface HTML5/Canvas e os sprites, expondo getters/setter de estado e constantes `MODO_CAMPEONATO`/`MODO_TREINO`.
  - `TelaSelecaoMapa` recebe `modo` no construtor e oferece `montarCorrida(...)` em visibilidade de pacote; o catálogo jogável foi consolidado nas pistas **Unicamp** e **Amazônia**.
  - `TelaConfiguracoes.capturarNovaTecla(String acao, String novaTecla)` passou a receber a tecla capturada no navegador.
  - `TelaCorrida` adicionou `exibir(ControladorTelas)` para seguir o mesmo contrato (`exibir` + `toString`) das demais telas.