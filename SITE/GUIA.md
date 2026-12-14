# MCC AZ no Java 17

Abra a pasta SITE no VS Code e importe o projeto Maven. O Maven usa `src/main/java` para a aplicação e `src/test/java` para as verificações. O pacote `br.mcc.site.modelos` reúne os objetos do campeonato. O pacote `br.mcc.site` reúne a leitura dos dados, o terminal e o servidor.

## Como executar

- [Main](src/main/java/br/mcc/site/Main.java) abre o terminal. Use I para consultar o ranking individual, o número de uma rodada para consultar o jogo ou 0 para sair.
- [Verificacao](src/test/java/br/mcc/site/Verificacao.java) executa as verificações com os dados locais. É um programa com método main.
- [App](src/main/java/br/mcc/site/App.java) inicia o servidor na porta 8080.

Se o Maven estiver no PATH, execute os comandos abaixo separadamente na pasta SITE.

```powershell
mvn compile exec:java
mvn compile exec:java "-Dexec.args=--online"
mvn test-compile exec:java "-Dexec.mainClass=br.mcc.site.Verificacao" "-Dexec.classpathScope=test"
```

O modo local lê [mcc-az.json](dados/mcc-az.json). O modo online consulta o [resultado oficial do AZ](https://api.mcchampionship.com/v1/rundown/AZ). Ambos usam [jogos.json](dados/jogos.json) para completar as informações dos jogos. O Maven copia esses dois arquivos para os recursos da aplicação.

## Como explicar o código na apresentação

Acompanhe ORANGE e MinuteTech pelo programa.

1. [LeitorMcc](src/main/java/br/mcc/site/LeitorMcc.java) usa o Gson para ler o JSON. A chave ORANGE em `eventScores` fornece 15.247 moedas. A mesma chave em `creators` fornece os apelidos. O laço percorre as equipes com pontuação e deixa de fora os espectadores.
2. O leitor procura MinuteTech em `individualScores`, cria um [Jogador](src/main/java/br/mcc/site/modelos/Jogador.java) e registra 2.224 moedas. O identificador numérico é local e vale para aquele carregamento.
3. O [Time](src/main/java/br/mcc/site/modelos/Time.java) recebe um `ArrayList<Jogador>`. A lista retornada por `getIntegrantes()` é uma cópia. Adicionar um item à cópia preserva o elenco original. Os objetos dentro dela são os mesmos usados pelo ranking individual.
4. [Campeonato](src/main/java/br/mcc/site/modelos/Campeonato.java) reúne os jogadores de todos os times, ordena a lista e atribui a posição de cada um. Se as moedas mudarem, chame `rankingIndividual()` de novo para recalcular as posições. A pontuação oficial dos times já inclui os multiplicadores. Alterar a pontuação de um jogador não recalcula o total oficial.
5. A [FinalDodgebolt](src/main/java/br/mcc/site/modelos/FinalDodgebolt.java) usa o placar de `dodgeboltData`. ORANGE venceu GREEN por 3 a 2. A ordem por moedas e o resultado da final são informações independentes.

### Onde aparece cada conceito

| Conceito | Exemplo no projeto |
|---|---|
| Encapsulamento | Os atributos nome e moedas são privados. Os métodos validam os valores antes de alterá-los. |
| Herança | Jogador e Time estendem [Participante](src/main/java/br/mcc/site/modelos/Participante.java) e herdam os métodos de moedas. |
| Classe abstrata | Participante define o comportamento comum e exige a implementação de `getResumo()`. |
| Polimorfismo | No terminal, a variável Participante recebe um Time. A chamada de `getResumo()` executa a versão definida em Time. Jogador também tem sua versão. |
| Sobrecarga | [Jogo](src/main/java/br/mcc/site/modelos/Jogo.java) aceita cinco ou seis argumentos. O construtor menor chama o maior com o tipo padrão “Pontos”. |
| Interface e ordenação | Participante implementa Comparable. Ao chamar `Collections.sort`, o Java usa `compareTo` para ordenar por moedas em ordem decrescente e depois pelo nome. |
| Vetores e laços | O índice da API indica em que posição guardar cada rodada e cada resultado. A exibição começa em 1 e o vetor começa em 0. |
| Exceções | O leitor informa campos ausentes com IOException. Um valor inválido no modelo gera IllegalArgumentException. O terminal informa o erro ao usuário. |

## Rodadas e recordes

O escopo é o MCC AZ. O código lê as partidas de `history`, confere a quantidade com `countOverride` quando disponível e ordena por `index`. A expectativa de seis partidas está na verificação específica do AZ.

[Rodada](src/main/java/br/mcc/site/modelos/Rodada.java) contém um Jogo e duas listas de [Posicao](src/main/java/br/mcc/site/modelos/Posicao.java). Uma mostra a partida e a outra, o acumulado. A ordem na rodada segue as colocações oficiais, inclusive quando há empate.

[LeitorDeJogos](src/main/java/br/mcc/site/LeitorDeJogos.java) transforma `MG_SKY_BATTLE` em “SKY BATTLE” para encontrar “Sky Battle” no catálogo. O texto do recordista vira uma referência ao Jogador do elenco quando o apelido coincide. Um recordista de outra edição recebe o identificador local 0 e fica fora da classificação. “Sem recorde” vira `null`. O campo `tipoDoRecorde` explica o que a marca mede. Os dados do catálogo são históricos e não indicam o vencedor da partida do AZ.

## Integração com o site

Abra a pasta SITE como projeto Maven. Execute [App.java](src/main/java/br/mcc/site/App.java) no VS Code ou use `mvn compile exec:java "-Dexec.mainClass=br.mcc.site.App"`. O servidor carrega os dois arquivos JSON ao iniciar. Reinicie o servidor se trocar o arquivo.

Acesse [os resultados em JSON](http://localhost:8080/api/campeonato). A página inicial depende dos arquivos de `src/main/resources/web` do [PR #24](https://github.com/mlaurasarmentov/mcc-trabalho-poo/pull/24). O JavaScript da página pode buscar os dados uma vez, antes de montar os elementos visuais.

```js
async function carregarCampeonato() {
  const resposta = await fetch("/api/campeonato");
  if (!resposta.ok) throw new Error("Não foi possível carregar o MCC AZ.");
  return resposta.json();
}
```

| Campo da resposta | Uso no app.js |
|---|---|
| `nome`, `totalDeMoedas` | Título da edição e soma dos pontos das equipes. |
| `times` | Equipes em ordem de classificação. Cada uma tem `nome` (código como ORANGE), `moedas` e `integrantes` (apelidos). Associe o código ao nome de exibição, à cor e ao ícone do front. |
| `jogadores` | Lista geral ordenada. Use o índice mais um como posição antes de agrupar por `time`. Use `apelido` como nome e `moedas` como pontuação. Os pronomes dependem dos perfis. |
| `rodadas` | Seis partidas em ordem. Use `codigoJogo` para identificar a imagem e `jogo.nome` para o título. Preveja uma imagem alternativa para Hole in the Wall e TGTTOSAWAF. O campo `jogo.recordista` pode estar ausente. |
| `rodadas[i].rankingDoJogo` e `rankingAcumulado` | Cada posição contém `lugar`, `time` e `moedas`. O multiplicador já foi aplicado. |
| `finalDodgebolt` | Leia `campeao.nome`, `vitorias`, `vice.nome` e `vitoriasVice`. A final é separada das rodadas. |

Ao integrar a branch do front, mantenha a versão combinada de Jogo e Jogador, a rota de ApiCampeonato no App e os diretórios de recursos `dados` e `src/main/resources` no pom.xml. O arquivo `src/Jogadores.java` é um rascunho antigo, fora da pasta de compilação Maven.
