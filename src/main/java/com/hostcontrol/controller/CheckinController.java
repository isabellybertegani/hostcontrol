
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
public class CheckinController {

    private final ReservaRepository reservaRepository;
    private final QuartoRepository quartoRepository;

    public CheckinController(
            ReservaRepository reservaRepository,
            QuartoRepository quartoRepository) {
        this.reservaRepository = reservaRepository;
        this.quartoRepository = quartoRepository;
    }

    @GetMapping("/checkin")
    public String listar(Model model) {
        model.addAttribute(
                "reservas",
                reservaRepository.findByStatus("Confirmada")
        );

        return "checkin/lista";
    }

    @PostMapping("/checkin/{id}")
    public String realizar(@PathVariable Long id) {

        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow();

        if (!"Confirmada".equals(reserva.getStatus())) {
            return "redirect:/checkin";
        }

        // Registra a data e o horario real da entrada
        reserva.setDataHoraCheckin(LocalDateTime.now());

        reserva.setStatus("Em andamento");
        reserva.getQuarto().setStatus("Ocupado");

        reservaRepository.save(reserva);
        quartoRepository.save(reserva.getQuarto());

        return "redirect:/checkin";
    }
}
