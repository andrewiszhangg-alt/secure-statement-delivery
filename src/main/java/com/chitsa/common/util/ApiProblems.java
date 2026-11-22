package com.chitsa.common.util;

import lombok.experimental.UtilityClass;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;

/** Builds the single JSON error document used by the API. */
@UtilityClass
public class ApiProblems {

    /**
     * Returns a problem detail for an error status and a client-safe sentence.
     * Callers choose the sentence. This method never accepts a throwable, a cause, or a path.
     */
    public static ProblemDetail of(HttpStatusCode status, String detail) {
        if (status == null || !(status.is4xxClientError() || status.is5xxServerError())) {
            throw new IllegalArgumentException("status must be an error");
        }
        if (detail == null || detail.isBlank()) {
            throw new IllegalArgumentException("detail must be present");
        }
        return ProblemDetail.forStatusAndDetail(status, detail);
    }
}
