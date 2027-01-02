package com.elleined.philippine_location_api.city;

import com.elleined.philippine_location_api.paging.PageRequest;

import java.util.List;

public interface CityService {

    List<CityDTO> getAll(Long regionId,
                         Long provinceId,
                         String name,
                         PageRequest request);

    int getAllTotal(Long regionId,
                    Long provinceId,
                    String name);
}
