package br.edu.prova.filmes.service;

import br.edu.prova.filmes.model.Filme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class TmdbService {

    private static final String BASE_URL = "https://api.themoviedb.org/3";
    private static final String IMAGE_BASE_URL = "https://image.tmdb.org/t/p/w500";
    private static final String DEFAULT_POSTER = "https://placehold.co/300x450?text=Sem+Poster";
    private static final String LANGUAGE = "pt-BR";

    @Value("${tmdb.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public List<Filme> listarFilmesPopulares() {
        String url = BASE_URL + "/movie/popular?api_key=" + apiKey + "&language=" + LANGUAGE + "&page=1";
        return buscarListaDeFilmes(url);
    }

    public List<Filme> buscarFilmesPorTitulo(String titulo) {
        String tituloEncoded = titulo.replace(" ", "%20");
        String url = BASE_URL + "/search/movie?api_key=" + apiKey + "&language=" + LANGUAGE
                + "&query=" + tituloEncoded + "&page=1";
        return buscarListaDeFilmes(url);
    }

    public Filme buscarFilmePorId(Long id) {
        String url = BASE_URL + "/movie/" + id + "?api_key=" + apiKey + "&language=" + LANGUAGE
                + "&append_to_response=credits";
        try {
            Map<?, ?> response = restTemplate.getForObject(url, Map.class);
            if (response == null) {
                return null;
            }
            return converterParaFilme(response);
        } catch (Exception e) {
            return null;
        }
    }

    private List<Filme> buscarListaDeFilmes(String url) {
        List<Filme> filmes = new ArrayList<>();
        try {
            Map<?, ?> response = restTemplate.getForObject(url, Map.class);
            if (response == null) {
                return filmes;
            }
            List<?> resultados = (List<?>) response.get("results");
            if (resultados == null) {
                return filmes;
            }
            for (Object item : resultados) {
                Map<?, ?> itemMap = (Map<?, ?>) item;
                Number tmdbId = (Number) itemMap.get("id");
                if (tmdbId == null) {
                    continue;
                }
                Filme filme = buscarFilmePorId(tmdbId.longValue());
                if (filme != null) {
                    filmes.add(filme);
                }
            }
        } catch (Exception e) {
        }
        return filmes;
    }

    private Filme converterParaFilme(Map<?, ?> data) {
        Number id = (Number) data.get("id");
        String titulo = getString(data, "title");
        String sinopse = getString(data, "overview");
        String posterPath = (String) data.get("poster_path");
        String posterUrl = (posterPath != null && !posterPath.isBlank())
                ? IMAGE_BASE_URL + posterPath
                : DEFAULT_POSTER;

        Number voteAverage = (Number) data.get("vote_average");
        Double nota = voteAverage != null ? voteAverage.doubleValue() : 0.0;

        String releaseDate = (String) data.get("release_date");
        Integer ano = null;
        if (releaseDate != null && releaseDate.length() >= 4) {
            try {
                ano = Integer.parseInt(releaseDate.substring(0, 4));
            } catch (NumberFormatException e) {
                ano = null;
            }
        }

        List<?> genresList = (List<?>) data.get("genres");
        String genero = "Não informado";
        if (genresList != null && !genresList.isEmpty()) {
            List<String> nomes = new ArrayList<>();
            for (Object g : genresList) {
                Map<?, ?> genreMap = (Map<?, ?>) g;
                String nome = (String) genreMap.get("name");
                if (nome != null) {
                    nomes.add(nome);
                }
            }
            if (!nomes.isEmpty()) {
                genero = String.join(", ", nomes);
            }
        }

        String diretor = "Não informado";
        Map<?, ?> credits = (Map<?, ?>) data.get("credits");
        if (credits != null) {
            List<?> crew = (List<?>) credits.get("crew");
            if (crew != null) {
                for (Object member : crew) {
                    Map<?, ?> memberMap = (Map<?, ?>) member;
                    if ("Director".equals(memberMap.get("job"))) {
                        String nome = (String) memberMap.get("name");
                        if (nome != null) {
                            diretor = nome;
                            break;
                        }
                    }
                }
            }
        }

        return new Filme(
                id != null ? id.longValue() : null,
                titulo,
                diretor,
                genero,
                ano,
                sinopse.isBlank() ? "Não informado" : sinopse,
                nota,
                posterUrl
        );
    }

    private String getString(Map<?, ?> map, String key) {
        Object val = map.get(key);
        if (val == null) {
            return "Não informado";
        }
        String str = val.toString();
        return str.isBlank() ? "Não informado" : str;
    }
}