package tn.esprit.autolocapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autolocapi.domain.Reservation;
import tn.esprit.autolocapi.domain.StatutReservation;

import java.time.LocalDate;
import java.util.List;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    /** Réservations d'un statut donné dont la date de fin est strictement avant la date fournie */
    List<Reservation> findByStatutAndDateFinBefore(StatutReservation statut, LocalDate date);
}