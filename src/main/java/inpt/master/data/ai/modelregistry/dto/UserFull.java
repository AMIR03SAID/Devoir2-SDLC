package inpt.master.data.ai.modelregistry.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record UserFull(
        String id,
        String title,
        String firstName,
        String lastName,
        String email,
        String organization,
        LocalDate dateOfBirth,
        LocalDateTime registerDate,
        String phone,
        String picture,
        LocationDto location
) {}