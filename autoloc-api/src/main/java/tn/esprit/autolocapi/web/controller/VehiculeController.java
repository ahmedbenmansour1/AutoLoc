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
import tn.esprit.autolocapi.dto.VehiculeDTO;
import tn.esprit.autolocapi.dto.VehiculeAgenceDTO;
import tn.esprit.autolocapi.service.IVehiculeService;
import tn.esprit.autolocapi.domain.CategorieVehicule;
import tn.esprit.autolocapi.domain.StatutVehicule;

import java.util.List;
import java.math.BigDecimal;

@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
@Tag(name = "Vehicules", description = "Gestion des véhicules")
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    @Operation(summary = "Lister les vehicules")
    @ApiResponse(responseCode = "200", description = "Liste retournée sous forme de DTO")
    @GetMapping
    public List<VehiculeDTO> findAll() {
        return vehiculeService.findAll();
    }

    @Operation(summary = "Consulter un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Véhicule trouvé"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")})
    @GetMapping("/{id}")
    public VehiculeDTO findById(@Parameter(description = "Identifiant du véhicule") @PathVariable Long id) {
        return vehiculeService.findById(id);
    }

    @Operation(summary = "Créer un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Véhicule créé"),
            @ApiResponse(responseCode = "400", description = "Données invalides")})
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDTO create(@Parameter(description = "Données du véhicule à créer") @Valid @RequestBody VehiculeDTO vehiculeDTO) {
        return vehiculeService.create(vehiculeDTO);
    }

    @Operation(summary = "Modifier un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Véhicule modifié"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")})
    @PutMapping("/{id}")
    public VehiculeDTO update(@Parameter(description = "Identifiant du véhicule") @PathVariable Long id,
                             @Parameter(description = "Nouvelles données du véhicule") @Valid @RequestBody VehiculeDTO vehiculeDTO) {
        return vehiculeService.update(id, vehiculeDTO);
    }

    @Operation(summary = "Supprimer un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Véhicule supprimé"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")})
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant du véhicule") @PathVariable Long id) {
        vehiculeService.deleteById(id);
    }

    // =========================================================================
    // Endpoints d'affectation
    // =========================================================================

    @Operation(summary = "Affecter un équipement à un véhicule",
               description = "Associe l'équipement identifié par idEquipement au véhicule identifié par idVehicule")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Équipement affecté au véhicule"),
            @ApiResponse(responseCode = "400", description = "Équipement déjà associé"),
            @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable")})
    @PutMapping("/{idVehicule}/equipements/{idEquipement}")
    public VehiculeDTO affecterVehiculeAEquipement(
            @Parameter(description = "Identifiant du véhicule") @PathVariable Long idVehicule,
            @Parameter(description = "Identifiant de l'équipement") @PathVariable Long idEquipement) {
        return vehiculeService.affecterVehiculeAEquipement(idVehicule, idEquipement);
    }

    @Operation(summary = "Désaffecter un équipement d'un véhicule")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Équipement désaffecté"),
            @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable"),
            @ApiResponse(responseCode = "409", description = "Équipement non associé au véhicule")})
    @DeleteMapping("/{idVehicule}/equipements/{idEquipement}")
    public VehiculeDTO desaffecterEquipement(@PathVariable Long idVehicule, @PathVariable Long idEquipement) {
        return vehiculeService.desaffecterVehiculeEquipement(idVehicule, idEquipement);
    }

    @Operation(summary = "Affecter un véhicule à une agence")
    @PutMapping("/{idVehicule}/agences/{agenceId}")
    public VehiculeDTO affecterAgence(@PathVariable Long idVehicule, @PathVariable Long agenceId) {
        return vehiculeService.affecterVehiculeAAgence(idVehicule, agenceId);
    }

    @Operation(summary = "Rechercher les véhicules par marque")
    @GetMapping("/recherche/marque")
    public List<VehiculeDTO> rechercherParMarque(@RequestParam String marque) {
        return vehiculeService.rechercherParMarque(marque);
    }

    @Operation(summary = "Rechercher les véhicules dont la marque contient un texte")
    @GetMapping("/recherche/marque-partielle")
    public List<VehiculeDTO> rechercherMarqueContenant(@RequestParam String marque) {
        return vehiculeService.rechercherMarqueContenant(marque);
    }

    @Operation(summary = "Rechercher les véhicules dont le modèle commence par un texte")
    @GetMapping("/recherche/modele-commence-par")
    public List<VehiculeDTO> rechercherModeleCommencantPar(@RequestParam String modele) {
        return vehiculeService.rechercherModeleCommencantPar(modele);
    }

    @Operation(summary = "Rechercher les véhicules par catégorie")
    @GetMapping("/recherche/categorie")
    public List<VehiculeDTO> rechercherParCategorie(@RequestParam CategorieVehicule categorie) {
        return vehiculeService.rechercherParCategorie(categorie);
    }

    @Operation(summary = "Rechercher les véhicules par statut")
    @GetMapping("/recherche/statut")
    public List<VehiculeDTO> rechercherParStatut(@RequestParam StatutVehicule statut) {
        return vehiculeService.rechercherParStatut(statut);
    }

    @Operation(summary = "Rechercher les véhicules au-dessus d'un tarif")
    @GetMapping("/recherche/tarif-superieur")
    public List<VehiculeDTO> rechercherParTarifSuperieur(@RequestParam BigDecimal tarif) {
        return vehiculeService.rechercherParTarifSuperieur(tarif);
    }

    @Operation(summary = "Rechercher les véhicules sous un tarif donné")
    @GetMapping("/recherche/tarif-inferieur")
    public List<VehiculeDTO> rechercherParTarifInferieur(@RequestParam BigDecimal tarif) {
        return vehiculeService.rechercherParTarifInferieur(tarif);
    }

    @Operation(summary = "Rechercher les véhicules à partir d'un tarif donné")
    @GetMapping("/recherche/tarif-superieur-ou-egal")
    public List<VehiculeDTO> rechercherParTarifSuperieurOuEgal(@RequestParam BigDecimal tarif) {
        return vehiculeService.rechercherParTarifSuperieurOuEgal(tarif);
    }

    @Operation(summary = "Rechercher les véhicules par marque et statut")
    @GetMapping("/recherche/marque-statut")
    public List<VehiculeDTO> rechercherParMarqueEtStatut(@RequestParam String marque,
                                                          @RequestParam StatutVehicule statut) {
        return vehiculeService.rechercherParMarqueEtStatut(marque, statut);
    }

    @Operation(summary = "Rechercher les véhicules de plusieurs catégories")
    @GetMapping("/recherche/categories")
    public List<VehiculeDTO> rechercherParCategories(@RequestParam List<CategorieVehicule> categories) {
        return vehiculeService.rechercherParCategories(categories);
    }

    @Operation(summary = "Rechercher par marque et tarif maximal")
    @GetMapping("/recherche/marque-tarif-inferieur")
    public List<VehiculeDTO> rechercherParMarqueEtTarifInferieur(@RequestParam String marque,
                                                                  @RequestParam BigDecimal tarif) {
        return vehiculeService.rechercherParMarqueEtTarifInferieur(marque, tarif);
    }

    @Operation(summary = "Lister les véhicules disponibles par tarif croissant")
    @GetMapping("/recherche/disponibles-tarif-croissant")
    public List<VehiculeDTO> rechercherDisponiblesParTarifCroissant() {
        return vehiculeService.rechercherDisponiblesParTarifCroissant();
    }

    @Operation(summary = "Lister tous les véhicules par tarif décroissant")
    @GetMapping("/recherche/tarif-decroissant")
    public List<VehiculeDTO> rechercherParTarifDecroissant() {
        return vehiculeService.rechercherParTarifDecroissant();
    }

    @Operation(summary = "Lister les véhicules d'une agence (JPQL)")
    @GetMapping("/agence/{agenceId}")
    public List<VehiculeDTO> getVehiculesByAgence(@PathVariable Long agenceId) {
        return vehiculeService.getVehiculesByAgence(agenceId);
    }

    @Operation(summary = "Lister les informations utiles des véhicules d'une agence (projection JPQL)")
    @GetMapping("/agence/{agenceId}/details")
    public List<VehiculeAgenceDTO> getVehiculeDetailsByAgence(@PathVariable Long agenceId) {
        return vehiculeService.getVehiculeDetailsByAgence(agenceId);
    }

    @Operation(summary = "Compter les véhicules d'une agence (JPQL)")
    @GetMapping("/agence/{agenceId}/count")
    public long countVehiculesByAgence(@PathVariable Long agenceId) {
        return vehiculeService.countVehiculesByAgence(agenceId);
    }

    @Operation(summary = "Compter les véhicules par agence (JPQL GROUP BY)")
    @GetMapping("/statistiques/par-agence")
    public List<Object[]> countVehiculesParAgence() {
        return vehiculeService.countVehiculesByAgence();
    }

    @Operation(summary = "Affecter une maintenance à un véhicule",
               description = "Crée une maintenance sur le véhicule identifié par son immatriculation et passe son statut à MAINTENANCE")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Maintenance créée et véhicule mis à jour"),
            @ApiResponse(responseCode = "400", description = "Immatriculation introuvable")})
    @PutMapping("/maintenance")
    public VehiculeDTO affecterMaintenanceAvehicule(
            @Parameter(description = "Description de la maintenance") @RequestParam String description,
            @Parameter(description = "Immatriculation du véhicule") @RequestParam String immatriculation) {
        return vehiculeService.affecterMaintenanceAvehicule(description, immatriculation);
    }
}

