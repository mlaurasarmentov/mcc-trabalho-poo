# Trabalho de POO: recriação do site do Minecraft Championship (MCC)

**Equipe:** Camila Batista, Leonardo Barreto e Maria Laura Veríssimo

**Código-fonte:** <https://github.com/mlaurasarmentov/mcc-trabalho-poo>

## 1. Introdução

O Minecraft Championship (também conhecido como MCC) é um campeonato internacional de Minecraft, organizado pela Noxcrew e célebre por suas parcerias com a Mojang, empresa responsável pelo jogo. A competição reúne 10 times de 4 jogadores, que disputam uma série de minijogos e acumulam moedas de acordo com seus desempenhos. Depois de 6 jogos, as duas equipes mais bem colocadas competem pelo primeiro lugar no Dodgebolt, a partida final.

Durante um evento, o espectador deve se atentar à contagem de moedas de cada equipe, ao minijogo atual e ao multiplicador de moedas adicionado, informações que podem se perder quando somente vistas por transmissões individuais. Como cada transmissão mostra apenas o ponto de vista de um participante, também há disponível uma página que reúne os dados importantes de cada partida, mas a qual organiza as informações de modo confuso, ou falta detalhes sobre partes do campeonato. O problema abordado neste projeto é como organizar e apresentar essas informações para melhorar a cobertura dos eventos no site do MCC Live.

A solução usa a edição **MCC AZ** como caso de estudo e precisa respeitar algumas particularidades:

- o time com mais moedas não é necessariamente o campeão, pois o título é decidido no Dodgebolt;
- a pontuação oficial de um time já inclui os multiplicadores das rodadas e não deve ser recalculada a partir das moedas individuais;
- as regras, os mapas e os recordes dos minijogos são dados históricos, que precisam ser combinados com os resultados da edição;
- os dados dos jogadores (pronomes, nacionalidade, descrição e redes sociais) não fazem parte dos resultados e vêm de um arquivo próprio.

## 2. Modelagem do problema

### Site original

<img src="docs/img/site-original.png" alt="Site original do MCC" width="75%">

**Figura 1:** estado atual do site.

Os principais defeitos identificados pela equipe foram:

- **Jogadores sem identificação:** os avatares aparecem apagados e a tela não mostra o perfil, ou seja, para achar informaçẽos adicionais sobre cada jogador, um usuário deve pesquisar por outras fontes;
- **Pouca informação sobre os minijogos:** não há nomes, regras, recordes ou multiplicadores visíveis, para a melhor experiência de novos espectadores;
- **Layout mal aproveitado:** um anúncio ocupa o centro, sobram áreas vazias nas laterais e não há espaço para palpites, que são escondidos por um botão ao lado da página.

### Proposta de redesign

Para fazer as adições requeridas, o time dividiu a organização do projeto em duas frentes: um diagrama UML, descrevendo as classes e suas relações dentro do programa, e um novo design de front-end, responsável por apresentar as novas informações ao usuário.

[![Diagrama de classes](docs/uml.png)](docs/uml.png)

**Figura 2:** diagrama de classes (os getters e setters simples foram omitidos). Clique na imagem para ampliar.

<img src="docs/img/design-figma.png" alt="Redesign do site no Figma" width="60%">

**Figura 3:** redesign do site no Figma.

O novo design remove o anúncio e usa reorganiza o site geral. Há três colunas, uma com times à esquerda; uma com jogo atual, jogador selecionado e espectadores no centro; e uma com um painel amplo para as previsões à direita. Os valores do protótipo são ilustrativos.

### Orientação a objetos na solução

- **Encapsulamento:** atributos privados, valores validados e listas devolvidas como cópias.
- **Herança e polimorfismo:** `Jogador` e `Time` estendem a classe abstrata `Participante` e implementam `getResumo()` cada um à sua maneira.
- **Interfaces:** `Participante` implementa `Comparable` para ordenar por moedas; `App` e `ApiCampeonato` implementam `HttpHandler`.
- **Sobrecarga:** `Jogo` tem dois construtores.
- **Relacionamentos:** um time *tem* jogadores (agregação); rodadas e posições só existem dentro do campeonato (composição).
- **Exceções:** `IOException` para falhas nos dados e `IllegalArgumentException` para valores inválidos.

