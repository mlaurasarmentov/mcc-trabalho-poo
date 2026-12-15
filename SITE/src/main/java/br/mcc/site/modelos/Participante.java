package br.mcc.site.modelos;

public abstract class Participante implements Comparable<Participante> {
    private String nome;
    private int moedas;

    protected Participante(String nome, int moedas) {
        if (moedas < 0) {
            throw new IllegalArgumentException("A pontuação não pode ser negativa.");
        }
        definirNome(nome);
        this.moedas = moedas;
    }

    protected final void definirNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Informe o nome do participante.");
        }
        this.nome = nome.strip();
    }

    public String getNome() {
        return nome;
    }

    public int getMoedas() {
        return moedas;
    }

    public void aumentarMoedas(int quantidade) {
        if (quantidade < 0 || quantidade > Integer.MAX_VALUE - moedas) {
            throw new IllegalArgumentException("Quantidade de moedas inválida.");
        }
        moedas += quantidade;
    }

    public void diminuirMoedas(int quantidade) {
        if (quantidade < 0) {
            throw new IllegalArgumentException("A quantidade deve ser positiva.");
        }
        moedas = Math.max(0, moedas - quantidade);
    }

    @Override
    public int compareTo(Participante outro) {
        if (moedas == outro.getMoedas()) {
            return nome.compareTo(outro.getNome());
        }
        // Quem tem mais moedas aparece primeiro.
        return outro.getMoedas() - moedas;
    }

    public abstract String getResumo();
}
