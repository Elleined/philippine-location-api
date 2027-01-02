package com.elleined.philippine_location_api.baranggay;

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

@WebMvcTest(BaranggayController.class)
@Import({BaranggayServiceImpl.class, ExceptionController.class, NoOpTransactionManagerConfig.class})
class BaranggayFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BaranggayRepository baranggayRepository;

    @Test
    void getBaranggaysFlow_validFilterAndPaging_returnsPagedBaranggaysWithNavigationMetadata() throws Exception {
        // Arrange
        BaranggayDTO baranggay = new BaranggayDTO(
                1001L, "Commonwealth", 1L, "NCR", 10L, "Metro Manila", 100L, "Quezon City"
        );
        when(baranggayRepository.findAllTotal(anyLong(), anyLong(), anyLong(), anyString())).thenReturn(6);
        when(baranggayRepository.findAll(anyLong(), anyLong(), anyLong(), anyString(), anyInt(), anyInt()))
                .thenReturn(List.of(baranggay));

        // Act
        ResultActions result = mockMvc.perform(get("/regions/1/provinces/10/cities/100/baranggays")
                .param("name", "Common")
                .param("page", "2")
                .param("size", "2"));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1001))
                .andExpect(jsonPath("$.content[0].name").value("Commonwealth"))
                .andExpect(jsonPath("$.content[0].region_id").value(1))
                .andExpect(jsonPath("$.content[0].province_id").value(10))
                .andExpect(jsonPath("$.content[0].city_id").value(100))
                .andExpect(jsonPath("$.content[0].city_name").value("Quezon City"))
                .andExpect(jsonPath("$.page_request.page").value(2))
                .andExpect(jsonPath("$.page_request.size").value(2))
                .andExpect(jsonPath("$.total_elements").value(6))
                .andExpect(jsonPath("$.total_pages").value(3))
                .andExpect(jsonPath("$.has_next_page").value(true))
                .andExpect(jsonPath("$.has_previous_page").value(true))
                .andExpect(jsonPath("$.next_page").value(3))
                .andExpect(jsonPath("$.previous_page").value(1));
        verify(baranggayRepository).findAllTotal(eq(1L), eq(10L), eq(100L), eq("Common"));
        verify(baranggayRepository).findAll(eq(1L), eq(10L), eq(100L), eq("Common"), eq(2), eq(2));
    }

    @Test
    void getBaranggaysFlow_sizeExceedsMax_returnsBadRequestProblemDetail() throws Exception {
        // Arrange
        String oversizedPage = String.valueOf(PageRequest.MAX_SIZE + 1);

        // Act
        ResultActions result = mockMvc.perform(get("/regions/1/provinces/10/cities/100/baranggays")
                .param("size", oversizedPage));

        // Assert
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Page size must not exceed " + PageRequest.MAX_SIZE));
        verifyNoInteractions(baranggayRepository);
    }
}
