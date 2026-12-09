package codequest.model;

import java.awt.Color;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Legge i corsi dai file di testo in /lezioni (formato descritto nel README). */
public final class LessonLoader {
    /** Ordine in cui i corsi compaiono nella schermata iniziale. */
    public static final String[] COURSE_IDS = {
            "html", "css", "javascript", "java", "cpp", "csharp", "php", "python", "assembly"
    };

    private LessonLoader() { }

    public static List<Course> loadAll() throws IOException {
        List<Course> courses = new ArrayList<>();
        for (String id : COURSE_IDS) {
            courses.add(load(id));
        }
        return courses;
    }

    static Course load(String id) throws IOException {
        String path = "/lezioni/" + id + ".txt";
        InputStream in = LessonLoader.class.getResourceAsStream(path);
        if (in == null) {
            in = openFallbackStream("lezioni/" + id + ".txt");
        }
        if (in == null) {
            throw new IOException("File delle lezioni non trovato: " + path);
        }
        Course course = new Course(id);
        Lesson lesson = null;
        Exercise ex = null;
        int exLine = 0;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            int n = 0;
            while ((line = r.readLine()) != null) {
                n++;
                if (line.trim().isEmpty() || line.startsWith("%%")) continue;
                if (line.startsWith("@")) {
                    close(ex, path, exLine);
                    ex = null;
                    if (line.equals("@corso")) continue;
                    if (line.startsWith("@lezione ")) {
                        lesson = new Lesson(line.substring(9).trim());
                        course.lessons.add(lesson);
                        continue;
                    }
                    if (lesson == null) throw error(path, n, "esercizio prima di @lezione");
                    ex = new Exercise(typeOf(line.trim(), path, n));
                    exLine = n;
                    lesson.exercises.add(ex);
                } else if (ex != null) {
                    parseExerciseLine(ex, line, path, n);
                } else {
                    parseCourseLine(course, line, path, n);
                }
            }
        }
        close(ex, path, exLine);
        if (course.lessons.isEmpty()) throw new IllegalStateException(path + ": nessuna lezione");
        for (Lesson l : course.lessons) {
            if (l.exercises.isEmpty()) {
                throw new IllegalStateException(path + ": lezione vuota '" + l.title + "'");
            }
        }
        return course;
    }

    private static Exercise.Type typeOf(String tag, String path, int n) {
        switch (tag) {
            case "@scelta": return Exercise.Type.SCELTA;
            case "@vf": return Exercise.Type.VERO_FALSO;
            case "@completa": return Exercise.Type.COMPLETA;
            case "@ordina": return Exercise.Type.ORDINA;
            case "@abbina": return Exercise.Type.ABBINA;
            default: throw error(path, n, "tag sconosciuto " + tag);
        }
    }

    private static void parseCourseLine(Course c, String line, String path, int n) {
        int colon = line.indexOf(':');
        if (colon < 0) throw error(path, n, "riga non valida");
        String key = line.substring(0, colon).trim();
        String value = line.substring(colon + 1).trim();
        switch (key) {
            case "nome": c.name = value; break;
            case "sigla": c.badge = value; break;
            case "descrizione": c.description = value; break;
            case "colore": c.color = Color.decode(value); break;
            case "ignoramaiuscole": c.ignoreCase = value.equalsIgnoreCase("si"); break;
            default: throw error(path, n, "chiave sconosciuta " + key);
        }
    }

    private static void parseExerciseLine(Exercise ex, String line, String path, int n) {
        if (line.startsWith("+ ")) {
            ex.correct = line.substring(2).trim();
        } else if (line.startsWith("- ")) {
            ex.wrong.add(line.substring(2).trim());
        } else if (line.startsWith("D: ")) {
            ex.prompt = line.substring(3).trim();
        } else if (line.startsWith("C: ")) {
            ex.code.add(line.substring(3)); // l'indentazione va conservata
        } else if (line.startsWith("S: ")) {
            ex.explanation = line.substring(3).trim();
        } else if (line.startsWith("R: ")) {
            String value = line.substring(3).trim();
            if (ex.type == Exercise.Type.VERO_FALSO) ex.correct = value;
            else ex.accepted.add(value);
        } else if (line.startsWith("T: ")) {
            for (String t : line.substring(3).split(" \\| ")) ex.tokens.add(t.trim());
        } else if (line.startsWith("X: ")) {
            for (String t : line.substring(3).split(" \\| ")) ex.wrong.add(t.trim());
        } else if (line.startsWith("P: ")) {
            String[] p = line.substring(3).split(" <-> ");
            if (p.length != 2) throw error(path, n, "coppia non valida, usa: sinistra <-> destra");
            ex.pairs.add(new String[] { p[0].trim(), p[1].trim() });
        } else {
            throw error(path, n, "riga non riconosciuta: " + line);
        }
    }

    private static void close(Exercise ex, String path, int line) {
        if (ex == null) return;
        String problem = ex.validate();
        if (problem != null) throw error(path, line, problem);
    }

    private static IllegalStateException error(String path, int line, String message) {
        return new IllegalStateException(path + ", riga " + line + ": " + message);
    }

    private static InputStream openFallbackStream(String relativePath) throws IOException {
        String[] candidates = {
            relativePath,
            "res/" + relativePath,
            "out/" + relativePath,
            "bin/" + relativePath,
            "CodeQuest/res/" + relativePath,
            "CodeQuest/out/" + relativePath,
            "CodeQuest/bin/" + relativePath
        };
        for (String cand : candidates) {
            java.nio.file.Path p = java.nio.file.Paths.get(cand);
            if (java.nio.file.Files.isRegularFile(p)) {
                return java.nio.file.Files.newInputStream(p);
            }
        }
        return null;
    }
}
