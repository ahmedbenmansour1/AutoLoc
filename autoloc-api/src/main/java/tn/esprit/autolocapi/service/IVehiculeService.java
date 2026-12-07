package tn.esprit.autolocapi.service;

import tn.esprit.autolocapi.dto.VehiculeDTO;
import tn.esprit.autolocapi.dto.VehiculeAgenceDTO;
import tn.esprit.autolocapi.domain.CategorieVehicule;
import tn.esprit.autolocapi.domain.StatutVehicule;

import java.math.BigDecimal;
import java.util.List;

public interface IVehiculeService {
    VehiculeDTO create(VehiculeDTO vehiculeDTO);
    VehiculeDTO findById(Long id);
    List<VehiculeDTO> findAll();
    VehiculeDTO update(Long id, VehiculeDTO vehiculeDTO);
    void deleteById(Long id);

    // --- Services d'affectation ---

    /** Ajoute un équipement à la liste des équipements d'un véhicule */
    VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement);
    VehiculeDTO desaffecterVehiculeEquipement(Long idVehicule, Long idEquipement);
    VehiculeDTO affecterVehiculeAAgence(Long vehiculeId, Long agenceId);
    List<VehiculeDTO> rechercherParMarque(String marque);
    List<VehiculeDTO> rechercherMarqueContenant(String marque);
    List<VehiculeDTO> rechercherModeleCommencantPar(String modele);
    List<VehiculeDTO> rechercherParCategorie(CategorieVehicule categorie);
    List<VehiculeDTO> rechercherParStatut(StatutVehicule statut);
    List<VehiculeDTO> rechercherParTarifSuperieur(BigDecimal tarif);
    List<VehiculeDTO> rechercherParTarifInferieur(BigDecimal tarif);
    List<VehiculeDTO> rechercherParTarifSuperieurOuEgal(BigDecimal tarif);
    List<VehiculeDTO> rechercherParMarqueEtStatut(String marque, StatutVehicule statut);
    List<VehiculeDTO> rechercherParCategories(List<CategorieVehicule> categories);
    List<VehiculeDTO> rechercherParMarqueEtTarifInferieur(String marque, BigDecimal tarif);
    List<VehiculeDTO> rechercherDisponiblesParTarifCroissant();
    List<VehiculeDTO> rechercherParTarifDecroissant();
    List<VehiculeDTO> getVehiculesByAgence(Long agenceId);
    List<VehiculeAgenceDTO> getVehiculeDetailsByAgence(Long agenceId);
    long countVehiculesByAgence(Long agenceId);
    List<Object[]> countVehiculesByAgence();

    /** Crée une maintenance pour un véhicule identifié par son immatriculation et passe son statut à MAINTENANCE */
    VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation);
}
