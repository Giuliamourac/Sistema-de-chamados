package com.sabesp.chamados.controller;

import com.sabesp.chamados.service.SaqService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.sabesp.chamados.security.AdminInterceptor;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@Controller
public class SaqAdminController {

    private final SaqService saqService;

    public SaqAdminController(SaqService saqService) {
        this.saqService = saqService;
    }
    // Token anti-CSRF para os formulários desta tela
    @ModelAttribute("csrfToken")
    public Object csrfToken(HttpSession sessao) {
        return sessao.getAttribute(AdminInterceptor.SESSAO_CSRF);
    }
    @GetMapping("/admin/saqAdmin")
    public String listar(@RequestParam(required = false) List<String> tipos, Model model) {
        model.addAttribute("saqs", saqService.listarAbertos(tipos));
        model.addAttribute("tiposSelecionados", tipos);
        return "admin/saqAdmin";
    }

    @GetMapping("/admin/saqAdmin/{id}")
    public String detalhe(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        try {
            model.addAttribute("saq", saqService.buscar(id));
            return "admin/saqDetalhe";
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            return "redirect:/admin/saqAdmin";
        }
    }

    @PostMapping("/admin/saqAdmin/{id}/responder")
    public String responder(@PathVariable Integer id,
                            @RequestParam String resposta,
                            RedirectAttributes redirect) {
        try {
            var saq = saqService.responder(id, resposta);
            redirect.addFlashAttribute("sucesso",
                    "SAQ respondido com sucesso! A resposta foi enviada para " + saq.getEmail() + ".");
            return "redirect:/admin/saqAdmin";
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            redirect.addFlashAttribute("respostaDigitada", resposta);
            return "redirect:/admin/saqAdmin/" + id;
        }
    }
}