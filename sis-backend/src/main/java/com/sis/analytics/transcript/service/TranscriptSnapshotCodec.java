package com.sis.analytics.transcript.service;

import com.sis.analytics.transcript.model.TranscriptData;
import com.sis.analytics.transcript.model.TranscriptSemester;
import com.sis.analytics.transcript.model.TranscriptSubject;
import com.sis.analytics.transcript.model.TranscriptYear;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Turns {@link TranscriptData} into a canonical JSON snapshot and back, and hashes it.
 * <p>
 * The output is deterministic (fixed key order, plain decimal numbers), so the same data
 * always gives the same SHA-256 hash. It deliberately does not depend on Jackson, whose
 * package names differ between Spring Boot 3 and 4. Pure logic, no Spring.
 */
public final class TranscriptSnapshotCodec {

    private TranscriptSnapshotCodec() {
    }

    // ------------------------------------------------------------------ encode

    public static String encode(TranscriptData data) {
        StringBuilder out = new StringBuilder(4096);
        out.append('{');
        field(out, "cgpa", data.cgpa(), true);
        field(out, "computerScienceGpa", data.computerScienceGpa(), false);
        field(out, "creditsEarned", data.creditsEarned(), false);
        field(out, "degreeClass", data.degreeClass(), false);
        field(out, "electronicsGpa", data.electronicsGpa(), false);
        field(out, "facultyName", data.facultyName(), false);
        field(out, "generatedOn", data.generatedOn() == null ? null : data.generatedOn().toString(), false);
        field(out, "gpaCredits", data.gpaCredits(), false);
        field(out, "intakeYear", data.intakeYear(), false);
        field(out, "programme", data.programme(), false);
        field(out, "registrationNo", data.registrationNo(), false);
        out.append(",\"semesters\":[");
        for (int i = 0; i < data.semesters().size(); i++) {
            if (i > 0) {
                out.append(',');
            }
            semester(out, data.semesters().get(i));
        }
        out.append(']');
        field(out, "studentId", data.studentId(), false);
        field(out, "studentName", data.studentName(), false);
        field(out, "universityName", data.universityName(), false);
        out.append(",\"years\":[");
        for (int i = 0; i < data.years().size(); i++) {
            if (i > 0) {
                out.append(',');
            }
            TranscriptYear year = data.years().get(i);
            out.append('{');
            field(out, "credits", year.credits(), true);
            field(out, "gpa", year.gpa(), false);
            field(out, "level", year.level(), false);
            out.append('}');
        }
        out.append("]}");
        return out.toString();
    }

    private static void semester(StringBuilder out, TranscriptSemester semester) {
        out.append('{');
        field(out, "credits", semester.credits(), true);
        field(out, "gpa", semester.gpa(), false);
        field(out, "label", semester.label(), false);
        field(out, "level", semester.level(), false);
        field(out, "semesterNo", semester.semesterNo(), false);
        out.append(",\"subjects\":[");
        for (int i = 0; i < semester.subjects().size(); i++) {
            if (i > 0) {
                out.append(',');
            }
            TranscriptSubject subject = semester.subjects().get(i);
            out.append('{');
            field(out, "code", subject.code(), true);
            field(out, "credits", subject.credits(), false);
            field(out, "gpaSubject", subject.gpaSubject(), false);
            field(out, "grade", subject.grade(), false);
            field(out, "gradePoint", subject.gradePoint(), false);
            field(out, "medicalResit", subject.medicalResit(), false);
            field(out, "name", subject.name(), false);
            field(out, "repeat", subject.repeat(), false);
            out.append('}');
        }
        out.append("]}");
    }

    private static void field(StringBuilder out, String name, Object value, boolean first) {
        if (!first) {
            out.append(',');
        }
        out.append('"').append(name).append("\":");
        if (value == null) {
            out.append("null");
        } else if (value instanceof BigDecimal decimal) {
            out.append(decimal.toPlainString());
        } else if (value instanceof Number || value instanceof Boolean) {
            out.append(value);
        } else {
            string(out, value.toString());
        }
    }

    private static void string(StringBuilder out, String value) {
        out.append('"');
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (c < 0x20) {
                        out.append(String.format("\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
                }
            }
        }
        out.append('"');
    }

    // ------------------------------------------------------------------ hash

