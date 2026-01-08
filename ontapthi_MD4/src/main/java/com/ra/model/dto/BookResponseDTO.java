package com.ra.model.dto;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class BookResponseDTO {
    private Long bookId;
    private String title;
    private String author;
    private Integer quantity;
    private Double price;
    private String imageUrl;
    private boolean status;
}
