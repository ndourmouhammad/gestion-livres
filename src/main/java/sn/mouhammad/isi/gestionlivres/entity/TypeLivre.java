package sn.mouhammad.isi.gestionlivres.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "type_livres")
@Getter
@Setter
@NoArgsConstructor
public class TypeLivre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    @Column(name = "nom",  nullable = false, unique = true)
    private String nom;

    @Override
    public String toString() {
        return nom;
    }

    @OneToMany(mappedBy = "typeLivre", cascade = CascadeType.ALL)
    @ToString.Exclude
    private List<Livre> livres = new ArrayList<>();

}
