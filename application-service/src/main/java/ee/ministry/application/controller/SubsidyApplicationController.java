package ee.ministry.application.controller;

import ee.ministry.application.dto.ApplicationDetailsResponse;
import ee.ministry.application.dto.ApplicationRequest;
import ee.ministry.application.dto.ApplicationResponse;
import ee.ministry.application.dto.StatusUpdateRequest;
import ee.ministry.application.service.SubsidyApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/applications")
public class SubsidyApplicationController {

    private final SubsidyApplicationService service;

    public SubsidyApplicationController(SubsidyApplicationService service) {
        this.service = service;
    }

    @GetMapping
    public List<ApplicationResponse> findAll() {
        return service.findAll().stream().map(ApplicationResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ApplicationResponse findById(@PathVariable UUID id) {
        return ApplicationResponse.from(service.findById(id));
    }

    @GetMapping("/{id}/details")
    public ApplicationDetailsResponse getDetails(@PathVariable UUID id) {
        return service.getDetails(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse create(@Valid @RequestBody ApplicationRequest request) {
        return ApplicationResponse.from(service.create(request));
    }

    @PatchMapping("/{id}/status")
    public ApplicationResponse updateStatus(@PathVariable UUID id, @Valid @RequestBody StatusUpdateRequest request) {
        return ApplicationResponse.from(service.updateStatus(id, request.status()));
    }
}
