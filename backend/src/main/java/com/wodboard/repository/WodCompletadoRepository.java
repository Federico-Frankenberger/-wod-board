package com.wodboard.repository;

import com.wodboard.entity.WodCompletado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WodCompletadoRepository extends JpaRepository<WodCompletado, Long> {
    List<WodCompletado> findByUsuarioIdOrderByCompletadoEnDesc(Long usuarioId);
    List<WodCompletado> findByWodIdOrderByCompletadoEnAsc(Long wodId);
    boolean existsByWodIdAndUsuarioId(Long wodId, Long usuarioId);

    @Query("SELECT wc.usuario.id FROM WodCompletado wc GROUP BY wc.usuario.id ORDER BY COUNT(wc) DESC LIMIT 1")
    Optional<Long> findUsuarioIdMasActivo();

    @Query("SELECT wc.wod.id FROM WodCompletado wc GROUP BY wc.wod.id ORDER BY COUNT(wc) DESC LIMIT 1")
    Optional<Long> findWodIdMasPopular();

    @Query("SELECT wc.wod.id, COUNT(wc) FROM WodCompletado wc GROUP BY wc.wod.id")
    List<Object[]> countByWod();

    @Query("SELECT wc.wod.id, wc.escala, COUNT(wc) FROM WodCompletado wc GROUP BY wc.wod.id, wc.escala")
    List<Object[]> countByWodAndEscala();

    Optional<WodCompletado> findByWodIdAndUsuarioId(Long wodId, Long usuarioId);

    @Query("SELECT wc FROM WodCompletado wc JOIN FETCH wc.usuario JOIN FETCH wc.wod w WHERE w.fecha = :fecha")
    List<WodCompletado> findByWodFecha(@Param("fecha") LocalDate fecha);

    @Query("SELECT wc FROM WodCompletado wc JOIN FETCH wc.usuario JOIN FETCH wc.wod w WHERE w.fecha >= :inicio AND w.fecha <= :fin AND (wc.estado = 'COMPLETADO' OR wc.estado IS NULL)")
    List<WodCompletado> findCompletadosEntreFechas(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);
}
