package inpt.master.data.ai.modelregistry.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;

@JsonIgnoreProperties(ignoreUnknown = false)
public record EvaluationCreateRequest(
        @NotBlank @Pattern(regexp = "^(accuracy|f1|auc|rmse|mae)$") String metric,
        @NotNull @DecimalMin("0.0") Double value,
        @Size(min = 2, max = 100) String datasetName,
        @Size(min = 2, max = 500) String comment,
        @NotNull Long author,
        @NotNull Long model
) {}
