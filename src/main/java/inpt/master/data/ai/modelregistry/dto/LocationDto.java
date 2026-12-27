package inpt.master.data.ai.modelregistry.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LocationDto(
        @Size(min = 5, max = 100) String street,
        @Size(min = 2, max = 30) String city,
        @Size(min = 2, max = 30) String state,
        @Size(min = 2, max = 30) String country,
        @Pattern(regexp = "^[+-]([0-9]|1[0-4]):[0-5][0-9]$") String timezone
) {}
