# Guia do código • MCC AZ

Acompanhe o time ORANGE desde a resposta da API até o primeiro lugar no terminal. Abra o projeto inteiro no VS Code e use Ctrl+P para localizar cada arquivo pelo nome. Para visualizar este Markdown formatado, use Ctrl+Shift+V.

## 1. Visão geral

| Arquivo | Pergunta que ele responde |
|---|---|
| [Main.java](src/mcc/Main.java) | De onde vêm os dados e o que aparece no terminal? |
| [LeitorMcc.java](src/mcc/LeitorMcc.java) | Como transformar uma resposta JSON em objetos Java? |
| [Participante.java](src/mcc/Participante.java) | Que informações todo participante deve fornecer? |
| [Time.java](src/mcc/Time.java) | Como representar uma equipe e seus integrantes? |
| [Campeonato.java](src/mcc/Campeonato.java) | Como reunir, ordenar e somar os resultados? |
| [Verificacao.java](testes/mcc/Verificacao.java) | Como saber se os resultados e as validações continuam corretos? |
| [mcc-az.json](dados/mcc-az.json) | Quais dados reais podem ser consultados sem rede? |
| [pom.xml](pom.xml) | Como o Maven encontra o código, os recursos e o Gson? |

Todos os arquivos Java declaram `package mcc;`. A raiz de código é `src`, então o pacote ocupa apenas a pasta `mcc`. Os testes usam o mesmo pacote em outra raiz, `testes`. Isso permite testar o método de conversão sem torná-lo público. Os imports trazem nomes de outras bibliotecas para o arquivo. Classes do mesmo pacote e as de java.lang, como String e System, dispensam import explícito.

### Um exemplo real de ponta a ponta

