package sn.mouhammad.isi.gestionlivres.entity;

import jakarta.persistence.*;
import javax.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "livres")
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class Livre {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le titre est obligatoire")
    @Size(min = 2, message = "Le titre doit contenir au moins 2 caracteres ")
    @Column(name = "titre", nullable = false)
    private String titre;

    @NotBlank(message = "L'auteur est obligatoire")
    @Column(name = "auteur", nullable = false)
    private String auteur;

    @Column(name = "annee")
    // annee entre 1900 et 2025
    @Min(value = 1900, message = "L'année doit être au moins 1900")
    @Max(value = 2025, message = "L'année ne peut pas dépasser 2025")
    @NotNull(message = "L'annee est obligatoire")
    private int annee;

    @Column(name = "prix")
    @Min(value = 0, message = "Le prix ne peut pas être négatif")
    @NotNull(message = "Le prix est obligatoire")
    private Double prix;

    // relation avec type livre obligatoire
    @NotNull(message = "Le type de livre est obligatoire")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_livre_id", nullable = false)
    @ToString.Exclude
    private TypeLivre typeLivre;

}
