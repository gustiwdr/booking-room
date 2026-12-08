package com.metrodata.serverapp.controller;

import com.metrodata.serverapp.dto.request.BookerRequest;
import com.metrodata.serverapp.dto.response.BookerResponse;
import com.metrodata.serverapp.service.BookerService;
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
@RequestMapping("/api/bookers")
public class BookerController {

    private final BookerService bookerService;

    @GetMapping
    public ResponseEntity<Page<BookerResponse>> getAllBookers(@PageableDefault(sort = "id") Pageable pageable) {
        return ResponseEntity.ok(bookerService.getAllBookers(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookerResponse> getBookerById(@PathVariable UUID id) {
        return ResponseEntity.ok(bookerService.getBookerById(id));
    }

    @PostMapping
    public ResponseEntity<BookerResponse> createBooker(@RequestBody @Valid BookerRequest request) {

        BookerResponse response = bookerService.createBooker(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookerResponse> updateBooker(@PathVariable UUID id, @RequestBody @Valid BookerRequest request) {
        return ResponseEntity.ok(bookerService.updateBooker(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<BookerResponse> deleteBooker(@PathVariable UUID id) {
        bookerService.deleteBooker(id);

        return ResponseEntity.noContent().build();
    }
}
