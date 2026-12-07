package tn.esprit.autolocapi.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autolocapi.domain.Employe;
import tn.esprit.autolocapi.dto.EmployeDTO;
import tn.esprit.autolocapi.exception.ResourceNotFoundException;
import tn.esprit.autolocapi.mapper.EmployeMapper;
import tn.esprit.autolocapi.repository.IAgenceRepository;
import tn.esprit.autolocapi.repository.IEmployeRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeServiceImpl implements IEmployeService {

    private final IEmployeRepository employeRepository;
    private final IAgenceRepository agenceRepository;
    private final EmployeMapper employeMapper;

    @Override
    public EmployeDTO create(EmployeDTO employeDTO) {
        if (employeDTO.getIdEmploye() != null) {
            throw new IllegalArgumentException("Un nouvel employé ne doit pas avoir d'identifiant");
        }
        Employe employe = employeMapper.toEntity(employeDTO);
        if (employeDTO.getAgenceId() != null) {
            employe.setAgence(agenceRepository.findById(employeDTO.getAgenceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Agence", employeDTO.getAgenceId())));
        }
        Employe saved = employeRepository.save(employe);
        return employeMapper.toDto(saved);
    }

    @Override
    public EmployeDTO findById(Long id) {
        Employe employe = employeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employe", id));
        return employeMapper.toDto(employe);
    }

    @Override
    public List<EmployeDTO> findAll() {
        return employeMapper.toDtoList(employeRepository.findAll());
    }

    @Override
    public EmployeDTO update(Long id, EmployeDTO employeDTO) {
        Employe existant = employeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employe", id));
        existant.setNom(employeDTO.getNom());
        existant.setPrenom(employeDTO.getPrenom());
        existant.setRole(employeDTO.getRole());
        if (employeDTO.getAgenceId() != null) {
            existant.setAgence(agenceRepository.findById(employeDTO.getAgenceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Agence", employeDTO.getAgenceId())));
        }
        return employeMapper.toDto(employeRepository.save(existant));
    }

    @Override
    public void deleteById(Long id) {
        if (!employeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employe", id);
        }
        employeRepository.deleteById(id);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public EmployeDTO affecterEmployeAAgence(Long employeId, Long agenceId) {
        Employe employe = employeRepository.findById(employeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employe", employeId));
        if (employe.getAgence() != null) {
            throw new IllegalStateException("L'employé est déjà affecté à une agence");
        }
        employe.setAgence(agenceRepository.findById(agenceId)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", agenceId)));
        return employeMapper.toDto(employeRepository.save(employe));
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public EmployeDTO desaffecterEmployeAgence(Long employeId) {
        Employe employe = employeRepository.findById(employeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employe", employeId));
        if (employe.getAgence() == null) {
            throw new IllegalStateException("L'employé n'est affecté à aucune agence");
        }
        employe.setAgence(null);
        return employeMapper.toDto(employeRepository.save(employe));
    }

}
