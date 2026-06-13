package com.wodboard.entity;

import com.wodboard.enums.TipoWod;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "wod", indexes = {
    @Index(name = "idx_wod_fecha", columnList = "fecha")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
public class Wod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "dia_semana", nullable = false)
    private String diaSemana;

    @Column(nullable = false)
    private LocalDate fecha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoWod tipo;

    @OneToMany(mappedBy = "wod", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("orden ASC")
    @Builder.Default
    private List<BloqueWod> bloques = new ArrayList<>();

    @OneToMany(mappedBy = "wod", cascade = CascadeType.REMOVE, orphanRemoval = true)
    @Builder.Default
    private List<WodCompletado> completados = new ArrayList<>();
}
