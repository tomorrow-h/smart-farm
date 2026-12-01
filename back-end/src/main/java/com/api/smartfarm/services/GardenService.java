package com.api.smartfarm.services;

import com.api.smartfarm.dto.request.garden.CreateGardenRequest;
import com.api.smartfarm.dto.response.garden.GardenOptionResponse;

import java.util.List;

public interface GardenService {

    List<GardenOptionResponse> getGardenOptions();

    GardenOptionResponse createGarden(CreateGardenRequest request);
}