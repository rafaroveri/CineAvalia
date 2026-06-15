package br.edu.prova.filmes.model;

public class FavoritoFilme {

    private Long filmeId;
    private String tituloFilme;
    private String posterUrl;
    private String genero;
    private Integer anoLancamento;
    private String emailUsuario;

    public FavoritoFilme() {
    }

    public FavoritoFilme(Long filmeId, String tituloFilme, String posterUrl,
                         String genero, Integer anoLancamento, String emailUsuario) {
        this.filmeId = filmeId;
        this.tituloFilme = tituloFilme;
        this.posterUrl = posterUrl;
        this.genero = genero;
        this.anoLancamento = anoLancamento;
        this.emailUsuario = emailUsuario;
    }

    public Long getFilmeId() {
        return filmeId;
    }

    public void setFilmeId(Long filmeId) {
        this.filmeId = filmeId;
    }

    public String getTituloFilme() {
        return tituloFilme;
    }

    public void setTituloFilme(String tituloFilme) {
        this.tituloFilme = tituloFilme;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = posterUrl;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public Integer getAnoLancamento() {
        return anoLancamento;
    }

    public void setAnoLancamento(Integer anoLancamento) {
        this.anoLancamento = anoLancamento;
    }

    public String getEmailUsuario() {
        return emailUsuario;
    }

    public void setEmailUsuario(String emailUsuario) {
        this.emailUsuario = emailUsuario;
    }
}
