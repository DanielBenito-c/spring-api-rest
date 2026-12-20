package es.upm.app.data.model;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;


@Data //@ToString, @EqualsAndHashCode, @Getter, @Setter, @RequiredArgsConstructor
@ToString(onlyExplicitlyIncluded = true)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor(access = AccessLevel.PROTECTED)  // required by JPA
@Entity
@Table(name = "park")
public class Park {

    @Id
    @GeneratedValue
    @EqualsAndHashCode.Include
    @ToString.Include
    private Long id;

    @NotBlank(message = "name es obligatorio")
    @Column(nullable = false) // Not Nullable, NO unique
    private String name;

    @NotBlank(message = "address es obligatorio")
    @Column(nullable = false) // Not Nullable, NO unique
    private String address;

    @NotNull(message = "openingTime es obligatorio")
    @Column(nullable = false) // Not Nullable, NO unique
    private LocalTime openingTime;

    @NotNull(message = "closingTime es obligatorio")
    @Column(nullable = false) // Not Nullable, NO unique
    private LocalTime closingTime;

    @Valid
    @NotEmpty(message = "zones debe tener al menos una zona")
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "park_id", nullable = false)
    private List<Zone> zones = new ArrayList<>();

    @Builder
    public Park(String name,
                String address,
                LocalTime openingTime,
                LocalTime closingTime,
                String zoneName,
                String zoneTheme) {
        this.name = name;
        this.address = address;
        this.openingTime = openingTime;
        this.closingTime = closingTime;
        this.addZone(zoneName, zoneTheme);
    }

    public Zone addZone(String name, String theme) {
        Zone zone = Zone.builder().name(name).theme(theme).build();
        this.zones.add(zone);
        return zone;
    }
}
