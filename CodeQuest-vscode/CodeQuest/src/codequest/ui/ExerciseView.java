package codequest.ui;

import codequest.model.Exercise;

import javax.swing.BorderFactory;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.JPanel;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** La parte interattiva di un esercizio. Una sottoclasse per ogni tipo. */
abstract class ExerciseView {
    final Exercise exercise;
    final VStack panel = new VStack(660, 16, 24);
    private final Runnable onChange;

    ExerciseView(Exercise exercise, String title, Runnable onChange) {
        this.exercise = exercise;
        this.onChange = onChange;
        panel.add(new TextBlock(title, Theme.font(Font.BOLD, 13), Theme.PRIMARY, false));
        panel.add(new TextBlock(exercise.prompt, Theme.font(Font.BOLD, 22), Theme.TEXT, false));
        if (!exercise.code.isEmpty()) panel.add(new CodeBlock(exercise.code));
    }

    static ExerciseView create(Exercise ex, boolean ignoreCase, Runnable onChange, Runnable onSubmit) {
        switch (ex.type) {
            case SCELTA: return new Choice(ex, onChange);
            case VERO_FALSO: return new Choice(ex, onChange);
            case COMPLETA: return new Fill(ex, ignoreCase, onChange, onSubmit);
            case ORDINA: return new Order(ex, onChange);
            case ABBINA: return new Match(ex, onChange, onSubmit);
            default: throw new IllegalArgumentException("Tipo non gestito: " + ex.type);
        }
    }

    final void changed() {
        onChange.run();
    }

    abstract boolean isReady();
    abstract boolean check();
    /** Blocca l'input e colora le risposte dopo la verifica. */
    abstract void lock(boolean correct);
    /** Scorciatoia da tastiera con i tasti numerici (parte da 0). */
    void pressNumber(int index) { }
    /** Chiamato quando la vista è visibile (per dare il focus). */
    void shown() { }
    /** Ferma eventuali animazioni. */
    void dispose() { }

    private static final class Choice extends ExerciseView {
        private final List<GameButton> buttons = new ArrayList<>();
        private GameButton selected;

        Choice(Exercise ex, Runnable onChange) {
            super(ex, ex.type == Exercise.Type.VERO_FALSO ? "VERO O FALSO?" : "SCEGLI LA RISPOSTA", onChange);
            List<String> options = new ArrayList<>();
            if (ex.type == Exercise.Type.VERO_FALSO) {
                Collections.addAll(options, "Vero", "Falso");
            } else {
                options.add(ex.correct);
                options.addAll(ex.wrong);
                Collections.shuffle(options);
            }
            for (String option : options) {
                GameButton b = GameButton.option(option, false);
                b.addActionListener(e -> select(b));
                buttons.add(b);
                panel.add(b);
            }
        }

        private void select(GameButton b) {
            if (!b.isEnabled()) return;
            selected = b;
            for (GameButton other : buttons) {
                other.setState(other == b ? GameButton.State.SELECTED : GameButton.State.NORMAL);
            }
            changed();
        }

        @Override boolean isReady() { return selected != null; }
        @Override boolean check() { return selected != null && selected.label().equals(exercise.correct); }

        @Override
        void lock(boolean correct) {
            for (GameButton b : buttons) {
                if (b.label().equals(exercise.correct)) b.setState(GameButton.State.CORRECT);
                else if (b == selected) b.setState(GameButton.State.WRONG);
                b.setEnabled(false);
            }
        }

        @Override
        void pressNumber(int index) {
            if (index < buttons.size()) select(buttons.get(index));
        }
    }

    private static final class Fill extends ExerciseView {
        private final JTextField field = new JTextField();
        private final boolean ignoreCase;

