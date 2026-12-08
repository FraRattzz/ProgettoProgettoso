package codequest.model;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Properties;

/** Progressi salvati in ~/.codequest/progressi.properties. */
public final class Progress {
    private final Path file;
    private final Properties data = new Properties();

    Progress(Path file) {
        this.file = file;
    }

    public static Progress load() throws IOException {
        String dir = System.getProperty("codequest.home",
                Paths.get(System.getProperty("user.home"), ".codequest").toString());
        Progress p = new Progress(Paths.get(dir, "progressi.properties"));
        if (Files.exists(p.file)) {
            try (InputStream in = Files.newInputStream(p.file)) {
                p.data.load(in);
            }
        }
        return p;
    }

    /** Scrittura su file temporaneo e rinomina, così un'interruzione non corrompe i dati. */
    public void save() throws IOException {
        Files.createDirectories(file.getParent());
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        try (OutputStream out = Files.newOutputStream(tmp)) {
            data.store(out, "CodeQuest - progressi");
        }
        Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
    }

    private int number(String key) {
        try {
            return Integer.parseInt(data.getProperty(key, "0"));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public int xp() { return number("xp"); }

    /** Numero di lezioni completate in sequenza in un corso. */
    public int completed(Course c) {
        return Math.min(number("completate." + c.id), c.lessons.size());
    }

    public int stars(Course c, int lesson) {
        return number("stelle." + c.id + "." + lesson);
    }

    /** Giorni consecutivi di studio; si azzera se si salta un giorno intero. */
    public int streak() {
        LocalDate last = lastDay();
        if (last == null || last.isBefore(LocalDate.now().minusDays(1))) return 0;
        return number("serie");
    }

    private LocalDate lastDay() {
        String s = data.getProperty("ultimoGiorno");
        if (s == null) return null;
        try {
            return LocalDate.parse(s);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public void recordLesson(Course c, int lesson, int stars, int xp) {
        LocalDate today = LocalDate.now();
        if (!today.equals(lastDay())) {
            data.setProperty("serie", String.valueOf(streak() + 1));
            data.setProperty("ultimoGiorno", today.toString());
        }
        data.setProperty("xp", String.valueOf(xp() + xp));
        if (lesson == completed(c)) {
            data.setProperty("completate." + c.id, String.valueOf(lesson + 1));
        }
        if (stars > stars(c, lesson)) {
            data.setProperty("stelle." + c.id + "." + lesson, String.valueOf(stars));
        }
    }

    public void reset() {
        data.clear();
    }
}
