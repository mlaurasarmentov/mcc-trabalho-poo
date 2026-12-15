package br.mcc.site.modelos;
import java.util.ArrayList;

public class Jogador extends Participante {
    private int id;
    private String pronomes;
    private String nacionalidade;
    private String descricao;
    private int ranking;
    private ArrayList<String> redesSociais = new ArrayList<>();

    public Jogador(int id, String nome){
        super(nome, 0);
        this.id = id;
    }

    public int getId(){
        return id;
    }

    public void setNome(String nome){
        definirNome(nome);
    }

    public String getPronomes(){
        return pronomes;
    }
    public void setPronomes(String pronomes){
        this.pronomes = pronomes;
    }

    public String getNacionalidade(){
        return nacionalidade;
    }
    public void setNacionalidade(String nacionalidade){
        this.nacionalidade = nacionalidade;
    }

    public String getDescricao(){
        return descricao;
    }
    public void setDescricao(String descricao){
        this.descricao = descricao;
    }

    public ArrayList<String> getRedesSociais(){
        return new ArrayList<>(redesSociais);
    }

    public void adicionarRedeSocial(String rede){
        if (rede == null || rede.isBlank() || redesSociais.contains(rede)) {
            return;
        }
        redesSociais.add(rede);
    }

    public void removerRedeSocial(String rede){
        redesSociais.remove(rede);
    }

    public int getRanking(){
        return ranking;
    }

    void setRanking(int posicao){
        ranking = posicao;
    }

    public void aumentarRanking(int maisRanking){
        if (maisRanking < 0) {
            throw new IllegalArgumentException("O valor deve ser positivo");
        }
        ranking += maisRanking;
    }

    public void diminuirRanking(int menosRanking){
        if (menosRanking < 0) {
            throw new IllegalArgumentException("O valor deve ser positivo");
        }
        ranking = Math.max(0, ranking - menosRanking);
    }

    @Override
    public String getResumo(){
        return getNome() + " (ranking " + ranking + ", " + getMoedas() + " moedas)";
    }

    @Override
    public String toString(){
        return getResumo();
    }
}
