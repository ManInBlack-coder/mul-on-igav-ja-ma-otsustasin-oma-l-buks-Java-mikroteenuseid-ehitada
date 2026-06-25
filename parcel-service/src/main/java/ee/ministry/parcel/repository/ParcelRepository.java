package ee.ministry.parcel.repository;

import ee.ministry.parcel.model.Parcel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ParcelRepository extends JpaRepository<Parcel, UUID> {

    Optional<Parcel> findByCadastralNumber(String cadastralNumber);

    boolean existsByCadastralNumber(String cadastralNumber);
}
