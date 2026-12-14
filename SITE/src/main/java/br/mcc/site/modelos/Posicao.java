package br.mcc.site.modelos;

public class Posicao {
    private final int lugar;
    private final String time;
    private final int moedas;

    public Posicao(int lugar, String time, int moedas) {
        this.lugar = lugar;
        this.time = time;
        this.moedas = moedas;
    }

    public int getLugar() {
        return lugar;
    }

    public String getTime() {
        return time;
    }

    public int getMoedas() {
        return moedas;
    }
}
