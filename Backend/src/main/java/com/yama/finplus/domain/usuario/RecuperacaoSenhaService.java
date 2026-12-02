package com.yama.finplus.domain.usuario;

import com.yama.finplus.infra.email.EmailService;
import com.yama.finplus.infra.exceptions.TokenInvalidoException;
import com.yama.finplus.infra.security.token.TokenRedefinicao;
import com.yama.finplus.repository.TokenRedefinicaoRepository;
import com.yama.finplus.repository.UsuarioRepository;
import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class RecuperacaoSenhaService {

    private static final Duration VALIDADE = Duration.ofMinutes(30);
    private final SecureRandom random = new SecureRandom();

    private final UsuarioRepository usuarioRepository;
    private final TokenRedefinicaoRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final String urlFront;

    public RecuperacaoSenhaService(UsuarioRepository usuarioRepository,
                                   TokenRedefinicaoRepository tokenRepository,
                                   PasswordEncoder passwordEncoder,
                                   EmailService emailService,
                                   @Value("${app.front-url}") String urlFront) {
        this.usuarioRepository = usuarioRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.urlFront = urlFront;
    }

    @Transactional
    public void solicitar(String email) {
        // se o e-mail não existir, não faz nada e o controller responde igual:
        // assim ninguém descobre quais e-mails têm conta
        usuarioRepository.findByEmail(email).ifPresent(usuario -> {
            String token = gerarToken();
            tokenRepository.save(new TokenRedefinicao(usuario, hash(token), LocalDateTime.now().plus(VALIDADE)));
            emailService.enviarRedefinicao(usuario.getEmail(), urlFront + "/redefinir-senha?token=" + token);
        });
    }

    @Transactional
    public void redefinir(String token, String novaSenha) {
        var registro = tokenRepository.findByTokenHash(hash(token))
                .filter(t -> !t.isUsado() && t.getExpiraEm().isAfter(LocalDateTime.now()))
                .orElseThrow(() -> new TokenInvalidoException("Link inválido ou expirado. Peça um novo."));

        registro.getUsuario().setSenha(passwordEncoder.encode(novaSenha));
        registro.setUsado(true); // uso único: o mesmo link não funciona duas vezes
    }

    private String gerarToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    // no banco fica só o hash: se alguém vir a tabela, não consegue usar os tokens
    private String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
