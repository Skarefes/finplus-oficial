package com.yama.finplus.infra.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;


@Service
@ConditionalOnProperty(name = "app.email.provedor", havingValue = "console")
public class EmailConsoleService implements EmailService {
    //Esse é apenas para local
    private static final Logger log = LoggerFactory.getLogger(EmailConsoleService.class);


    @Override
    public void enviarRedefinicao(String destino, String link) {
        // SÓ PARA TESTE LOCAL: o link dá acesso à conta, não deixe isso em produção real
        log.info("[E-MAIL SIMULADO] Para: {} | Link: {}", destino, link);
    }
}
