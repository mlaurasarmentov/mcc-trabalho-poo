package br.mcc.site.modelos;

public class Jogo {
    private String nome;
    private String regras;
    private String mapa;
    private Jogador recordista;
    private int melhorPontuacao;
    private String tipoDoRecorde;

    public Jogo(String nome, String regras, String mapa, Jogador recordista, int melhorPontuacao) {
        this(nome, regras, mapa, recordista, melhorPontuacao, "Pontos");
    }

    public Jogo(String nome, String regras, String mapa, Jogador recordista,
                int melhorPontuacao, String tipoDoRecorde) {
        this.tipoDoRecorde = tipoDoRecorde;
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

    public Jogador getRecordista() {
        return recordista;
    }
    public void setRecordista(Jogador recordista) {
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
    public String getTipoDoRecorde() {
        return tipoDoRecorde;
    }
    public void setTipoDoRecorde(String tipoDoRecorde) {
        this.tipoDoRecorde = tipoDoRecorde;
    }

    public boolean registrarRun(Jogador jogador, int pontuacao) {
        if (jogador == null || pontuacao < 0) {
            throw new IllegalArgumentException("Jogador ou pontuação inválida.");
        }
        if (pontuacao > melhorPontuacao) {
            if (tipoDoRecorde == null || tipoDoRecorde.isBlank()) {
                tipoDoRecorde = "Pontos";
            }
            setMelhorPontuacao(pontuacao);
            setRecordista(jogador);
            return true;
        }
        return false;
    }

    public String getResumo() {
        String recorde = "Sem recorde";
        if (recordista != null) {
            recorde = tipoDoRecorde + ": " + recordista.getNome() + " (" + melhorPontuacao + ")";
        }
        return "Jogo: " + getNome() + " | Mapa: " + getMapa() +
               " | Melhor run: " + recorde + "\n" +
               "Regras: " + getRegras() + "\n";
    }
}
