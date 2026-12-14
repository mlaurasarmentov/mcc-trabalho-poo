package mcc;

import java.util.List;

/** Resultado de uma partida e classificação do campeonato logo após ela. */
public record Rodada(
        int numero,
        String codigoJogo,
        Jogo jogo,
        double multiplicador,
        List<Posicao> rankingDoJogo,
        List<Posicao> rankingAcumulado
) {
    public record Posicao(int lugar, String time, int moedas) {}

    public Rodada(int numero, String codigoJogo, double multiplicador,
                  List<Posicao> rankingDoJogo, List<Posicao> rankingAcumulado) {
        this(numero, codigoJogo, new Jogo(nomeDoCodigo(codigoJogo), "A definir",
                "A definir", "A definir", 0), multiplicador, rankingDoJogo, rankingAcumulado);
    }

    public Rodada {
        if (numero < 1 || codigoJogo == null || codigoJogo.isBlank() || jogo == null
                || !Double.isFinite(multiplicador) || multiplicador <= 0) {
            throw new IllegalArgumentException("Identificação ou multiplicador de rodada inválido.");
        }
        rankingDoJogo = List.copyOf(rankingDoJogo);
        rankingAcumulado = List.copyOf(rankingAcumulado);
    }

    public String nomeJogo() {
        return jogo.getNome();
    }

    private static String nomeDoCodigo(String codigoJogo) {
        return switch (codigoJogo) {
            case null -> throw new IllegalArgumentException("Código do jogo ausente.");
            case "MG_MELTDOWN" -> "Meltdown";
            case "MG_HOLE_IN_THE_WALL" -> "Hole in the Wall";
            case "MG_TGTTOSAWAF" -> "TGTTOSAWAF";
            case "MG_SKY_BATTLE" -> "Sky Battle";
            case "MG_ACE_RACE" -> "Ace Race";
            case "MG_RAILROAD_RUSH" -> "Railroad Rush";
            default -> codigoJogo;
        };
    }
}
