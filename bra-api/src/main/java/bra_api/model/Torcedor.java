package bra_api.model;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "torcedores")
public class Torcedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O nome do torcedor e obrigatorio.")
    @Column(nullable = false, length = 120)
    private String nome;

    @NotBlank(message = "O e-mail e obrigatorio.")
    @Email(message = "Formato de e-mail invalido.")
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @NotBlank(message = "A senha e obrigatoria.")
    @Column(nullable = false, length = 255)
    private String senha;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clube_coracao_id")
    private Clube clubeCoracao;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "torcedor_atletas_favoritos",
        joinColumns = @JoinColumn(name = "torcedor_id"),
        inverseJoinColumns = @JoinColumn(name = "atleta_id")
    )
    private Set<Atleta> atletasFavoritos = new HashSet<>();

    // Construtor
    public Torcedor(
        String nome,
        String email,
        String senhaHash,
        Clube clubeCoracao
    ) {
        this.nome = nome;
        this.email = email;
        this.senha = senhaHash;
        this.clubeCoracao = clubeCoracao;
    }

    // Adiciona um atleta favorito à lista de favoritos do torcedor.
    public void favoritarAtleta(Atleta atleta) {
        if (atleta != null) {
            this.atletasFavoritos.add(atleta);
        }
    }

    // Remove um atleta da lista de favoritos do torcedor.
    public void desfavoritarAtleta(Atleta atleta) {
        if (atleta != null) {
            this.atletasFavoritos.remove(atleta);
        }
    }
}