O trecho abaixo é um recorte válido da estrutura da [resposta oficial do MCC AZ](https://api.mcchampionship.com/v1/rundown/AZ). Para facilitar a leitura, só aparece uma equipe.

```json
{
  "code": 200,
  "data": {
    "eventScores": { "ORANGE": 15247 },
    "creators": {
      "ORANGE": ["MinuteTech", "TeanaKitten", "hannahxxrose", "ish13c"]
    }
  }
}
```

1. Main escolhe a origem dos dados. Os dois caminhos entregam texto a converter.
2. O Gson lê esse texto e preenche Resposta e Dados.
3. O leitor encontra a chave ORANGE em eventScores. Com a mesma chave, busca a lista em creators.
4. O construtor de Time recebe a cor, 15247 e a lista. O construtor de Participante valida a cor e a pontuação.
5. Campeonato cadastra o objeto. Depois de carregar todos os times, ele ordena uma cópia da lista.
6. Main pede o resumo do primeiro participante e imprime a linha abaixo.

```text
1. ORANGE — 15247 moedas | MinuteTech, TeanaKitten, hannahxxrose, ish13c
```

## 2. Participante.java

A classe abstrata reúne o estado comum a quem participa de uma classificação. O compilador impede criar diretamente um `new Participante(...)`. Uma classe concreta precisa completar o comportamento abstrato.

| Identificador | Tipo e papel |
|---|---|
| `nome` | Atributo String privado. Para Time, contém o identificador da equipe, como ORANGE. |
| `moedas` | Atributo int privado. Guarda a pontuação histórica daquela edição. |
| `nome`, `moedas` do construtor | Parâmetros temporários. Em `this.nome = nome.strip()`, o lado esquerdo pertence ao objeto e o direito vem do parâmetro. |

- **Participante(String nome, int moedas)** é o construtor protegido. Uma subclasse pode chamá-lo com super. Também é acessível no mesmo pacote. Rejeita nome ausente, vazio ou só com espaços e pontuação negativa. O operador || interrompe a avaliação quando a primeira condição é verdadeira, evitando chamar isBlank em null. strip remove espaços das extremidades.
- **getNome()** devolve o nome armazenado.
- **getMoedas()** devolve a pontuação como inteiro. Zero é uma pontuação válida.
- **getResumo()** declara que haverá uma representação textual. O método abstrato termina em ponto e vírgula porque a implementação cabe à subclasse.

Os dois atributos são final. Cada um recebe um valor uma vez durante a construção. Essa escolha preserva os totais de uma edição encerrada. Um novo carregamento cria novos objetos.

## 3. Time.java

`extends Participante` indica herança. O time pode usar getNome e getMoedas sem repetir esses métodos. Os atributos privados da classe mãe permanecem acessíveis diretamente apenas dentro dela.

| Identificador | Significado |
|---|---|
| `nome` e `moedas` | Parâmetros encaminhados a super(nome, moedas). |
| `integrantes` | O parâmetro recebe uma List<String> com apelidos. O atributo privado this.integrantes guarda uma cópia protegida. |
| `apelido` | String local do laço for. Em cada passagem representa um integrante. |

- **Time(String nome, int moedas, List<String> integrantes)** inicializa a parte herdada, rejeita lista ausente ou vazia e verifica cada apelido. List.copyOf protege o elenco contra alterações externas. O teste da edição confere quatro integrantes por equipe. O construtor aceita outros tamanhos positivos.
- **getIntegrantes()** retorna a lista protegida. Tentar chamar add nessa lista provoca UnsupportedOperationException.
- **getResumo()** combina os dois getters herdados com String.join, que intercala vírgula e espaço entre os apelidos. A anotação @Override pede ao compilador que confirme a sobrescrita.

**Polimorfismo em execução.** No laço de Main, a variável participante tem tipo Participante e aponta para um Time. Ao chamar participante.getResumo(), a JVM executa a versão de Time. Essa mesma chamada poderá atender a outra subclasse quando houver uma coleção com outros participantes.

## 4. Campeonato.java

Um campeonato reúne equipes por composição de objetos. Um Time é um Participante. Um Campeonato contém vários times.

| Identificador | Tipo e uso |
|---|---|
| `nome` | String passada ao construtor e guardada como atributo privado, aqui MCC AZ. |
| `times` | ArrayList<Time> interna que começa vazia. final mantém a referência, mas a lista ainda aceita inclusões pela classe. |
| `time` | Parâmetro da inclusão. Na soma, outra variável local com esse nome representa a equipe atual. |
| `cadastrado` | Equipe que já está na lista e será comparada com a nova. |
| `ranking` | ArrayList<Time> local que recebe uma cópia da lista para ordenação. |
| `total` | Acumulador int que começa em zero a cada chamada. |

- **Campeonato(String nome)** rejeita edição sem nome e guarda a identificação.
- **getNome()** fornece a identificação para o título do terminal.
- **adicionarTime(Time time)** rejeita null e percorre os cadastrados. equalsIgnoreCase impede cadastrar ORANGE e orange como duas equipes. A inclusão só ocorre depois de todas as comparações. O retorno void indica que o método altera o estado sem devolver valor.
- **rankingPorMoedas()** usa Comparator.comparingInt com a referência Time::getMoedas. Para cada equipe, o comparador consulta a pontuação. reversed coloca a maior primeiro. thenComparing usa Time::getNome em ordem alfabética quando há empate. List.copyOf entrega o resultado sem permitir mudanças. As posições impressas são sequenciais inclusive em empates.
- **totalDeMoedas()** percorre os times e executa `total += time.getMoedas()`. Os dez totais oficiais somam 116.724. O método não reaplica multiplicadores nem soma novamente os resultados individuais.

**Experimento.** Coloque um ponto de interrupção em times.add(time). Observe o tamanho de times antes e depois da linha. Depois avance até ranking.sort e compare a ordem de ranking com a de times. Apenas a primeira lista é ordenada.

## 5. LeitorMcc.java

Esta classe concentra a leitura de dados. As classes de domínio podem trabalhar sem conhecer HTTP, arquivos ou Gson.

### Estruturas de transferência

| Nome | Conteúdo e finalidade |
|---|---|
| `URL` | String privada, static e final. O endereço compartilhado termina em /v1/rundown/AZ. |
| `Resposta` | Record privado que corresponde ao objeto externo do JSON. |
| `code` | int do corpo da resposta. O leitor exige 200. |
| `data` | Referência ao record Dados. Contém os mapas consumidos pela aplicação. |
| `Dados` | Record privado que agrupa os dois mapas. Os nomes dos componentes coincidem com os campos da API. |
| `eventScores` | Map<String, Integer>. Cada cor aponta para um total. Integer permite representar um valor ausente como null e funciona como argumento genérico. |
| `creators` | Map<String, List<String>>. Cada chave aponta para uma lista de apelidos. |

Um record gera o construtor com os componentes na ordem declarada e os métodos de leitura code(), data(), eventScores() e creators(). Também fornece equals para comparar os componentes, hashCode para coleções baseadas em hash e toString para representação textual. Os mapas contidos continuam sendo objetos próprios. O leitor mantém essas estruturas privadas. O Gson ignora campos extras que não foram declarados.

### lerLocal()

Retorna um Campeonato. A variável **arquivo** é um InputStream aberto por getResourceAsStream. A barra em /mcc-az.json indica a raiz dos recursos da aplicação. O Maven copia o conteúdo da pasta dados para essa raiz. Se o recurso estiver ausente, o método lança IOException.

readAllBytes lê o arquivo inteiro. O construtor de String decodifica os bytes em UTF-8 e converter recebe o texto. O bloco try com recurso fecha arquivo automaticamente, inclusive se a conversão falhar.

### consultarApi()

| Variável | Função |
|---|---|
| `pedido` | HttpRequest criado com a URI da constante URL, operação GET e limite de 15 segundos para a requisição. |
| `cliente` | HttpClient que envia o pedido. O try com recurso cuida do fechamento em Java 21. |
| `resposta` | HttpResponse<String> recebida pela rede. statusCode() informa o status HTTP e body() devolve o texto. |

O envio é síncrono. A execução aguarda a resposta e rejeita status diferente de 200. O método entrega o corpo a converter. Uma falha de rede pode gerar IOException e uma interrupção pode gerar InterruptedException. O modo online preserva o arquivo local. Em caso de indisponibilidade, execute de novo sem --online.

### converter(String json)

**json** contém o texto local ou remoto. **resposta** aqui é um objeto Resposta criado por new Gson().fromJson. O argumento Resposta.class informa qual tipo deve ser preenchido. O nome da variável também aparece em consultarApi, em outro escopo e com outro tipo.

Se o Gson lançar JsonParseException, a variável **erro** guarda a causa, repassada a uma IOException com mensagem mais clara. Depois, o método confere se a resposta existe, se code() vale 200 e se data() existe. O retorno vem de montarCampeonato. A ausência de modificador de acesso restringe o método ao pacote mcc.

### montarCampeonato(Dados dados)

| Variável | Função |
|---|---|
| `dados` | Parâmetro que recebe o conteúdo de data(). |
| `campeonato` | Novo objeto Campeonato da edição AZ, preenchido ao longo do laço. |
| `entrada` | Map.Entry<String, Integer> que representa um par de cor e moedas. |
| `cor` | Chave String obtida por getKey(). Liga os dois mapas. |
| `time` | Objeto gerado com a cor, o total de getValue() e a lista de creators().get(cor). |

O método valida se há pontuações e se todas as suas chaves aparecem em creators. A expressão keySet().containsAll permite chaves extras em creators. Isso importa porque NONE e SPECTATORS também aparecem nessa seção. O laço percorre somente as entradas de eventScores e rejeita totais nulos antes da conversão automática de Integer para int. Ao final, devolve o campeonato preenchido.

## 6. Main.java

A classe coordena a execução e a saída. Seus métodos são static e podem ser chamados sem criar um objeto Main.

### main(String[] args)

| Variável | Significado |
|---|---|
| `args` | Vetor de argumentos do terminal. args[0] só é lido se o tamanho for positivo, graças ao curto-circuito de &&. |
| `leitor` | Instância de LeitorMcc criada pelo construtor padrão gerado pelo Java. |
| `online` | boolean verdadeiro quando o primeiro argumento é --online. |
| `campeonato` | Resultado do operador ternário. Se online for verdadeiro, chama consultarApi(). Caso contrário, chama lerLocal(). Apenas o caminho escolhido é executado. |
| `erro` | Variável de cada catch. O primeiro trata IOException ou IllegalArgumentException. O segundo trata InterruptedException e restaura a indicação de interrupção da thread. |

System.err recebe as mensagens de falha. System.out recebe a saída normal. A instrução Thread.currentThread().interrupt() preserva o aviso de interrupção para o restante do programa.

### exibirRanking(Campeonato campeonato)

**campeonato** recebe o mesmo objeto carregado por main. **posicao** começa em 1 e aumenta uma unidade com ++ a cada linha. **participante** recebe cada time da lista ordenada. O método imprime título, resumos e total. O modificador private restringe a chamada à própria classe.

## 7. Verificacao.java

Este é um programa de teste manual, executável pelo botão Run do VS Code. Os resultados esperados são específicos do MCC AZ. Não é preciso habilitar a opção -ea, pois as falhas lançam AssertionError diretamente.

| Método | Parâmetros e variáveis | Comportamento |
|---|---|---|
| main | args é exigido pela assinatura tradicional e fica sem uso. leitor carrega o campeonato local. | Chama os dois grupos de verificações. Propaga IOException se o arquivo falhar. |
| verificarRanking | campeonato é a entrada. ranking guarda a classificação. nomes é um Set<String> implementado com HashSet, que mantém apenas valores distintos. time é a equipe percorrida. | Valida edição, dez times, total, líder, moedas do líder, quatro integrantes por time e quarenta apelidos únicos. addAll reúne os apelidos. |
| verificarRanking, segundo laço | i é o índice atual e começa em 1. anterior e atual são as moedas das posições i − 1 e i. | Compara vizinhos e exige anterior maior ou igual a atual. Começar em 1 evita acessar o índice −1. |
| verificarErros | leitor e campeonato são os objetos testados. esperado é a exceção capturada em cada caso. | Tenta recadastrar o líder, criar um time com −1 moeda e ler um JSON incompleto. Se alguma tentativa passar, lança AssertionError. |
| conferir | condicao é o boolean que deve ser verdadeiro. mensagem identifica a falha. | Se !condicao for verdadeiro, interrompe a execução com AssertionError. |

Os sublinhados em 116_724 e 15_247 facilitam a leitura dos literais inteiros e não alteram o valor. O método getFirst lê o primeiro item após a conferência da quantidade de equipes.

## 8. Configuração e diagnóstico

O pom.xml define o projeto Maven. groupId identifica o grupo, artifactId identifica o projeto e version registra a versão da aplicação. modelVersion identifica o formato do POM. maven.compiler.release seleciona Java 21 e project.build.sourceEncoding define UTF-8. A dependência com.google.code.gson fornece Gson 2.11.0.

sourceDirectory aponta para src, testSourceDirectory para testes e resources para dados. O maven-compiler-plugin compila as classes. O exec-maven-plugin executa a classe indicada pela propriedade exec.mainClass, cujo padrão é mcc.Main. O comando de teste no README substitui essa propriedade por mcc.Verificacao e inclui as classes de teste.

| Sintoma | O que conferir |
|---|---|
| O VS Code não encontra Gson | Abra a pasta que contém o pom.xml e aguarde a importação Maven com internet. |
| getFirst ou o fechamento de HttpClient falha na compilação | Confira o JDK do projeto em Java: Configure Java Runtime e o do Maven em mvn -v. Use JDK 21. |
| Arquivo mcc-az.json ausente | Confira dados/mcc-az.json e a configuração de recursos do Maven. Execute o projeto inteiro. |
| A consulta online falhou | Rode sem --online para usar a cópia local. Confira o status HTTP e a conexão antes de repetir. |

## 9. Integração com a equipe

Execute `mcc.Main` no VS Code. Digite de 1 a 6 para ver uma rodada, I para consultar o ranking individual ou 0 para sair. Para consultar a API, passe `--online` como argumento. Execute `mcc.Verificacao` para testar com os dados locais.

- **Jogador.** `Campeonato.rankingIndividual()` cruza os apelidos dos elencos com individualScores e retorna 40 resultados. A entrada placeholder fica de fora. Cada resultado contém apelido, time e moedas. A classe de perfil de jogador continua a cargo da equipe.
- **Jogo.** `Campeonato.getRodadas()` retorna as seis partidas em ordem. Cada `rodada.jogo()` fornece o objeto do PR #23. O construtor de Rodada aceita também um Jogo já preenchido, logo após o código. Até receber o cadastro, “A definir” e zero indicam dados pendentes. Os placares de times ficam em `rankingDoJogo()` e `rankingAcumulado()`.
- **Final.** `Campeonato.getFinalDodgebolt()` usa dodgeboltData para identificar o campeão e o vice. No AZ, ORANGE venceu GREEN por 3 a 2.

O código atual termina no terminal. A camada web futura poderá usar os objetos de Campeonato sem depender da formatação de exibirRanking.
