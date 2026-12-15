# mcc-trabalho-poo
Trabalho de POO para melhorar o site do MCC (Minecraft Championship) para cobertura de eventos LIVE.

A aplicação, feita em Java 17, lê os resultados da edição MCC AZ e os mostra em uma página web com a classificação das equipes, o ranking individual, as rodadas e a final (Dodgebolt).

## Como executar

Com o Maven instalado, dentro da pasta `SITE`:

```bash
mvn compile exec:java "-Dexec.mainClass=br.mcc.site.App"
```

Depois, acesse http://localhost:8080.
