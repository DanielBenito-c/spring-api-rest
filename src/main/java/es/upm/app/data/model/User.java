package es.upm.app.data.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.Objects;

@Builder
@Data //@ToString, @EqualsAndHashCode, @Getter, @Setter, @RequiredArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)  //solo ID
@NoArgsConstructor  // required by JPA
@AllArgsConstructor  // required by Lombok - Builder
@Entity
@Table(name = "appUser") // conflict with user table
public class User {
    @Id
    @GeneratedValue
    @EqualsAndHashCode.Include
    private Long id;
    @NotNull
    @Size(min = 3, max = 20)
    @Column(nullable = false, unique = true)
    private String name;
    @Email
    @Column(unique = true)
    private String email; // Nullable
    @Min(0)
    @Max(150)
    private Integer age;  // Nullable
    @Column(nullable = false)
    private Boolean active;  // Auto

    public void onCreate() {
        this.active = Objects.requireNonNullElse(this.active, true);
    }
}