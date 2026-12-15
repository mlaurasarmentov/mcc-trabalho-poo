package br.mcc.site;

import br.mcc.site.modelos.Campeonato;
import br.mcc.site.modelos.Jogador;
import com.google.gson.Gson;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class LeitorDePerfis {
    private static class DadosPerfil {
        private String nome;
        private String pronomes;
        private String nacionalidade;
        private String descricao;
        private ArrayList<String> redesSociais;
    }

    public void carregarPerfis(Campeonato campeonato) throws IOException {
        try (InputStream arquivo = getClass().getResourceAsStream("/perfis.json")) {
            if (arquivo == null) {
                throw new IOException("Arquivo perfis.json ausente.");
            }
            preencherPerfis(new String(arquivo.readAllBytes(), StandardCharsets.UTF_8), campeonato);
        }
    }

    void preencherPerfis(String json, Campeonato campeonato) throws IOException {
        DadosPerfil[] perfis = new Gson().fromJson(json, DadosPerfil[].class);
        if (perfis == null) {
            throw new IOException("Arquivo perfis.json vazio.");
        }
        for (DadosPerfil perfil : perfis) {
            if (perfil == null || perfil.nome == null || perfil.nome.isBlank()) {
                continue;
            }
            Jogador jogador = campeonato.buscarJogador(perfil.nome);
            if (jogador != null) {
                preencher(jogador, perfil);
            }
        }
    }

    private void preencher(Jogador jogador, DadosPerfil perfil) {
        jogador.setPronomes(textoOuVazio(perfil.pronomes));
        jogador.setNacionalidade(textoOuVazio(perfil.nacionalidade));
        jogador.setDescricao(textoOuVazio(perfil.descricao));
        if (perfil.redesSociais != null) {
            for (String rede : perfil.redesSociais) {
                jogador.adicionarRedeSocial(rede);
            }
        }
    }

    private String textoOuVazio(String texto) {
        if (texto == null || texto.isBlank()) {
            return "";
        }
        return texto;
    }
}
