package com.yama.finplus.domain.usuario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DadosRedefinirSenha(
        @NotBlank String token,
        @NotBlank @Size(min = 6) String novaSenha
) {
}
