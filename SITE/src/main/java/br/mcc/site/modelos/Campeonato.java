package br.mcc.site.modelos;

import java.util.ArrayList;
import java.util.Collections;

public class Campeonato {
    private final String nome;
    private final ArrayList<Time> times = new ArrayList<>();
    private final ArrayList<Rodada> rodadas = new ArrayList<>();
    private FinalDodgebolt finalDodgebolt;

    public Campeonato(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Informe a edição do campeonato.");
        }
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }

    public void adicionarTime(Time time) {
        if (time == null) {
            throw new IllegalArgumentException("Time ausente.");
        }
        for (Time cadastrado : times) {
            if (cadastrado.getNome().equalsIgnoreCase(time.getNome())) {
                throw new IllegalArgumentException("Time repetido. " + time.getNome());
            }
        }
        if (finalDodgebolt != null) {
            throw new IllegalStateException("Os resultados já foram registrados.");
        }
        times.add(time);
    }

    public void adicionarRodada(Rodada rodada) {
        if (rodada == null || rodada.getNumero() != rodadas.size() + 1) {
            throw new IllegalArgumentException("As rodadas devem seguir a ordem do campeonato.");
        }
        rodadas.add(rodada);
    }

    public ArrayList<Rodada> getRodadas() {
        return new ArrayList<>(rodadas);
    }

    public Time buscarTime(String nome) {
        for (Time time : times) {
            if (time.getNome().equalsIgnoreCase(nome)) {
                return time;
            }
        }
        throw new IllegalArgumentException("Time desconhecido: " + nome);
    }

    public Jogador buscarJogador(String nome) {
        for (Time time : times) {
            for (Jogador jogador : time.getIntegrantes()) {
                if (jogador.getNome().equalsIgnoreCase(nome)) {
                    return jogador;
                }
            }
        }
        return null;
    }

    public Time timeDoJogador(Jogador jogador) {
        for (Time time : times) {
            if (time.getIntegrantes().contains(jogador)) {
                return time;
            }
        }
        throw new IllegalArgumentException("Jogador fora do campeonato.");
    }

    public ArrayList<Jogador> rankingIndividual() {
        ArrayList<Jogador> ranking = new ArrayList<>();
        for (Time time : times) {
            ranking.addAll(time.getIntegrantes());
        }
        Collections.sort(ranking);
        for (int i = 0; i < ranking.size(); i++) {
            ranking.get(i).setRanking(i + 1);
        }
        return ranking;
    }

    public void registrarFinal(String primeiro, int pontosA, String segundo, int pontosB) {
        Time a = buscarTime(primeiro);
        Time b = buscarTime(segundo);
        if (a == b || pontosA == pontosB || Math.max(pontosA, pontosB) != 3
                || Math.min(pontosA, pontosB) < 0) {
            throw new IllegalArgumentException("Final de Dodgebolt inválida.");
        }
        if (pontosA > pontosB) {
            finalDodgebolt = new FinalDodgebolt(a, pontosA, b, pontosB);
        } else {
            finalDodgebolt = new FinalDodgebolt(b, pontosB, a, pontosA);
        }
    }

    public FinalDodgebolt getFinalDodgebolt() {
        return finalDodgebolt;
    }

    public ArrayList<Time> rankingPorMoedas() {
        // Ordenar a cópia preserva a ordem original de cadastro.
        ArrayList<Time> ranking = new ArrayList<>(times);
        Collections.sort(ranking);
        return ranking;
    }

    public int totalDeMoedas() {
        int total = 0;
        for (Time time : times) {
            total += time.getMoedas();
        }
        return total;
    }
}
