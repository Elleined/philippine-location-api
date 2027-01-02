package com.elleined.philippine_location_api.province;

import com.elleined.philippine_location_api.config.NoOpTransactionManagerConfig;
import com.elleined.philippine_location_api.exception.ExceptionController;
import com.elleined.philippine_location_api.paging.PageRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProvinceController.class)
@Import({ProvinceServiceImpl.class, ExceptionController.class, NoOpTransactionManagerConfig.class})
class ProvinceFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProvinceRepository provinceRepository;

    @Test
    void getProvincesFlow_validFilterAndPaging_returnsPagedProvincesWithNavigationMetadata() throws Exception {
        // Arrange
        ProvinceDTO province = new ProvinceDTO(11L, "Bulacan", 3L, "Region III");
        when(provinceRepository.findAllTotal(anyLong(), anyString())).thenReturn(5);
        when(provinceRepository.findAll(anyLong(), anyString(), anyInt(), anyInt())).thenReturn(List.of(province));

        // Act
        ResultActions result = mockMvc.perform(get("/regions/3/provinces")
                .param("name", "Bul")
                .param("page", "2")
                .param("size", "2"));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(11))
                .andExpect(jsonPath("$.content[0].name").value("Bulacan"))
                .andExpect(jsonPath("$.content[0].region_id").value(3))
                .andExpect(jsonPath("$.content[0].region_name").value("Region III"))
                .andExpect(jsonPath("$.page_request.page").value(2))
                .andExpect(jsonPath("$.page_request.size").value(2))
                .andExpect(jsonPath("$.total_elements").value(5))
                .andExpect(jsonPath("$.total_pages").value(3))
                .andExpect(jsonPath("$.has_next_page").value(true))
                .andExpect(jsonPath("$.has_previous_page").value(true))
                .andExpect(jsonPath("$.next_page").value(3))
                .andExpect(jsonPath("$.previous_page").value(1));
        verify(provinceRepository).findAllTotal(eq(3L), eq("Bul"));
        verify(provinceRepository).findAll(eq(3L), eq("Bul"), eq(2), eq(2));
    }

    @Test
    void getProvincesFlow_sizeExceedsMax_returnsBadRequestProblemDetail() throws Exception {
        // Arrange
        String oversizedPage = String.valueOf(PageRequest.MAX_SIZE + 1);

        // Act
        ResultActions result = mockMvc.perform(get("/regions/3/provinces")
                .param("size", oversizedPage));

        // Assert
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Page size must not exceed " + PageRequest.MAX_SIZE));
        verifyNoInteractions(provinceRepository);
    }
}
