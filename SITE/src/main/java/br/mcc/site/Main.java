package br.mcc.site;

import br.mcc.site.modelos.Campeonato;
import br.mcc.site.modelos.Participante;
import br.mcc.site.modelos.Jogador;
import br.mcc.site.modelos.Rodada;
import br.mcc.site.modelos.Posicao;
import br.mcc.site.modelos.FinalDodgebolt;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        LeitorMcc leitor = new LeitorMcc();
        boolean online = args.length > 0 && "--online".equals(args[0]);

        try {
            Campeonato campeonato;
            if (online) {
                campeonato = leitor.consultarApi();
            } else {
                campeonato = leitor.lerLocal();
            }
            exibirRanking(campeonato);
            try (Scanner entrada = new Scanner(System.in)) {
                consultarRodadas(campeonato, entrada);
            }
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
        FinalDodgebolt resultado = campeonato.getFinalDodgebolt();
        System.out.printf("Dodgebolt | %s %d x %d %s | Campeão: %s%n",
                resultado.getCampeao().getNome(), resultado.getVitorias(), resultado.getVitoriasVice(),
                resultado.getVice().getNome(), resultado.getCampeao().getNome());
    }

    private static void consultarRodadas(Campeonato campeonato, Scanner entrada) {
        List<Rodada> rodadas = campeonato.getRodadas();
        System.out.println("\nEscolha um minigame para ver as duas classificações.");
        for (Rodada rodada : rodadas) {
            System.out.println(rodada.getNumero() + " - " + rodada.getJogo().getNome());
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
                    for (Jogador jogador : campeonato.rankingIndividual()) {
                        String time = campeonato.timeDoJogador(jogador).getNome();
                        System.out.printf("%2d. %-18s %-8s %d moedas%n", jogador.getRanking(),
                                jogador.getNome(), time, jogador.getMoedas());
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
        System.out.println("\nRodada " + rodada.getNumero() + " | Multiplicador " + rodada.getMultiplicador() + "x");
        System.out.println(rodada.getJogo().getResumo());
        System.out.printf("%-26s | %s%n", "Minigame", "Acumulado após a rodada");
        List<Posicao> placar = rodada.getRankingDoJogo();
        List<Posicao> acumulado = rodada.getRankingAcumulado();
        for (int i = 0; i < placar.size(); i++) {
            Posicao jogo = placar.get(i);
            Posicao geral = acumulado.get(i);
            System.out.printf("%2d. %-8s %6d moedas | %2d. %-8s %6d moedas%n",
                    jogo.getLugar(), jogo.getTime(), jogo.getMoedas(), geral.getLugar(), geral.getTime(), geral.getMoedas());
        }
    }
}
