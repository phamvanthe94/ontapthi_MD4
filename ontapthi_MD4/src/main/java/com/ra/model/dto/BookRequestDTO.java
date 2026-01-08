package com.ra.model.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class BookRequestDTO {

    @NotBlank(message = "Title không được để trống")
    private String title;

    @NotBlank(message = "Author không được để trống")
    private String author;

    @NotNull(message = "Quantity không được null")
    @Min(value = 0, message = "Quantity phải >= 0")
    private Integer quantity;

    @NotNull(message = "Price không được null")
    @Positive(message = "Price phải > 0")
    private Double price;

    // upload ảnh bìa
    private MultipartFile image;

    private boolean status;
}
