import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;


public class LeitorDeJogos {
    private String caminhoDoArquivo;

    public LeitorDeJogos(String caminhoDoArquivo) {
        this.caminhoDoArquivo = caminhoDoArquivo;
    }

    public String getCaminhoDoArquivo() {
        return caminhoDoArquivo;
    }
    public void setCaminhoDoArquivo(String caminhoDoArquivo) {
        this.caminhoDoArquivo = caminhoDoArquivo;
    }

    public ArrayList<Jogo> carregarJogos() throws FileNotFoundException {
        Gson gson = new Gson();
        FileReader leitor = new FileReader(caminhoDoArquivo);

        try {
            
            Jogo[] vetorDeJogos = gson.fromJson(leitor, Jogo[].class);

            ArrayList<Jogo> jogos = new ArrayList<>();
            if (vetorDeJogos == null) { 
                return jogos;
            }
            for (Jogo jogo : vetorDeJogos) {
                jogo.setMelhorPontuacao(jogo.getMelhorPontuacao());
                jogos.add(jogo);
            }
            return jogos;
        } catch (JsonParseException e) {
            throw new IllegalArgumentException("O arquivo " + caminhoDoArquivo + " não é um JSON válido.");
        } finally {
            try {
                leitor.close();
            } catch (IOException e) {
                System.out.println("Não foi possível fechar o arquivo " + caminhoDoArquivo);
            }
        }
    }
}
