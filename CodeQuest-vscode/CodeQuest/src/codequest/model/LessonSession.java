package codequest.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/** Stato di una partita: coda degli esercizi, vite e punteggio. */
public final class LessonSession {
    public static final int MAX_HEARTS = 5;

    private final Deque<Exercise> queue = new ArrayDeque<>();
    private final int total;
    private int solved;
    private int attempts;
    private int mistakes;
    private int hearts = MAX_HEARTS;

    public LessonSession(Lesson lesson) {
        List<Exercise> list = new ArrayList<>(lesson.exercises);
        Collections.shuffle(list);
        queue.addAll(list);
        total = list.size();
    }

    public Exercise current() {
        return queue.peekFirst();
    }

    /** Registra l'esito. Gli esercizi sbagliati tornano in fondo alla coda. */
    public void answer(boolean correct) {
        Exercise ex = queue.pollFirst();
        if (ex == null) return;
        attempts++;
        if (correct) {
            solved++;
        } else {
            mistakes++;
            hearts--;
            queue.addLast(ex);
        }
    }

    public int hearts() { return hearts; }
    public int mistakes() { return mistakes; }
    public double progress() { return (double) solved / total; }
    public boolean isFailed() { return hearts <= 0; }
    public boolean isCompleted() { return queue.isEmpty(); }

    public int accuracyPercent() {
        return attempts == 0 ? 0 : Math.round(100f * solved / attempts);
    }

    /** 3 stelle senza errori, 2 con uno o due errori, altrimenti 1. */
    public int stars() {
        return mistakes == 0 ? 3 : mistakes <= 2 ? 2 : 1;
    }

    /** 10 XP per la lezione, più 5 se è perfetta. */
    public int xpEarned() {
        return mistakes == 0 ? 15 : 10;
    }
}
