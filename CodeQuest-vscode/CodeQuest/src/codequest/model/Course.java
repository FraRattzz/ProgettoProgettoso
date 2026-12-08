package codequest.model;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/** Il corso di un linguaggio. */
public final class Course {
    public final String id;
    public String name;
    public String badge;
    public String description = "";
    public Color color = Color.GRAY;
    public boolean ignoreCase;
    public final List<Lesson> lessons = new ArrayList<>();

    public Course(String id) {
        this.id = id;
        this.name = id;
        this.badge = id;
    }
}
