package com.sis.analytics.lookup.repository;

import com.sis.analytics.lookup.entity.GradingScale;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GradingScaleRepository extends JpaRepository<GradingScale, Long> {

    List<GradingScale> findAllByOrderBySortOrderAsc();
}
