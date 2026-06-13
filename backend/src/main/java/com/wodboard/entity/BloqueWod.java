package com.wodboard.entity;

import com.wodboard.enums.TipoWod;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "bloque_wod")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
public class BloqueWod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wod_id", nullable = false)
    private Wod wod;

    @Column(nullable = false)
    private Integer orden;

    @Column(nullable = false)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column
    private TipoWod tipo;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String descripcion;

    @Column(columnDefinition = "TEXT")
    private String observaciones;

    @Column
    private String duracion;
}
