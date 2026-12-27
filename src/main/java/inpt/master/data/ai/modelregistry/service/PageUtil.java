package inpt.master.data.ai.modelregistry.service;

import inpt.master.data.ai.modelregistry.exception.ApiException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;

final class PageUtil {
    private PageUtil() {}

    /** page >= 0 et 1 <= limit <= 100, sinon PARAMS_NOT_VALID. Le tri est dans le nom des méthodes des repositories. */
    static Pageable of(int page, int limit) {
        if (page < 0 || limit < 1 || limit > 100) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "PARAMS_NOT_VALID",
                    "page must be >= 0 and limit between 1 and 100");
        }
        return PageRequest.of(page, limit);
    }
}
