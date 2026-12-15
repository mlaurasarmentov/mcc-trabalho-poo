package br.mcc.site;

import br.mcc.site.modelos.Campeonato;
import br.mcc.site.modelos.Jogador;
import br.mcc.site.modelos.Jogo;
import com.google.gson.Gson;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class LeitorDeJogos {
    // No arquivo da equipe, o recordista aparece como texto.
    private static class DadosJogo {
        private String nome;
        private String regras;
        private String mapa;
        private String recordista;
        private int melhorPontuacao;
        private String tipoDoRecorde;
    }

    public ArrayList<Jogo> carregarJogos(Campeonato campeonato) throws IOException {
        InputStream arquivo = getClass().getResourceAsStream("/jogos.json");
        if (arquivo == null) {
            throw new IOException("Arquivo jogos.json ausente.");
        }
        ArrayList<Jogo> jogos = new ArrayList<>();
        try (InputStreamReader leitor = new InputStreamReader(arquivo, StandardCharsets.UTF_8)) {
            DadosJogo[] dados = new Gson().fromJson(leitor, DadosJogo[].class);
            if (dados == null) {
                throw new IOException("Catálogo de jogos vazio.");
            }
            for (DadosJogo item : dados) {
                if (item == null || item.nome == null || item.nome.isBlank()) {
                    throw new IOException("Jogo sem nome no catálogo.");
                }
                Jogador recordista = null;
                String nome = item.recordista;
                if (nome != null && !nome.isBlank() && !nome.equalsIgnoreCase("Sem recorde")) {
                    recordista = campeonato.buscarJogador(nome);
                    if (recordista == null) {
                        // Um recordista histórico pode não ter disputado o AZ.
                        recordista = new Jogador(0, nome);
                    }
                }
                jogos.add(new Jogo(item.nome, item.regras, item.mapa, recordista,
                        item.melhorPontuacao, item.tipoDoRecorde));
            }
        }
        return jogos;
    }

    public Jogo buscarJogo(ArrayList<Jogo> jogos, String codigo) {
        String nome = codigo.replaceFirst("^MG_", "").replace('_', ' ');
        for (Jogo jogo : jogos) {
            if (jogo.getNome().equalsIgnoreCase(nome)) {
                return jogo;
            }
        }
        return new Jogo(nome, "A definir", "A definir", null, 0, "");
    }
}
