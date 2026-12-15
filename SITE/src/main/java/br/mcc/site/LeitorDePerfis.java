package br.mcc.site;

import br.mcc.site.modelos.Campeonato;
import br.mcc.site.modelos.Jogador;
import com.google.gson.Gson;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class LeitorDePerfis {
    private static class DadosPerfil {
        private String nome;
        private String pronomes;
        private String nacionalidade;
        private String descricao;
        private ArrayList<String> redesSociais = new ArrayList<>();
    }

    public void carregarPerfis(Campeonato campeonato) throws IOException {
        InputStream arquivo = getClass().getResourceAsStream("/perfis.json");
        if (arquivo == null) {
            throw new IOException("Arquivo perfis.json ausente.");
        }
        try (InputStreamReader leitor = new InputStreamReader(arquivo, StandardCharsets.UTF_8)) {
            DadosPerfil[] perfis = new Gson().fromJson(leitor, DadosPerfil[].class);
            if (perfis == null) {
                throw new IOException("Arquivo perfis.json vazio.");
            }
            for (DadosPerfil perfil : perfis) {
                Jogador jogador = campeonato.buscarJogador(perfil.nome);
                if (jogador != null) {
                    preencher(jogador, perfil);
                }
            }
        }
    }

    private void preencher(Jogador jogador, DadosPerfil perfil) {
        jogador.setPronomes(perfil.pronomes);
        jogador.setNacionalidade(perfil.nacionalidade);
        jogador.setDescricao(perfil.descricao);
        for (String rede : perfil.redesSociais) {
            jogador.adicionarRedeSocial(rede);
        }
    }
}
