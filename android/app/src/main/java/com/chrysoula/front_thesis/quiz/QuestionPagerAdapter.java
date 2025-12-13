package com.chrysoula.front_thesis.quiz;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import java.util.List;

//adapter that creates a QuestionFragment per position
public class QuestionPagerAdapter extends FragmentStateAdapter {

    private final QuizViewModel vm;

    public QuestionPagerAdapter(@NonNull FragmentActivity activity) {

        super(activity);
        this.vm = new ViewModelProvider(activity).get(QuizViewModel.class);  //get activity scoped vm so all the fragments read/write same quiz
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return QuestionFragment.newInstance(position);  //one page per question
    }

    @Override
    public int getItemCount() {

        List<Question> qs = vm.getQuestions().getValue();    //if the questions list is null, return 0 else return the size
        return (qs == null) ? 0 : qs.size();
    }
}
