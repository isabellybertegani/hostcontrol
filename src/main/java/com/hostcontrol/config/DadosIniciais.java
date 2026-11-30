package com.hostcontrol.config;

import com.hostcontrol.model.Usuario;
import com.hostcontrol.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DadosIniciais implements CommandLineRunner {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    public DadosIniciais(UsuarioRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        criarSeNaoExistir("admin", env("ADMIN_PASSWORD", "trocar@123"), "ADMIN");
        criarSeNaoExistir("recepcao", env("RECEPCAO_PASSWORD", "recepcao@123"), "USER");
    }

    private void criarSeNaoExistir(String username, String senha, String perfil) {
        if (repo.findByUsername(username).isEmpty()) {
            Usuario u = new Usuario();
            u.setUsername(username);
            u.setSenha(encoder.encode(senha));
            u.setPerfil(perfil);
            repo.save(u);
        }
    }

    private String env(String nome, String padrao) {
        String v = System.getenv(nome);
        return (v == null || v.isBlank()) ? padrao : v;
    }
}