package inpt.master.data.ai.modelregistry.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = false)
public record ModelCreateRequest(
        @NotBlank @Size(min = 3, max = 50) String name,
        @Size(min = 6, max = 1000) String description,
        @NotBlank @Pattern(regexp = "^(pytorch|tensorflow|sklearn|xgboost|other)$") String framework,
        @NotBlank @Pattern(regexp = "^\\d+(\\.\\d+)*$") String version,
        @URL @Size(min = 6, max = 200) String artifactUrl,
        @Min(0) Long downloads,
        List<@NotBlank String> tags,
        @NotNull Long owner
) {}
