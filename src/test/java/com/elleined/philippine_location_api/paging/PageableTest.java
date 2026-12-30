package com.elleined.philippine_location_api.paging;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PageableTest {

    @Test
    void firstPageWithMoreElementsHasNextAndNoPrevious() {
        Pageable<String> pageable = Pageable.of(List.of("a", "b"), PageRequest.of(1, 2), 5);

        assertThat(pageable.getTotalPages()).isEqualTo(3);
        assertThat(pageable.hasNextPage()).isTrue();
        assertThat(pageable.hasPreviousPage()).isFalse();
        assertThat(pageable.getNextPage()).isEqualTo(2);
        assertThat(pageable.getPreviousPage()).isNull();
    }

    @Test
    void middlePageHasBothNextAndPrevious() {
        Pageable<String> pageable = Pageable.of(List.of("c", "d"), PageRequest.of(2, 2), 5);

        assertThat(pageable.getTotalPages()).isEqualTo(3);
        assertThat(pageable.hasNextPage()).isTrue();
        assertThat(pageable.hasPreviousPage()).isTrue();
        assertThat(pageable.getNextPage()).isEqualTo(3);
        assertThat(pageable.getPreviousPage()).isEqualTo(1);
    }

    @Test
    void lastPageHasPreviousAndNoNext() {
        Pageable<String> pageable = Pageable.of(List.of("e"), PageRequest.of(3, 2), 5);

        assertThat(pageable.getTotalPages()).isEqualTo(3);
        assertThat(pageable.hasNextPage()).isFalse();
        assertThat(pageable.hasPreviousPage()).isTrue();
        assertThat(pageable.getNextPage()).isNull();
        assertThat(pageable.getPreviousPage()).isEqualTo(2);
    }

    @Test
    void exactDivisionCalculatesExactTotalPages() {
        Pageable<String> pageable = Pageable.of(List.of("a", "b"), PageRequest.of(2, 2), 4);

        assertThat(pageable.getTotalPages()).isEqualTo(2);
        assertThat(pageable.hasNextPage()).isFalse();
        assertThat(pageable.hasPreviousPage()).isTrue();
        assertThat(pageable.getNextPage()).isNull();
        assertThat(pageable.getPreviousPage()).isEqualTo(1);
    }

    @Test
    void singleItemOnSinglePageHasNoNavigation() {
        Pageable<String> pageable = Pageable.of(List.of("only"), PageRequest.of(1, 5), 1);

        assertThat(pageable.getTotalPages()).isEqualTo(1);
        assertThat(pageable.hasNextPage()).isFalse();
        assertThat(pageable.hasPreviousPage()).isFalse();
        assertThat(pageable.getNextPage()).isNull();
        assertThat(pageable.getPreviousPage()).isNull();
    }

    @Test
    void emptyResultHasZeroPagesAndNoNavigation() {
        Pageable<String> pageable = Pageable.of(List.of(), PageRequest.of(1, 5), 0);

        assertThat(pageable.getTotalPages()).isZero();
        assertThat(pageable.hasNextPage()).isFalse();
        assertThat(pageable.hasPreviousPage()).isFalse();
        assertThat(pageable.getNextPage()).isNull();
        assertThat(pageable.getPreviousPage()).isNull();
    }

    @Test
    void pageBeyondTotalPagesHasPreviousAndNoNext() {
        Pageable<String> pageable = Pageable.of(List.of(), PageRequest.of(5, 2), 4);

        assertThat(pageable.getTotalPages()).isEqualTo(2);
        assertThat(pageable.hasNextPage()).isFalse();
        assertThat(pageable.hasPreviousPage()).isTrue();
        assertThat(pageable.getNextPage()).isNull();
        assertThat(pageable.getPreviousPage()).isEqualTo(4);
    }

    @Test
    void largeTotalElementsDoesNotOverflowTotalPages() {
        Pageable<String> pageable = Pageable.of(List.of(), PageRequest.of(1, 2), Integer.MAX_VALUE);

        assertThat(pageable.getTotalPages()).isEqualTo(1_073_741_824);
    }
}
