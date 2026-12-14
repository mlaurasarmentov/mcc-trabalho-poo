package mcc;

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
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.Map;

public class LeitorMcc {
    private static final String URL = "https://api.mcchampionship.com/v1/rundown/AZ";

    // Os nomes correspondem aos campos do JSON da Noxcrew.
    private record Resposta(int code, Dados data) {}
    private record Dados(
            Map<String, Integer> eventScores,
            Map<String, Integer> individualScores,
            Map<String, Integer> dodgeboltData,
            Map<String, List<String>> creators,
            Map<String, Registro> history
    ) {}

    private record Registro(
            Integer index, String game, double multiplier, Integer countOverride,
            Map<String, Integer> gameScores, Map<String, Integer> gamePlacements,
            Map<String, Integer> eventScores, Map<String, Integer> eventPlacements
    ) {}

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
        try (HttpClient cliente = HttpClient.newHttpClient()) {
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
        Resposta resposta;
        try {
            resposta = new Gson().fromJson(json, Resposta.class);
        } catch (JsonParseException erro) {
            throw new IOException("JSON inválido.", erro);
        }
        if (resposta == null || resposta.code() != 200 || resposta.data() == null) {
            throw new IOException("Resposta inválida da API.");
        }
        try {
            return montarCampeonato(resposta.data());
        } catch (IllegalArgumentException erro) {
            throw new IOException("Dados do MCC AZ inválidos. " + erro.getMessage(), erro);
        }
    }

    private Campeonato montarCampeonato(Dados dados) throws IOException {
        if (dados.eventScores() == null || dados.eventScores().isEmpty()
                || dados.creators() == null
                || !dados.creators().keySet().containsAll(dados.eventScores().keySet())) {
            throw new IOException("Pontuações e integrantes incompatíveis.");
        }

        Campeonato campeonato = new Campeonato("MCC AZ");

        // creators também inclui NONE e SPECTATORS. Só os times pontuados competiram.
        for (Map.Entry<String, Integer> entrada : dados.eventScores().entrySet()) {
            String cor = entrada.getKey();
            if (entrada.getValue() == null) {
                throw new IOException("Pontuação ausente para " + cor);
            }
            Time time = new Time(cor, entrada.getValue(), dados.creators().get(cor));
            campeonato.adicionarTime(time);
        }
        carregarRodadas(dados, campeonato);
        campeonato.registrarPontuacoes(dados.individualScores());
        Map<String, Integer> placar = dados.dodgeboltData();
        if (placar == null || placar.size() != 2 || placar.containsValue(null)) {
            throw new IOException("Placar de Dodgebolt incompleto.");
        }
        List<String> finalistas = List.copyOf(placar.keySet());
        String a = finalistas.getFirst();
        String b = finalistas.getLast();
        campeonato.registrarFinal(a, placar.get(a), b, placar.get(b));
        return campeonato;
    }

    private void carregarRodadas(Dados dados, Campeonato campeonato) throws IOException {
        if (dados.history() == null) {
            throw new IOException("Histórico ausente.");
        }

        List<Registro> partidas = new ArrayList<>();
        for (Registro registro : dados.history().values()) {
            if (registro == null) {
                throw new IOException("Registro de histórico vazio.");
            }
            // O histórico do AZ contém uma configuração junto das seis partidas.
            if (registro.countOverride() != null && registro.game() == null && registro.index() == null) {
                continue;
            }
            if (registro.index() == null || registro.game() == null) {
                throw new IOException("Rodada sem índice ou jogo.");
            }
            partidas.add(registro);
        }
        if (partidas.size() != 6) {
            throw new IOException("O MCC AZ deve conter seis rodadas.");
        }

        partidas.sort(Comparator.comparingInt(Registro::index));
        Set<String> times = dados.eventScores().keySet();
        for (Registro partida : partidas) {
            List<Rodada.Posicao> jogo = montarRanking(times, partida.gameScores(), partida.gamePlacements());
            List<Rodada.Posicao> acumulado = montarRanking(times, partida.eventScores(), partida.eventPlacements());
            campeonato.adicionarRodada(new Rodada(partida.index() + 1, partida.game(),
                    partida.multiplier(), jogo, acumulado));
        }
    }

    private List<Rodada.Posicao> montarRanking(Set<String> times, Map<String, Integer> pontos,
                                              Map<String, Integer> lugares) throws IOException {
        if (pontos == null || lugares == null || !times.equals(pontos.keySet())
                || !times.equals(lugares.keySet())) {
            throw new IOException("Times incompatíveis no ranking da rodada.");
        }

        List<Rodada.Posicao> ranking = new ArrayList<>();
        for (String time : times) {
            Integer moedas = pontos.get(time);
            Integer indice = lugares.get(time);
            if (moedas == null || moedas < 0 || indice == null || indice < 0 || indice >= times.size()) {
                throw new IOException("Resultado inválido para " + time);
            }
            // A API já aplicou o multiplicador e definiu a ordem dos empates.
            ranking.add(new Rodada.Posicao(indice + 1, time, moedas));
        }
        ranking.sort(Comparator.comparingInt(Rodada.Posicao::lugar));
        for (int i = 0; i < ranking.size(); i++) {
            if (ranking.get(i).lugar() != i + 1) {
                throw new IOException("Posição repetida no ranking da rodada.");
            }
        }
        return ranking;
    }
}
