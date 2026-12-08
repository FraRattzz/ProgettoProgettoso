package codequest.model;

import java.util.ArrayList;
import java.util.List;

public final class Lesson {
    public final String title;
    public final List<Exercise> exercises = new ArrayList<>();

    public Lesson(String title) {
        this.title = title;
    }
}
