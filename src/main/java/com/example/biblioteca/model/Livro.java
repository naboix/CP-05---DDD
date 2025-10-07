package com.example.biblioteca.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Livro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Título não pode ser vazio")
    private String titulo;

    private String autor;

    private Integer ano;

    @Enumerated(EnumType.STRING)
    private Status status;

    public enum Status {
        DISPONIVEL,
        EMPRESTADO
    }

    @PrePersist
    public void prePersist() {
        if (status == null) status = Status.DISPONIVEL;
    }
}
