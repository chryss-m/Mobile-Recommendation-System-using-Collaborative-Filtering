package com.chrysoula.front_thesis.quiz;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ProgressBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;
import com.chrysoula.front_thesis.R;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class QuizActivity extends AppCompatActivity {

    private ViewPager2 pager;
    private ProgressBar progress;
    private QuizViewModel vm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        //all fragments share the same vm --> same quiz
        vm = new ViewModelProvider(this).get(QuizViewModel.class);

        List<Question> custom = new ArrayList<>();

        //QUESTIONS- ANSWERS
        custom.add(new Question(
                "How many people are you?",
                Arrays.asList("Just me", "2", "3–5", "6+")
        ));

        custom.add(new Question(
                "Mood",
                Arrays.asList("Calm — chat/relax",
                        "Active — walk/beach etc.",
                        "Lively — music/event/crowds",
                        "Social — friends/low-noise")
        ));

        custom.add(new Question(
                "Appetite for food",
                Arrays.asList("None", "Coffee/Snack", "Full meal", "Drinks")
        ));

        custom.add(new Question(
                "Indoor vs Outdoor",
                Arrays.asList("Indoor only", "Prefer indoor", "Outdoor only", "Prefer outdoor", "No preference")
        ));

        custom.add(new Question(
                "Max travel time",
                Arrays.asList("5–10 min", "15–25 min", "30–45 min", "60+ min")
        ));

        vm.setQuestions(custom);

        progress = findViewById(R.id.progress);
        pager = findViewById(R.id.pager);
        pager.setUserInputEnabled(false);


        //adapter that creates a QuestionFragment per position
        QuestionPagerAdapter adapter = new QuestionPagerAdapter(this);
        pager.setAdapter(adapter);

        //for progress bar configuration
        final int total = vm.totalQuestions();
        progress.setMax(total);

        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override public void onPageSelected(int position) {

                super.onPageSelected(position);
                progress.setProgress(position + 1);
            }
        });

        //observe the finish from the view model --> when true, go to the results activity
        vm.getFinished().observe(this, finished -> {
            if (Boolean.TRUE.equals(finished)) {

                Intent i = new Intent(QuizActivity.this, ResultsActivity.class);
                i.putExtra("total", vm.totalQuestions());   //pass total num of questions

                List<Integer> sel = vm.getSelections().getValue();
                ArrayList<Integer> list = (sel != null) ? new ArrayList<>(sel) : new ArrayList<>();
                i.putIntegerArrayListExtra("selections", list);

                startActivity(i);
                finish();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    //called when the next button is pressed
    public void goNext() {
        int next = pager.getCurrentItem() + 1;

        if (next < vm.totalQuestions()) {
            pager.setCurrentItem(next, true);
        }
        else {
            vm.finishQuiz();
        }
    }
}
