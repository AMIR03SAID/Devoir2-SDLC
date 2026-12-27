package inpt.master.data.ai.modelregistry.dto;

import java.time.LocalDateTime;

public record EvaluationResponse(
        String id,
        String metric,
        Double value,
        String datasetName,
        String comment,
        UserPreview author,
        String model,
        LocalDateTime publishDate
) {}