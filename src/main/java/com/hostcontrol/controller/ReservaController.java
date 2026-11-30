
package com.hostcontrol.controller;

import com.hostcontrol.model.Reserva;
import com.hostcontrol.model.Hospede;
import com.hostcontrol.model.Quarto;

import com.hostcontrol.repository.ReservaRepository;
import com.hostcontrol.repository.HospedeRepository;
import com.hostcontrol.repository.QuartoRepository;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class ReservaController {

    private final ReservaRepository reservaRepository;
    private final HospedeRepository hospedeRepository;
    private final QuartoRepository quartoRepository;

    public ReservaController(
            ReservaRepository reservaRepository,
            HospedeRepository hospedeRepository,
            QuartoRepository quartoRepository) {

        this.reservaRepository = reservaRepository;
        this.hospedeRepository = hospedeRepository;
        this.quartoRepository = quartoRepository;
    }

    private void carregarListas(Model model) {
        model.addAttribute("hospedes", hospedeRepository.findAll());
        model.addAttribute("quartos", quartoRepository.findAll());
    }

    @GetMapping("/reservas")
    public String listar(Model model) {
        model.addAttribute("reservas", reservaRepository.findAll());
        return "reservas/lista";
    }

    @GetMapping("/reservas/novo")
    public String novo(Model model) {
        model.addAttribute("reserva", new Reserva());
        carregarListas(model);
        return "reservas/formulario";
    }

    @GetMapping("/reservas/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {

        return reservaRepository.findById(id)
                .map(reserva -> {
                    model.addAttribute("reserva", reserva);
                    model.addAttribute("hospedeId",
                            reserva.getHospede().getId());
                    model.addAttribute("quartoId",
                            reserva.getQuarto().getId());
                    carregarListas(model);
                    return "reservas/formulario";
                })
                .orElse("redirect:/reservas");
    }

    @PostMapping("/reservas/salvar")
    public String salvar(
            @RequestParam(required = false) Long reservaId,
            @RequestParam Long hospedeId,
            @RequestParam Long quartoId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dataEntrada,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dataSaida,
            Model model) {

        if (dataEntrada == null || dataSaida == null
                || !dataSaida.isAfter(dataEntrada)) {

            model.addAttribute("erro",
                    "A data de saída deve ser posterior à entrada.");
            carregarListas(model);
            return "reservas/formulario";
        }

        boolean conflito;

        if (reservaId == null) {
            conflito =
                    reservaRepository.existsByQuarto_IdAndDataEntradaLessThanAndDataSaidaGreaterThanAndStatusNot(
        quartoId, dataSaida, dataEntrada, "Cancelada");
        } else {
            conflito =
                    reservaRepository.existsByQuarto_IdAndIdNotAndDataEntradaLessThanAndDataSaidaGreaterThanAndStatusNot(
                            quartoId, reservaId, dataSaida, dataEntrada,
                            "Cancelada");
        }

        if (conflito) {
            model.addAttribute("erro",
                    "Esse quarto já possui uma reserva nesse período.");
            carregarListas(model);
            return "reservas/formulario";
        }

        Reserva reserva;

        if (reservaId == null) {
            reserva = new Reserva();
        } else {
            reserva = reservaRepository.findById(reservaId)
                    .orElseThrow();
        }

        Hospede hospede = hospedeRepository.findById(hospedeId)
                .orElseThrow();

        Quarto quarto = quartoRepository.findById(quartoId)
                .orElseThrow();

        reserva.setHospede(hospede);
        reserva.setQuarto(quarto);
        reserva.setDataEntrada(dataEntrada);
        reserva.setDataSaida(dataSaida);
        reserva.setStatus("Confirmada");

        reservaRepository.save(reserva);

        return "redirect:/reservas";
    }

    @PostMapping("/reservas/cancelar/{id}")
    public String cancelar(@PathVariable Long id) {

        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow();

        reserva.setStatus("Cancelada");

        reservaRepository.save(reserva);

        return "redirect:/reservas";
    }
}
