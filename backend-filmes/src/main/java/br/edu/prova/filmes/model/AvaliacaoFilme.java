package br.edu.prova.filmes.model;

public class AvaliacaoFilme {

    private Long filmeId;
    private String tituloFilme;
    private String posterUrl;
    private Double notaUsuario;
    private String comentario;
    private String emailUsuario;

    public AvaliacaoFilme() {
    }

    public AvaliacaoFilme(Long filmeId, String tituloFilme, String posterUrl,
                          Double notaUsuario, String comentario, String emailUsuario) {
        this.filmeId = filmeId;
        this.tituloFilme = tituloFilme;
        this.posterUrl = posterUrl;
        this.notaUsuario = notaUsuario;
        this.comentario = comentario;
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

    public Double getNotaUsuario() {
        return notaUsuario;
    }

    public void setNotaUsuario(Double notaUsuario) {
        this.notaUsuario = notaUsuario;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public String getEmailUsuario() {
        return emailUsuario;
    }

    public void setEmailUsuario(String emailUsuario) {
        this.emailUsuario = emailUsuario;
    }
}
