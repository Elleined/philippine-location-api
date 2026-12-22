package com.elleined.philippine_location_api.province;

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
                .andExpect(jsonPath("$.total_elements").value(1));
    }
}
