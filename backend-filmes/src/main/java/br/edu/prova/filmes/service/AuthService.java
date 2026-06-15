package br.edu.prova.filmes.service;

import br.edu.prova.filmes.model.AuthResponse;
import br.edu.prova.filmes.model.CadastroRequest;
import br.edu.prova.filmes.model.LoginRequest;
import br.edu.prova.filmes.model.Usuario;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class AuthService {

    private final List<Usuario> usuarios = new ArrayList<>();
    private final Map<String, String> tokens = new HashMap<>();
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final AtomicLong idCounter = new AtomicLong(1);

    public void cadastrarUsuario(CadastroRequest request) {
        if (request.getNome() == null || request.getNome().isBlank()) {
            throw new IllegalArgumentException("Nome é obrigatório.");
        }
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email é obrigatório.");
        }
        if (request.getSenha() == null || request.getSenha().isBlank()) {
            throw new IllegalArgumentException("Senha é obrigatória.");
        }
        boolean emailExiste = usuarios.stream()
                .anyMatch(u -> u.getEmail().equalsIgnoreCase(request.getEmail()));
        if (emailExiste) {
            throw new IllegalArgumentException("Email já cadastrado.");
        }

        Usuario usuario = new Usuario(
                idCounter.getAndIncrement(),
                request.getNome(),
                request.getEmail(),
                passwordEncoder.encode(request.getSenha())
        );
        usuarios.add(usuario);
    }

    public AuthResponse login(LoginRequest request) {
        Usuario usuario = usuarios.stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(request.getEmail()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Usuário ou senha inválidos."));

        if (!passwordEncoder.matches(request.getSenha(), usuario.getSenha())) {
            throw new IllegalArgumentException("Usuário ou senha inválidos.");
        }

        String token = UUID.randomUUID().toString();
        tokens.put(token, usuario.getEmail());

        return new AuthResponse(token, usuario.getNome(), usuario.getEmail());
    }

    public boolean validarToken(String token) {
        return token != null && tokens.containsKey(token);
    }

    public String buscarEmailPorToken(String token) {
        return tokens.get(token);
    }

    public Usuario buscarUsuarioPorEmail(String email) {
        return usuarios.stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email))
                .findFirst()
                .orElse(null);
    }
}
