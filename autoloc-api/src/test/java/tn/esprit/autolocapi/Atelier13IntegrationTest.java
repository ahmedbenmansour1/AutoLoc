package tn.esprit.autolocapi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.autolocapi.domain.CategorieVehicule;
import tn.esprit.autolocapi.domain.RoleEmploye;
import tn.esprit.autolocapi.domain.StatutReservation;
import tn.esprit.autolocapi.domain.StatutVehicule;
import tn.esprit.autolocapi.dto.AgenceDTO;
import tn.esprit.autolocapi.dto.ClientDTO;
import tn.esprit.autolocapi.dto.EmployeDTO;
import tn.esprit.autolocapi.dto.EquipementDTO;
import tn.esprit.autolocapi.dto.MaintenanceDTO;
import tn.esprit.autolocapi.dto.ReservationDTO;
import tn.esprit.autolocapi.dto.VehiculeDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class Atelier13IntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Test
    void employeAgence_affectationEtDesaffectationRetournentLesBonsStatuts() throws Exception {
        long agenceId = createAgence("Agence Employe " + UUID.randomUUID());
        long employeId = createEmploye();

        mockMvc.perform(put("/employes/{id}/agence/{agenceId}", employeId, agenceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.agenceId").value(agenceId));
        mockMvc.perform(put("/employes/{id}/agence/{agenceId}", employeId, agenceId))
                .andExpect(status().isConflict());
        mockMvc.perform(delete("/employes/{id}/agence", employeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.agenceId").value(nullValue()));
        mockMvc.perform(delete("/employes/{id}/agence", employeId))
                .andExpect(status().isConflict());
        mockMvc.perform(put("/employes/{id}/agence/{agenceId}", 987654L, agenceId))
                .andExpect(status().isNotFound());
    }

    @Test
    void affectationsVehiculeAgenceEtEquipementGerentLesCasSuccesConflitEtIntrouvable() throws Exception {
        long agenceId = createAgence("Agence Vehicule " + UUID.randomUUID());
        long vehiculeId = createVehicule("Affectation", "120.00", null);
        mockMvc.perform(put("/vehicules/{vehiculeId}/agences/{agenceId}", vehiculeId, agenceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.agenceId").value(agenceId));
        mockMvc.perform(put("/vehicules/{vehiculeId}/agences/{agenceId}", vehiculeId, agenceId))
                .andExpect(status().isConflict());
        mockMvc.perform(put("/vehicules/{vehiculeId}/agences/{agenceId}", 987654L, agenceId))
                .andExpect(status().isNotFound());
        mockMvc.perform(put("/vehicules/{vehiculeId}/agences/{agenceId}", vehiculeId, 987654L))
                .andExpect(status().isNotFound());

        long equipementId = createEquipement("GPS " + UUID.randomUUID());
        mockMvc.perform(put("/vehicules/{vehiculeId}/equipements/{equipementId}", vehiculeId, equipementId))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/vehicules/{vehiculeId}/equipements/{equipementId}", vehiculeId, equipementId))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/vehicules/{vehiculeId}/equipements/{equipementId}", vehiculeId, equipementId))
                .andExpect(status().isConflict());
        mockMvc.perform(delete("/vehicules/{vehiculeId}/equipements/{equipementId}", 987654L, equipementId))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/vehicules/{vehiculeId}/equipements/{equipementId}", vehiculeId, 987654L))
                .andExpect(status().isNotFound());
    }

    @Test
    void recherchesKeywords_marqueTarifEtDisponibilitesTriees() throws Exception {
        String token = UUID.randomUUID().toString().substring(0, 8);
        String marque = "Atelier13-" + token;
        createVehicule(marque, "Voyage-Premier", "120.00", null, CategorieVehicule.SUV,
                StatutVehicule.DISPONIBLE);
        createVehicule(marque, "Voyage-Second", "70.00", null, CategorieVehicule.BERLINE,
                StatutVehicule.DISPONIBLE);
        createVehicule(marque, "Autre-Troisieme", "49.00", null, CategorieVehicule.SUV,
                StatutVehicule.LOUE);

        mockMvc.perform(get("/vehicules/recherche/marque").param("marque", marque.toLowerCase()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].marque").value(marque))
                .andExpect(jsonPath("$[1].marque").value(marque));
        mockMvc.perform(get("/vehicules/recherche/marque-partielle").param("marque", token.substring(0, 4)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].marque").value(marque));
        mockMvc.perform(get("/vehicules/recherche/modele-commence-par").param("modele", "Voyage-"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[?(@.modele == 'Voyage-Second')]").exists());
        mockMvc.perform(get("/vehicules/recherche/tarif-superieur").param("tarif", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.marque == '" + marque + "')]").exists());
        mockMvc.perform(get("/vehicules/recherche/tarif-inferieur").param("tarif", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.marque == '" + marque + "')]").exists());
        mockMvc.perform(get("/vehicules/recherche/tarif-superieur-ou-egal").param("tarif", "80"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.marque == '" + marque + "')]").exists());
        mockMvc.perform(get("/vehicules/recherche/marque-statut").param("marque", marque)
                        .param("statut", "DISPONIBLE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[1].statut").value("DISPONIBLE"));
        mockMvc.perform(get("/vehicules/recherche/categories").param("categories", "SUV", "BERLINE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
        mockMvc.perform(get("/vehicules/recherche/marque-tarif-inferieur").param("marque", marque)
                        .param("tarif", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tarifJournalier").value(closeTo(70.0, 0.001)));
        mockMvc.perform(get("/vehicules/recherche/disponibles-tarif-croissant"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tarifJournalier").value(closeTo(70.0, 0.001)));
        mockMvc.perform(get("/vehicules/recherche/tarif-decroissant"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.marque == '" + marque + "')]").exists());

        String nomAgence = "Agence-" + token + "-Fin";
        createAgence(nomAgence);
        mockMvc.perform(get("/agences/recherche/nom-se-termine-par").param("suffixe", "-Fin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.nom == '" + nomAgence + "')]").exists());

        MaintenanceDTO maintenance = MaintenanceDTO.builder().dateDebut(LocalDate.of(2026, 6, 1))
                .dateFin(LocalDate.of(2026, 6, 5)).description("Révision " + token).build();
        mockMvc.perform(post("/maintenances").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(maintenance)))
                .andExpect(status().isCreated());
        mockMvc.perform(get("/maintenances/recherche/date-fin-entre")
                        .param("debut", "2026-06-04").param("fin", "2026-06-06"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].description").value("Révision " + token));
    }

    @Test
    void requetesJpql_listesEtComptagesIncluentLesAgencesVides() throws Exception {
        long agenceVideId = createAgence("Agence Vide " + UUID.randomUUID());
        mockMvc.perform(get("/vehicules/agence/{id}", agenceVideId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        mockMvc.perform(get("/vehicules/agence/{id}/count", agenceVideId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(0));
        mockMvc.perform(get("/vehicules/statistiques/par-agence"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@[0] == %d && @[1] == 0)]", agenceVideId).exists());

        long agenceId = createAgence("Agence JPQL " + UUID.randomUUID());
        long vehiculeId = createVehicule("JPQL", "95.00", agenceId);
        mockMvc.perform(get("/vehicules/agence/{id}", agenceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idVehicule").value(vehiculeId));
        mockMvc.perform(get("/vehicules/agence/{id}/details", agenceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].marque").value("JPQL"))
                .andExpect(jsonPath("$[0].modele").value("Test"));
        mockMvc.perform(get("/vehicules/agence/{id}/count", agenceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(1));
        mockMvc.perform(get("/vehicules/statistiques/par-agence"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@[0] == %d)]", agenceId).exists());

        long clientId = createClient();
        ReservationDTO reservation = ReservationDTO.builder()
                .dateDebut(LocalDate.of(2026, 7, 1))
                .dateFin(LocalDate.of(2026, 7, 3))
                .statut(StatutReservation.CONFIRMEE)
                .clientId(clientId)
                .vehiculeId(vehiculeId)
                .build();
        JsonNode reservationNode = objectMapper.readTree(mockMvc.perform(post("/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reservation)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());

        mockMvc.perform(get("/reservations/client/{id}", clientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idReservation").value(reservationNode.get("idReservation").asLong()));
        mockMvc.perform(get("/reservations/client/{id}/count", clientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(1));
        mockMvc.perform(get("/reservations/statistiques/par-client"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@[0] == %d)]", clientId).exists());
        mockMvc.perform(get("/reservations/recherche/date-debut-apres").param("date", "2026-06-15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].clientId").value(clientId));
        mockMvc.perform(get("/reservations/recherche/date-fin-avant").param("date", "2026-07-05"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].clientId").value(clientId));
    }

    private long createAgence(String nom) throws Exception {
        AgenceDTO dto = AgenceDTO.builder().nom(nom).ville("Tunis").adresse("Rue de test")
                .telephone("+21671123456").build();
        String response = mockMvc.perform(post("/agences").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("idAgence").asLong();
    }

    private long createEmploye() throws Exception {
        EmployeDTO dto = EmployeDTO.builder().nom("Test").prenom("Employe")
                .role(RoleEmploye.AGENT).build();
        String response = mockMvc.perform(post("/employes").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("idEmploye").asLong();
    }

    private long createVehicule(String marque, String tarif, Long agenceId) throws Exception {
        return createVehicule(marque, "Test", tarif, agenceId, CategorieVehicule.BERLINE,
                StatutVehicule.DISPONIBLE);
    }

    private long createVehicule(String marque, String modele, String tarif, Long agenceId,
                                CategorieVehicule categorie, StatutVehicule statut) throws Exception {
        VehiculeDTO dto = VehiculeDTO.builder()
                .immatriculation("T13-" + UUID.randomUUID().toString().substring(0, 8))
                .marque(marque).modele(modele).categorie(categorie)
                .tarifJournalier(new BigDecimal(tarif)).statut(statut)
                .agenceId(agenceId).build();
        String response = mockMvc.perform(post("/vehicules").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("idVehicule").asLong();
    }

    private long createEquipement(String libelle) throws Exception {
        EquipementDTO dto = EquipementDTO.builder().libelle(libelle).build();
        String response = mockMvc.perform(post("/equipements").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("idEquipement").asLong();
    }

    private long createClient() throws Exception {
        String token = UUID.randomUUID().toString().substring(0, 8);
        ClientDTO dto = ClientDTO.builder().nom("Client").prenom("Test")
                .email(token + "@example.test").telephone("+21698765432")
                .numPermis("T13-" + token).dateInscription(LocalDate.of(2026, 1, 1)).build();
        String response = mockMvc.perform(post("/clients").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("idClient").asLong();
    }
}
