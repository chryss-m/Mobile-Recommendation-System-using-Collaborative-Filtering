package com.chrysoula.front_thesis.quiz;

import java.util.List;

//question--> text for the question and a list of choices
public class Question {
    public final String text;
    public final List<String> choices;

    public Question(String text, List<String> choices) {
        this.text = text;
        this.choices = choices;
    }
}
