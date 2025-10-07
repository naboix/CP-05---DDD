package com.example.biblioteca.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Emprestimo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Livro livro;

    @ManyToOne(optional = false)
    private Usuario usuario;

    @NotNull(message = "Data de retirada é obrigatória")
    private LocalDate dataRetirada;

    @NotNull(message = "Data prevista para devolução é obrigatória")
    private LocalDate dataPrevistaDevolucao;

    private LocalDate dataDevolucao;

    public boolean isAtivo() {
        return dataDevolucao == null;
    }
}
