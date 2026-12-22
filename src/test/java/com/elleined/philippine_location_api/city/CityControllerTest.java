package com.elleined.philippine_location_api.city;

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

@WebMvcTest(CityController.class)
class CityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CityService cityService;

    @Test
    void getAllReturnsPagedCities() throws Exception {
        CityDTO city = new CityDTO(100L, "Quezon City", 1L, "NCR", 10L, "Metro Manila");
        when(cityService.getAllTotal(1L, 10L, null)).thenReturn(1);
        when(cityService.getAll(1L, 10L, null, PageRequest.of(1, 5))).thenReturn(List.of(city));

        mockMvc.perform(get("/regions/1/provinces/10/cities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(100))
                .andExpect(jsonPath("$.content[0].name").value("Quezon City"))
                .andExpect(jsonPath("$.content[0].province_id").value(10))
                .andExpect(jsonPath("$.content[0].province_name").value("Metro Manila"))
                .andExpect(jsonPath("$.total_elements").value(1))
                .andExpect(jsonPath("$.total_pages").value(1));
    }

    @Test
    void getAllWithFilterAndPagingParamsReturnsPagedResult() throws Exception {
        CityDTO city = new CityDTO(101L, "Manila", 1L, "NCR", 10L, "Metro Manila");
        when(cityService.getAllTotal(1L, 10L, "Man")).thenReturn(4);
        when(cityService.getAll(1L, 10L, "Man", PageRequest.of(2, 2))).thenReturn(List.of(city));

        mockMvc.perform(get("/regions/1/provinces/10/cities")
                        .param("name", "Man")
                        .param("page", "2")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Manila"))
                .andExpect(jsonPath("$.total_elements").value(4))
                .andExpect(jsonPath("$.total_pages").value(2))
                .andExpect(jsonPath("$.has_next_page").value(false))
                .andExpect(jsonPath("$.has_previous_page").value(true));
    }

    @Test
    void getAllWhenNoMatchesReturnsEmptyPage() throws Exception {
        when(cityService.getAllTotal(999L, 999L, null)).thenReturn(0);
        when(cityService.getAll(999L, 999L, null, PageRequest.of(1, 5))).thenReturn(List.of());

        mockMvc.perform(get("/regions/999/provinces/999/cities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.total_elements").value(0));
    }

    @Test
    void getAllWithInvalidProvinceIdReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/regions/1/provinces/invalid/cities"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllWithInvalidSizeTypeReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/regions/1/provinces/10/cities").param("size", "bad"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllWithNonPositiveSizeThrowsIllegalArgumentException() {
        assertThatThrownBy(() -> mockMvc.perform(get("/regions/1/provinces/10/cities").param("size", "-5")))
                .isInstanceOf(ServletException.class)
                .hasCauseInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Page size must be greater than zero");
    }
}
