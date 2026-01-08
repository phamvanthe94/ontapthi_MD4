package com.ra.service;

import com.ra.model.dto.BookRequestDTO;
import com.ra.model.dto.BookResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BookService {
    Page<BookResponseDTO> findAll(Pageable pageable);

    BookResponseDTO create(BookRequestDTO dto);

    BookResponseDTO update(Long id, BookRequestDTO dto);

    Page<BookResponseDTO> searchByTitle(String title, Pageable pageable);

    Page<BookResponseDTO> searchByAuthorAndQuantity(String author, Integer quantity, Pageable pageable);
}
