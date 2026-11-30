
package com.hostcontrol.repository;

import com.hostcontrol.model.Reserva;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    boolean existsByQuarto_IdAndDataEntradaLessThanAndDataSaidaGreaterThanAndStatusNot(
            Long quartoId,
            LocalDate dataSaida,
            LocalDate dataEntrada,
            String status
    );

    boolean existsByQuarto_IdAndIdNotAndDataEntradaLessThanAndDataSaidaGreaterThanAndStatusNot(
            Long quartoId,
            Long reservaId,
            LocalDate dataSaida,
            LocalDate dataEntrada,
            String status
    );

    List<Reserva> findByStatus(String status);

    // Historico de Check-in
    List<Reserva> findByDataHoraCheckinIsNotNullOrderByDataHoraCheckinDesc();

    // Historico de Check-out
    List<Reserva> findByDataHoraCheckoutIsNotNullOrderByDataHoraCheckoutDesc();
}
