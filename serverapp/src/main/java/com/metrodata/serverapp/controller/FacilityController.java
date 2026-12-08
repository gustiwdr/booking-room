package com.metrodata.serverapp.controller;

import com.metrodata.serverapp.dto.request.FacilityRequest;
import com.metrodata.serverapp.dto.response.FacilityResponse;
import com.metrodata.serverapp.service.FacilityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/facilities")
public class FacilityController {

    private final FacilityService facilityService;

    @GetMapping
    public ResponseEntity<Page<FacilityResponse>> getAllFacilitys(@PageableDefault(sort = "id") Pageable pageable) {
        return ResponseEntity.ok(facilityService.getAllFacilities(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FacilityResponse> getFacilityById(@PathVariable UUID id) {
        return ResponseEntity.ok(facilityService.getFacilityById(id));
    }

    @PostMapping
    public ResponseEntity<FacilityResponse> createFacility(@RequestBody @Valid FacilityRequest request) {

        FacilityResponse response = facilityService.createFacility(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FacilityResponse> updateFacility(@PathVariable UUID id, @RequestBody @Valid FacilityRequest request) {
        return ResponseEntity.ok(facilityService.updateFacility(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<FacilityResponse> deleteFacility(@PathVariable UUID id) {
        facilityService.deleteFacility(id);

        return ResponseEntity.noContent().build();
    }
}
