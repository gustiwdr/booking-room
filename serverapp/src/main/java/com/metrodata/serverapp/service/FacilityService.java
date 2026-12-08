package com.metrodata.serverapp.service;

import com.metrodata.serverapp.dto.request.FacilityRequest;
import com.metrodata.serverapp.dto.response.FacilityResponse;
import com.metrodata.serverapp.entity.Facility;
import com.metrodata.serverapp.exception.ResourceNotFoundException;
import com.metrodata.serverapp.mapper.FacilityMapper;
import com.metrodata.serverapp.repository.FacilityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FacilityService {

    private final FacilityRepository facilityRepository;
    private final FacilityMapper facilityMapper;

    @Transactional(readOnly = true)
    public Page<FacilityResponse> getAllFacilities(Pageable pageable) {
        return facilityRepository.findAll(pageable).map(facilityMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public FacilityResponse getFacilityById(UUID id) {
        Facility facility = facilityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Facility not found"));

        return facilityMapper.toResponse(facility);
    }

    @Transactional
    public FacilityResponse createFacility(FacilityRequest request) {

        Facility facility = facilityMapper.toEntity(request);
        Facility savedFacility = facilityRepository.save(facility);

        return facilityMapper.toResponse(savedFacility);
    }

    @Transactional
    public FacilityResponse updateFacility(UUID id, FacilityRequest request) {

        Facility existingFacility = facilityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Facility not found."));

        facilityMapper.updateEntityFromRequest(request, existingFacility);
        Facility savedFacility = facilityRepository.saveAndFlush(existingFacility);

        return facilityMapper.toResponse(savedFacility);
    }

    @Transactional
    public void deleteFacility(UUID id) {

        if (!facilityRepository.existsById(id)) {
            throw new ResourceNotFoundException("Facility not found");
        }

        facilityRepository.deleteById(id);
    }
}
