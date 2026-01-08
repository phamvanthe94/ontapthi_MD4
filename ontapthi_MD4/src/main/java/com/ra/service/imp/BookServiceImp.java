package com.ra.service.imp;

import com.ra.model.dto.BookRequestDTO;
import com.ra.model.dto.BookResponseDTO;
import com.ra.model.entity.Book;
import com.ra.repository.BookRepository;
import com.ra.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class BookServiceImp implements BookService {

    private final BookRepository bookRepository;
    private final UploadFileService uploadFileService;

    @Override
    public Page<BookResponseDTO> findAll(Pageable pageable) {
        return bookRepository.findAll(pageable).map(this::toResponse);
    }

    @Override
    public BookResponseDTO create(BookRequestDTO dto) {
        // validate trùng title
        if (bookRepository.existsByTitleIgnoreCase(dto.getTitle())) {
            throw new RuntimeException("Title đã tồn tại");
        }

        String imageUrl = null;
        if (dto.getImage() != null && !dto.getImage().isEmpty()) {
            imageUrl = uploadFileService.uploadFile(dto.getImage());
        }

        Book book = Book.builder()
                .title(dto.getTitle())
                .author(dto.getAuthor())
                .quantity(dto.getQuantity())
                .price(dto.getPrice())
                .imageUrl(imageUrl)
                .status(dto.isStatus())
                .build();

        return toResponse(bookRepository.save(book));
    }

    @Override
    public BookResponseDTO update(Long id, BookRequestDTO dto) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        // nếu đổi title thì mới check trùng
        if (!book.getTitle().equalsIgnoreCase(dto.getTitle())
                && bookRepository.existsByTitleIgnoreCase(dto.getTitle())) {
            throw new RuntimeException("Title đã tồn tại");
        }

        book.setTitle(dto.getTitle());
        book.setAuthor(dto.getAuthor());
        book.setQuantity(dto.getQuantity());
        book.setPrice(dto.getPrice());
        book.setStatus(dto.isStatus());

        MultipartFile newImage = dto.getImage();
        if (newImage != null && !newImage.isEmpty()) {
            String newImageUrl = uploadFileService.uploadFile(newImage);
            book.setImageUrl(newImageUrl);
        }

        return toResponse(bookRepository.save(book));
    }

    @Override
    public Page<BookResponseDTO> searchByTitle(String title, Pageable pageable) {
        return bookRepository.findByTitleContainingIgnoreCase(title, pageable).map(this::toResponse);
    }

    @Override
    public Page<BookResponseDTO> searchByAuthorAndQuantity(String author, Integer quantity, Pageable pageable) {
        return bookRepository
                .findByAuthorContainingIgnoreCaseAndQuantityGreaterThanEqual(author, quantity, pageable)
                .map(this::toResponse);
    }

    private BookResponseDTO toResponse(Book book) {
        return BookResponseDTO.builder()
                .bookId(book.getBookId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .quantity(book.getQuantity())
                .price(book.getPrice())
                .imageUrl(book.getImageUrl())
                .status(book.isStatus())
                .build();
    }
}
