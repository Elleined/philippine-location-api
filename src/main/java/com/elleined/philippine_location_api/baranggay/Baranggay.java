package com.elleined.philippine_location_api.baranggay;

import org.springframework.data.relational.core.mapping.Table;

@Table("baranggay")
public record Baranggay(Long id,
                        String name,
                        Long regionId,
                        Long provinceId,
                        Long cityId) {
}
