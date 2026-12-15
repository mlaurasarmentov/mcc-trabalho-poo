package br.mcc.site;

import br.mcc.site.modelos.Campeonato;
import br.mcc.site.modelos.Jogo;
import br.mcc.site.modelos.Jogador;
import br.mcc.site.modelos.Rodada;
import br.mcc.site.modelos.Posicao;
import br.mcc.site.modelos.FinalDodgebolt;
import br.mcc.site.modelos.Time;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Verificacao {
    public static void main(String[] args) throws IOException {
        LeitorMcc leitor = new LeitorMcc();
        Campeonato campeonato = leitor.lerLocal();
        verificarRanking(campeonato);
        verificarResultados(campeonato);
        verificarRodadas(campeonato);
        verificarPerfis(campeonato);
        verificarPerfisIncompletos(leitor.lerLocal());
        verificarErros(leitor, campeonato);
        System.out.println("Todas as verificações passaram.");
    }

    private static void verificarRanking(Campeonato campeonato) {
        List<Time> ranking = campeonato.rankingPorMoedas();
        ArrayList<String> nomes = new ArrayList<>();

        conferir(campeonato.getNome().equals("MCC AZ"), "Edição incorreta");
        conferir(ranking.size() == 10, "Quantidade de times incorreta");
        conferir(campeonato.totalDeMoedas() == 116_724, "Total incorreto");
        conferir(ranking.get(0).getNome().equals("ORANGE"), "Líder incorreto");
        conferir(ranking.get(0).getMoedas() == 15_247, "Pontuação do líder incorreta");

        for (Time time : ranking) {
            conferir(time.getIntegrantes().size() == 4, "Elenco inválido em " + time.getNome());
            for (Jogador jogador : time.getIntegrantes()) {
                if (!nomes.contains(jogador.getNome())) {
                    nomes.add(jogador.getNome());
                }
            }
        }
        conferir(nomes.size() == 40, "Esperados 40 jogadores distintos");

        for (int i = 1; i < ranking.size(); i++) {
            int anterior = ranking.get(i - 1).getMoedas();
            int atual = ranking.get(i).getMoedas();
            conferir(anterior >= atual, "Ranking fora de ordem");
        }
    }

    private static void verificarPerfis(Campeonato campeonato) {
        for (Jogador jogador : campeonato.rankingIndividual()) {
            conferir(jogador.getDescricao() != null, "Perfil ausente de " + jogador.getNome());
        }
        Jogador grian = campeonato.buscarJogador("Grian");
        conferir(grian.getPronomes().equals("he/him"), "Pronomes incorretos");
        conferir(grian.getRedesSociais().size() == 2, "Redes sociais incorretas");
    }

    private static void verificarPerfisIncompletos(Campeonato campeonato) throws IOException {
        LeitorDePerfis leitor = new LeitorDePerfis();
        Jogador grian = campeonato.buscarJogador("Grian");

        leitor.carregarPerfis(campeonato);
        conferir(grian.getRedesSociais().size() == 2, "Rede social repetida aceita");

        leitor.preencherPerfis("[null, {}, {\"nome\": \" \"}]", campeonato);
        conferir(grian.getPronomes().equals("he/him"), "Perfil sem nome alterou um jogador");

        leitor.preencherPerfis("[{\"nome\": \"Grian\", \"pronomes\": \" \", \"redesSociais\": null}]", campeonato);
        conferir(grian.getPronomes().isEmpty(), "Pronomes em branco aceitos");
        conferir(grian.getDescricao().isEmpty(), "Descrição nula aceita");

        leitor.preencherPerfis("[{\"nome\": \"Grian\", \"redesSociais\": [null, \" \"]}]", campeonato);
        conferir(grian.getRedesSociais().size() == 2, "Rede social vazia aceita");
        System.out.println("Perfis nulos, vazios e repetidos tratados.");
    }

    private static void verificarResultados(Campeonato campeonato) {
        List<Jogador> ranking = campeonato.rankingIndividual();
        conferir(ranking.size() == 40, "Quantidade de resultados individuais incorreta");
        Jogador lider = ranking.get(0);
        conferir(lider.getNome().equals("Purpled") && lider.getMoedas() == 3023
                && campeonato.timeDoJogador(lider).getNome().equals("PURPLE"), "Líder individual incorreto");
        int anterior = Integer.MAX_VALUE;
        for (Jogador jogador : ranking) {
            conferir(jogador.getMoedas() <= anterior, "Ranking individual fora de ordem");
            conferir(campeonato.timeDoJogador(jogador).getIntegrantes().contains(jogador), "Equipe incorreta");
            anterior = jogador.getMoedas();
        }
        FinalDodgebolt placar = campeonato.getFinalDodgebolt();
        conferir(placar.getCampeao() == campeonato.buscarTime("orange") && placar.getVitorias() == 3
                && placar.getVice() == campeonato.buscarTime("green") && placar.getVitoriasVice() == 2,
                "Placar incorreto");

        Campeonato exemplo = new Campeonato("Teste");
        exemplo.adicionarTime(placar.getCampeao());
        exemplo.adicionarTime(placar.getVice());
        exemplo.registrarFinal("ORANGE", 1, "GREEN", 3);
        conferir(exemplo.getFinalDodgebolt().getCampeao() == placar.getVice(), "Campeão definido por moedas");
    }

    private static void verificarRodadas(Campeonato campeonato) {
        List<String> nomes = List.of("Meltdown", "Hole in the Wall", "TGTTOSAWAF",
                "Sky Battle", "Ace Race", "Railroad Rush");
        conferir(campeonato.getRodadas().size() == nomes.size(), "Número de rodadas incorreto");
        for (Rodada rodada : campeonato.getRodadas()) {
            conferir(rodada.getJogo().getNome().equals(nomes.get(rodada.getNumero() - 1)), "Jogo incorreto");
            conferir(rodada.getRankingDoJogo().size() == 10 && rodada.getRankingAcumulado().size() == 10,
                    "Ranking de rodada incompleto");
        }
        Rodada ultima = campeonato.getRodadas().get(nomes.size() - 1);
        for (Posicao posicao : ultima.getRankingAcumulado()) {
            conferir(posicao.getMoedas() == campeonato.buscarTime(posicao.getTime()).getMoedas(),
                    "Acumulado diferente do total");
        }
        Jogador a = new Jogador(1, "A");
        Jogador b = new Jogador(2, "B");
        Jogo jogo = new Jogo("Teste", "Regras", "Mapa", a, 10);
        conferir(!jogo.registrarRun(b, 10) && jogo.getRecordista() == a, "Empate trocou recordista");
        conferir(jogo.registrarRun(b, 11) && jogo.getRecordista() == b
                && jogo.getMelhorPontuacao() == 11, "Recorde não atualizado");
    }

    private static void verificarErros(LeitorMcc leitor, Campeonato campeonato) {
        try {
            campeonato.adicionarTime(campeonato.rankingPorMoedas().get(0));
            throw new AssertionError("Time repetido aceito");
        } catch (IllegalArgumentException esperado) {
            System.out.println("Time duplicado rejeitado.");
        }

        try {
            new Time("Teste", -1, campeonato.rankingPorMoedas().get(0).getIntegrantes());
            throw new AssertionError("Moedas negativas aceitas");
        } catch (IllegalArgumentException esperado) {
            System.out.println("Moedas negativas rejeitadas.");
        }

        try {
            leitor.converter("{");
            throw new AssertionError("JSON inválido aceito");
        } catch (IOException esperado) {
            System.out.println("JSON inválido rejeitado.");
        }
    }

    private static void conferir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }
}
