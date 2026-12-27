package inpt.master.data.ai.modelregistry.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;
import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = false)
public record UserCreateRequest(
        @Pattern(regexp = "^(mr|miss|dr)?$") String title,
        @NotBlank @Size(min = 2, max = 50) String firstName,
        @NotBlank @Size(min = 2, max = 50) String lastName,
        @NotBlank @Email String email,
        @Size(min = 2, max = 100) String organization,
        LocalDate dateOfBirth,
        String phone,
        @URL String picture,
        @Valid LocationDto location
) {}
