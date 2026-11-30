# Análise de Caixa Branca — Processamento de Pedidos

**Aluna:** Isabelly Emilye Hoffmann Furquim  
**RA:** 252288  
**Instituição:** Facens  
**Cenário:** 3 — Processamento de Pedidos  
**Linguagem:** Java

## 1. Introdução

Este trabalho tem como objetivo analisar a qualidade de um código Java legado utilizando técnicas de teste de caixa branca.

O cenário atribuído foi o **Cenário 3 — Processamento de Pedidos**, implementado na classe `ProcessadorPedidos`.

Foram analisados dois métodos principais:

- `calcularAcrescimo()`
- `processar()`

A atividade contempla análise estática, modelagem do fluxo de controle, cálculo da complexidade ciclomática, identificação de caminhos independentes, planejamento e execução de testes e refatoração do código original.

## 2. Estrutura do projeto

O projeto está organizado da seguinte maneira:

```text
atividade-caixa-branca/
├── original/
│   └── ProcessadorPedidos.java
├── revisado/
│   └── ProcessadorPedidos.java
├── testes/
│   └── TestesProcessadorPedidos.java
├── diagramas/
│   ├── calcularAcrescimo.png
│   └── processar.png
├── evidencias/
│   └── resultado-testes.txt
├── PLANO_DE_TESTE.xlsx
└── README.md
```

## 3. Instruções de execução

### Requisitos

- Java JDK 17 ou superior.
- IDE Java ou terminal de comandos.

### Compilação

Na pasta raiz do projeto, execute:

```bash
javac -d testes revisado/ProcessadorPedidos.java testes/TestesProcessadorPedidos.java
```

### Execução dos testes

Após a compilação, execute:

```bash
java -cp testes TestesProcessadorPedidos
```

A execução apresentou 11 casos de teste aprovados, sem falhas.

O resultado da execução foi registrado na pasta `evidencias`, no arquivo `resultado-testes.txt`.

## 4. Análise estática

A análise estática foi realizada sobre o código original, identificando problemas relacionados à qualidade, validação, estado dos atributos, tratamento de exceções e confiabilidade.

As ocorrências identificadas foram registradas na aba **CAIXA BRANCA (ESTÁTICO)** da planilha `PLANO_DE_TESTE.xlsx`.

Principais problemas encontrados:

| Problema | Severidade |
|---|---|
| Ausência de documentação JavaDoc | Baixa |
| Estado dos atributos preservado entre chamadas | Alta |
| Pagamento inválido não gera erro | Média |
| Ausência de validação de parcelas | Média |
| Ausência de validação para vetor nulo | Alta |
| Preços negativos ignorados silenciosamente | Média |
| Estado de aprovação anterior pode ser preservado | Crítica |
| Exceções ignoradas no catch | Alta |

Um dos problemas mais relevantes ocorre no método `processar()`. Caso uma execução anterior tenha aprovado um pedido, uma exceção em uma execução posterior pode fazer com que o método retorne o valor anterior de `aprovado`, pois o bloco `catch` não redefine o atributo.

## 5. Modelagem do fluxo de controle

Foram elaborados dois grafos de fluxo de controle com base na versão original do código.

### 5.1 Método calcularAcrescimo()

**Diagrama:** `diagramas/calcularAcrescimo.png`

O método verifica a forma de pagamento utilizando uma estrutura `switch`. Para pagamentos com cartão de crédito, também verifica a quantidade de parcelas.

As principais decisões são:

- Pagamento PIX: acréscimo igual a zero.
- Pagamento CREDITO: verifica a quantidade de parcelas.
- Crédito parcelado: acréscimo de 8%.
- Crédito em uma parcela: acréscimo de 3%.
- Demais formas de pagamento: acréscimo igual a zero.

**Cálculo da complexidade ciclomática:**

- Nós (N): 10
- Arestas (E): 12
- Componentes conectados (P): 1

Fórmula:

V(G) = E - N + 2P

V(G) = 12 - 10 + 2

**V(G) = 4**

A complexidade também pode ser interpretada considerando uma unidade inicial, duas unidades adicionais pelas três alternativas do `switch` e uma pela decisão da quantidade de parcelas.

### 5.2 Método processar()

**Diagrama:** `diagramas/processar.png`

O método percorre o vetor de preços, calcula o subtotal, verifica a condição VIP, calcula o acréscimo por meio do método `calcularAcrescimo()` e determina se o pedido será aprovado.

As principais decisões são:

- Continuação ou término do laço `for`.
- Verificação dos preços para determinar se serão somados.
- Verificação da condição VIP para aplicação do desconto.
- Verificação do total para atualização dos atributos.
- Desvio excepcional para o bloco `catch`.

Para simplificar a modelagem, as possíveis exceções `RuntimeException` originadas dentro do `try` são representadas por um desvio excepcional agregado para o `catch`.

**Cálculo da complexidade ciclomática:**

- Nós (N): 18
- Arestas (E): 22
- Componentes conectados (P): 1

Fórmula:

V(G) = E - N + 2P

V(G) = 22 - 18 + 2

**V(G) = 6**

