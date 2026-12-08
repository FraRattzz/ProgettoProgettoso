package codequest.ui;

import codequest.model.Course;
import codequest.model.LessonSession;
import codequest.model.Progress;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import java.awt.Dimension;
import java.io.IOException;
import java.util.List;

/** Finestra principale: gestisce la navigazione tra le schermate. */
public final class AppFrame extends JFrame {
    private final List<Course> courses;
    private final Progress progress;

    public AppFrame(List<Course> courses, Progress progress) {
        super("CodeQuest - impara a programmare giocando");
        this.courses = courses;
        this.progress = progress;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(860, 640));
        setSize(1000, 760);
        setLocationRelativeTo(null);
        showHome();
    }

    private void show(JComponent screen) {
        setContentPane(screen);
        revalidate();
        repaint();
    }

    void showHome() {
        show(new HomePanel(courses, progress, this::showPath, () -> {
            progress.reset();
            save();
            showHome();
        }));
    }

    void showPath(Course course) {
        show(new PathPanel(course, progress, this::showHome, index -> startLesson(course, index)));
    }

    void startLesson(Course course, int index) {
        LessonSession session = new LessonSession(course.lessons.get(index));
        show(new LessonPanel(course, session, () -> showPath(course), () -> finish(course, index, session)));
    }

    private void finish(Course course, int index, LessonSession session) {
        if (!session.isFailed()) {
            progress.recordLesson(course, index, session.stars(), session.xpEarned());
            save();
        }
        show(new ResultPanel(session, () -> showPath(course), () -> startLesson(course, index)));
    }

    private void save() {
        try {
            progress.save();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Impossibile salvare i progressi:\n" + e.getMessage(),
                    "Errore", JOptionPane.WARNING_MESSAGE);
        }
    }
}
