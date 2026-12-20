package es.upm.app.data.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Builder
@Data //@ToString, @EqualsAndHashCode, @Getter, @Setter, @RequiredArgsConstructor
@ToString(onlyExplicitlyIncluded = true)
@EqualsAndHashCode(onlyExplicitlyIncluded = true) //solo ID
@NoArgsConstructor  // required by JPA
@AllArgsConstructor  // required by Lombok - Builder
@Entity
@Table(name = "zone")
public class Zone {

    @Id
    @GeneratedValue
    @EqualsAndHashCode.Include
    @ToString.Include
    private Long id;

    @NotBlank(message = "name es obligatorio")
    @Column(nullable = false) // Not Nullable, NO unique
    private String name;

    @NotBlank(message = "theme es obligatorio")
    @Column(nullable = false) // Not Nullable, NO unique
    private String theme;

    @Builder.Default
    @OneToMany
    @JoinColumn(name = "zone_id")
    private List<Attraction> attractions = new ArrayList<>();

    public void addAttraction(Attraction attraction) {
        if (attraction == null) {
            throw new IllegalArgumentException("attraction es obligatoria");
        }
        if (this.attractions.contains(attraction)) {
            throw new IllegalArgumentException("la attraction ya está en la zona");
        }
        this.attractions.add(attraction);
    }
}
