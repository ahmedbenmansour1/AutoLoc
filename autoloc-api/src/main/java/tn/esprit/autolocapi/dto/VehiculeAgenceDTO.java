package tn.esprit.autolocapi.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

/** Projection légère des informations utiles d'un véhicule pour une agence. */
@Getter
@AllArgsConstructor
public class VehiculeAgenceDTO {
    private final String marque;
    private final String modele;
    private final BigDecimal tarifJournalier;
}
