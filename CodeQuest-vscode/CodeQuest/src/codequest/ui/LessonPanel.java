package codequest.ui;

import codequest.model.Course;
import codequest.model.Exercise;
import codequest.model.LessonSession;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

/** Svolgimento di una lezione: esercizio, vite, correzione. */
final class LessonPanel extends JPanel {
    private final Course course;
    private final LessonSession session;
    private final Runnable onFinished;

    private final ProgressBar bar = new ProgressBar(Theme.GREEN);
    private final Hearts hearts = new Hearts();
    private final JScrollPane scroll = new JScrollPane();
    private final JPanel footer = new JPanel(new GridBagLayout());
    private final Face face = new Face();
    private final TextBlock feedbackTitle = new TextBlock("", Theme.font(Font.BOLD, 18), Theme.TEXT, false);
    private final TextBlock feedbackText = new TextBlock("", Theme.font(Font.PLAIN, 14), Theme.TEXT, false);
    private final VStack feedback = new VStack(2000, 4, 0);
    private final GameButton action = GameButton.primary("CONTROLLA", Theme.GREEN);
    private final GameButton danger = GameButton.primary("CONTINUA", Theme.RED);
    private ExerciseView view;
    private boolean checked;

    LessonPanel(Course course, LessonSession session, Runnable onQuit, Runnable onFinished) {
        super(new BorderLayout());
        this.course = course;
        this.session = session;
        this.onFinished = onFinished;
        setBackground(Theme.BG);

        JPanel top = new JPanel(new BorderLayout(18, 0));
        top.setBackground(Theme.BG);
        top.setBorder(BorderFactory.createEmptyBorder(16, 24, 8, 24));
        GameButton quit = GameButton.option("X", false);
        quit.getAccessibleContext().setAccessibleName("Esci dalla lezione");
        quit.addActionListener(e -> {
            int answer = JOptionPane.showConfirmDialog(this,
                    "Uscire dalla lezione? I progressi di questa partita andranno persi.",
                    "Esci", JOptionPane.YES_NO_OPTION);
            if (answer == JOptionPane.YES_OPTION) onQuit.run();
        });
        top.add(quit, BorderLayout.WEST);
        top.add(bar, BorderLayout.CENTER);
        top.add(hearts, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        add(scroll, BorderLayout.CENTER);

        buildFooter();
        add(footer, BorderLayout.SOUTH);

        action.addActionListener(e -> advance());
        danger.addActionListener(e -> advance());
        bindKeys();
        showExercise();
    }

    private void buildFooter() {
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(14, 24, 14, 24)));
        footer.setPreferredSize(new Dimension(800, 150));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.anchor = GridBagConstraints.CENTER;
        footer.add(face, c);

        feedback.add(feedbackTitle);
        feedback.add(feedbackText);
        JScrollPane textScroll = new JScrollPane(feedback);
        textScroll.setBorder(null);
        textScroll.setOpaque(false);
        textScroll.getViewport().setOpaque(false);
        textScroll.setPreferredSize(new Dimension(100, 100));
        textScroll.setMinimumSize(new Dimension(100, 40));
        c.gridx = 1;
        c.weightx = 1;
        c.weighty = 1;
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(0, 16, 0, 16);
        footer.add(textScroll, c);

        JPanel buttons = new JPanel(new BorderLayout());
        buttons.setOpaque(false);
        buttons.add(action, BorderLayout.CENTER);
        buttons.setPreferredSize(new Dimension(170, 52));
        buttons.setMinimumSize(new Dimension(170, 52));
        c.gridx = 2;
        c.weightx = 0;
        c.weighty = 0;
        c.fill = GridBagConstraints.NONE;
        c.insets = new Insets(0, 0, 0, 0);
        footer.add(buttons, c);
    }

    private void setActionButton(GameButton b) {
        JPanel holder = (JPanel) footer.getComponent(2);
        holder.removeAll();
        holder.add(b, BorderLayout.CENTER);
        holder.revalidate();
        holder.repaint();
    }

    private void bindKeys() {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "avanti");
        getActionMap().put("avanti", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { advance(); }
        });
        for (int i = 0; i < 9; i++) {
            final int index = i;
            getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, 0), "n" + i);
            getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD1 + i, 0), "n" + i);
            getActionMap().put("n" + i, new AbstractAction() {
                @Override public void actionPerformed(ActionEvent e) {
                    if (!checked) view.pressNumber(index);
                }
            });
        }
    }

    private void showExercise() {
        if (view != null) view.dispose();
        checked = false;
        Exercise ex = session.current();
        view = ExerciseView.create(ex, course.ignoreCase, this::updateButton, this::submit);
        scroll.setViewportView(view.panel);
        footer.setBackground(Theme.BG);
        face.set(Mascot.Mood.NEUTRAL);
        feedbackTitle.setForeground(Theme.MUTED);
        feedbackTitle.setText(ex.type == Exercise.Type.ABBINA ? "Trova tutte le coppie" : "Tocca a te!");
        feedbackText.setForeground(Theme.MUTED);
        feedbackText.setText("");
        setActionButton(action);
        action.relabel("CONTROLLA");
        updateButton();
        view.shown();
    }

    private void updateButton() {
        if (view != null && !checked) action.setEnabled(view.isReady());
    }

    /** Il tasto principale: prima controlla, poi passa oltre. */
    private void advance() {
        if (!checked) {
            submit();
        } else if (session.isCompleted() || session.isFailed()) {
            view.dispose();
            onFinished.run();
        } else {
            showExercise();
        }
    }

    private void submit() {
        if (checked || !view.isReady()) return;
        checked = true;
        Exercise ex = view.exercise;
        boolean correct = view.check();
        view.lock(correct);
        session.answer(correct);
        bar.setValue(session.progress());
        hearts.repaint();

        Color tone = correct ? Theme.darker(Theme.GREEN, 0.75) : Theme.darker(Theme.RED, 0.8);
        footer.setBackground(correct ? Theme.GREEN_BG : Theme.RED_BG);
        face.set(correct ? Mascot.Mood.HAPPY : Mascot.Mood.SAD);
        feedbackTitle.setForeground(tone);
        feedbackTitle.setText(correct ? "Esatto!" : "Non proprio...");
        String details = ex.explanation;
        if (!correct && !ex.solution().isEmpty()) {
            details = "Soluzione: " + ex.solution() + (details.isEmpty() ? "" : "\n" + details);
        }
        feedbackText.setForeground(Theme.TEXT);
        feedbackText.setText(details);

        GameButton next = correct ? action : danger;
        next.relabel("CONTINUA");
        next.setEnabled(true);
        setActionButton(next);
        footer.revalidate();
        footer.repaint();
    }

    private final class Hearts extends JComponent {
        Hearts() {
            setPreferredSize(new Dimension(LessonSession.MAX_HEARTS * 28, 40));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            for (int i = 0; i < LessonSession.MAX_HEARTS; i++) {
                Icons.heart(g2, 3 + i * 28, getHeight() / 2.0 - 11, 22,
                        i < session.hearts() ? Theme.RED : Theme.LOCKED);
            }
            g2.dispose();
        }
    }

    private static final class Face extends JComponent {
        private Mascot.Mood mood = Mascot.Mood.NEUTRAL;

        Face() {
            setPreferredSize(new Dimension(84, 84));
            setMinimumSize(new Dimension(84, 84));
        }

        void set(Mascot.Mood m) {
            mood = m;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            Mascot.paint(g2, 0, 0, 84, mood);
            g2.dispose();
        }
    }
}
