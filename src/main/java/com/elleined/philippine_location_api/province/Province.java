package com.elleined.philippine_location_api.province;


import org.springframework.data.relational.core.mapping.Table;

@Table("province")
public record Province(Long id,
                       String name,
                       Long regionId) {
}
