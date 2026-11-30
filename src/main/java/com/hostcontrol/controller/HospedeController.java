
package com.hostcontrol.controller;

import com.hostcontrol.model.Hospede;
import com.hostcontrol.repository.HospedeRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class HospedeController {

    private final HospedeRepository hospedeRepository;

    public HospedeController(HospedeRepository hospedeRepository) {
        this.hospedeRepository = hospedeRepository;
    }

    @GetMapping("/hospedes")
    public String listar(Model model) {
        model.addAttribute("hospedes", hospedeRepository.findAll());
        return "hospedes/lista";
    }

    @GetMapping("/hospedes/novo")
    public String novo(Model model) {
        model.addAttribute("hospede", new Hospede());
        return "hospedes/formulario";
    }

    @GetMapping("/hospedes/editar/{id}")
public String editar(@PathVariable Long id, Model model) {

    return hospedeRepository.findById(id)
            .map(hospede -> {
                model.addAttribute("hospede", hospede);
                return "hospedes/formulario";
            })
            .orElse("redirect:/hospedes");
    }

    @PostMapping("/hospedes/salvar")
    public String salvar(@ModelAttribute Hospede hospede) {
        hospedeRepository.save(hospede);
        return "redirect:/hospedes";
    }

    @PostMapping("/hospedes/excluir/{id}")
    public String excluir(@PathVariable Long id) {
        hospedeRepository.deleteById(id);
        return "redirect:/hospedes";
    }
}
