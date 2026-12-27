package inpt.master.data.ai.modelregistry.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ModelFull(
        String id,
        String name,
        String description,
        String framework,
        String version,
        String artifactUrl,
        Long downloads,
        List<String> tags,
        LocalDateTime publishDate,
        UserPreview owner
) {}