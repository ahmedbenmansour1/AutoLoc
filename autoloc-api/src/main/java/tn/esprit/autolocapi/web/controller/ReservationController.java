package tn.esprit.autolocapi.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autolocapi.dto.ReservationDTO;
import tn.esprit.autolocapi.dto.ReservationResponseDTO;
import tn.esprit.autolocapi.dto.ReservationWithContratRequestDTO;
import tn.esprit.autolocapi.domain.StatutReservation;
import tn.esprit.autolocapi.service.IReservationService;

import java.util.List;
import java.time.LocalDate;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
@Tag(name = "Reservations", description = "Gestion des réservations")
public class ReservationController {

    private final IReservationService reservationService;

    @Operation(summary = "Lister les reservations")
    @ApiResponse(responseCode = "200", description = "Liste retournée sous forme de DTO")
    @GetMapping
    public List<ReservationDTO> findAll() {
        return reservationService.findAll();
    }

    @Operation(summary = "Consulter une réservation")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réservation trouvée"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable")})
    @GetMapping("/{id}")
    public ReservationDTO findById(@Parameter(description = "Identifiant de la réservation") @PathVariable Long id) {
        return reservationService.findById(id);
    }

    @Operation(summary = "Créer une réservation")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Réservation créée"),
            @ApiResponse(responseCode = "400", description = "Données invalides")})
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationDTO create(@Parameter(description = "Données de la réservation à créer") @Valid @RequestBody ReservationDTO reservationDTO) {
        return reservationService.create(reservationDTO);
    }

    @Operation(summary = "Modifier une réservation")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réservation modifiée"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable")})
    @PutMapping("/{id}")
    public ReservationDTO update(@Parameter(description = "Identifiant de la réservation") @PathVariable Long id,
                                 @Parameter(description = "Nouvelles données de la réservation") @Valid @RequestBody ReservationDTO reservationDTO) {
        return reservationService.update(id, reservationDTO);
    }

    @Operation(summary = "Supprimer une réservation")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Réservation supprimée"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable")})
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant de la réservation") @PathVariable Long id) {
        reservationService.deleteById(id);
    }

    // =========================================================================
    // Endpoints d'affectation
    // =========================================================================

    @Operation(summary = "Affecter une réservation à un client",
               description = "Associe la réservation identifiée par son id au client trouvé par nom et prénom")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Client affecté à la réservation"),
            @ApiResponse(responseCode = "400", description = "Client introuvable avec ce nom/prénom"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable")})
    @PutMapping("/{idReservation}/affecter-client")
    public ReservationResponseDTO affecterReservationAClient(
            @Parameter(description = "Identifiant de la réservation") @PathVariable Long idReservation,
            @Parameter(description = "Nom du client") @RequestParam String nom,
            @Parameter(description = "Prénom du client") @RequestParam String prenom) {
        return reservationService.affecterReservationAClient(idReservation, nom, prenom);
    }

    @Operation(summary = "Créer une réservation et son contrat associé",
               description = "Crée atomiquement une réservation et son contrat. Le montant total est calculé automatiquement.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Réservation et contrat créés"),
            @ApiResponse(responseCode = "400", description = "Données invalides")})
    @PostMapping("/avec-contrat")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponseDTO creerReservationEtContratAssocie(
            @Parameter(description = "Données de la réservation et du contrat") @Valid @RequestBody ReservationWithContratRequestDTO requestDTO) {
        return reservationService.creerReservationEtContratAssocie(requestDTO);
    }

    @Operation(summary = "Rechercher les réservations dont le début est après une date")
    @GetMapping("/recherche/date-debut-apres")
    public List<ReservationDTO> rechercherParDateDebutApres(@RequestParam LocalDate date) {
        return reservationService.rechercherParDateDebutApres(date);
    }

    @Operation(summary = "Rechercher les réservations dont la fin précède une date")
    @GetMapping("/recherche/date-fin-avant")
    public List<ReservationDTO> rechercherParDateFinAvant(@RequestParam LocalDate date) {
        return reservationService.rechercherParDateFinAvant(date);
    }


    @Operation(summary = "Lister les réservations d'un client (JPQL)")
    @GetMapping("/client/{clientId}")
    public List<ReservationDTO> getReservationsByClient(@PathVariable Long clientId) {
        return reservationService.getReservationsByClient(clientId);
    }

    @Operation(summary = "Compter les réservations d'un client (JPQL)")
    @GetMapping("/client/{clientId}/count")
    public long countReservationsByClient(@PathVariable Long clientId) {
        return reservationService.countReservationsByClient(clientId);
    }

    @Operation(summary = "Compter les réservations par client (JPQL GROUP BY)")
    @GetMapping("/statistiques/par-client")
    public List<Object[]> countReservationsParClient() {
        return reservationService.countReservationsByClient();
    }
}

