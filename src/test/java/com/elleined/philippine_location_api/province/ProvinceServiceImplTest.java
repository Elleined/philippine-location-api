package com.elleined.philippine_location_api.province;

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
class ProvinceServiceImplTest {

    @Mock
    private ProvinceRepository provinceRepository;

    @InjectMocks
    private ProvinceServiceImpl provinceService;

    @Test
    void getAllDelegatesToRepository() {
        ProvinceDTO dto = new ProvinceDTO(10L, "Metro Manila", 1L, "NCR");
        when(provinceRepository.findAll(1L, "Metro", 1, 5)).thenReturn(List.of(dto));

        List<ProvinceDTO> result = provinceService.getAll(1L, "Metro", PageRequest.of(1, 5));

        assertThat(result).containsExactly(dto);
        verify(provinceRepository).findAll(1L, "Metro", 1, 5);
    }

    @Test
    void getAllWithNullNameDelegatesToRepository() {
        ProvinceDTO dto = new ProvinceDTO(10L, "Metro Manila", 1L, "NCR");
        when(provinceRepository.findAll(1L, null, 2, 10)).thenReturn(List.of(dto));

        List<ProvinceDTO> result = provinceService.getAll(1L, null, PageRequest.of(2, 10));

        assertThat(result).containsExactly(dto);
        verify(provinceRepository).findAll(1L, null, 2, 10);
    }

    @Test
    void getAllWhenNoMatchesReturnsEmptyList() {
        when(provinceRepository.findAll(999L, "UNKNOWN", 1, 5)).thenReturn(List.of());

        List<ProvinceDTO> result = provinceService.getAll(999L, "UNKNOWN", PageRequest.of(1, 5));

        assertThat(result).isEmpty();
        verify(provinceRepository).findAll(999L, "UNKNOWN", 1, 5);
    }

    @Test
    void getAllTotalDelegatesToRepository() {
        when(provinceRepository.findAllTotal(1L, "Metro")).thenReturn(1);

        int total = provinceService.getAllTotal(1L, "Metro");

        assertThat(total).isEqualTo(1);
        verify(provinceRepository).findAllTotal(1L, "Metro");
    }

    @Test
    void getAllTotalWhenNoMatchesReturnsZero() {
        when(provinceRepository.findAllTotal(999L, null)).thenReturn(0);

        int total = provinceService.getAllTotal(999L, null);

        assertThat(total).isZero();
        verify(provinceRepository).findAllTotal(999L, null);
    }
}
