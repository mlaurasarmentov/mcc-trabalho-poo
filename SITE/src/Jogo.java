public class Jogo {
    private String nome;
    private String regras;
    private String mapa;           
    private String recordista;      
    private int melhorPontuacao;
    private String tipoDoRecorde;

    public Jogo(String nome, String regras, String mapa, String recordista, int melhorPontuacao, String tipoDoRecorde) {
        this.nome = nome;
        this.regras = regras;
        this.mapa = mapa;
        this.recordista = recordista;
        setMelhorPontuacao(melhorPontuacao);
        this.tipoDoRecorde = tipoDoRecorde;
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

    public String getTipoDoRecorde() {
        return tipoDoRecorde;
    }
    public void setTipoDoRecorde(String tipoDoRecorde) {
        this.tipoDoRecorde = tipoDoRecorde;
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
        String recorde;
        if (getTipoDoRecorde() == null || getTipoDoRecorde().isEmpty()) {
            recorde = "Sem recorde";
        } else {
            recorde = getTipoDoRecorde() + ": " + getRecordista() + " (" + getMelhorPontuacao() + ")";
        }

        return "Jogo: " + getNome() + " | Mapa: " + getMapa() + "\n" +
               "Recorde: " + recorde + "\n" +
               "Regras: " + getRegras() + "\n";
    }
}
