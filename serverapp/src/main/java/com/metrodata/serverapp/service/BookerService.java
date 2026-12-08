package com.metrodata.serverapp.service;

import com.metrodata.serverapp.dto.request.BookerRequest;
import com.metrodata.serverapp.dto.response.BookerResponse;
import com.metrodata.serverapp.entity.Booker;
import com.metrodata.serverapp.exception.ResourceNotFoundException;
import com.metrodata.serverapp.mapper.BookerMapper;
import com.metrodata.serverapp.repository.BookerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookerService {

    private final BookerRepository bookerRepository;
    private final BookerMapper bookerMapper;

    @Transactional(readOnly = true)
    public Page<BookerResponse> getAllBookers(Pageable pageable) {
        return bookerRepository.findAll(pageable).map(bookerMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public BookerResponse getBookerById(UUID id) {

        Booker booker = bookerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booker not found."));

        return bookerMapper.toResponse(booker);
    }

    @Transactional
    public BookerResponse createBooker(BookerRequest request) {

        Booker booker = bookerMapper.toEntity(request);
        booker.setEmail(normalizeEmail(request.getEmail()));
        Booker savedBooker = bookerRepository.save(booker);

        return bookerMapper.toResponse(savedBooker);
    }

    @Transactional
    public BookerResponse updateBooker(UUID id, BookerRequest request) {

        Booker existingBooker = bookerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booker not found."));

        bookerMapper.updateEntityFromRequest(request, existingBooker);
        existingBooker.setEmail(normalizeEmail(request.getEmail()));
        Booker savedBooker = bookerRepository.save(existingBooker);

        return bookerMapper.toResponse(savedBooker);
    }

    @Transactional
    public void deleteBooker(UUID id) {

        if (!bookerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Booker not found.");
        }

        bookerRepository.deleteById(id);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
