package org.example.librarymanagementsystem.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookForm {

    private Long id;

    @NotBlank
    private String title;

    @NotBlank
    private String isbn;

    @NotNull
    @Min(1)
    private Integer totalCopies;

    @NotNull
    @Min(0)
    private Integer availableCopies;

    @NotNull
    private Long authorId;
}
