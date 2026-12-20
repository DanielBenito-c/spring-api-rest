package es.upm.app.data.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import es.upm.app.data.validation.MinBirthYear;
import lombok.*;

import java.time.LocalDate;
import java.util.Objects;

@Builder
@Data //@ToString, @EqualsAndHashCode, @Getter, @Setter, @RequiredArgsConstructor
@ToString(onlyExplicitlyIncluded = true)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)  //solo ID
@NoArgsConstructor  // required by JPA
@AllArgsConstructor  // required by Lombok - Builder
@Entity
@Table(name = "appUser") // conflict with user table
public class User {

    private static final int MIN_BIRTH_YEAR = 1900;
    private static final int MAX_NAME_LENGTH = 50;

    @Id
    @GeneratedValue
    @EqualsAndHashCode.Include
    @ToString.Include
    private Long id;

    @NotBlank(message = "name es obligatorio")
    @Size(max = MAX_NAME_LENGTH, message = "name no puede superar los " + MAX_NAME_LENGTH + " caracteres")
    @Column(nullable = false, length = MAX_NAME_LENGTH) // Not Nullable, NO unique
    private String name;

    @NotNull(message = "email es obligatorio")
    @Email
    @Column(nullable = false, unique = true) // Not Nullable, Unique
    private String email;

    @NotNull(message = "dateOfBirth es obligatorio")
    @MinBirthYear(MIN_BIRTH_YEAR)
    @Column(nullable = false) // Not Nullable
    private LocalDate dateOfBirth;

    @NotNull(message = "gender es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false) // Not Nullable
    private Gender gender;

    @Column(nullable = false)
    private Boolean active; // Auto

    public enum Gender {
        MALE,
        FEMALE,
        NON_BINARY,
        OTHER,
        PREFER_NOT_TO_SAY
    }

    public void onCreate() {
        this.active = Objects.requireNonNullElse(this.active, true);
    }
}