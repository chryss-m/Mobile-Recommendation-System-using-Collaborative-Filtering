package com.chrysoula.front_thesis.quiz;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.chrysoula.front_thesis.R;
import java.util.List;

//fragment that displays a single question with the button choices and a next button to move to the following question
public class QuestionFragment extends Fragment {

    private static final String ARG_INDEX = "arg_index";   //which question should be displayed

    public static QuestionFragment newInstance(int index) {

        Bundle b = new Bundle();
        b.putInt(ARG_INDEX, index); //which question to display

        QuestionFragment f = new QuestionFragment();
        f.setArguments(b);
        return f;
    }

    private QuizViewModel vm;
    private int index;


    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup container, @Nullable Bundle s) {
        return inf.inflate(R.layout.fragment_question, container, false);
    }

    @SuppressLint("DefaultLocale")
    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);

        vm = new ViewModelProvider(requireActivity()).get(QuizViewModel.class);

        index = requireArguments().getInt(ARG_INDEX);  //read which question index is this fragment responsible for

        TextView tvQ = v.findViewById(R.id.tvQuestion);
        RadioGroup rg = v.findViewById(R.id.radioGroup);
        RadioButton r1 = v.findViewById(R.id.choice1);
        RadioButton r2 = v.findViewById(R.id.choice2);
        RadioButton r3 = v.findViewById(R.id.choice3);
        RadioButton r4 = v.findViewById(R.id.choice4);
        RadioButton r5 = v.findViewById(R.id.choice5);
        Button btnNext = v.findViewById(R.id.btnNext);

        //load the questions list from view model
        List<Question> qs = vm.getQuestions().getValue();

        if (qs == null || index < 0 || index >= qs.size()) {
            btnNext.setEnabled(false);
            return;
        }

        Question q = qs.get(index);
        tvQ.setText(String.format("Q%d. %s", index + 1, q.text));

        //4 choices
        r1.setText(q.choices.get(0));
        r2.setText(q.choices.get(1));
        r3.setText(q.choices.get(2));
        r4.setText(q.choices.get(3));

        //5th choice appears only in the last question
        if (q.choices.size() >= 5) {
            r5.setText(q.choices.get(4));
            r5.setVisibility(View.VISIBLE);
        }
        else {
            r5.setVisibility(View.GONE);
        }

        btnNext.setEnabled(false);  //initially disabled -> user selects an answer --> enabled


        final int[] ids = (q.choices.size() >= 5)
                ? new int[]{ R.id.choice1, R.id.choice2, R.id.choice3, R.id.choice4, R.id.choice5 }
                : new int[]{ R.id.choice1, R.id.choice2, R.id.choice3, R.id.choice4 };

        List<Integer> sel = vm.getSelections().getValue();
        if (sel != null) {

            Integer prev = sel.get(index);

            if (prev != null && prev >= 0 && prev < ids.length) {
                rg.check(ids[prev]);
                btnNext.setEnabled(true);
            }
        }

        rg.setOnCheckedChangeListener((group, checkedId) -> {
            btnNext.setEnabled(checkedId != -1);
        });


        //Next button listener--> find what user chose, save it to vm and ask the activity to go to the next question
        btnNext.setOnClickListener(b -> {

            int checkedId = rg.getCheckedRadioButtonId();
            int chosen = -1;
            for (int i = 0; i < ids.length; i++) {
                if (checkedId == ids[i]) {
                    chosen = i;
                    break;
                }
            }

            if (chosen >= 0) {
                vm.selectAnswer(index, chosen);
                ((QuizActivity) requireActivity()).goNext();
            }
        });
    }
}
