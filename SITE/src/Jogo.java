public class Jogo {
    private String nome;
    private String regras;
    private String mapa;           
    private String recordista;      
    private int melhorPontuacao;    

    public Jogo(String nome, String regras, String mapa, String recordista, int melhorPontuacao) {
        this.nome = nome;
        this.regras = regras;
        this.mapa = mapa;
        this.recordista = recordista;
        setMelhorPontuacao(melhorPontuacao); 
    }

    public String getNome() {
        return nome;
    }
    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getRegras() {
        return regras;
    }
    public void setRegras(String regras) {
        this.regras = regras;
    }

    public String getMapa() {
        return mapa;
    }
    public void setMapa(String mapa) {
        this.mapa = mapa;
    }

    public String getRecordista() {
        return recordista;
    }
    public void setRecordista(String recordista) {
        this.recordista = recordista;
    }

    public int getMelhorPontuacao() {
        return melhorPontuacao;
    }
    public void setMelhorPontuacao(int melhorPontuacao) {
        if (melhorPontuacao < 0) {
            throw new IllegalArgumentException("A pontuação não pode ser negativa.");
        }
        this.melhorPontuacao = melhorPontuacao;
    }

    
    public boolean registrarRun(String jogador, int pontuacao) {
        if (pontuacao > melhorPontuacao) {
            setMelhorPontuacao(pontuacao);
            setRecordista(jogador);
            return true;
        }
        return false;
    }

    public String getResumo() {
        return "Jogo: " + getNome() + " | Mapa: " + getMapa() +
               " | Melhor run: " + getRecordista() + " (" + getMelhorPontuacao() + " pontos)\n" +
               "Regras: " + getRegras() + "\n";
    }
}
