package mcc;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class Campeonato {
    public record ResultadoIndividual(String apelido, String time, int moedas) {}
    public record FinalDodgebolt(Time campeao, int vitorias, Time vice, int vitoriasVice) {}

    private final String nome;
    private final ArrayList<Time> times = new ArrayList<>();
    private final ArrayList<Rodada> rodadas = new ArrayList<>();
    private List<ResultadoIndividual> rankingIndividual = List.of();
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
        if (finalDodgebolt != null || !rankingIndividual.isEmpty()) {
            throw new IllegalStateException("Os resultados já foram registrados.");
        }
        times.add(time);
    }

    public void adicionarRodada(Rodada rodada) {
        if (rodada == null || rodada.numero() != rodadas.size() + 1) {
            throw new IllegalArgumentException("As rodadas devem seguir a ordem do campeonato.");
        }
        rodadas.add(rodada);
    }

    public List<Rodada> getRodadas() {
        return List.copyOf(rodadas);
    }

    public Time buscarTime(String nome) {
        for (Time time : times) {
            if (time.getNome().equalsIgnoreCase(nome)) {
                return time;
            }
        }
        throw new IllegalArgumentException("Time desconhecido: " + nome);
    }

    public void registrarPontuacoes(Map<String, Integer> pontos) {
        if (pontos == null) {
            throw new IllegalArgumentException("Pontuações individuais ausentes.");
        }
        ArrayList<ResultadoIndividual> ranking = new ArrayList<>();
        // Percorrer o elenco exclui a chave "placeholder" da API.
        for (Time time : times) {
            for (String apelido : time.getIntegrantes()) {
                Integer moedas = pontos.get(apelido);
                if (moedas == null || moedas < 0) {
                    throw new IllegalArgumentException("Pontuação inválida para " + apelido);
                }
                ranking.add(new ResultadoIndividual(apelido, time.getNome(), moedas));
            }
        }
        ranking.sort(Comparator.comparingInt(ResultadoIndividual::moedas).reversed()
                .thenComparing(ResultadoIndividual::apelido));
        rankingIndividual = List.copyOf(ranking);
    }

    public List<ResultadoIndividual> rankingIndividual() {
        return rankingIndividual;
    }

    public void registrarFinal(String primeiro, int pontosA, String segundo, int pontosB) {
        Time a = buscarTime(primeiro);
        Time b = buscarTime(segundo);
        if (a == b || pontosA == pontosB || Math.max(pontosA, pontosB) != 3
                || Math.min(pontosA, pontosB) < 0) {
            throw new IllegalArgumentException("Final de Dodgebolt inválida.");
        }
        finalDodgebolt = pontosA > pontosB
                ? new FinalDodgebolt(a, pontosA, b, pontosB)
                : new FinalDodgebolt(b, pontosB, a, pontosA);
    }

    public FinalDodgebolt getFinalDodgebolt() {
        return finalDodgebolt;
    }

    public List<Time> rankingPorMoedas() {
        // Ordenar a cópia preserva a ordem original de cadastro.
        ArrayList<Time> ranking = new ArrayList<>(times);
        ranking.sort(Comparator.comparingInt(Time::getMoedas).reversed()
                .thenComparing(Time::getNome));
        return List.copyOf(ranking);
    }

    public int totalDeMoedas() {
        int total = 0;
        for (Time time : times) {
            total += time.getMoedas();
        }
        return total;
    }
}
