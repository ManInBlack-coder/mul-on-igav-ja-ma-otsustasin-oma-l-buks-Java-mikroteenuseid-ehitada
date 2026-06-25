package ee.ministry.parcel.service;

import ee.ministry.parcel.dto.ParcelRequest;
import ee.ministry.parcel.exception.DuplicateCadastralNumberException;
import ee.ministry.parcel.exception.ParcelNotFoundException;
import ee.ministry.parcel.model.Parcel;
import ee.ministry.parcel.repository.ParcelRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ParcelService {

    private final ParcelRepository repository;

    public ParcelService(ParcelRepository repository) {
        this.repository = repository;
    }

    public List<Parcel> findAll() {
        return repository.findAll();
    }

    public Parcel findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ParcelNotFoundException(id));
    }

    public Parcel findByCadastralNumber(String cadastralNumber) {
        return repository.findByCadastralNumber(cadastralNumber)
                .orElseThrow(() -> new ParcelNotFoundException(cadastralNumber));
    }

    public Parcel create(ParcelRequest request) {
        if (repository.existsByCadastralNumber(request.cadastralNumber())) {
            throw new DuplicateCadastralNumberException(request.cadastralNumber());
        }
        Parcel parcel = new Parcel();
        applyRequest(parcel, request);
        return repository.save(parcel);
    }

    public Parcel update(UUID id, ParcelRequest request) {
        Parcel parcel = findById(id);
        repository.findByCadastralNumber(request.cadastralNumber())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateCadastralNumberException(request.cadastralNumber());
                });
        applyRequest(parcel, request);
        return repository.save(parcel);
    }

    public void delete(UUID id) {
        Parcel parcel = findById(id);
        repository.delete(parcel);
    }

    private void applyRequest(Parcel parcel, ParcelRequest request) {
        parcel.setCadastralNumber(request.cadastralNumber());
        parcel.setAreaHectares(request.areaHectares());
        parcel.setLandUseType(request.landUseType());
        parcel.setOwnerApplicantId(request.ownerApplicantId());
        parcel.setMunicipality(request.municipality());
    }
}
