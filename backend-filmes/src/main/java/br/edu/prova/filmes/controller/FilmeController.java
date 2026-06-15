package br.edu.prova.filmes.controller;

import br.edu.prova.filmes.model.AvaliacaoFilme;
import br.edu.prova.filmes.model.Filme;
import br.edu.prova.filmes.model.FavoritoFilme;
import br.edu.prova.filmes.service.AuthService;
import br.edu.prova.filmes.service.TmdbService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/filmes")
@CrossOrigin(origins = "http://localhost:3000")
public class FilmeController {

    private final TmdbService tmdbService;
    private final AuthService authService;

    private final List<AvaliacaoFilme> avaliacoes = new ArrayList<>();
    private final List<FavoritoFilme> favoritos = new ArrayList<>();

    public FilmeController(TmdbService tmdbService, AuthService authService) {
        this.tmdbService = tmdbService;
        this.authService = authService;
    }


    private String extrairEmailDoToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }
        String token = authHeader.substring(7);
        if (!authService.validarToken(token)) {
            return null;
        }
        return authService.buscarEmailPorToken(token);
    }

    private ResponseEntity<?> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("erro", "Token inválido ou não informado."));
    }


    @GetMapping("/populares")
    public ResponseEntity<?> listarPopulares(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        String email = extrairEmailDoToken(authHeader);
        if (email == null) return unauthorized();

        List<Filme> filmes = tmdbService.listarFilmesPopulares();
        return ResponseEntity.ok(filmes);
    }

    @GetMapping("/buscar")
    public ResponseEntity<?> buscarPorTitulo(
            @RequestParam String titulo,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        String email = extrairEmailDoToken(authHeader);
        if (email == null) return unauthorized();

        if (titulo == null || titulo.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("erro", "Título não informado."));
        }
        List<Filme> filmes = tmdbService.buscarFilmesPorTitulo(titulo);
        return ResponseEntity.ok(filmes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        String email = extrairEmailDoToken(authHeader);
        if (email == null) return unauthorized();

        Filme filme = tmdbService.buscarFilmePorId(id);
        if (filme == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", "Filme não encontrado."));
        }
        return ResponseEntity.ok(filme);
    }


    @PostMapping("/{id}/avaliacao")
    public ResponseEntity<?> avaliarFilme(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        String email = extrairEmailDoToken(authHeader);
        if (email == null) return unauthorized();

        Object notaObj = body.get("notaUsuario");
        if (notaObj == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("erro", "Nota é obrigatória."));
        }

        double nota;
        try {
            nota = Double.parseDouble(notaObj.toString());
        } catch (NumberFormatException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("erro", "Nota inválida."));
        }

        if (nota < 0 || nota > 10) {
            return ResponseEntity.badRequest()
                    .body(Map.of("erro", "A nota deve estar entre 0 e 10."));
        }

        String comentario = body.get("comentario") != null
                ? body.get("comentario").toString()
                : "";

        Filme filme = tmdbService.buscarFilmePorId(id);
        if (filme == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", "Filme não encontrado."));
        }

        AvaliacaoFilme existente = avaliacoes.stream()
                .filter(a -> a.getFilmeId().equals(id) && a.getEmailUsuario().equalsIgnoreCase(email))
                .findFirst()
                .orElse(null);

        if (existente != null) {
            existente.setNotaUsuario(nota);
            existente.setComentario(comentario);
            existente.setTituloFilme(filme.getTitulo());
            existente.setPosterUrl(filme.getPosterUrl());
        } else {
            AvaliacaoFilme avaliacao = new AvaliacaoFilme(
                    id,
                    filme.getTitulo(),
                    filme.getPosterUrl(),
                    nota,
                    comentario,
                    email
            );
            avaliacoes.add(avaliacao);
        }

        return ResponseEntity.ok(Map.of("mensagem", "Avaliação salva com sucesso."));
    }

    @GetMapping("/avaliacoes")
    public ResponseEntity<?> listarAvaliacoes(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        String email = extrairEmailDoToken(authHeader);
        if (email == null) return unauthorized();

        List<AvaliacaoFilme> minhas = avaliacoes.stream()
                .filter(a -> a.getEmailUsuario().equalsIgnoreCase(email))
                .collect(Collectors.toList());

        return ResponseEntity.ok(minhas);
    }

    @DeleteMapping("/avaliacoes/{filmeId}")
    public ResponseEntity<?> removerAvaliacao(
            @PathVariable Long filmeId,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        String email = extrairEmailDoToken(authHeader);
        if (email == null) return unauthorized();

        boolean removido = avaliacoes.removeIf(
                a -> a.getFilmeId().equals(filmeId) && a.getEmailUsuario().equalsIgnoreCase(email));

        if (!removido) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", "Avaliação não encontrada."));
        }
        return ResponseEntity.ok(Map.of("mensagem", "Avaliação removida com sucesso."));
    }


    @PostMapping("/{id}/favorito")
    public ResponseEntity<?> adicionarFavorito(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        String email = extrairEmailDoToken(authHeader);
        if (email == null) return unauthorized();

        boolean jaFavorito = favoritos.stream()
                .anyMatch(f -> f.getFilmeId().equals(id) && f.getEmailUsuario().equalsIgnoreCase(email));

        if (jaFavorito) {
            return ResponseEntity.badRequest()
                    .body(Map.of("erro", "Filme já está nos favoritos."));
        }

        Filme filme = tmdbService.buscarFilmePorId(id);
        if (filme == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", "Filme não encontrado."));
        }

        FavoritoFilme favorito = new FavoritoFilme(
                id,
                filme.getTitulo(),
                filme.getPosterUrl(),
                filme.getGenero(),
                filme.getAnoLancamento(),
                email
        );
        favoritos.add(favorito);

        return ResponseEntity.ok(Map.of("mensagem", "Filme adicionado aos favoritos."));
    }

    @GetMapping("/favoritos")
    public ResponseEntity<?> listarFavoritos(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        String email = extrairEmailDoToken(authHeader);
        if (email == null) return unauthorized();

        List<FavoritoFilme> meus = favoritos.stream()
                .filter(f -> f.getEmailUsuario().equalsIgnoreCase(email))
                .collect(Collectors.toList());

        return ResponseEntity.ok(meus);
    }

    @DeleteMapping("/favoritos/{filmeId}")
    public ResponseEntity<?> removerFavorito(
            @PathVariable Long filmeId,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        String email = extrairEmailDoToken(authHeader);
        if (email == null) return unauthorized();

        boolean removido = favoritos.removeIf(
                f -> f.getFilmeId().equals(filmeId) && f.getEmailUsuario().equalsIgnoreCase(email));

        if (!removido) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", "Favorito não encontrado."));
        }
        return ResponseEntity.ok(Map.of("mensagem", "Filme removido dos favoritos."));
    }
}