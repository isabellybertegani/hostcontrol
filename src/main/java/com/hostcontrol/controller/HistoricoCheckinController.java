package com.hostcontrol.controller;

import com.hostcontrol.repository.ReservaRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HistoricoCheckinController {
    
private final ReservaRepository reservaRepository;

    public HistoricoCheckinController(
            ReservaRepository reservaRepository) {
        this.reservaRepository = reservaRepository;
    }

@GetMapping("/checkin/historico")
 public String historico(Model model) {

        model.addAttribute(
                "reservas",
                reservaRepository
                        .findByDataHoraCheckinIsNotNullOrderByDataHoraCheckinDesc()
        );

        return "checkin/historico";
    }
}

