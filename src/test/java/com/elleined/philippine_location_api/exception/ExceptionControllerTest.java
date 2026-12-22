package com.elleined.philippine_location_api.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindException;
import org.springframework.validation.ObjectError;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ExceptionControllerTest {

    private final ExceptionController controller = new ExceptionController();

    @Test
    void handlePhilippineLocationAPIExceptionReturnsBadRequestWithMessage() {
        ResponseEntity<String> response = controller.handlePhilippineLocationAPIException(
                new PhilippineLocationAPIException("Region not found")
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEqualTo("Region not found");
    }

    @Test
    void handleBindExceptionReturnsBadRequestWithErrorMessages() {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "target");
        bindingResult.addError(new ObjectError("target", "Field must not be blank"));
        BindException ex = new BindException(bindingResult);

        ResponseEntity<List<String>> response = controller.handleBindException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).containsExactly("Field must not be blank");
    }

    @Test
    @SuppressWarnings("unchecked")
    void handleConstraintViolationExceptionReturnsBadRequestWithFormattedMessages() {
        ConstraintViolation<Object> violation = mock(ConstraintViolation.class);
        Path path = mock(Path.class);
        when(path.toString()).thenReturn("page");
        when(violation.getPropertyPath()).thenReturn(path);
        when(violation.getMessage()).thenReturn("must be greater than 0");

        ResponseEntity<List<String>> response = controller.handleConstraintViolationException(
                new ConstraintViolationException(Set.of(violation))
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).containsExactly("page: must be greater than 0");
    }
}
