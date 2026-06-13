package com.wodboard.entity;

import com.wodboard.enums.Escala;
import com.wodboard.enums.EstadoEjecucion;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "wod_completado",
    uniqueConstraints = @UniqueConstraint(name = "uk_wod_usuario", columnNames = {"wod_id", "usuario_id"}),
    indexes = {
        @Index(name = "idx_wod_completado_usuario", columnList = "usuario_id"),
        @Index(name = "idx_wod_completado_wod", columnList = "wod_id")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
public class WodCompletado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "wod_id", nullable = false)
    private Wod wod;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "completado_en", nullable = false)
    private LocalDateTime completadoEn;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Escala escala;

    @Column(columnDefinition = "TEXT")
    private String nota;

    @Column(name = "duracion_segundos")
    private Integer duracionSegundos;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado")
    private EstadoEjecucion estado;
}
