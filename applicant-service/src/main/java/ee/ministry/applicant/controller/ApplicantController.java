package ee.ministry.applicant.controller;

import ee.ministry.applicant.dto.ApplicantRequest;
import ee.ministry.applicant.dto.ApplicantResponse;
import ee.ministry.applicant.service.ApplicantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/applicants")
public class ApplicantController {

    private final ApplicantService service;

    public ApplicantController(ApplicantService service) {
        this.service = service;
    }

    @GetMapping
    public List<ApplicantResponse> findAll() {
        return service.findAll().stream().map(ApplicantResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ApplicantResponse findById(@PathVariable UUID id) {
        return ApplicantResponse.from(service.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicantResponse create(@Valid @RequestBody ApplicantRequest request) {
        return ApplicantResponse.from(service.create(request));
    }

    @PutMapping("/{id}")
    public ApplicantResponse update(@PathVariable UUID id, @Valid @RequestBody ApplicantRequest request) {
        return ApplicantResponse.from(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
