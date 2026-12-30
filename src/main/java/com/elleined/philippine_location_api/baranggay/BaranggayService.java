package com.elleined.philippine_location_api.baranggay;


import com.elleined.philippine_location_api.paging.PageRequest;

import java.util.List;

public interface BaranggayService {
    List<BaranggayDTO> getAll(Long regionId,
                              Long provinceId,
                              Long cityId,
                              String name,
                              PageRequest request);

    int getAllTotal(Long regionId,
                    Long provinceId,
                    Long cityId,
                    String name);
}
