package br.mcc.site;

import br.mcc.site.modelos.Campeonato;
import br.mcc.site.modelos.Rodada;
import br.mcc.site.modelos.Time;
import br.mcc.site.modelos.Jogo;
import br.mcc.site.modelos.Jogador;
import br.mcc.site.modelos.Posicao;
import com.google.gson.JsonObject;
import com.google.gson.JsonElement;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;

public class LeitorMcc {
    private static final String URL = "https://api.mcchampionship.com/v1/rundown/AZ";

    public Campeonato lerLocal() throws IOException {
        try (InputStream arquivo = getClass().getResourceAsStream("/mcc-az.json")) {
            if (arquivo == null) {
                throw new IOException("Arquivo mcc-az.json ausente.");
            }
            return converter(new String(arquivo.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    public Campeonato consultarApi() throws IOException, InterruptedException {
        HttpRequest pedido = HttpRequest.newBuilder(URI.create(URL))
                .timeout(Duration.ofSeconds(15)).GET().build();
        HttpClient cliente = HttpClient.newHttpClient();
        try {
            HttpResponse<String> resposta = cliente.send(pedido, HttpResponse.BodyHandlers.ofString());
            if (resposta.statusCode() != 200) {
                throw new IOException("A API retornou HTTP " + resposta.statusCode());
            }
            return converter(resposta.body());
        } catch (java.net.ConnectException erro) {
            throw new IOException("Não foi possível conectar à API. Execute sem --online para usar os dados locais.", erro);
        }
    }

    Campeonato converter(String json) throws IOException {
        try {
            JsonObject resposta = new Gson().fromJson(json, JsonObject.class);
            if (resposta == null || inteiro(resposta, "code") != 200) {
                throw new IOException("Resposta inválida da API.");
            }
            JsonObject dados = objeto(resposta, "data");
            Campeonato campeonato = new Campeonato("MCC AZ");
            carregarTimes(dados, campeonato);
            carregarRodadas(dados, campeonato);
            carregarFinal(objeto(dados, "dodgeboltData"), campeonato);
            return campeonato;
        } catch (JsonParseException | IllegalArgumentException | IllegalStateException erro) {
            throw new IOException("Dados inválidos do MCC AZ. " + erro.getMessage(), erro);
        }
    }

    private JsonObject objeto(JsonObject dados, String campo) throws IOException {
        if (!dados.has(campo) || !dados.get(campo).isJsonObject()) {
            throw new IOException("Objeto ausente ou inválido: " + campo);
        }
        return dados.getAsJsonObject(campo);
    }

    private int inteiro(JsonObject dados, String campo) throws IOException {
        JsonElement valor = dados.get(campo);
        if (valor == null || !valor.isJsonPrimitive() || !valor.getAsJsonPrimitive().isNumber()) {
            throw new IOException("Número ausente ou inválido: " + campo);
        }
        return Integer.parseInt(valor.getAsString());
    }

    private void carregarTimes(JsonObject dados, Campeonato campeonato) throws IOException {
        JsonObject pontos = objeto(dados, "eventScores");
        JsonObject elencos = objeto(dados, "creators");
        JsonObject individuais = objeto(dados, "individualScores");
        ArrayList<String> nomes = new ArrayList<>();
        if (pontos.size() == 0) {
            throw new IOException("Nenhum time pontuou.");
        }
        // Em creators também há espectadores. Usamos apenas as cores com pontuação.
        for (String cor : pontos.keySet()) {
            if (!elencos.has(cor) || !elencos.get(cor).isJsonArray()) {
                throw new IOException("Elenco ausente para " + cor);
            }
            ArrayList<Jogador> integrantes = new ArrayList<>();
            for (JsonElement item : elencos.getAsJsonArray(cor)) {
                if (!item.isJsonPrimitive() || !item.getAsJsonPrimitive().isString()) {
                    throw new IOException("Apelido inválido em " + cor);
                }
                String nome = item.getAsString();
                if (nomes.contains(nome)) {
                    throw new IOException("Jogador repetido: " + nome);
                }
                nomes.add(nome);
                Jogador jogador = new Jogador(nomes.size(), nome);
                jogador.aumentarMoedas(inteiro(individuais, nome));
                aplicarPerfil(jogador);
                integrantes.add(jogador);
            }
            campeonato.adicionarTime(new Time(cor, inteiro(pontos, cor), integrantes));
        }
    }

    // Pronomes, nacionalidade e descrição vêm de perfis.json. Campo vazio fica sem valor.
    private void aplicarPerfil(Jogador jogador) throws IOException {
        try (InputStream arquivo = getClass().getResourceAsStream("/perfis.json")) {
            if (arquivo == null) {
                return;
            }
            JsonObject perfis = new Gson().fromJson(
                    new String(arquivo.readAllBytes(), StandardCharsets.UTF_8), JsonObject.class);
            if (perfis == null || !perfis.has(jogador.getNome())) {
                return;
            }
            JsonObject perfil = objeto(perfis, jogador.getNome());
            jogador.setPronomes(texto(perfil, "pronomes"));
            jogador.setNacionalidade(texto(perfil, "nacionalidade"));
            jogador.setDescricao(texto(perfil, "descricao"));
        }
    }

    private String texto(JsonObject dados, String campo) {
        JsonElement valor = dados.get(campo);
        return valor == null || !valor.isJsonPrimitive() || valor.getAsString().isBlank()
                ? null : valor.getAsString().strip();
    }

    private void carregarRodadas(JsonObject dados, Campeonato campeonato) throws IOException {
        JsonObject historico = objeto(dados, "history");
        LeitorDeJogos leitor = new LeitorDeJogos();
        ArrayList<Jogo> jogos = leitor.carregarJogos(campeonato);
        ArrayList<Time> times = campeonato.rankingPorMoedas();
        ArrayList<JsonObject> partidas = new ArrayList<>();
        int quantidade = -1;
        for (String chave : historico.keySet()) {
            JsonObject registro = objeto(historico, chave);
            if (registro.has("countOverride") && !registro.has("game") && !registro.has("index")) {
                quantidade = inteiro(registro, "countOverride");
            } else {
                partidas.add(registro);
            }
        }
        if (partidas.isEmpty() || (quantidade != -1 && quantidade != partidas.size())) {
            throw new IOException("Histórico de rodadas incompleto.");
        }

        // A ordem das chaves no JSON pode mudar. O índice começa em zero.
        Rodada[] ordem = new Rodada[partidas.size()];
        for (JsonObject partida : partidas) {
            int indice = inteiro(partida, "index");
            if (indice < 0 || indice >= ordem.length || ordem[indice] != null) {
                throw new IOException("Índice de rodada inválido ou repetido.");
            }
            JsonElement game = partida.get("game");
            JsonElement fator = partida.get("multiplier");
            if (game == null || !game.isJsonPrimitive() || !game.getAsJsonPrimitive().isString()
                    || fator == null || !fator.isJsonPrimitive() || !fator.getAsJsonPrimitive().isNumber()) {
                throw new IOException("Rodada sem jogo ou multiplicador válido.");
            }
            String codigo = game.getAsString();
            Jogo jogo = leitor.buscarJogo(jogos, codigo);
            ArrayList<Posicao> ranking = montarRanking(times, objeto(partida, "gameScores"),
                    objeto(partida, "gamePlacements"));
            ArrayList<Posicao> acumulado = montarRanking(times, objeto(partida, "eventScores"),
                    objeto(partida, "eventPlacements"));
            ordem[indice] = new Rodada(indice + 1, codigo, jogo, fator.getAsDouble(), ranking, acumulado);
        }
        for (Rodada rodada : ordem) {
            campeonato.adicionarRodada(rodada);
        }
    }

    private ArrayList<Posicao> montarRanking(ArrayList<Time> times, JsonObject pontos,
                                             JsonObject lugares) throws IOException {
        if (pontos.size() != times.size() || lugares.size() != times.size()) {
            throw new IOException("Quantidade de times incompatível.");
        }
        Posicao[] ordem = new Posicao[times.size()];
        for (Time time : times) {
            String cor = time.getNome();
            int moedas = inteiro(pontos, cor);
            int indice = inteiro(lugares, cor);
            if (moedas < 0 || indice < 0 || indice >= ordem.length || ordem[indice] != null) {
                throw new IOException("Resultado inválido para " + cor);
            }
            ordem[indice] = new Posicao(indice + 1, cor, moedas);
        }
        ArrayList<Posicao> ranking = new ArrayList<>();
        for (Posicao posicao : ordem) {
            ranking.add(posicao);
        }
        return ranking;
    }

    private void carregarFinal(JsonObject placar, Campeonato campeonato) throws IOException {
        if (placar.size() != 2) {
            throw new IOException("Placar de Dodgebolt incompleto.");
        }
        ArrayList<String> times = new ArrayList<>(placar.keySet());
        String a = times.get(0);
        String b = times.get(1);
        campeonato.registrarFinal(a, inteiro(placar, a), b, inteiro(placar, b));
    }
}
