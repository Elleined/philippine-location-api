package com.elleined.philippine_location_api.city;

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
class CityServiceImplTest {

    @Mock
    private CityRepository cityRepository;

    @InjectMocks
    private CityServiceImpl cityService;

    @Test
    void getAllDelegatesToRepository() {
        CityDTO dto = new CityDTO(100L, "Quezon City", 1L, "NCR", 10L, "Metro Manila");
        when(cityRepository.findAll(1L, 10L, "Quezon", 1, 5)).thenReturn(List.of(dto));

        List<CityDTO> result = cityService.getAll(1L, 10L, "Quezon", PageRequest.of(1, 5));

        assertThat(result).containsExactly(dto);
        verify(cityRepository).findAll(1L, 10L, "Quezon", 1, 5);
    }

    @Test
    void getAllWithNullNameDelegatesToRepository() {
        CityDTO dto = new CityDTO(100L, "Quezon City", 1L, "NCR", 10L, "Metro Manila");
        when(cityRepository.findAll(1L, 10L, null, 2, 10)).thenReturn(List.of(dto));

        List<CityDTO> result = cityService.getAll(1L, 10L, null, PageRequest.of(2, 10));

        assertThat(result).containsExactly(dto);
        verify(cityRepository).findAll(1L, 10L, null, 2, 10);
    }

    @Test
    void getAllWhenNoMatchesReturnsEmptyList() {
        when(cityRepository.findAll(999L, 999L, "UNKNOWN", 1, 5)).thenReturn(List.of());

        List<CityDTO> result = cityService.getAll(999L, 999L, "UNKNOWN", PageRequest.of(1, 5));

        assertThat(result).isEmpty();
        verify(cityRepository).findAll(999L, 999L, "UNKNOWN", 1, 5);
    }

    @Test
    void getAllTotalDelegatesToRepository() {
        when(cityRepository.findAllTotal(1L, 10L, "Quezon")).thenReturn(1);

        int total = cityService.getAllTotal(1L, 10L, "Quezon");

        assertThat(total).isEqualTo(1);
        verify(cityRepository).findAllTotal(1L, 10L, "Quezon");
    }

    @Test
    void getAllTotalWhenNoMatchesReturnsZero() {
        when(cityRepository.findAllTotal(999L, 999L, null)).thenReturn(0);

        int total = cityService.getAllTotal(999L, 999L, null);

        assertThat(total).isZero();
        verify(cityRepository).findAllTotal(999L, 999L, null);
    }
}
