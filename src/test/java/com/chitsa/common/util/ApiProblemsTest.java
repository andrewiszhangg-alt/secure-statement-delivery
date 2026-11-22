package com.chitsa.common.util;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ApiProblemsTest {

    @Test
    void of_copiesTheStatusAndDetail() {
        var problem = ApiProblems.of(HttpStatus.NOT_FOUND, "Account not found");

        assertThat(problem.getStatus()).isEqualTo(404);
        assertThat(problem.getTitle()).isEqualTo(HttpStatus.NOT_FOUND.getReasonPhrase());
        assertThat(problem.getDetail()).isEqualTo("Account not found");
        assertThat(problem.getProperties()).isNull();
    }

    @Test
    void of_rejectsASuccessStatus() {
        assertThatThrownBy(() -> ApiProblems.of(HttpStatus.OK, "saved"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("status must be an error");
    }

    @Test
    void of_rejectsAMissingStatus() {
        assertThatThrownBy(() -> ApiProblems.of(null, "saved"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("status must be an error");
    }

    @Test
    void of_rejectsABlankDetail() {
        assertThatThrownBy(() -> ApiProblems.of(HttpStatus.BAD_REQUEST, " "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("detail must be present");
    }
}
