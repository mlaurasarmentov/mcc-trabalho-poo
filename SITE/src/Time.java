package mcc;

import java.util.List;

public class Time extends Participante {
    private final List<String> integrantes;

    public Time(String nome, int moedas, List<String> integrantes) {
        super(nome, moedas);
        if (integrantes == null || integrantes.isEmpty()) {
            throw new IllegalArgumentException("O time precisa de integrantes.");
        }
        for (String apelido : integrantes) {
            if (apelido == null || apelido.isBlank()) {
                throw new IllegalArgumentException("Apelido inválido no time " + nome);
            }
        }
        this.integrantes = List.copyOf(integrantes);
    }

    public List<String> getIntegrantes() {
        return integrantes;
    }

    @Override
    public String getResumo() {
        return getNome() + " — " + getMoedas() + " moedas | " + String.join(", ", integrantes);
    }
}
