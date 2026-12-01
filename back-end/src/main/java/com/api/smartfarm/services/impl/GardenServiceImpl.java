package com.api.smartfarm.services.impl;

import com.api.smartfarm.dto.request.garden.CreateGardenRequest;
import com.api.smartfarm.dto.response.garden.GardenOptionResponse;
import com.api.smartfarm.entities.Garden;
import com.api.smartfarm.enums.ErrorCode;
import com.api.smartfarm.enums.GardenStatus;
import com.api.smartfarm.exceptions.AppException;
import com.api.smartfarm.repositories.DeviceRepository;
import com.api.smartfarm.repositories.GardenRepository;
import com.api.smartfarm.services.GardenService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
public class GardenServiceImpl implements GardenService {

    private final GardenRepository gardenRepository;
    private final DeviceRepository deviceRepository;

    @Override
    @Transactional(readOnly = true)
    public List<GardenOptionResponse> getGardenOptions() {
        return gardenRepository.findAllByOrderByNameAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public GardenOptionResponse createGarden(CreateGardenRequest request) {
        String code = request.getCode().trim().toUpperCase(Locale.ROOT);

        if (gardenRepository.existsByCodeIgnoreCase(code)) {
            throw new AppException(
                    ErrorCode.RESOURCE_ALREADY_EXISTS,
                    "Garden code"
            );
        }

        Garden garden = new Garden();
        garden.setName(request.getName().trim());
        garden.setCode(code);
        garden.setDescription(request.getDescription());
        garden.setStatus(GardenStatus.ACTIVE);

        Garden savedGarden = gardenRepository.save(garden);

        return toResponse(savedGarden);
    }

    private GardenOptionResponse toResponse(Garden garden) {
        return GardenOptionResponse.builder()
                .id(garden.getId())
                .name(garden.getName())
                .code(garden.getCode())
                .description(garden.getDescription())
                .status(garden.getStatus().name())
                .deviceCount(
                        deviceRepository.countByGarden_Id(garden.getId())
                )
                .build();
    }
}