package com.elleined.philippine_location_api.city;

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
                .andExpect(jsonPath("$.total_elements").value(1));
    }
}
