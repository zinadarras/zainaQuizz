package com.example.myapplication;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class QuestionPreviewAdapter extends RecyclerView.Adapter<QuestionPreviewAdapter.VH> {

    private final List<Question> questions;

    public QuestionPreviewAdapter(List<Question> questions) {
        this.questions = questions;
    }

    @Override
    public VH onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_question_preview, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(VH holder, int position) {
        Question q = questions.get(position);
        holder.tvQuestion.setText((position + 1) + ". " + q.getQuestionText());
        holder.tvType.setText(q.getType().name());
    }

    @Override
    public int getItemCount() {
        return questions.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvQuestion, tvType;
        VH(View itemView) {
            super(itemView);
            tvQuestion = itemView.findViewById(R.id.tvPreviewQuestionText);
            tvType = itemView.findViewById(R.id.tvPreviewQuestionType);
        }
    }
}