package br.mcc.site.modelos;

public class FinalDodgebolt {
    private final Time campeao;
    private final int vitorias;
    private final Time vice;
    private final int vitoriasVice;

    public FinalDodgebolt(Time campeao, int vitorias, Time vice, int vitoriasVice) {
        this.campeao = campeao;
        this.vitorias = vitorias;
        this.vice = vice;
        this.vitoriasVice = vitoriasVice;
    }

    public Time getCampeao() {
        return campeao;
    }

    public int getVitorias() {
        return vitorias;
    }

    public Time getVice() {
        return vice;
    }

    public int getVitoriasVice() {
        return vitoriasVice;
    }
}
