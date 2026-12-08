package codequest;

import codequest.model.Course;
import codequest.model.LessonLoader;
import codequest.model.Progress;
import codequest.ui.AppFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.util.List;

/** Punto di ingresso di CodeQuest. */
public final class Main {
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            try {
                List<Course> courses = LessonLoader.loadAll();
                new AppFrame(courses, Progress.load()).setVisible(true);
            } catch (IOException | IllegalStateException e) {
                JOptionPane.showMessageDialog(null, "Impossibile avviare CodeQuest:\n" + e.getMessage(),
                        "Errore", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
