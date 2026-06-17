package ee.ministry.applicant.service;

import ee.ministry.applicant.dto.ApplicantRequest;
import ee.ministry.applicant.exception.ApplicantNotFoundException;
import ee.ministry.applicant.exception.DuplicateRegistryCodeException;
import ee.ministry.applicant.model.Applicant;
import ee.ministry.applicant.repository.ApplicantRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ApplicantService {

    private final ApplicantRepository repository;

    public ApplicantService(ApplicantRepository repository) {
        this.repository = repository;
    }

    public List<Applicant> findAll() {
        return repository.findAll();
    }

    public Applicant findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ApplicantNotFoundException(id));
    }

    public Applicant create(ApplicantRequest request) {
        if (repository.existsByRegistryCode(request.registryCode())) {
            throw new DuplicateRegistryCodeException(request.registryCode());
        }
        Applicant applicant = new Applicant();
        applyRequest(applicant, request);
        return repository.save(applicant);
    }

    public Applicant update(UUID id, ApplicantRequest request) {
        Applicant applicant = findById(id);
        repository.findByRegistryCode(request.registryCode())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateRegistryCodeException(request.registryCode());
                });
        applyRequest(applicant, request);
        return repository.save(applicant);
    }

    public void delete(UUID id) {
        Applicant applicant = findById(id);
        repository.delete(applicant);
    }

    private void applyRequest(Applicant applicant, ApplicantRequest request) {
        applicant.setRegistryCode(request.registryCode());
        applicant.setName(request.name());
        applicant.setType(request.type());
        applicant.setEmail(request.email());
        applicant.setPhone(request.phone());
        applicant.setAddress(request.address());
    }
}