Como convenções, o código usa nomes em português, embora o site seja redigido em inglês, separa o modelo da leitura e da execução, e o trabalho foi integrado por branches e pull requests.

## 3. Ferramentas utilizadas

| Ferramenta | Uso |
|---|---|
| Visual Studio Code | IDE usada no desenvolvimento. |
| Java 17 | Back-end, seguindo a modelagem UML. O servidor usa o `HttpServer` do próprio Java, sem framework web. |
| Maven | Compilação, organização de dependências e execução. |
| Gson 2.11.0 | Biblioteca de leitura e escrita de JSON. |
| HTML, CSS e JavaScript | Front-end, sem frameworks. |
| Figma | Redesign das telas. |
| Git e GitHub | Versionamento e trabalho em equipe. |
| Claude | Auxílio no código. |

Os resultados vêm da API oficial do MC Championship, e os perfis dos jogadores, da MC Championship Wiki e da Wikitubia.

### Estrutura de pacotes

```text
SITE/
├── dados/                  mcc-az.json, jogos.json, perfis.json
├── pom.xml
└── src/
    ├── main/
    │   ├── java/br/mcc/site/
    │   │   ├── modelos/    Participante, Jogador, Time, Campeonato,
    │   │   │               Rodada, Posicao, Jogo, FinalDodgebolt
    │   │   └──             LeitorMcc, LeitorDeJogos, LeitorDePerfis,
    │   │                   ApiCampeonato, App, Main
    │   └── resources/web/  index.html, app.js, style.css, img/
    └── test/java/br/mcc/site/  Verificacao
```

Para executar, dentro da pasta `SITE`, rode o comando abaixo e acesse <http://localhost:8080>:

```bash
mvn compile exec:java "-Dexec.mainClass=br.mcc.site.App"
```

## 4. Resultados e considerações finais

### Resultados alcançados

O projeto resultou em um site que apresenta, em um só lugar, os resultados do MCC AZ, seguindo o design feito no Figma:

<img src="docs/img/site-final.png" alt="Site desenvolvido pela equipe, em execução local" width="70%">

**Figura 4:** site desenvolvido, em execução local, com um jogador selecionado.

Nele, é possível ver a classificação dos times e o placar do Dodgebolt, navegar pelas 6 rodadas (com regras, recorde e multiplicador), consultar o ranking individual e o perfil de cada jogador e registrar um palpite para as perguntas feitas ao longo do campeonado, mas, por enquanto, salvo apenas no navegador. Pelo terminal, também se consulta a classificação acumulada e a API do MCC. A classe `Verificacao` confere os rankings, as rodadas, os perfis e o tratamento de dados inválidos.

Como limitações, o site mostra apenas a edição AZ, lê um arquivo local ao iniciar e não se atualiza em tempo real, como o MCC Live oficial. Além disso, o site só está disponível em host local.

### Dificuldades encontradas

A principal dificuldade foi integrar partes desenvolvidas em paralelo. A leitura dos dados, o modelo de classes e o front-end precisavam concordar sobre os mesmos objetos, e mudanças em classes como `Jogo` e `Jogador` exigiram ajustes em mais de uma frente. Conseguir os dados do próprio site também foi um dos desafios, já que o MCC Live carrega dados de uma API própria conectada ao servidos de Minecraft usado.

### Aprendizagem

Recriar o site do Minecraft Championship nos ajudou a colocar o conceito de classes em um resultado tangível, modelando o problema que nós vimos no site original para fazer uma versão que consideramos mais acessível para um novo usuário. O projeto, além de nos mostrar o uso prático de Programação Orientada a Objetos, matéria principal da disciplina, nos ensinou a ver o funcionamento de um site de verdade, mesmo que local, ao pegar bancos de dados e organizar um front.

### Considerações finais sobre a cadeira

Em geral, Programação Orientada a Objetos foi uma ótima cadeira, tanto gostamos da organização das aulas, alternando entre teórica e prática, quanto da metodologia das aulas, até a divisão geral de notas. Como sugestão para a disciplina, propomos entregas intermediárias do projeto ao longo da cadeira, como entrega oficial da modelagem antes da implementação, envio da UML etc. 
