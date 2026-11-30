
package com.hostcontrol.controller;

import com.hostcontrol.model.Reserva;
import com.hostcontrol.repository.ReservaRepository;
import com.hostcontrol.repository.QuartoRepository;

import java.time.LocalDateTime;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class CheckoutController {

    private final ReservaRepository reservaRepository;
    private final QuartoRepository quartoRepository;

    public CheckoutController(
            ReservaRepository reservaRepository,
            QuartoRepository quartoRepository) {
        this.reservaRepository = reservaRepository;
        this.quartoRepository = quartoRepository;
    }

    @GetMapping("/checkout")
    public String listar(Model model) {
        model.addAttribute(
                "reservas",
                reservaRepository.findByStatus("Em andamento")
        );

        return "checkout/lista";
    }

    @PostMapping("/checkout/{id}")
    public String realizar(@PathVariable Long id) {

        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow();

        if (!"Em andamento".equals(reserva.getStatus())) {
            return "redirect:/checkout";
        }

        // Registra a data e o horario real da saida
        reserva.setDataHoraCheckout(LocalDateTime.now());

        reserva.setStatus("Concluída");
        reserva.getQuarto().setStatus("Disponível");

        reservaRepository.save(reserva);
        quartoRepository.save(reserva.getQuarto());

        return "redirect:/checkout";
    }
}