        Fill(Exercise ex, boolean ignoreCase, Runnable onChange, Runnable onSubmit) {
            super(ex, "COMPLETA IL CODICE", onChange);
            this.ignoreCase = ignoreCase;
            field.setFont(Theme.mono(Font.PLAIN, 20));
            field.setForeground(Theme.TEXT);
            field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.BLUE, 2, true),
                    BorderFactory.createEmptyBorder(10, 14, 10, 14)));
            field.getAccessibleContext().setAccessibleName("Risposta");
            field.addActionListener(e -> onSubmit.run());
            field.getDocument().addDocumentListener(new DocumentListener() {
                @Override public void insertUpdate(DocumentEvent e) { changed(); }
                @Override public void removeUpdate(DocumentEvent e) { changed(); }
                @Override public void changedUpdate(DocumentEvent e) { changed(); }
            });
            panel.add(new TextBlock("Scrivi la parte mancante:", Theme.font(Font.PLAIN, 14), Theme.MUTED, false));
            panel.add(field);
        }

        @Override boolean isReady() { return !field.getText().trim().isEmpty(); }
        @Override boolean check() { return exercise.matchesTyped(field.getText(), ignoreCase); }

        @Override
        void lock(boolean correct) {
            field.setEditable(false);
            field.setFocusable(false);
            field.setBackground(correct ? Theme.GREEN_BG : Theme.RED_BG);
        }

        @Override void shown() { SwingUtilities.invokeLater(field::requestFocusInWindow); }
    }

    private static final class Order extends ExerciseView {
        private final FlowBox answer = new FlowBox(52);
        private final FlowBox bank = new FlowBox(52);
        private boolean locked;

        Order(Exercise ex, Runnable onChange) {
            super(ex, "METTI IN ORDINE", onChange);
            List<String> all = new ArrayList<>(ex.tokens);
            all.addAll(ex.wrong);
            Collections.shuffle(all);
            // evita che le tessere escano già nell'ordine giusto
            if (all.equals(ex.tokens)) Collections.rotate(all, 1);
            for (String token : all) {
                GameButton source = GameButton.option(token, true);
                source.addActionListener(e -> take(source));
                bank.add(source);
            }
            panel.add(new TextBlock("La tua risposta (clicca una tessera per toglierla):",
                    Theme.font(Font.PLAIN, 14), Theme.MUTED, false));
            panel.add(answer);
            panel.add(new Separator());
            panel.add(bank);
        }

        private void take(GameButton source) {
            if (locked || !source.isEnabled()) return;
            source.setEnabled(false);
            source.setState(GameButton.State.GHOST);
            GameButton chip = GameButton.option(source.label(), true);
            chip.setState(GameButton.State.SELECTED);
            chip.addActionListener(e -> {
                if (locked) return;
                answer.remove(chip);
                source.setEnabled(true);
                source.setState(GameButton.State.NORMAL);
                refresh();
            });
            answer.add(chip);
            refresh();
        }

        private void refresh() {
            panel.revalidate();
            panel.repaint();
            changed();
        }

        private List<String> chosen() {
            List<String> list = new ArrayList<>();
            for (java.awt.Component c : answer.getComponents()) list.add(((GameButton) c).label());
            return list;
        }

        @Override boolean isReady() { return answer.getComponentCount() > 0; }
        @Override boolean check() { return chosen().equals(exercise.tokens); }

        @Override
        void lock(boolean correct) {
            locked = true;
            for (java.awt.Component c : answer.getComponents()) {
                ((GameButton) c).setState(correct ? GameButton.State.CORRECT : GameButton.State.WRONG);
            }
        }
    }

    /** Abbinamento a coppie: l'esercizio si conclude quando sono tutte trovate. */
    private static final class Match extends ExerciseView {
        private final List<Timer> timers = new ArrayList<>();
        private GameButton leftSelected;
        private GameButton rightSelected;
        private int found;

        Match(Exercise ex, Runnable onChange, Runnable onSubmit) {
            super(ex, "ABBINA LE COPPIE", onChange);
            List<String[]> left = new ArrayList<>(ex.pairs);
            List<String[]> right = new ArrayList<>(ex.pairs);
            Collections.shuffle(left);
            Collections.shuffle(right);
            JPanel grid = new JPanel(new GridLayout(left.size(), 2, 14, 10));
            grid.setOpaque(false);
            for (int i = 0; i < left.size(); i++) {
                GameButton l = GameButton.option(left.get(i)[0], true);
                GameButton r = GameButton.option(right.get(i)[1], false);
                l.putClientProperty("pair", left.get(i));
                r.putClientProperty("pair", right.get(i));
                l.addActionListener(e -> pick(l, true, onSubmit));
                r.addActionListener(e -> pick(r, false, onSubmit));
                grid.add(l);
                grid.add(r);
            }
            grid.setPreferredSize(new java.awt.Dimension(600, left.size() * 68));
            panel.add(grid);
        }

        private void pick(GameButton b, boolean isLeft, Runnable onSubmit) {
            if (!b.isEnabled()) return;
            GameButton previous = isLeft ? leftSelected : rightSelected;
            if (previous != null) previous.setState(GameButton.State.NORMAL);
            b.setState(GameButton.State.SELECTED);
            if (isLeft) leftSelected = b;
            else rightSelected = b;
            if (leftSelected == null || rightSelected == null) return;

            GameButton l = leftSelected;
            GameButton r = rightSelected;
            leftSelected = null;
            rightSelected = null;
            if (l.getClientProperty("pair") == r.getClientProperty("pair")) {
                for (GameButton done : new GameButton[] { l, r }) {
                    done.setState(GameButton.State.CORRECT);
                    done.setEnabled(false);
                }
                if (++found == exercise.pairs.size()) {
                    changed();
                    onSubmit.run();
                }
            } else {
                l.setState(GameButton.State.WRONG);
                r.setState(GameButton.State.WRONG);
                Timer t = new Timer(500, e -> {
                    for (GameButton x : new GameButton[] { l, r }) {
                        if (x.isEnabled() && x != leftSelected && x != rightSelected) {
                            x.setState(GameButton.State.NORMAL);
                        }
                    }
                });
                t.setRepeats(false);
                timers.add(t);
                t.start();
            }
        }

        @Override boolean isReady() { return found == exercise.pairs.size(); }
        @Override boolean check() { return isReady(); }
        @Override void lock(boolean correct) { }
        @Override void dispose() { timers.forEach(Timer::stop); }
    }
}
