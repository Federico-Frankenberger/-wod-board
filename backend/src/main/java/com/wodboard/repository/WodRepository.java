package com.wodboard.repository;

import com.wodboard.entity.Wod;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WodRepository extends JpaRepository<Wod, Long> {
    List<Wod> findAllByOrderByFechaDesc();
    Optional<Wod> findFirstByFechaOrderByIdDesc(LocalDate fecha);
    List<Wod> findByFechaBetweenOrderByFechaAsc(LocalDate inicio, LocalDate fin);
}
