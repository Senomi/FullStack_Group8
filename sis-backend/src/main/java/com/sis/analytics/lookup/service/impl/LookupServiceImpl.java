package com.sis.analytics.lookup.service.impl;

import com.sis.analytics.integration.port.AcademicCatalogPort;
import com.sis.analytics.integration.port.StudentDirectoryPort;
import com.sis.analytics.integration.port.dto.AcademicYearInfo;
import com.sis.analytics.integration.port.dto.StudentInfo;
import com.sis.analytics.lookup.dto.AcademicYearResponse;
import com.sis.analytics.lookup.dto.BatchResponse;
import com.sis.analytics.lookup.dto.GradingScaleResponse;
import com.sis.analytics.lookup.dto.LookupStudentResponse;
import com.sis.analytics.lookup.service.GradingScaleService;
import com.sis.analytics.lookup.service.LookupService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

@Service
public class LookupServiceImpl implements LookupService {

    private final GradingScaleService gradingScale;
    private final StudentDirectoryPort students;
    private final AcademicCatalogPort catalog;

    public LookupServiceImpl(GradingScaleService gradingScale, StudentDirectoryPort students,
                             AcademicCatalogPort catalog) {
        this.gradingScale = gradingScale;
        this.students = students;
        this.catalog = catalog;
    }

    @Override
    public List<GradingScaleResponse> gradingScale() {
        return gradingScale.getScale().stream().map(GradingScaleResponse::from).toList();
    }

    @Override
    public List<BatchResponse> batches() {
        Map<Integer, long[]> counts = new TreeMap<>(Comparator.reverseOrder());
        for (StudentInfo student : students.findAll()) {
            if (student.intakeYear() == null) {
                continue;
            }
            long[] count = counts.computeIfAbsent(student.intakeYear(), y -> new long[2]);
            count[0]++;
            if (student.isActive()) {
                count[1]++;
            }
        }
        List<BatchResponse> batches = new ArrayList<>();
        counts.forEach((year, count) -> batches.add(new BatchResponse(year, count[0], count[1])));
        return batches;
    }

    @Override
    public List<AcademicYearResponse> academicYears() {
        return catalog.findAcademicYears().stream()
                .sorted(Comparator.comparing(AcademicYearInfo::startDate,
                        Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .map(AcademicYearResponse::from)
                .toList();
    }

    @Override
    public List<LookupStudentResponse> students(Integer intakeYear, String query) {
        List<StudentInfo> pool = intakeYear == null ? students.findAll() : students.findByIntakeYear(intakeYear);
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return pool.stream()
                .filter(s -> needle.isEmpty()
                        || (s.registrationNo() != null && s.registrationNo().toLowerCase(Locale.ROOT).contains(needle))
                        || (s.fullName() != null && s.fullName().toLowerCase(Locale.ROOT).contains(needle)))
                .sorted(Comparator.comparing(StudentInfo::registrationNo, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(LookupStudentResponse::from)
                .toList();
    }
}
