package mcc;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Verificacao {
    public static void main(String[] args) throws IOException {
        LeitorMcc leitor = new LeitorMcc();
        Campeonato campeonato = leitor.lerLocal();
        verificarRanking(campeonato);
        verificarResultados(campeonato);
        verificarRodadas(campeonato);
        verificarErros(leitor, campeonato);
        System.out.println("Todas as verificações passaram.");
    }

    private static void verificarRanking(Campeonato campeonato) {
        List<Time> ranking = campeonato.rankingPorMoedas();
        Set<String> nomes = new HashSet<>();

        conferir(campeonato.getNome().equals("MCC AZ"), "Edição incorreta");
        conferir(ranking.size() == 10, "Quantidade de times incorreta");
        conferir(campeonato.totalDeMoedas() == 116_724, "Total incorreto");
        conferir(ranking.getFirst().getNome().equals("ORANGE"), "Líder incorreto");
        conferir(ranking.getFirst().getMoedas() == 15_247, "Pontuação do líder incorreta");

        for (Time time : ranking) {
            conferir(time.getIntegrantes().size() == 4, "Elenco inválido em " + time.getNome());
            nomes.addAll(time.getIntegrantes());
        }
        conferir(nomes.size() == 40, "Esperados 40 jogadores distintos");

        for (int i = 1; i < ranking.size(); i++) {
            int anterior = ranking.get(i - 1).getMoedas();
            int atual = ranking.get(i).getMoedas();
            conferir(anterior >= atual, "Ranking fora de ordem");
        }
    }

    private static void verificarResultados(Campeonato campeonato) {
        List<Campeonato.ResultadoIndividual> ranking = campeonato.rankingIndividual();
        conferir(ranking.size() == 40, "Quantidade de resultados individuais incorreta");
        conferir(ranking.getFirst().equals(new Campeonato.ResultadoIndividual("Purpled", "PURPLE", 3023)),
                "Líder individual incorreto");
        int anterior = Integer.MAX_VALUE;
        for (Campeonato.ResultadoIndividual resultado : ranking) {
            conferir(resultado.moedas() <= anterior, "Ranking individual fora de ordem");
            conferir(campeonato.buscarTime(resultado.time()).getIntegrantes().contains(resultado.apelido()),
                    "Equipe incorreta");
            anterior = resultado.moedas();
        }
        Campeonato.FinalDodgebolt placar = campeonato.getFinalDodgebolt();
        conferir(placar.campeao() == campeonato.buscarTime("orange") && placar.vitorias() == 3
                && placar.vice() == campeonato.buscarTime("green") && placar.vitoriasVice() == 2,
                "Placar incorreto");

        Campeonato exemplo = new Campeonato("Teste");
        exemplo.adicionarTime(placar.campeao());
        exemplo.adicionarTime(placar.vice());
        exemplo.registrarFinal("ORANGE", 1, "GREEN", 3);
        conferir(exemplo.getFinalDodgebolt().campeao() == placar.vice(), "Campeão definido por moedas");
    }

    private static void verificarRodadas(Campeonato campeonato) {
        List<String> nomes = List.of("Meltdown", "Hole in the Wall", "TGTTOSAWAF",
                "Sky Battle", "Ace Race", "Railroad Rush");
        conferir(campeonato.getRodadas().size() == nomes.size(), "Número de rodadas incorreto");
        for (Rodada rodada : campeonato.getRodadas()) {
            conferir(rodada.jogo().getNome().equals(nomes.get(rodada.numero() - 1)), "Jogo incorreto");
            conferir(rodada.rankingDoJogo().size() == 10 && rodada.rankingAcumulado().size() == 10,
                    "Ranking de rodada incompleto");
        }
        Rodada ultima = campeonato.getRodadas().getLast();
        for (Rodada.Posicao posicao : ultima.rankingAcumulado()) {
            conferir(posicao.moedas() == campeonato.buscarTime(posicao.time()).getMoedas(),
                    "Acumulado diferente do total");
        }
        Jogo jogo = new Jogo("Teste", "Regras", "Mapa", "A", 10);
        conferir(!jogo.registrarRun("B", 10) && jogo.getRecordista().equals("A"), "Empate trocou recordista");
        conferir(jogo.registrarRun("B", 11) && jogo.getRecordista().equals("B")
                && jogo.getMelhorPontuacao() == 11, "Recorde não atualizado");
    }

    private static void verificarErros(LeitorMcc leitor, Campeonato campeonato) {
        try {
            campeonato.adicionarTime(campeonato.rankingPorMoedas().getFirst());
            throw new AssertionError("Time repetido aceito");
        } catch (IllegalArgumentException esperado) {
            System.out.println("Time duplicado rejeitado.");
        }

        try {
            new Time("Teste", -1, List.of("A"));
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
