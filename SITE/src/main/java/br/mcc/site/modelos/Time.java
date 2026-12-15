package br.mcc.site.modelos;

import java.util.ArrayList;

public class Time extends Participante {
    private final ArrayList<Jogador> integrantes;

    public Time(String nome, int moedas, ArrayList<Jogador> integrantes) {
        super(nome, moedas);
        if (integrantes == null || integrantes.isEmpty() || integrantes.contains(null)) {
            throw new IllegalArgumentException("Elenco inválido em " + nome);
        }
        this.integrantes = new ArrayList<>(integrantes);
    }

    public ArrayList<Jogador> getIntegrantes() {
        return new ArrayList<>(integrantes);
    }

    @Override
    public String getResumo() {
        ArrayList<String> nomes = new ArrayList<>();
        for (Jogador jogador : integrantes) {
            nomes.add(jogador.getNome());
        }
        return getNome() + " — " + getMoedas() + " moedas | " + String.join(", ", nomes);
    }
}