    /** Lower-case hex SHA-256 of the UTF-8 bytes of a snapshot. */
    public static String sha256(String snapshot) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(snapshot.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    // ------------------------------------------------------------------ decode

    public static TranscriptData decode(String json) {
        Map<String, Object> root = asMap(new Parser(json).parseDocument());
        List<TranscriptSemester> semesters = new ArrayList<>();
        for (Object item : asList(root.get("semesters"))) {
            Map<String, Object> semester = asMap(item);
            List<TranscriptSubject> subjects = new ArrayList<>();
            for (Object subjectItem : asList(semester.get("subjects"))) {
                Map<String, Object> subject = asMap(subjectItem);
                subjects.add(new TranscriptSubject(
                        str(subject.get("code")),
                        str(subject.get("name")),
                        integer(subject.get("credits")),
                        str(subject.get("grade")),
                        decimal(subject.get("gradePoint")),
                        bool(subject.get("gpaSubject")),
                        bool(subject.get("repeat")),
                        bool(subject.get("medicalResit"))));
            }
            semesters.add(new TranscriptSemester(
                    integer(semester.get("level")),
                    integer(semester.get("semesterNo")),
                    str(semester.get("label")),
                    decimal(semester.get("gpa")),
                    integer(semester.get("credits")),
                    subjects));
        }
        List<TranscriptYear> years = new ArrayList<>();
        for (Object item : asList(root.get("years"))) {
            Map<String, Object> year = asMap(item);
            years.add(new TranscriptYear(integer(year.get("level")), decimal(year.get("gpa")), integer(year.get("credits"))));
        }
        String generatedOn = str(root.get("generatedOn"));
        return new TranscriptData(
                str(root.get("universityName")),
                str(root.get("facultyName")),
                longValue(root.get("studentId")),
                str(root.get("registrationNo")),
                str(root.get("studentName")),
                str(root.get("programme")),
                root.get("intakeYear") == null ? null : integer(root.get("intakeYear")),
                semesters,
                years,
                decimal(root.get("computerScienceGpa")),
                decimal(root.get("electronicsGpa")),
                decimal(root.get("cgpa")),
                integer(root.get("gpaCredits")),
                integer(root.get("creditsEarned")),
                str(root.get("degreeClass")),
                generatedOn == null ? null : LocalDate.parse(generatedOn));
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> asMap(Object value) {
        if (!(value instanceof Map)) {
            throw new IllegalArgumentException("Transcript snapshot is malformed: object expected");
        }
        return (Map<String, Object>) value;
    }

    @SuppressWarnings("unchecked")
    private static List<Object> asList(Object value) {
        if (value == null) {
            return List.of();
        }
        if (!(value instanceof List)) {
            throw new IllegalArgumentException("Transcript snapshot is malformed: array expected");
        }
        return (List<Object>) value;
    }

    private static String str(Object value) {
        return value == null ? null : value.toString();
    }

    private static BigDecimal decimal(Object value) {
        return value == null ? null : (BigDecimal) value;
    }

    private static int integer(Object value) {
        return value == null ? 0 : ((BigDecimal) value).intValueExact();
    }

    private static Long longValue(Object value) {
        return value == null ? null : ((BigDecimal) value).longValueExact();
    }

    private static boolean bool(Object value) {
        return Boolean.TRUE.equals(value);
    }

    /** Minimal JSON parser for snapshots written by {@link #encode}. Numbers become BigDecimal. */
    private static final class Parser {
        private final String text;
        private int pos;

        Parser(String text) {
            this.text = text == null ? "" : text;
        }

        Object parseDocument() {
            Object value = parseValue();
            skipWhitespace();
            if (pos != text.length()) {
                throw error("unexpected trailing content");
            }
            return value;
        }

        private Object parseValue() {
            skipWhitespace();
            if (pos >= text.length()) {
                throw error("unexpected end of input");
            }
            char c = text.charAt(pos);
            if (c == '{') {
                return parseObject();
            }
            if (c == '[') {
                return parseArray();
            }
            if (c == '"') {
                return parseString();
            }
            if (text.startsWith("true", pos)) {
                pos += 4;
                return Boolean.TRUE;
            }
            if (text.startsWith("false", pos)) {
                pos += 5;
                return Boolean.FALSE;
            }
            if (text.startsWith("null", pos)) {
                pos += 4;
                return null;
            }
            return parseNumber();
        }

        private Map<String, Object> parseObject() {
            Map<String, Object> map = new LinkedHashMap<>();
            pos++; // {
            skipWhitespace();
            if (peek() == '}') {
                pos++;
                return map;
            }
            while (true) {
                skipWhitespace();
                String key = parseString();
                skipWhitespace();
                expect(':');
                map.put(key, parseValue());
                skipWhitespace();
                char c = next();
                if (c == '}') {
                    return map;
                }
                if (c != ',') {
                    throw error("',' or '}' expected");
                }
            }
        }

        private List<Object> parseArray() {
            List<Object> list = new ArrayList<>();
            pos++; // [
            skipWhitespace();
            if (peek() == ']') {
                pos++;
                return list;
            }
            while (true) {
                list.add(parseValue());
                skipWhitespace();
                char c = next();
                if (c == ']') {
                    return list;
                }
                if (c != ',') {
                    throw error("',' or ']' expected");
                }
            }
        }

        private String parseString() {
            expect('"');
            StringBuilder sb = new StringBuilder();
            while (true) {
                char c = next();
                if (c == '"') {
                    return sb.toString();
                }
                if (c != '\\') {
                    sb.append(c);
                    continue;
                }
                char escaped = next();
                switch (escaped) {
                    case '"' -> sb.append('"');
                    case '\\' -> sb.append('\\');
                    case '/' -> sb.append('/');
                    case 'b' -> sb.append('\b');
                    case 'f' -> sb.append('\f');
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    case 'u' -> {
                        if (pos + 4 > text.length()) {
                            throw error("bad unicode escape");
                        }
                        sb.append((char) Integer.parseInt(text.substring(pos, pos + 4), 16));
                        pos += 4;
                    }
                    default -> throw error("bad escape");
                }
            }
        }

        private BigDecimal parseNumber() {
            int start = pos;
            while (pos < text.length() && "+-0123456789.eE".indexOf(text.charAt(pos)) >= 0) {
                pos++;
            }
            if (start == pos) {
                throw error("value expected");
            }
            return new BigDecimal(text.substring(start, pos));
        }

        private void skipWhitespace() {
            while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) {
                pos++;
            }
        }

        private char peek() {
            return pos < text.length() ? text.charAt(pos) : '\0';
        }

        private char next() {
            if (pos >= text.length()) {
                throw error("unexpected end of input");
            }
            return text.charAt(pos++);
        }

        private void expect(char expected) {
            if (next() != expected) {
                throw error("'" + expected + "' expected");
            }
        }

        private IllegalArgumentException error(String message) {
            return new IllegalArgumentException("Transcript snapshot is malformed at position " + pos + ": " + message);
        }
    }
}
