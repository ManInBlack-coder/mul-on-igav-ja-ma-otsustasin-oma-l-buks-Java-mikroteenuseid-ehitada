package ee.ministry.application.client;

import java.util.UUID;

public record ApplicantDto(
        UUID id,
        String registryCode,
        String name,
        String type,
        String email,
        String phone,
        String address,
        String createdAt
) {
}
