package com.elleined.philippine_location_api.province;

import com.elleined.philippine_location_api.paging.PageRequest;

import java.util.List;

public interface ProvinceService {
    List<ProvinceDTO> getAll(Long regionId,
                             String name,
                             PageRequest request);

    int getAllTotal(Long regionId, String name);
}
