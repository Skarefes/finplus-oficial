package com.yama.finplus.controller;

import com.yama.finplus.domain.usuario.DadosEsqueciSenha;
import com.yama.finplus.domain.usuario.DadosRedefinirSenha;
import com.yama.finplus.domain.usuario.RecuperacaoSenhaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class RecuperacaoSenhaController {
    private final RecuperacaoSenhaService service;

    public RecuperacaoSenhaController(RecuperacaoSenhaService service) {
        this.service = service;
    }

    @PostMapping("/esqueci-senha")
    public ResponseEntity<Void> esqueci(@RequestBody @Valid DadosEsqueciSenha dados) {
        service.solicitar(dados.email());
        return ResponseEntity.noContent().build(); // 204 sempre, exista o e-mail ou não
    }

    @PostMapping("/redefinir-senha")
    public ResponseEntity<Void> redefinir(@RequestBody @Valid DadosRedefinirSenha dados) {
        service.redefinir(dados.token(), dados.novaSenha());
        return ResponseEntity.noContent().build();
    }
}
