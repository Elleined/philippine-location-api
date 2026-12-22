package com.elleined.philippine_location_api.province;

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

@WebMvcTest(ProvinceController.class)
class ProvinceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProvinceService provinceService;

    @Test
    void getAllByReturnsPagedProvinces() throws Exception {
        ProvinceDTO province = new ProvinceDTO(10L, "Metro Manila", 1L, "NCR");
        when(provinceService.getAllTotal(1L, null)).thenReturn(1);
        when(provinceService.getAll(1L, null, PageRequest.of(1, 5))).thenReturn(List.of(province));

        mockMvc.perform(get("/regions/1/provinces"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(10))
                .andExpect(jsonPath("$.content[0].name").value("Metro Manila"))
                .andExpect(jsonPath("$.content[0].region_id").value(1))
                .andExpect(jsonPath("$.content[0].region_name").value("NCR"))
                .andExpect(jsonPath("$.total_elements").value(1))
                .andExpect(jsonPath("$.total_pages").value(1));
    }

    @Test
    void getAllByWithFilterAndPagingParamsReturnsPagedResult() throws Exception {
        ProvinceDTO province = new ProvinceDTO(11L, "Bulacan", 2L, "Region III");
        when(provinceService.getAllTotal(2L, "Bul")).thenReturn(3);
        when(provinceService.getAll(2L, "Bul", PageRequest.of(1, 2))).thenReturn(List.of(province));

        mockMvc.perform(get("/regions/2/provinces")
                        .param("name", "Bul")
                        .param("page", "1")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Bulacan"))
                .andExpect(jsonPath("$.total_elements").value(3))
                .andExpect(jsonPath("$.total_pages").value(2))
                .andExpect(jsonPath("$.has_next_page").value(true))
                .andExpect(jsonPath("$.next_page").value(2));
    }

    @Test
    void getAllByWhenNoMatchesReturnsEmptyPage() throws Exception {
        when(provinceService.getAllTotal(999L, null)).thenReturn(0);
        when(provinceService.getAll(999L, null, PageRequest.of(1, 5))).thenReturn(List.of());

        mockMvc.perform(get("/regions/999/provinces"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.total_elements").value(0))
                .andExpect(jsonPath("$.total_pages").value(0));
    }

    @Test
    void getAllByWithInvalidRegionIdReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/regions/invalid/provinces"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllByWithInvalidPageTypeReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/regions/1/provinces").param("page", "bad"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllByWithNonPositivePageThrowsIllegalArgumentException() {
        assertThatThrownBy(() -> mockMvc.perform(get("/regions/1/provinces").param("page", "-1")))
                .isInstanceOf(ServletException.class)
                .hasCauseInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Page number must be greater than zero");
    }
}
