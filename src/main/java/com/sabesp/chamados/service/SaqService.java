package com.sabesp.chamados.service;

import com.sabesp.chamados.model.Saq;
import com.sabesp.chamados.model.StatusSaq;
import com.sabesp.chamados.model.TipoSaq;
import com.sabesp.chamados.repository.SaqRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class SaqService {

    private static final int MAX_TEXTO = 2000;
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final SaqRepository saqRepository;
    private final EmailFicticioService emailService;

    public SaqService(SaqRepository saqRepository, EmailFicticioService emailService) {
        this.saqRepository = saqRepository;
        this.emailService = emailService;
    }

    @Transactional
    public Saq criar(String tipo, String email, String detalhe) {
        TipoSaq tipoSaq = converterTipo(tipo);
        if (tipoSaq == null) {
            throw new IllegalArgumentException("Selecione o motivo do contato.");
        }
        String emailLimpo = email == null ? "" : email.trim();
        if (!EMAIL.matcher(emailLimpo).matches() || emailLimpo.length() > 150) {
            throw new IllegalArgumentException("Informe um e-mail válido.");
        }
        String texto = validarTexto(detalhe, "Descreva o motivo do contato.", "O detalhe");

        Saq saq = new Saq();
        saq.setTipo(tipoSaq);
        saq.setEmail(emailLimpo);
        saq.setDetalhe(texto);
        return saqRepository.save(saq);
    }

    @Transactional(readOnly = true)
    public List<Saq> listarAbertos(List<String> tipos) {
        List<TipoSaq> filtro = new ArrayList<>();
        if (tipos != null) {
            for (String t : tipos) {
                TipoSaq convertido = converterTipo(t);
                if (convertido != null) filtro.add(convertido);
            }
        }
        if (filtro.isEmpty()) {
            return saqRepository.findByStatusOrderByDataAberturaAsc(StatusSaq.ABERTO);
        }
        return saqRepository.findByStatusAndTipoInOrderByDataAberturaAsc(StatusSaq.ABERTO, filtro);
    }

    @Transactional(readOnly = true)
    public Saq buscar(Integer id) {
        return saqRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("SAQ não encontrado."));
    }

    @Transactional
    public Saq responder(Integer id, String resposta) {
        Saq saq = buscar(id);
        if (saq.getStatus() != StatusSaq.ABERTO) {
            throw new IllegalArgumentException("Este SAQ já foi respondido.");
        }
        String texto = validarTexto(resposta, "Digite a resposta para o SAQ.", "A resposta");
        saq.responder(texto);
        saqRepository.save(saq);

        emailService.enviar(
                saq.getEmail(),
                "SoliCenter | Resposta ao seu SAQ (" + saq.getTipoDescricao() + ")",
                "Olá,\n\nRecebemos seu SAQ aberto em " + saq.getDataAbertura().format(DATA)
                        + " e temos uma resposta para você:\n\n" + texto
                        + "\n\nAtenciosamente,\nEquipe SoliCenter");
        return saq;
    }

    private TipoSaq converterTipo(String valor) {
        if (valor == null) return null;
        try {
            return TipoSaq.valueOf(valor.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private String validarTexto(String valor, String mensagemVazio, String nomeCampo) {
        String texto = valor == null ? "" : valor.trim();
        if (texto.isEmpty()) throw new IllegalArgumentException(mensagemVazio);
        if (texto.length() > MAX_TEXTO) {
            throw new IllegalArgumentException(nomeCampo + " aceita no máximo " + MAX_TEXTO + " caracteres.");
        }
        return texto;
    }
}