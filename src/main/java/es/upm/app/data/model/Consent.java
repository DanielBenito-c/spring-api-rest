package es.upm.app.data.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;

@Builder
@Data //@ToString, @EqualsAndHashCode, @Getter, @Setter, @RequiredArgsConstructor
@ToString(onlyExplicitlyIncluded = true)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor  // required by JPA
@AllArgsConstructor  // required by Lombok - Builder
@Entity
public class Consent {

    @Id
    @GeneratedValue
    @EqualsAndHashCode.Include
    @ToString.Include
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

    @OneToOne
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private User user;

    public void onCreate() {
        this.grantedAt = LocalDateTime.now();
    }
}
