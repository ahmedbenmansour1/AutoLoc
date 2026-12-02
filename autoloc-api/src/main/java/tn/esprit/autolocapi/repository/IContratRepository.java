package tn.esprit.autolocapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autolocapi.domain.Contrat;
import tn.esprit.autolocapi.domain.Reservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    boolean existsByReservation(Reservation reservation);

    /** Retourne la première réservation confirmée sans contrat associé */
    @Query("SELECT r FROM Reservation r WHERE r.statut = 'CONFIRMEE' AND r.contrat IS NULL ORDER BY r.idReservation ASC")
    Optional<Reservation> findFirstReservationConfirmeeWithoutContrat();

    /** Contrats valides dont la réservation se termine entre deux dates (incluses) */
    @Query("SELECT c FROM Contrat c JOIN FETCH c.reservation r " +
            "WHERE c.valide = true AND r.dateFin BETWEEN :debut AND :fin")
    List<Contrat> findContratsArrivantAEcheance(@Param("debut") LocalDate debut,
                                                @Param("fin") LocalDate fin);
}