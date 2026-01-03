package com.example.superquiz;

import android.content.DialogInterface;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import com.example.superquiz.databinding.FragmentQuizBinding;

import java.util.Arrays;
import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link QuizFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class QuizFragment extends Fragment implements View.OnClickListener {

    private FragmentQuizBinding binding;
    private QuestionBank mQuestionBank;
    private Question mCurrentQuestion;
    private int mScore;
    private int mNumberOfQuestions;
    private boolean mAnswerSelected;

    private static final String ARG_USERNAME = "ARG_USERNAME";
    private String mUserName;
    
    public QuizFragment() {
        // Required empty public constructor
    }

    public static QuizFragment newInstance(String userName) {
        QuizFragment fragment = new QuizFragment();
        Bundle args = new Bundle();
        args.putString(ARG_USERNAME, userName);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        if (getArguments() != null) {
            mUserName = getArguments().getString(ARG_USERNAME);
        }
        
        mQuestionBank = this.generateQuestions();
        mScore = 0;
        mNumberOfQuestions = 10; // Increased to 10
        mAnswerSelected = false;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentQuizBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        binding.answer1.setOnClickListener(this);
        binding.answer2.setOnClickListener(this);
        binding.answer3.setOnClickListener(this);
        binding.answer4.setOnClickListener(this);
        binding.next.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mNumberOfQuestions == 0) {
                     endGame();
                } else {
                     mCurrentQuestion = mQuestionBank.getQuestion();
                     displayQuestion(mCurrentQuestion);
                     resetButtons();
                }
            }
        });
        
        binding.answer1.setTag(0);
        binding.answer2.setTag(1);
        binding.answer3.setTag(2);
        binding.answer4.setTag(3);
        
        // Hide next button initially
        binding.next.setVisibility(View.INVISIBLE);

        mCurrentQuestion = mQuestionBank.getQuestion();
        this.displayQuestion(mCurrentQuestion);
    }
    
    @Override
    public void onClick(View v) {
        if (mAnswerSelected) return; // Prevent multiple clicks

        int responseIndex = (int) v.getTag();
        mAnswerSelected = true;

        if (responseIndex == mCurrentQuestion.getAnswerIndex()) {
            // Good Answer
            mScore++;
            v.setBackgroundColor(getResources().getColor(android.R.color.holo_green_light));
            binding.feedbackText.setText("Good Answer! \uD83D\uDCAA"); // Muscle emoji
            binding.feedbackText.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
            binding.feedbackText.setVisibility(View.VISIBLE);
        } else {
            // Wrong answer
            v.setBackgroundColor(getResources().getColor(android.R.color.holo_red_light));
            binding.feedbackText.setText("Bad Answer! \uD83D\uDE1E"); // Disappointed face
            binding.feedbackText.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            binding.feedbackText.setVisibility(View.VISIBLE);
        }
        
        if (mNumberOfQuestions == 0) {
            binding.next.setText("Finish");
        } else {
            binding.next.setText("Next Question");
        }
        
        binding.next.setVisibility(View.VISIBLE);
        binding.next.setEnabled(true);
        mNumberOfQuestions--;
    }

    private void resetButtons() {
        binding.next.setVisibility(View.INVISIBLE);
        binding.next.setEnabled(false);
        binding.feedbackText.setVisibility(View.INVISIBLE);
        mAnswerSelected = false;
        
        // Reset button colors
        binding.answer1.setBackgroundColor(getResources().getColor(android.R.color.transparent));
        binding.answer2.setBackgroundColor(getResources().getColor(android.R.color.transparent));
        binding.answer3.setBackgroundColor(getResources().getColor(android.R.color.transparent));
        binding.answer4.setBackgroundColor(getResources().getColor(android.R.color.transparent));
    }

    private void endGame() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());

        builder.setTitle("Well done " + mUserName + "!")
                .setMessage("Your score is " + mScore)
                .setPositiveButton("Rejouer", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // Go back to the previous fragment
                        FragmentManager fragmentManager = getParentFragmentManager();
                        fragmentManager.popBackStack(); 
                    }
                })
                .setCancelable(false)
                .create()
                .show();
    }

    private void displayQuestion(final Question question) {
        binding.question.setText(question.getQuestion());
        binding.answer1.setText(question.getChoiceList().get(0));
        binding.answer2.setText(question.getChoiceList().get(1));
        binding.answer3.setText(question.getChoiceList().get(2));
        binding.answer4.setText(question.getChoiceList().get(3));
        
        // Update counter
        int totalQuestions = 10;
        int currentQuestionNum = totalQuestions - mNumberOfQuestions; // Logic might be slightly off due to decrement timing
        // mNumberOfQuestions starts at 10. When displaying first q, it is 10.
        // Current question is (10 - 10) + 1 = 1.
        binding.questionCount.setText("Question " + (11 - mNumberOfQuestions) + "/10");
    }

    private QuestionBank generateQuestions() {
        return new QuestionBank(Arrays.asList(
                new Question("Who is the creator of Android?",
                        Arrays.asList("Andy Rubin", "Steve Wozniak", "Jake Wharton", "Paul Smith"), 0),
                new Question("When did the first man land on the moon?",
                        Arrays.asList("1958", "1962", "1967", "1969"), 3),
                new Question("What is the house number of The Simpsons?",
                        Arrays.asList("42", "101", "666", "742"), 3),
                new Question("Who painted the Mona Lisa?",
                        Arrays.asList("Michelangelo", "Leonardo da Vinci", "Raphael", "Caravaggio"), 1),
                new Question("What is the capital of France?",
                        Arrays.asList("London", "Berlin", "Paris", "Madrid"), 2),
                new Question("How many continents are there?",
                       Arrays.asList("5", "6", "7", "8"), 2),
                new Question("Which planet is known as the Red Planet?",
                       Arrays.asList("Venus", "Mars", "Jupiter", "Saturn"), 1),
                new Question("What is the largest mammal in the world?",
                       Arrays.asList("Elephant", "Blue Whale", "Giraffe", "Hippopotamus"), 1),
                new Question("In which year did Titanic sink?",
                       Arrays.asList("1910", "1912", "1914", "1918"), 1),
                new Question("Who wrote 'Romeo and Juliet'?",
                       Arrays.asList("Charles Dickens", "William Shakespeare", "Mark Twain", "Jane Austen"), 1),
                new Question("What is the chemical symbol for Gold?",
                       Arrays.asList("Au", "Ag", "Fe", "Cu"), 0),
                new Question("Which country is known as the Land of the Rising Sun?",
                       Arrays.asList("China", "Japan", "Thailand", "South Korea"), 1)
        ));
    }
}