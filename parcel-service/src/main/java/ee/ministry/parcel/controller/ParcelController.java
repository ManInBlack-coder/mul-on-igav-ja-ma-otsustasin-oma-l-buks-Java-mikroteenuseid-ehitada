package ee.ministry.parcel.controller;

import ee.ministry.parcel.dto.ParcelRequest;
import ee.ministry.parcel.dto.ParcelResponse;
import ee.ministry.parcel.service.ParcelService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/parcels")
public class ParcelController {

    private final ParcelService service;

    public ParcelController(ParcelService service) {
        this.service = service;
    }

    @GetMapping
    public List<ParcelResponse> findAll() {
        return service.findAll().stream().map(ParcelResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ParcelResponse findById(@PathVariable UUID id) {
        return ParcelResponse.from(service.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ParcelResponse create(@Valid @RequestBody ParcelRequest request) {
        return ParcelResponse.from(service.create(request));
    }

    @PutMapping("/{id}")
    public ParcelResponse update(@PathVariable UUID id, @Valid @RequestBody ParcelRequest request) {
        return ParcelResponse.from(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
