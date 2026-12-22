package com.elleined.philippine_location_api.baranggay;

import com.elleined.philippine_location_api.paging.PageRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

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
                .andExpect(jsonPath("$.total_elements").value(1));
    }
}
