package br.edu.prova.filmes.model;

public class Filme {

    private Long id;
    private String titulo;
    private String diretor;
    private String genero;
    private Integer anoLancamento;
    private String sinopse;
    private Double notaMediaApi;
    private String posterUrl;

    public Filme() {
    }

    public Filme(Long id, String titulo, String diretor, String genero,
                 Integer anoLancamento, String sinopse, Double notaMediaApi, String posterUrl) {
        this.id = id;
        this.titulo = titulo;
        this.diretor = diretor;
        this.genero = genero;
        this.anoLancamento = anoLancamento;
        this.sinopse = sinopse;
        this.notaMediaApi = notaMediaApi;
        this.posterUrl = posterUrl;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDiretor() {
        return diretor;
    }

    public void setDiretor(String diretor) {
        this.diretor = diretor;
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

    public String getSinopse() {
        return sinopse;
    }

    public void setSinopse(String sinopse) {
        this.sinopse = sinopse;
    }

    public Double getNotaMediaApi() {
        return notaMediaApi;
    }

    public void setNotaMediaApi(Double notaMediaApi) {
        this.notaMediaApi = notaMediaApi;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = posterUrl;
    }
}
