package com.elleined.philippine_location_api.region;

import com.elleined.philippine_location_api.paging.PageRequest;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RegionController.class)
class RegionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RegionService regionService;

    @Test
    void getAllReturnsPagedRegionsWithDefaults() throws Exception {
        RegionDTO region = new RegionDTO(1L, "NCR", "National Capital Region");
        when(regionService.getAllTotal(null)).thenReturn(1);
        when(regionService.getAll(null, PageRequest.of(1, 5))).thenReturn(List.of(region));

        mockMvc.perform(get("/regions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].name").value("NCR"))
                .andExpect(jsonPath("$.content[0].description").value("National Capital Region"))
                .andExpect(jsonPath("$.page_request.page").value(1))
                .andExpect(jsonPath("$.page_request.size").value(5))
                .andExpect(jsonPath("$.total_elements").value(1))
                .andExpect(jsonPath("$.total_pages").value(1))
                .andExpect(jsonPath("$.has_next_page").value(false))
                .andExpect(jsonPath("$.has_previous_page").value(false))
                .andExpect(jsonPath("$.next_page").isEmpty())
                .andExpect(jsonPath("$.previous_page").isEmpty());
    }

    @Test
    void getAllWithFilterAndPagingParamsReturnsNavigationMetadata() throws Exception {
        RegionDTO region = new RegionDTO(2L, "Region III", "Central Luzon");
        when(regionService.getAllTotal("Region")).thenReturn(5);
        when(regionService.getAll("Region", PageRequest.of(2, 2))).thenReturn(List.of(region));

        mockMvc.perform(get("/regions")
                        .param("name", "Region")
                        .param("page", "2")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(2))
                .andExpect(jsonPath("$.page_request.page").value(2))
                .andExpect(jsonPath("$.page_request.size").value(2))
                .andExpect(jsonPath("$.total_elements").value(5))
                .andExpect(jsonPath("$.total_pages").value(3))
                .andExpect(jsonPath("$.has_next_page").value(true))
                .andExpect(jsonPath("$.has_previous_page").value(true))
                .andExpect(jsonPath("$.next_page").value(3))
                .andExpect(jsonPath("$.previous_page").value(1));
    }

    @Test
    void getAllWhenNoMatchesReturnsEmptyPage() throws Exception {
        when(regionService.getAllTotal("UNKNOWN")).thenReturn(0);
        when(regionService.getAll("UNKNOWN", PageRequest.of(1, 5))).thenReturn(List.of());

        mockMvc.perform(get("/regions").param("name", "UNKNOWN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.total_elements").value(0))
                .andExpect(jsonPath("$.total_pages").value(0))
                .andExpect(jsonPath("$.has_next_page").value(false))
                .andExpect(jsonPath("$.has_previous_page").value(false));
    }

    @Test
    void getAllWithInvalidPageTypeReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/regions").param("page", "abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllWithInvalidSizeTypeReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/regions").param("size", "xyz"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllWithNonPositivePageThrowsIllegalArgumentException() {
        assertThatThrownBy(() -> mockMvc.perform(get("/regions").param("page", "0")))
                .isInstanceOf(ServletException.class)
                .hasCauseInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Page number must be greater than zero");
    }

    @Test
    void getAllWithNonPositiveSizeThrowsIllegalArgumentException() {
        assertThatThrownBy(() -> mockMvc.perform(get("/regions").param("size", "0")))
                .isInstanceOf(ServletException.class)
                .hasCauseInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Page size must be greater than zero");
    }
}
