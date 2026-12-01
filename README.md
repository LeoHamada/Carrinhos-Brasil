# Módulo de funcionamento dos carros — Carrinhos Brasil (MC322)

Código Java sem declaração de `package`, para facilitar a integração inicial com os demais módulos. Cada classe deve ficar em um arquivo `.java` com o mesmo nome.

## Arquivos
- `Compravel.java`, `Reparavel.java`: contratos das peças.
- `Componente.java`: classe abstrata com atributos comuns, desempenho, desgaste e reparo.
- `Carroceria.java`, `Motor.java`, `Roda.java`, `Suspensao.java`: especializações de componente.
- `Veiculo.java`: composição 1:1 das quatro peças e cálculo do desempenho agregado.
- `Piloto.java`: piloto associado ao veículo ativo (`Serializable`).
- `Jogador.java`: moedas, XP, nível, inventário, equipamento e reparos.
- `LojaAutoPecas.java`: catálogo, compra e melhoria de peças.
- `SaldoInsuficienteException.java`: exceção de saldo.

## Compilação
Com JDK 11 ou superior, dentro desta pasta:

```bash
javac *.java
```

## Exemplo mínimo

```java
Carroceria carroceria = new Carroceria("Fusca original", "Fusca", 1.0, 500, 1, 180);
Motor motor = new Motor("Motor 1600", 65, 110, 900, 1, 120);
Roda roda = new Roda("Pneu rua", "Rua", 14, 250, 1, 12);
Suspensao suspensao = new Suspensao("Suspensão padrão", 1.0, 15, 200, 1, 18);

Veiculo veiculo = new Veiculo(carroceria, motor, roda, suspensao);
Jogador jogador = new Jogador("Jogador 1", veiculo);
jogador.adicionarMoedas(2000);

LojaAutoPecas loja = new LojaAutoPecas();
loja.adicionarAoCatalogo(new Motor("Motor preparado", 100, 170, 1500, 2, 135));
```

## Decisões de implementação
- Cada peça fornece contribuições para os cinco atributos dinâmicos. `Veiculo.calcularDesempenho()` soma as contribuições e aplica um fator simples de redução por peso em velocidade e aceleração.
- `fatorPista = 1.0` representa desgaste padrão; o desgaste aplicado a cada peça é `5 * fatorPista` pontos de durabilidade.
- O reparo restaura a durabilidade a 100%. Seu preço é proporcional à fração de durabilidade perdida e custa até metade do preço original da peça.
- Cada melhoria aumenta em 5% as contribuições de desempenho; as subclasses também atualizam seu atributo específico.
- A curva de desempenho, desgaste, custos e progressão são regras iniciais de gameplay, pois o UML define os métodos e atributos, mas não fixa essas fórmulas. Ajuste os valores em conjunto com o grupo.
- `registrarRecorde` foi mantido como ponto de integração: o UML mostra o método, mas o armazenamento de recordes não faz parte do escopo deste módulo de peças/veículo.
