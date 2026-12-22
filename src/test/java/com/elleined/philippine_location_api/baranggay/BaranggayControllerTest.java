package com.elleined.philippine_location_api.baranggay;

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

@WebMvcTest(BaranggayController.class)
class BaranggayControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BaranggayService baranggayService;

    @Test
    void getAllReturnsPagedBaranggays() throws Exception {
        BaranggayDTO baranggay = new BaranggayDTO(1000L, "Batasan Hills", 1L, "NCR", 10L, "Metro Manila", 100L, "Quezon City");
        when(baranggayService.getAllTotal(1L, 10L, 100L, null)).thenReturn(1);
        when(baranggayService.getAll(1L, 10L, 100L, null, PageRequest.of(1, 5))).thenReturn(List.of(baranggay));

        mockMvc.perform(get("/regions/1/provinces/10/cities/100/baranggays"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1000))
                .andExpect(jsonPath("$.content[0].name").value("Batasan Hills"))
                .andExpect(jsonPath("$.content[0].city_id").value(100))
                .andExpect(jsonPath("$.content[0].city_name").value("Quezon City"))
                .andExpect(jsonPath("$.total_elements").value(1))
                .andExpect(jsonPath("$.total_pages").value(1));
    }

    @Test
    void getAllWithFilterAndPagingParamsReturnsPagedResult() throws Exception {
        BaranggayDTO baranggay = new BaranggayDTO(1001L, "Commonwealth", 1L, "NCR", 10L, "Metro Manila", 100L, "Quezon City");
        when(baranggayService.getAllTotal(1L, 10L, 100L, "Common")).thenReturn(6);
        when(baranggayService.getAll(1L, 10L, 100L, "Common", PageRequest.of(2, 2))).thenReturn(List.of(baranggay));

        mockMvc.perform(get("/regions/1/provinces/10/cities/100/baranggays")
                        .param("name", "Common")
                        .param("page", "2")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Commonwealth"))
                .andExpect(jsonPath("$.total_elements").value(6))
                .andExpect(jsonPath("$.total_pages").value(3))
                .andExpect(jsonPath("$.has_next_page").value(true))
                .andExpect(jsonPath("$.has_previous_page").value(true))
                .andExpect(jsonPath("$.next_page").value(3))
                .andExpect(jsonPath("$.previous_page").value(1));
    }

    @Test
    void getAllWhenNoMatchesReturnsEmptyPage() throws Exception {
        when(baranggayService.getAllTotal(999L, 999L, 999L, null)).thenReturn(0);
        when(baranggayService.getAll(999L, 999L, 999L, null, PageRequest.of(1, 5))).thenReturn(List.of());

        mockMvc.perform(get("/regions/999/provinces/999/cities/999/baranggays"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.total_elements").value(0));
    }

    @Test
    void getAllWithInvalidCityIdReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/regions/1/provinces/10/cities/invalid/baranggays"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllWithInvalidPageTypeReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/regions/1/provinces/10/cities/100/baranggays").param("page", "bad"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllWithNonPositivePageThrowsIllegalArgumentException() {
        assertThatThrownBy(() -> mockMvc.perform(get("/regions/1/provinces/10/cities/100/baranggays").param("page", "0")))
                .isInstanceOf(ServletException.class)
                .hasCauseInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Page number must be greater than zero");
    }
}
