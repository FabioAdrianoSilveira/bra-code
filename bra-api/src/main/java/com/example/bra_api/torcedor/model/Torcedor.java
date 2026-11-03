package com.example.bra_api.torcedor.model;

import jakarta.annotation.Nullable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Entidade que representa o Torcedor no sistema Brasileirão Analyst.
 * Segue o modelo definido no caso de uso UC 01 - Manter cadastro.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "senha")
@Entity
@Table(name = "torcedores")
public class Torcedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private @Nullable Long id;

    @NotBlank(message = "O nome é obrigatório!")
    @Column(nullable = false)
    private String nome;

    @NotBlank(message = "O e-mail é obrigatório!")
    @Email(message = "Formato de e-mail inválido!")
    @Column(nullable = false, unique = true)
    private String email;

    @NotBlank(message = "A senha é obrigatória!")
    @Column(nullable = false)
    private String senha;

    @NotBlank(message = "O clube é obrigatório!")
    @Column(nullable = false)
    private String clube;

    public Torcedor(String nome, String email, String senha, String clube) {
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.clube = clube;
    }
}

