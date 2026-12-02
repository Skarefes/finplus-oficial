package com.yama.finplus.domain.usuario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DadosTrocaSenha(
        @NotBlank String senhaAtual,
        @NotBlank @Size(min = 6, message = "Nova senha deve ter no minimo 6 digitos") String novaSenha
) {
}
