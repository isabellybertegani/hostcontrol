package com.hostcontrol.controller;

import com.hostcontrol.repository.ReservaRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
public class HistoricoCheckoutController {
    
    private final ReservaRepository reservaRepository;

    public HistoricoCheckoutController(
            ReservaRepository reservaRepository) {
        this.reservaRepository = reservaRepository;
    }

    @GetMapping("/checkout/historico")
    public String historico(Model model) {

        model.addAttribute(
                "reservas",
                reservaRepository
                        .findByDataHoraCheckoutIsNotNullOrderByDataHoraCheckoutDesc()
        );

        return "checkout/historico";
    }
}
    
