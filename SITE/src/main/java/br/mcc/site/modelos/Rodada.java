package br.mcc.site.modelos;

import java.util.ArrayList;

public class Rodada {
    private final int numero;
    private final String codigoJogo;
    private final Jogo jogo;
    private final double multiplicador;
    private final ArrayList<Posicao> rankingDoJogo;
    private final ArrayList<Posicao> rankingAcumulado;

    public Rodada(int numero, String codigoJogo, Jogo jogo, double multiplicador,
                  ArrayList<Posicao> rankingDoJogo, ArrayList<Posicao> rankingAcumulado) {
        if (numero < 1 || codigoJogo == null || codigoJogo.isBlank() || jogo == null
                || !Double.isFinite(multiplicador) || multiplicador <= 0) {
            throw new IllegalArgumentException("Identificação ou multiplicador de rodada inválido.");
        }
        this.numero = numero;
        this.codigoJogo = codigoJogo;
        this.jogo = jogo;
        this.multiplicador = multiplicador;
        this.rankingDoJogo = new ArrayList<>(rankingDoJogo);
        this.rankingAcumulado = new ArrayList<>(rankingAcumulado);
    }

    public int getNumero() {
        return numero;
    }

    public String getCodigoJogo() {
        return codigoJogo;
    }

    public Jogo getJogo() {
        return jogo;
    }

    public double getMultiplicador() {
        return multiplicador;
    }

    public ArrayList<Posicao> getRankingDoJogo() {
        return new ArrayList<>(rankingDoJogo);
    }

    public ArrayList<Posicao> getRankingAcumulado() {
        return new ArrayList<>(rankingAcumulado);
    }
}
