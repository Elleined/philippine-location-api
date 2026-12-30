package com.elleined.philippine_location_api.city;

import org.springframework.data.relational.core.mapping.Table;

@Table("city")
public record City(Long id,
                   String name,
                   Long regionId,
                   Long provinceId) {
}
