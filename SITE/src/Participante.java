package mcc;

public abstract class Participante {
    private final String nome;
    private final int moedas;

    protected Participante(String nome, int moedas) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Informe o nome do participante.");
        }
        if (moedas < 0) {
            throw new IllegalArgumentException("A pontuação não pode ser negativa.");
        }
        this.nome = nome.strip();
        this.moedas = moedas;
    }

    public String getNome() {
        return nome;
    }

    public int getMoedas() {
        return moedas;
    }

    public abstract String getResumo();
}
