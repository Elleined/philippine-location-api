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
    void handlePhilippineLocationAPIExceptionWithNullMessageReturnsBadRequest() {
        ResponseEntity<String> response = controller.handlePhilippineLocationAPIException(
                new PhilippineLocationAPIException(null)
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNull();
    }

    @Test
    void handleBindExceptionReturnsBadRequestWithErrorMessages() {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "target");
        bindingResult.addError(new ObjectError("target", "Field must not be blank"));
        bindingResult.addError(new ObjectError("target", "Size must be positive"));
        BindException ex = new BindException(bindingResult);

        ResponseEntity<List<String>> response = controller.handleBindException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).containsExactlyInAnyOrder("Field must not be blank", "Size must be positive");
    }

    @Test
    void handleBindExceptionWithNoErrorsReturnsEmptyList() {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "target");
        BindException ex = new BindException(bindingResult);

        ResponseEntity<List<String>> response = controller.handleBindException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEmpty();
    }

    @Test
    @SuppressWarnings("unchecked")
    void handleConstraintViolationExceptionReturnsBadRequestWithFormattedMessages() {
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

        ResponseEntity<List<String>> response = controller.handleConstraintViolationException(
                new ConstraintViolationException(Set.of(violation1, violation2))
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).containsExactlyInAnyOrder(
                "page: must be greater than 0",
                "size: must not be null"
        );
    }

    @Test
    void handleConstraintViolationExceptionWithEmptySetReturnsEmptyList() {
        ResponseEntity<List<String>> response = controller.handleConstraintViolationException(
                new ConstraintViolationException(Set.of())
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEmpty();
    }
}
