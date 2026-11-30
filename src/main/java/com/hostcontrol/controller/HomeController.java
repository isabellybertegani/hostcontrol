
package com.hostcontrol.controller;

import com.hostcontrol.repository.HospedeRepository;
import com.hostcontrol.repository.QuartoRepository;
import com.hostcontrol.repository.ReservaRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final HospedeRepository hospedeRepository;
    private final QuartoRepository quartoRepository;
    private final ReservaRepository reservaRepository;

    public HomeController(
            HospedeRepository hospedeRepository,
            QuartoRepository quartoRepository,
            ReservaRepository reservaRepository) {

        this.hospedeRepository = hospedeRepository;
        this.quartoRepository = quartoRepository;
        this.reservaRepository = reservaRepository;
    }

    @GetMapping("/")
    public String inicio(Model model) {

        long totalHospedes = hospedeRepository.count();

        long quartosDisponiveis = quartoRepository.findAll()
                .stream()
                .filter(quarto -> "Disponível".equals(quarto.getStatus()))
                .count();

        long quartosOcupados = quartoRepository.findAll()
                .stream()
                .filter(quarto -> "Ocupado".equals(quarto.getStatus()))
                .count();

        long reservasAtivas =
                reservaRepository.findByStatus("Confirmada").size()
                + reservaRepository.findByStatus("Em andamento").size();

        model.addAttribute("totalHospedes", totalHospedes);
        model.addAttribute("quartosDisponiveis", quartosDisponiveis);
        model.addAttribute("quartosOcupados", quartosOcupados);
        model.addAttribute("reservasAtivas", reservasAtivas);

        return "index";
    }
}
