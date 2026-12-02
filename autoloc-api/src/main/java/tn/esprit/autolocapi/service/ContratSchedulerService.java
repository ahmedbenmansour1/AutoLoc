package tn.esprit.autolocapi.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autolocapi.domain.Contrat;
import tn.esprit.autolocapi.repository.IContratRepository;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContratSchedulerService {

    private final IContratRepository contratRepository;

    /**
     * Du lundi au vendredi à 7h00 : identifie les contrats dont la réservation
     * se termine dans les 48 heures (aujourd'hui, demain ou après-demain).
     */
    @Scheduled(cron = "0 0 7 ? * MON-FRI", zone = "Africa/Tunis")
    @Transactional(readOnly = true)
    public void identifierContratsArrivantAEcheance() {
        LocalDate aujourdHui = LocalDate.now();
        LocalDate limite = aujourdHui.plusDays(2);

        List<Contrat> contrats = contratRepository.findContratsArrivantAEcheance(aujourdHui, limite);

        if (contrats.isEmpty()) {
            log.info("[Scheduler] Aucun contrat n'arrive à échéance d'ici le {}", limite);
            return;
        }

        log.info("[Scheduler] {} contrat(s) arrivent à échéance sous 48h :", contrats.size());
        contrats.forEach(c -> log.info("  - Contrat #{} | réservation #{} | fin le {}",
                c.getIdContrat(),
                c.getReservation().getIdReservation(),
                c.getReservation().getDateFin()));
    }
}