A complexidade também pode ser interpretada considerando uma unidade inicial, quatro decisões de controle (`for`, condição dos preços, condição VIP e condição do total) e uma decisão excepcional agregada para o `catch`.

## 6. Caminhos básicos independentes

Os caminhos básicos representam trajetórias independentes no fluxo de controle. Eles permitem verificar diferentes decisões presentes nos métodos analisados.

### 6.1 Método calcularAcrescimo()

Foram identificados quatro caminhos independentes:

| Caminho | Condição | Comportamento |
|---|---|---|
| P1 | Pagamento PIX | Retorna acréscimo zero |
| P2 | Pagamento diferente de PIX e CREDITO | Retorna acréscimo zero pelo default |
| P3 | Crédito com mais de uma parcela | Retorna acréscimo de 8% |
| P4 | Crédito com uma parcela | Retorna acréscimo de 3% |

### 6.2 Método processar()

Foram identificados seis caminhos independentes:

| Caminho | Condição | Comportamento |
|---|---|---|
| P1 | Vetor vazio e VIP falso | Subtotal permanece zero e o pedido é aprovado |
| P2 | Preço válido e não negativo | O preço é somado ao subtotal |
| P3 | Preço negativo | O valor é ignorado no código original |
| P4 | VIP verdadeiro e subtotal superior a 100 | É aplicado desconto de 10% |
| P5 | VIP verdadeiro e subtotal menor ou igual a 100 | O desconto não é aplicado |
| P6 | Ocorrência de RuntimeException | O fluxo segue para o catch e retorna o estado anterior |

Os caminhos representam decisões distintas do código original. Algumas combinações podem ocorrer em uma mesma execução.

## 7. Matriz de casos de teste

Foram implementados e executados 11 casos de teste na versão revisada, contemplando situações normais, limites e entradas inválidas.

| ID | Cenário | Resultado esperado | Resultado obtido |
|---|---|---|---|
| T01 | Pagamento PIX | Acréscimo 0 | PASSOU |
| T02 | Crédito em uma parcela | Acréscimo 3 | PASSOU |
| T03 | Crédito parcelado | Acréscimo 8 | PASSOU |
| T04 | Pedido VIP | Total 99 | PASSOU |
| T05 | Pedido sem desconto | Total 100 | PASSOU |
| T06 | Vetor vazio | Pedido aprovado com total 0 | PASSOU |
| T07 | Preço negativo | Lançamento de exceção | PASSOU |
| T08 | Vetor nulo | Lançamento de exceção | PASSOU |
| T09 | Pagamento inválido | Lançamento de exceção | PASSOU |
| T10 | Parcelas inválidas | Lançamento de exceção | PASSOU |
| T11 | Estado reiniciado | Total anterior zerado após erro | PASSOU |

**Resultado geral: 11 testes aprovados e nenhum reprovado.**

A saída da execução foi armazenada na pasta `evidencias`.

## 8. Correções realizadas na versão revisada

A versão revisada contemplou as seguintes melhorias:

- Validação dos parâmetros de entrada.
- Rejeição de preços negativos e valores não finitos.
- Validação da forma de pagamento.
- Validação da quantidade de parcelas.
- Reinicialização dos atributos antes de cada processamento.
- Remoção do bloco `catch` que ignorava exceções.
- Melhor organização e documentação dos métodos com JavaDoc.
- Manutenção da interação entre `processar()` e `calcularAcrescimo()`.

As validações passaram a impedir que entradas inválidas sejam processadas silenciosamente.

## 9. Limitações

A análise foi realizada sobre o código-base fornecido para a atividade.

A representação do `catch` considera um desvio excepcional agregado, sem separar individualmente cada possível origem de `RuntimeException`.

Os caminhos básicos apresentados representam decisões de controle e não todas as combinações possíveis de entrada.

A complexidade ciclomática da versão revisada não foi incluída nesta análise, que teve como foco a estrutura do código original.

## 10. Comparação entre original e revisado

| Critério | Original | Revisado |
|---|---|---|
| Validação de entrada | Insuficiente | Implementada |
| Tratamento de erros | Exceções ignoradas | Exceções lançadas nas validações |
| Estado dos atributos | Pode preservar dados anteriores | Reinicializado a cada processamento |
| Preços negativos | Ignorados silenciosamente | Rejeitados |
| Pagamento inválido | Retorna acréscimo zero | Lança exceção |
| Parcelas inválidas | Não são validadas | São rejeitadas |
| Documentação | Ausente | JavaDoc adicionado aos métodos |

## 11. Conclusão

A análise do código legado permitiu identificar problemas que poderiam comprometer a confiabilidade do processamento de pedidos.

A modelagem do fluxo de controle possibilitou estudar os caminhos independentes e calcular a complexidade ciclomática dos métodos analisados.

A refatoração corrigiu os problemas identificados, melhorou as validações e tornou o processamento mais previsível.

A execução dos 11 casos de teste apresentou 100% de aprovação, demonstrando que os cenários implementados tiveram os resultados esperados na versão revisada.

Dessa forma, a atividade permitiu aplicar conceitos de teste de caixa branca, análise estática, complexidade ciclomática, caminhos básicos e refatoração de código Java.
