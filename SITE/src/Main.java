package mcc;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        LeitorMcc leitor = new LeitorMcc();
        boolean online = args.length > 0 && "--online".equals(args[0]);

        try {
            Campeonato campeonato = online ? leitor.consultarApi() : leitor.lerLocal();
            exibirRanking(campeonato);
            consultarRodadas(campeonato);
        } catch (IOException | IllegalArgumentException erro) {
            System.err.println("Falha ao carregar o campeonato. " + erro.getMessage());
        } catch (InterruptedException erro) {
            Thread.currentThread().interrupt();
            System.err.println("Consulta interrompida.");
        }
    }

    private static void exibirRanking(Campeonato campeonato) {
        System.out.println(campeonato.getNome() + " | Ranking por moedas");
        int posicao = 1;

        for (Participante participante : campeonato.rankingPorMoedas()) {
            System.out.println(posicao + ". " + participante.getResumo());
            posicao++;
        }

        System.out.println("Total de moedas dos times = " + campeonato.totalDeMoedas());
        Campeonato.FinalDodgebolt resultado = campeonato.getFinalDodgebolt();
        System.out.printf("Dodgebolt | %s %d x %d %s | Campeão: %s%n",
                resultado.campeao().getNome(), resultado.vitorias(), resultado.vitoriasVice(),
                resultado.vice().getNome(), resultado.campeao().getNome());
    }

    private static void consultarRodadas(Campeonato campeonato) {
        List<Rodada> rodadas = campeonato.getRodadas();
        Scanner entrada = new Scanner(System.in);
        System.out.println("\nEscolha um minigame para ver as duas classificações.");
        for (Rodada rodada : rodadas) {
            System.out.println(rodada.numero() + " - " + rodada.nomeJogo());
        }
        System.out.println("I - Ranking individual");
        System.out.println("0 - Sair");

        while (true) {
            System.out.print("\nRodada (1 a " + rodadas.size() + "), I ou 0 para sair > ");
            if (!entrada.hasNextLine()) {
                return;
            }
            try {
                String opcao = entrada.nextLine().strip();
                if (opcao.equalsIgnoreCase("I")) {
                    int lugar = 1;
                    for (Campeonato.ResultadoIndividual resultado : campeonato.rankingIndividual()) {
                        System.out.printf("%2d. %-18s %-8s %d moedas%n", lugar++, resultado.apelido(),
                                resultado.time(), resultado.moedas());
                    }
                    continue;
                }
                int numero = Integer.parseInt(opcao);
                if (numero == 0) {
                    return;
                }
                if (numero < 1 || numero > rodadas.size()) {
                    System.out.println("Essa rodada não existe.");
                    continue;
                }
                exibirRodada(rodadas.get(numero - 1));
            } catch (NumberFormatException erro) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }

    private static void exibirRodada(Rodada rodada) {
        System.out.println("\n" + rodada.nomeJogo() + " | Multiplicador " + rodada.multiplicador() + "x");
        System.out.printf("%-26s | %s%n", "Minigame", "Acumulado após a rodada");
        for (int i = 0; i < rodada.rankingDoJogo().size(); i++) {
            Rodada.Posicao jogo = rodada.rankingDoJogo().get(i);
            Rodada.Posicao geral = rodada.rankingAcumulado().get(i);
            System.out.printf("%2d. %-8s %6d moedas | %2d. %-8s %6d moedas%n",
                    jogo.lugar(), jogo.time(), jogo.moedas(), geral.lugar(), geral.time(), geral.moedas());
        }
    }
}
