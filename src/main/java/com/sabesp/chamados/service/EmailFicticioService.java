package com.sabesp.chamados.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class EmailFicticioService {
    private static final Logger log = LoggerFactory.getLogger(EmailFicticioService.class);

    public void enviar(String para, String assunto, String corpo) {
        log.info("\n========== E-MAIL FICTÍCIO ==========\nPara: {}\nAssunto: {}\n\n{}\n=====================================",
                para, assunto, corpo);
    }
}
