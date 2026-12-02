package com.yama.finplus.infra.email;

public interface EmailService {
    // implementações reais devem capturar e registrar erros de envio: se a exceção
    // subisse, o usuário com conta receberia erro e o sem conta não, revelando quem tem conta
    void enviarRedefinicao(String destino, String link);
}
