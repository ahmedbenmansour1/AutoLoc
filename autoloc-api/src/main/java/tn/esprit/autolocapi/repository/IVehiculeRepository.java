package tn.esprit.autolocapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autolocapi.domain.CategorieVehicule;
import tn.esprit.autolocapi.domain.StatutVehicule;
import tn.esprit.autolocapi.domain.Vehicule;
import tn.esprit.autolocapi.dto.VehiculeAgenceDTO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    Optional<Vehicule> findByImmatriculationIgnoreCase(String immatriculation);

    List<Vehicule> findByMarqueIgnoreCase(String marque);

    List<Vehicule> findByMarqueContainingIgnoreCase(String marque);

    List<Vehicule> findByModeleStartingWithIgnoreCase(String modele);

    List<Vehicule> findByCategorie(CategorieVehicule categorie);

    List<Vehicule> findByStatut(StatutVehicule statut);

    List<Vehicule> findByTarifJournalierGreaterThan(BigDecimal tarif);

    List<Vehicule> findByTarifJournalierLessThan(BigDecimal tarif);

    List<Vehicule> findByTarifJournalierGreaterThanEqual(BigDecimal tarif);

    List<Vehicule> findByMarqueIgnoreCaseAndStatut(String marque, StatutVehicule statut);

    List<Vehicule> findByCategorieIn(List<CategorieVehicule> categories);

    List<Vehicule> findByMarqueIgnoreCaseAndTarifJournalierLessThan(String marque, BigDecimal tarif);

    List<Vehicule> findByStatutOrderByTarifJournalierAsc(StatutVehicule statut);

    List<Vehicule> findAllByOrderByTarifJournalierDesc();

    @Query("select v from Vehicule v where v.agence.idAgence = :agenceId")
    List<Vehicule> getVehiculesByAgence(@Param("agenceId") Long agenceId);

    @Query("select new tn.esprit.autolocapi.dto.VehiculeAgenceDTO(v.marque, v.modele, v.tarifJournalier) " +
            "from Vehicule v where v.agence.idAgence = :agenceId order by v.tarifJournalier asc")
    List<VehiculeAgenceDTO> getVehiculeDetailsByAgence(@Param("agenceId") Long agenceId);

    @Query("select count(v) from Vehicule v where v.agence.idAgence = :agenceId")
    long countVehiculesByAgence(@Param("agenceId") Long agenceId);

    @Query("select a.idAgence, count(v) from Agence a left join a.vehicules v group by a.idAgence")
    List<Object[]> countVehiculesByAgence();
}
