package com.yama.finplus.domain.usuario;

import jakarta.validation.constraints.NotBlank;

public record DadosEsqueciSenha(
        @NotBlank String email
) {
}
