package tn.esprit.autolocapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autolocapi.domain.Reservation;
import tn.esprit.autolocapi.domain.StatutReservation;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    /** Réservations d'un statut donné dont la date de fin est strictement avant la date fournie */
    List<Reservation> findByStatutAndDateFinBefore(StatutReservation statut, LocalDate date);

    List<Reservation> findByDateDebutAfter(LocalDate date);

    List<Reservation> findByDateFinBefore(LocalDate date);

    @Query("select r from Reservation r where r.client.idClient = :clientId")
    List<Reservation> getReservationsByClient(@Param("clientId") Long clientId);

    @Query("select count(r) from Reservation r where r.client.idClient = :clientId")
    long countReservationsByClient(@Param("clientId") Long clientId);

    @Query("select c.idClient, count(r) from Client c left join c.reservations r group by c.idClient")
    List<Object[]> countReservationsByClient();
}
