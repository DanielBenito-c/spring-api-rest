package es.upm.app.data.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Builder
@Data //@ToString, @EqualsAndHashCode, @Getter, @Setter, @RequiredArgsConstructor
@ToString(onlyExplicitlyIncluded = true)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor  // required by JPA
@AllArgsConstructor  // required by Lombok - Builder
@Entity
@Table(name = "attraction")
public class Attraction {

    @Id
    @GeneratedValue
    @EqualsAndHashCode.Include
    @ToString.Include
    private Long id;

    @NotBlank(message = "name es obligatorio")
    @Column(nullable = false) // Not Nullable, NO unique
    private String name;

    @Min(value = 0, message = "minHeightCm no puede ser negativa")
    private Integer minHeightCm;

    @NotNull(message = "capacity es obligatorio")
    @Positive(message = "capacity debe ser mayor que cero")
    @Column(nullable = false) // Not Nullable, NO unique
    private Integer capacity;
}
