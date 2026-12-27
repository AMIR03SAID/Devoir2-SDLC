package inpt.master.data.ai.modelregistry.dto;

import java.util.List;

public record ListResponse<T>(
        List<T> data,
        long total,
        int page,
        int limit
) {}