package ee.ministry.application.repository;

import ee.ministry.application.model.SubsidyApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SubsidyApplicationRepository extends JpaRepository<SubsidyApplication, UUID> {
}
