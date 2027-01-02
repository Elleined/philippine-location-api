package com.elleined.philippine_location_api.city;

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

@WebMvcTest(CityController.class)
@Import({CityServiceImpl.class, ExceptionController.class, NoOpTransactionManagerConfig.class})
class CityFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CityRepository cityRepository;

    @Test
    void getCitiesFlow_validFilterAndPaging_returnsPagedCitiesWithNavigationMetadata() throws Exception {
        // Arrange
        CityDTO city = new CityDTO(101L, "Manila", 1L, "NCR", 10L, "Metro Manila");
        when(cityRepository.findAllTotal(anyLong(), anyLong(), anyString())).thenReturn(4);
        when(cityRepository.findAll(anyLong(), anyLong(), anyString(), anyInt(), anyInt())).thenReturn(List.of(city));

        // Act
        ResultActions result = mockMvc.perform(get("/regions/1/provinces/10/cities")
                .param("name", "Man")
                .param("page", "2")
                .param("size", "2"));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(101))
                .andExpect(jsonPath("$.content[0].name").value("Manila"))
                .andExpect(jsonPath("$.content[0].region_id").value(1))
                .andExpect(jsonPath("$.content[0].province_id").value(10))
                .andExpect(jsonPath("$.content[0].province_name").value("Metro Manila"))
                .andExpect(jsonPath("$.page_request.page").value(2))
                .andExpect(jsonPath("$.page_request.size").value(2))
                .andExpect(jsonPath("$.total_elements").value(4))
                .andExpect(jsonPath("$.total_pages").value(2))
                .andExpect(jsonPath("$.has_next_page").value(false))
                .andExpect(jsonPath("$.has_previous_page").value(true))
                .andExpect(jsonPath("$.next_page").isEmpty())
                .andExpect(jsonPath("$.previous_page").value(1));
        verify(cityRepository).findAllTotal(eq(1L), eq(10L), eq("Man"));
        verify(cityRepository).findAll(eq(1L), eq(10L), eq("Man"), eq(2), eq(2));
    }

    @Test
    void getCitiesFlow_sizeExceedsMax_returnsBadRequestProblemDetail() throws Exception {
        // Arrange
        String oversizedPage = String.valueOf(PageRequest.MAX_SIZE + 1);

        // Act
        ResultActions result = mockMvc.perform(get("/regions/1/provinces/10/cities")
                .param("size", oversizedPage));

        // Assert
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Page size must not exceed " + PageRequest.MAX_SIZE));
        verifyNoInteractions(cityRepository);
    }
}
