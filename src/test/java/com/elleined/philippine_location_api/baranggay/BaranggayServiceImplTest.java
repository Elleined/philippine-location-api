package com.elleined.philippine_location_api.baranggay;

import com.elleined.philippine_location_api.paging.PageRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BaranggayServiceImplTest {

    @Mock
    private BaranggayRepository baranggayRepository;

    @InjectMocks
    private BaranggayServiceImpl baranggayService;

    @Test
    void getAllDelegatesToRepository() {
        BaranggayDTO dto = new BaranggayDTO(1000L, "Batasan Hills", 1L, "NCR", 10L, "Metro Manila", 100L, "Quezon City");
        when(baranggayRepository.findAll(1L, 10L, 100L, "Batasan", 1, 5)).thenReturn(List.of(dto));

        List<BaranggayDTO> result = baranggayService.getAll(1L, 10L, 100L, "Batasan", PageRequest.of(1, 5));

        assertThat(result).containsExactly(dto);
        verify(baranggayRepository).findAll(1L, 10L, 100L, "Batasan", 1, 5);
    }

    @Test
    void getAllWithNullNameDelegatesToRepository() {
        BaranggayDTO dto = new BaranggayDTO(1000L, "Batasan Hills", 1L, "NCR", 10L, "Metro Manila", 100L, "Quezon City");
        when(baranggayRepository.findAll(1L, 10L, 100L, null, 2, 10)).thenReturn(List.of(dto));

        List<BaranggayDTO> result = baranggayService.getAll(1L, 10L, 100L, null, PageRequest.of(2, 10));

        assertThat(result).containsExactly(dto);
        verify(baranggayRepository).findAll(1L, 10L, 100L, null, 2, 10);
    }

    @Test
    void getAllWhenNoMatchesReturnsEmptyList() {
        when(baranggayRepository.findAll(999L, 999L, 999L, "UNKNOWN", 1, 5)).thenReturn(List.of());

        List<BaranggayDTO> result = baranggayService.getAll(999L, 999L, 999L, "UNKNOWN", PageRequest.of(1, 5));

        assertThat(result).isEmpty();
        verify(baranggayRepository).findAll(999L, 999L, 999L, "UNKNOWN", 1, 5);
    }

    @Test
    void getAllTotalDelegatesToRepository() {
        when(baranggayRepository.findAllTotal(1L, 10L, 100L, "Batasan")).thenReturn(1);

        int total = baranggayService.getAllTotal(1L, 10L, 100L, "Batasan");

        assertThat(total).isEqualTo(1);
        verify(baranggayRepository).findAllTotal(1L, 10L, 100L, "Batasan");
    }

    @Test
    void getAllTotalWhenNoMatchesReturnsZero() {
        when(baranggayRepository.findAllTotal(999L, 999L, 999L, null)).thenReturn(0);

        int total = baranggayService.getAllTotal(999L, 999L, 999L, null);

        assertThat(total).isZero();
        verify(baranggayRepository).findAllTotal(999L, 999L, 999L, null);
    }
}
