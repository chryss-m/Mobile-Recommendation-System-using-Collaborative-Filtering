package com.chrysoula.front_thesis.quiz;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import java.util.ArrayList;
import java.util.List;

public class QuizViewModel extends ViewModel {

    private final MutableLiveData<List<Question>> questions = new MutableLiveData<>();
    private final MutableLiveData<List<Integer>> selections = new MutableLiveData<>();
    private final MutableLiveData<Boolean> finished = new MutableLiveData<>(false);

    public LiveData<List<Question>> getQuestions() { return questions; }
    public LiveData<List<Integer>> getSelections() { return selections; }
    public LiveData<Boolean> getFinished() { return finished; }

    public int totalQuestions() {
        List<Question> qs = questions.getValue();

        if(qs==null){
            return 0;
        }
        else{
            return qs.size();
        }
    }

    public void setQuestions(List<Question> data) {
        if (data == null) {
            data = new ArrayList<>();
        }

        questions.setValue(data);

        List<Integer> sel = new ArrayList<>();
        for (int i = 0; i < data.size(); i++){
            sel.add(-1);
        }
        selections.setValue(sel);
    }

    public void selectAnswer(int questionIndex, int choiceIndex) {

        List<Integer> sel = selections.getValue();
        if (sel == null) return;

        if (questionIndex < 0 || questionIndex >= sel.size()) return;

        sel.set(questionIndex, choiceIndex);
        selections.setValue(sel);
    }

    public int getAnsweredCount() {
        List<Integer> sel = selections.getValue();
        if (sel == null) return 0;

        int c = 0;
        for (int v : sel) if (v >= 0) c++;

        return c;
    }

    public void finishQuiz() {
        finished.setValue(true);
    }

}
