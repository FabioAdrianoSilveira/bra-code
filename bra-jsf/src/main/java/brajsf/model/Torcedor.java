package brajsf.model;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Modelo de Torcedor para o frontend JSF.
 * Segue o modelo da aula de LP2 e o caso de uso UC 01.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "senha")
public class Torcedor implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String nome;
    private String email;
    private String senha;
    private String clube;

    public Torcedor(String nome, String email, String senha, String clube) {
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.clube = clube;
    }
}

