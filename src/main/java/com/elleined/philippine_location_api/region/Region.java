package com.elleined.philippine_location_api.region;

import org.springframework.data.relational.core.mapping.Table;

@Table("region")
public record Region(Long id,
                     String name,
                     String description) {
}
