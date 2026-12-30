package com.elleined.philippine_location_api.region;

import com.elleined.philippine_location_api.exception.ExceptionController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RegionController.class)
@Import({RegionServiceImpl.class, ExceptionController.class, RegionFlowIntegrationTest.TransactionTestConfig.class})
class RegionFlowIntegrationTest {

    @TestConfiguration
    static class TransactionTestConfig {
        @Bean
        PlatformTransactionManager transactionManager() {
            return new AbstractPlatformTransactionManager() {
                @Override
                protected Object doGetTransaction() {
                    return new Object();
                }

                @Override
                protected void doBegin(Object transaction, TransactionDefinition definition) {
                    // no-op for web slice integration test
                }

                @Override
                protected void doCommit(DefaultTransactionStatus status) {
                    // no-op for web slice integration test
                }

                @Override
                protected void doRollback(DefaultTransactionStatus status) {
                    // no-op for web slice integration test
                }
            };
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RegionRepository regionRepository;

    @Test
    void getRegionsFlow_validFilterAndPaging_returnsPagedRegionsWithNavigationMetadata() throws Exception {
        // Arrange
        RegionDTO region = new RegionDTO(3L, "Region III", "Central Luzon");
        when(regionRepository.findAllTotal(anyString())).thenReturn(5);
        when(regionRepository.findAll(anyString(), anyInt(), anyInt())).thenReturn(List.of(region));

        // Act
        ResultActions result = mockMvc.perform(get("/regions")
                .param("name", "Region")
                .param("page", "2")
                .param("size", "2"));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(3))
                .andExpect(jsonPath("$.content[0].name").value("Region III"))
                .andExpect(jsonPath("$.content[0].description").value("Central Luzon"))
                .andExpect(jsonPath("$.page_request.page").value(2))
                .andExpect(jsonPath("$.page_request.size").value(2))
                .andExpect(jsonPath("$.total_elements").value(5))
                .andExpect(jsonPath("$.total_pages").value(3))
                .andExpect(jsonPath("$.has_next_page").value(true))
                .andExpect(jsonPath("$.has_previous_page").value(true))
                .andExpect(jsonPath("$.next_page").value(3))
                .andExpect(jsonPath("$.previous_page").value(1));
        verify(regionRepository).findAllTotal(eq("Region"));
        verify(regionRepository).findAll(eq("Region"), eq(2), eq(2));
    }

    @Test
    void getRegionsFlow_noMatchingRegion_returnsEmptyPage() throws Exception {
        // Arrange
        when(regionRepository.findAllTotal(anyString())).thenReturn(0);
        when(regionRepository.findAll(anyString(), anyInt(), anyInt())).thenReturn(List.of());

        // Act
        ResultActions result = mockMvc.perform(get("/regions")
                .param("name", "NONEXISTENT")
                .param("page", "1")
                .param("size", "5"));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.total_elements").value(0))
                .andExpect(jsonPath("$.total_pages").value(0))
                .andExpect(jsonPath("$.has_next_page").value(false))
                .andExpect(jsonPath("$.has_previous_page").value(false))
                .andExpect(jsonPath("$.next_page").isEmpty())
                .andExpect(jsonPath("$.previous_page").isEmpty());
        verify(regionRepository).findAllTotal(eq("NONEXISTENT"));
        verify(regionRepository).findAll(eq("NONEXISTENT"), eq(1), eq(5));
    }
}
