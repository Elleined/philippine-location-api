package com.elleined.philippine_location_api.region;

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
class RegionServiceImplTest {

    @Mock
    private RegionRepository regionRepository;

    @InjectMocks
    private RegionServiceImpl regionService;

    @Test
    void getAllDelegatesToRepository() {
        RegionDTO dto = new RegionDTO(1L, "NCR", "National Capital Region");
        when(regionRepository.findAll("NCR", 1, 5)).thenReturn(List.of(dto));

        List<RegionDTO> result = regionService.getAll("NCR", PageRequest.of(1, 5));

        assertThat(result).containsExactly(dto);
        verify(regionRepository).findAll("NCR", 1, 5);
    }

    @Test
    void getAllWithNullNameReturnsAllRegions() {
        RegionDTO dto = new RegionDTO(1L, "NCR", "National Capital Region");
        when(regionRepository.findAll(null, 2, 10)).thenReturn(List.of(dto));

        List<RegionDTO> result = regionService.getAll(null, PageRequest.of(2, 10));

        assertThat(result).containsExactly(dto);
        verify(regionRepository).findAll(null, 2, 10);
    }

    @Test
    void getAllWhenNoMatchesReturnsEmptyList() {
        when(regionRepository.findAll("UNKNOWN", 1, 5)).thenReturn(List.of());

        List<RegionDTO> result = regionService.getAll("UNKNOWN", PageRequest.of(1, 5));

        assertThat(result).isEmpty();
        verify(regionRepository).findAll("UNKNOWN", 1, 5);
    }

    @Test
    void getAllTotalDelegatesToRepository() {
        when(regionRepository.findAllTotal("NCR")).thenReturn(1);

        int total = regionService.getAllTotal("NCR");

        assertThat(total).isEqualTo(1);
        verify(regionRepository).findAllTotal("NCR");
    }

    @Test
    void getAllTotalWhenNoMatchesReturnsZero() {
        when(regionRepository.findAllTotal("UNKNOWN")).thenReturn(0);

        int total = regionService.getAllTotal("UNKNOWN");

        assertThat(total).isZero();
        verify(regionRepository).findAllTotal("UNKNOWN");
    }
}
