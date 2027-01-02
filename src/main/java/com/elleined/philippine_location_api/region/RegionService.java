package com.elleined.philippine_location_api.region;

import com.elleined.philippine_location_api.paging.PageRequest;

import java.util.List;

public interface RegionService {
    List<RegionDTO> getAll(String name,
                           PageRequest request);

    int getAllTotal(String name);
}
