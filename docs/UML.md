# Modelagem UML

Diagrama de classes do projeto, conforme o código da `main`.

![Diagrama de classes](uml.png)

**Cores:** rosa para a superclasse abstrata; laranja-claro para as subclasses; verde para as outras classes do modelo; azul para a leitura dos dados; lilás para a execução (terminal e servidor); cinza para as interfaces do Java.

Para o diagrama não ficar grande demais, os getters e setters simples foram omitidos.

## Pacotes

| Pacote | Classes |
|---|---|
| `br.mcc.site.modelos` | `Participante`, `Jogador`, `Time`, `Campeonato`, `Rodada`, `Posicao`, `FinalDodgebolt`, `Jogo` |
| `br.mcc.site` | `LeitorMcc`, `LeitorDeJogos`, `LeitorDePerfis`, `Main`, `App`, `ApiCampeonato` |

## Decisões de modelagem

- **Herança e polimorfismo:** `Jogador` e `Time` herdam da classe abstrata `Participante`, que guarda o que os dois têm em comum (`nome`, `moedas`, `aumentarMoedas()`, `diminuirMoedas()`). Cada subclasse sobrescreve o método abstrato `getResumo()`, então a mesma chamada funciona para jogadores e times.
- **Interfaces:** `Participante` implementa `Comparable`, o que permite ordenar times e jogadores por moedas com `Collections.sort`. `App` e `ApiCampeonato` implementam `HttpHandler` para responder às requisições do site.
- **`Time` não herda de `Jogador`:** um time *tem* jogadores (agregação, pela lista `integrantes`), mas não *é* um jogador.
- **Composição no `Campeonato`:** o campeonato reúne os times, as rodadas e o resultado da final. As rodadas e suas posições só existem dentro do campeonato (composição, losango preenchido).
- **`Jogo` fora da hierarquia:** um jogo não é um participante. Cada `Rodada` aponta para o `Jogo` disputado, e o `Jogo` guarda o `Jogador` recordista.
- **Leitura dos dados:** `LeitorMcc` monta o `Campeonato` a partir da API do MCC (ou do arquivo local `mcc-az.json`). `LeitorDeJogos` lê regras, mapa e recordes do `jogos.json`. `LeitorDePerfis` preenche os dados de cada `Jogador` (pronomes, nacionalidade, descrição e redes sociais) a partir do `perfis.json`.
- **Exceções:** os leitores lançam `IOException` quando o arquivo ou a API falham e quando o JSON é inválido. As classes do modelo lançam `IllegalArgumentException` para valores inválidos, como moedas negativas ou time repetido.
