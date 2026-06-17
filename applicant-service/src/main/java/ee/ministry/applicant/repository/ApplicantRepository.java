package ee.ministry.applicant.repository;

import ee.ministry.applicant.model.Applicant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ApplicantRepository extends JpaRepository<Applicant, UUID> {

    Optional<Applicant> findByRegistryCode(String registryCode);

    boolean existsByRegistryCode(String registryCode);
}
