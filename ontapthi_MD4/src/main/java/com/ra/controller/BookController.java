package com.ra.controller;

import com.ra.model.dto.BookRequestDTO;
import com.ra.model.dto.BookResponseDTO;
import com.ra.model.dto.ResponseWrapper;
import com.ra.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @GetMapping
    public ResponseEntity<?> findAll(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sortBy", defaultValue = "bookId") String sortBy,
            @RequestParam(name = "orderBy", defaultValue = "asc") String orderBy
    ) {
        Sort sort = orderBy.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<BookResponseDTO> result = bookService.findAll(pageable);

        return ResponseEntity.ok(
                ResponseWrapper.builder()
                        .code(HttpStatus.OK.value())
                        .message(HttpStatus.OK.getReasonPhrase())
                        .data(result.getContent())
                        .build()
        );
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @ModelAttribute BookRequestDTO dto) {
        BookResponseDTO created = bookService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ResponseWrapper.builder()
                        .code(HttpStatus.CREATED.value())
                        .message("Book created successfully")
                        .data(created)
                        .build()
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @Valid @ModelAttribute BookRequestDTO dto) {
        BookResponseDTO updated = bookService.update(id, dto);
        return ResponseEntity.ok(
                ResponseWrapper.builder()
                        .code(HttpStatus.OK.value())
                        .message("Book updated successfully")
                        .data(updated)
                        .build()
        );
    }

    // GET /api/books/search?title=abc
    // GET /api/books/search?author=kim&quantity=5
    @GetMapping("/search")
    public ResponseEntity<?> search(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) Integer quantity,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sortBy", defaultValue = "bookId") String sortBy,
            @RequestParam(name = "orderBy", defaultValue = "asc") String orderBy
    ) {
        Sort sort = orderBy.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<BookResponseDTO> result;
        if (title != null && !title.isBlank()) {
            result = bookService.searchByTitle(title, pageable);
        } else if (author != null && !author.isBlank() && quantity != null) {
            result = bookService.searchByAuthorAndQuantity(author, quantity, pageable);
        } else {
            throw new RuntimeException("Tham số search không hợp lệ");
        }

        return ResponseEntity.ok(
                ResponseWrapper.builder()
                        .code(HttpStatus.OK.value())
                        .message(HttpStatus.OK.getReasonPhrase())
                        .data(result.getContent())
                        .build()
        );
    }
}
