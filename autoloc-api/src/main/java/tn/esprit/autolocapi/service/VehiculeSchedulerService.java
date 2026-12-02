package tn.esprit.autolocapi.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autolocapi.domain.Reservation;
import tn.esprit.autolocapi.domain.StatutReservation;
import tn.esprit.autolocapi.domain.StatutVehicule;
import tn.esprit.autolocapi.domain.Vehicule;
import tn.esprit.autolocapi.repository.IReservationRepository;
import tn.esprit.autolocapi.repository.IVehiculeRepository;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VehiculeSchedulerService {

    private final IReservationRepository reservationRepository;
    private final IVehiculeRepository vehiculeRepository;

    /**
     * Tous les jours à 1h00 : clôture les locations terminées
     * (StatutReservation.TERMINEE) et remet le véhicule à DISPONIBLE.
     */
    @Scheduled(cron = "0 0 1 * * ?", zone = "Africa/Tunis")
    @Transactional
    public void libererVehiculesFinLocation() {
        LocalDate aujourdHui = LocalDate.now();

        List<Reservation> terminees = reservationRepository
                .findByStatutAndDateFinBefore(StatutReservation.CONFIRMEE, aujourdHui);

        int vehiculesLiberes = 0;
        for (Reservation reservation : terminees) {
            // 1. Fermer la location
            reservation.setStatut(StatutReservation.TERMINEE);
            reservationRepository.save(reservation);

            // 2. Remettre le véhicule à DISPONIBLE (sauf maintenance ou autre location en cours)
            Vehicule vehicule = reservation.getVehicule();
            if (vehicule != null
                    && vehicule.getStatut() == StatutVehicule.LOUE
                    && !aUneLocationEnCours(vehicule, aujourdHui)) {
                vehicule.setStatut(StatutVehicule.DISPONIBLE);
                vehiculeRepository.save(vehicule);
                vehiculesLiberes++;
            }
        }

        log.info("[Scheduler] {} location(s) clôturée(s), {} véhicule(s) remis DISPONIBLE",
                terminees.size(), vehiculesLiberes);
    }

    private boolean aUneLocationEnCours(Vehicule vehicule, LocalDate date) {
        return vehicule.getReservations() != null && vehicule.getReservations().stream()
                .anyMatch(r -> r.getStatut() == StatutReservation.CONFIRMEE
                        && !r.getDateDebut().isAfter(date)
                        && !r.getDateFin().isBefore(date));
    }
}