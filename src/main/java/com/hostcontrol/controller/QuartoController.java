
package com.hostcontrol.controller;

import com.hostcontrol.model.Quarto;
import com.hostcontrol.repository.QuartoRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
public class QuartoController {

    private final QuartoRepository quartoRepository;

    public QuartoController(QuartoRepository quartoRepository) {
        this.quartoRepository = quartoRepository;
    }

    @GetMapping("/quartos")
    public String listar(Model model) {
        model.addAttribute("quartos", quartoRepository.findAll());
        return "quartos/lista";
    }

    @GetMapping("/quartos/novo")
    public String novo(Model model) {
        model.addAttribute("quarto", new Quarto());
        return "quartos/formulario";
    }

    @GetMapping("/quartos/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        return quartoRepository.findById(id)
                .map(quarto -> {
                    model.addAttribute("quarto", quarto);
                    return "quartos/formulario";
                })
                .orElse("redirect:/quartos");
    }

    @PostMapping("/quartos/salvar")
    public String salvar(@ModelAttribute Quarto quarto) {
        quartoRepository.save(quarto);
        return "redirect:/quartos";
    }

    @PostMapping("/quartos/excluir/{id}")
    public String excluir(@PathVariable Long id) {
        quartoRepository.deleteById(id);
        return "redirect:/quartos";
    }
}
