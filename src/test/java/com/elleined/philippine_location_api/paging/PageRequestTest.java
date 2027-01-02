package com.elleined.philippine_location_api.paging;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PageRequestTest {

    @Test
    void ofValidValuesCreatesPageRequest() {
        PageRequest request = PageRequest.of(2, 10);

        assertThat(request.page()).isEqualTo(2);
        assertThat(request.size()).isEqualTo(10);
    }

    @Test
    void ofMinimumValidValuesCreatesPageRequest() {
        PageRequest request = PageRequest.of(1, 1);

        assertThat(request.page()).isEqualTo(1);
        assertThat(request.size()).isEqualTo(1);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -100})
    void ofNonPositivePageThrowsException(int invalidPage) {
        assertThatThrownBy(() -> PageRequest.of(invalidPage, 5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Page number must be greater than zero");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -10})
    void ofNonPositiveSizeThrowsException(int invalidSize) {
        assertThatThrownBy(() -> PageRequest.of(1, invalidSize))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Page size must be greater than zero");
    }

    @Test
    void ofSizeExceedingMaxSizeThrowsException() {
        assertThatThrownBy(() -> PageRequest.of(1, PageRequest.MAX_SIZE + 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Page size must not exceed " + PageRequest.MAX_SIZE);
    }
}
