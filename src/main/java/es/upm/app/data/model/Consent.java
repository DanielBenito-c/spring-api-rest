package es.upm.app.data.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Builder
@Data //@ToString, @EqualsAndHashCode, @Getter, @Setter, @RequiredArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor  // required by JPA
@AllArgsConstructor  // required by Lombok - Builder
@Entity
public class Consent {
    @Id
    @GeneratedValue
    @EqualsAndHashCode.Include
    private Long id;
    @Column(nullable = false)
    private LocalDateTime grantedAt;
    @NotNull
    @Column(nullable = false)
    private String source;
    private LocalDateTime revokedAt;
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ConsentPurpose purpose;
    @NotNull
    @OneToOne(optional = false)
    private User user;

    public void onCreate() {
        this.grantedAt = LocalDateTime.now();
    }
}
