package com.sabesp.chamados.controller;

import com.sabesp.chamados.model.TipoSaq;
import com.sabesp.chamados.service.SaqService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class SaqController {

    private final SaqService saqService;

    public SaqController(SaqService saqService) {
        this.saqService = saqService;
    }

    @GetMapping("/saq")
    public String saq(Model model) {
        model.addAttribute("tipos", TipoSaq.values());
        return "saq";
    }

    @PostMapping("/saq")
    public String enviar(@RequestParam String motivo,
                         @RequestParam String email,
                         @RequestParam String detalhe,
                         RedirectAttributes redirect) {
        try {
            saqService.criar(motivo, email, detalhe);
            redirect.addFlashAttribute("sucesso", "Sua dúvida foi enviada! Responderemos no e-mail informado.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            // devolve o que a pessoa digitou
            redirect.addFlashAttribute("motivoDigitado", motivo);
            redirect.addFlashAttribute("emailDigitado", email);
            redirect.addFlashAttribute("detalheDigitado", detalhe);
        }
        return "redirect:/saq";
    }
}
