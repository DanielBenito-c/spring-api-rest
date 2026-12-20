package es.upm.app.data.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import es.upm.app.data.validation.ValidDateRange;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
@Data //@ToString, @EqualsAndHashCode, @Getter, @Setter, @RequiredArgsConstructor
@ToString(onlyExplicitlyIncluded = true)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor  // required by JPA
@AllArgsConstructor  // required by Lombok - Builder
@ValidDateRange
@Entity
@Table(name = "ticket")
public class Ticket {

    @Id
    @GeneratedValue
    @EqualsAndHashCode.Include
    @ToString.Include
    private Long id;

    @NotNull(message = "user es obligatorio")
    @ManyToOne(optional = false)
    @JoinColumn(nullable = false)
    private User user;


    @NotNull(message = "park es obligatorio")
    @ManyToOne(optional = false)
    @JoinColumn(nullable = false)
    private Park park;

    @NotNull(message = "ticketType es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketType type;

    @NotNull(message = "price es obligatorio")
    @DecimalMin(value = "0.0", message = "price no puede ser negativo")
    @Column(nullable = false)
    private BigDecimal price;

    private LocalDate purchaseDate;

    @NotNull(message = "validDate es obligatorio")
    @Column(nullable = false)
    private LocalDate validDate;

    public enum TicketType {
        STANDARD,
        FAST_PASS
    }

    public void onCreate() {
        this.purchaseDate = LocalDate.now();
    }
}
