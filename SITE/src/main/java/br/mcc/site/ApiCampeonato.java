package br.mcc.site;

import br.mcc.site.modelos.Campeonato;
import br.mcc.site.modelos.Jogador;
import br.mcc.site.modelos.Time;
import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;

public class ApiCampeonato implements HttpHandler {
    private final byte[] resposta;

    public ApiCampeonato(Campeonato campeonato) {
        Gson gson = new Gson();
        JsonObject dados = new JsonObject();
        dados.addProperty("nome", campeonato.getNome());
        dados.addProperty("totalDeMoedas", campeonato.totalDeMoedas());

        JsonArray times = new JsonArray();
        for (Time time : campeonato.rankingPorMoedas()) {
            JsonObject equipe = new JsonObject();
            equipe.addProperty("nome", time.getNome());
            equipe.addProperty("moedas", time.getMoedas());
            JsonArray nomes = new JsonArray();
            for (Jogador jogador : time.getIntegrantes()) {
                nomes.add(jogador.getNome());
            }
            equipe.add("integrantes", nomes);
            times.add(equipe);
        }
        dados.add("times", times);

        JsonArray jogadores = new JsonArray();
        for (Jogador jogador : campeonato.rankingIndividual()) {
            JsonObject resultado = new JsonObject();
            resultado.addProperty("apelido", jogador.getNome());
            resultado.addProperty("time", campeonato.timeDoJogador(jogador).getNome());
            resultado.addProperty("moedas", jogador.getMoedas());
            resultado.addProperty("pronomes", jogador.getPronomes());
            resultado.addProperty("nacionalidade", jogador.getNacionalidade());
            resultado.addProperty("descricao", jogador.getDescricao());
            resultado.add("redesSociais", gson.toJsonTree(jogador.getRedesSociais()));
            jogadores.add(resultado);
        }
        dados.add("jogadores", jogadores);
        dados.add("rodadas", gson.toJsonTree(campeonato.getRodadas()));
        dados.add("finalDodgebolt", gson.toJsonTree(campeonato.getFinalDodgebolt()));
        resposta = gson.toJson(dados).getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public void handle(HttpExchange troca) throws IOException {
        try (troca) {
            if (!troca.getRequestURI().getPath().equals("/api/campeonato")) {
                troca.sendResponseHeaders(404, -1);
                return;
            }
            if (!troca.getRequestMethod().equals("GET")) {
                troca.getResponseHeaders().set("Allow", "GET");
                troca.sendResponseHeaders(405, -1);
                return;
            }
            troca.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
            troca.sendResponseHeaders(200, resposta.length);
            troca.getResponseBody().write(resposta);
        }
    }
}
