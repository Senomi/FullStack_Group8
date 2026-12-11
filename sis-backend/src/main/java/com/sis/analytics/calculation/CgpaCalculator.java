package com.sis.analytics.calculation;

import com.sis.analytics.calculation.model.DegreeClass;
import com.sis.analytics.calculation.model.DegreeClassBands;
import com.sis.analytics.calculation.model.GpaFigure;
import com.sis.analytics.calculation.model.ResolvedSubject;

import java.util.List;

/** Overall CGPA (all counted subjects to date) and the degree class from configurable bands. */
public class CgpaCalculator {

    private final DegreeClassBands bands;

    public CgpaCalculator(DegreeClassBands bands) {
        this.bands = bands;
    }

    public GpaFigure calculate(List<ResolvedSubject> subjects) {
        return GpaMath.weightedAverage(subjects);
    }

    public DegreeClass degreeClass(GpaFigure cgpa) {
        return cgpa.hasCredits() ? bands.classify(cgpa.gpa()) : null;
    }
}
