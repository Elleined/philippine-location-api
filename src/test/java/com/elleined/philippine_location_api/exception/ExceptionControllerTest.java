package com.elleined.philippine_location_api.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindException;
import org.springframework.validation.ObjectError;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ExceptionControllerTest {

    private final ExceptionController controller = new ExceptionController();

    @Test
    void handleBadRequestForIllegalArgumentExceptionReturnsProblemDetailWithMessage() {
        ProblemDetail response = controller.handleBadRequest(
                new IllegalArgumentException("Page number must be greater than zero")
        );

        assertThat(response.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(response.getDetail()).isEqualTo("Page number must be greater than zero");
    }

    @Test
    void handleBadRequestForIllegalArgumentExceptionWithNullMessageReturnsBadRequest() {
        ProblemDetail response = controller.handleBadRequest(
                new IllegalArgumentException((String) null)
        );

        assertThat(response.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(response.getDetail()).isNull();
    }

    @Test
    void handleBadRequestForBindExceptionReturnsProblemDetailWithErrorMessages() {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "target");
        bindingResult.addError(new ObjectError("target", "Field must not be blank"));
        bindingResult.addError(new ObjectError("target", "Size must be positive"));
        BindException ex = new BindException(bindingResult);

        ProblemDetail response = controller.handleBadRequest(ex);

        assertThat(response.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(response.getDetail()).contains("Field must not be blank", "Size must be positive");
    }

    @Test
    void handleBadRequestForBindExceptionWithNoErrorsReturnsEmptyDetail() {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "target");
        BindException ex = new BindException(bindingResult);

        ProblemDetail response = controller.handleBadRequest(ex);

        assertThat(response.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(response.getDetail()).isEmpty();
    }

    @Test
    @SuppressWarnings("unchecked")
    void handleBadRequestForConstraintViolationExceptionReturnsProblemDetailWithFormattedMessages() {
        ConstraintViolation<Object> violation1 = mock(ConstraintViolation.class);
        Path path1 = mock(Path.class);
        when(path1.toString()).thenReturn("page");
        when(violation1.getPropertyPath()).thenReturn(path1);
        when(violation1.getMessage()).thenReturn("must be greater than 0");

        ConstraintViolation<Object> violation2 = mock(ConstraintViolation.class);
        Path path2 = mock(Path.class);
        when(path2.toString()).thenReturn("size");
        when(violation2.getPropertyPath()).thenReturn(path2);
        when(violation2.getMessage()).thenReturn("must not be null");

        ProblemDetail response = controller.handleBadRequest(
                new ConstraintViolationException(Set.of(violation1, violation2))
        );

        assertThat(response.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(response.getDetail()).contains("page: must be greater than 0", "size: must not be null");
    }

    @Test
    void handleBadRequestForConstraintViolationExceptionWithEmptySetReturnsEmptyDetail() {
        ProblemDetail response = controller.handleBadRequest(
                new ConstraintViolationException(Set.of())
        );

        assertThat(response.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(response.getDetail()).isEmpty();
    }
}
