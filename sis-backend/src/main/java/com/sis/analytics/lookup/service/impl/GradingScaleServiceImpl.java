package com.sis.analytics.lookup.service.impl;

import com.sis.analytics.calculation.model.DefaultGradingScheme;
import com.sis.analytics.calculation.model.GradeBand;
import com.sis.analytics.calculation.model.GradingScheme;
import com.sis.analytics.lookup.entity.GradingScale;
import com.sis.analytics.lookup.repository.GradingScaleRepository;
import com.sis.analytics.lookup.service.GradingScaleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Runs outside any caller transaction (NOT_SUPPORTED), so a missing or empty table, before the
 * V400 migration exists, falls back to the default scale without marking a caller's
 * transaction (for example Member 03's) for rollback.
 */
@Service
@Transactional(propagation = Propagation.NOT_SUPPORTED)
public class GradingScaleServiceImpl implements GradingScaleService {

    private static final Logger log = LoggerFactory.getLogger(GradingScaleServiceImpl.class);

    private final GradingScaleRepository repository;
    private final AtomicBoolean fallbackWarned = new AtomicBoolean(false);

    public GradingScaleServiceImpl(GradingScaleRepository repository) {
        this.repository = repository;
    }

    @Override
    public GradingScheme currentScheme() {
        try {
            List<GradingScale> rows = repository.findAllByOrderBySortOrderAsc();
            if (!rows.isEmpty()) {
                return new GradingScheme(rows.stream().map(GradingScale::toBand).toList());
            }
            warnFallback("the grading_scale table is empty");
        } catch (DataAccessException ex) {
            warnFallback("the grading_scale table could not be read (" + ex.getClass().getSimpleName() + ")");
        }
        return DefaultGradingScheme.scheme();
    }

    @Override
    public List<GradeBand> getScale() {
        return currentScheme().bands();
    }

    @Override
    public GradeBand gradeForMarks(int totalMarks) {
        return currentScheme().forMarks(totalMarks)
                .orElseThrow(() -> new IllegalArgumentException("No grade covers " + totalMarks + " marks"));
    }

    @Override
    public BigDecimal gradePointFor(String grade) {
        return currentScheme().pointsFor(grade);
    }

    private void warnFallback(String reason) {
        if (fallbackWarned.compareAndSet(false, true)) {
            log.warn("M4 analytics: {}; using the default scale from section 7.4 until the V400 migration seeds it.",
                    reason);
        }
    }
}
