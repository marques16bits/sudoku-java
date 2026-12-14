# Sudoku Java
Jogo desktop desenvolvido como projeto de estudo do desafio Sudoku da DIO.

## Executar
Requer JDK 17 ou superior. No terminal, na pasta do projeto:

```sh
mkdir -p out
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

No IntelliJ IDEA, abra a pasta, configure o JDK e execute `src/Main.java` (marque `src` como Sources Root se necessário).

## Funcionalidades
- Tabuleiro 9x9 com pistas fixas, três dificuldades baseadas na quantidade alvo de espaços vazios (35, 45, 52).
- Geração aleatória com backtracking e verificação de solução única.
- Cronômetro, três dicas por partida, reinício, destaque de respostas incorretas e vitória.

## Arquitetura
`Board` gera e valida tabuleiros; `Main` controla a interface Swing; `BoardTest` testa pistas e soluções.

```mermaid
flowchart TD
 A[Novo jogo] --> B[Gerar solução]
 B --> C[Remover pistas mantendo solução única]
 C --> D[Exibir tabuleiro]
 D --> E[Receber jogada]
 E --> F{Completo e correto?}
 F -->|Não| D
 F -->|Sim| G[Vitória]
```

## Testes
`java -cp out BoardTest` após compilar. Os testes verificam soluções e pistas; a interface precisa de teste manual em ambiente gráfico.

## Referência
Implementação própria inspirada no desafio [Sudoku da DIO](https://github.com/digitalinnovationone/sudoku). Não utiliza argumentos de linha de comando do projeto de referência: gera tabuleiros automaticamente.
