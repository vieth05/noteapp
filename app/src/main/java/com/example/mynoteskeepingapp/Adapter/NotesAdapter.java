package com.example.mynoteskeepingapp.Adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mynoteskeepingapp.MainActivity;
import com.example.mynoteskeepingapp.R;
import com.example.mynoteskeepingapp.activity.UpdateNotesActivity;
import com.example.mynoteskeepingapp.model.Notes;

import java.util.ArrayList;
import java.util.List;

public class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.NotesViewHolder> {

    MainActivity mainActivity;
    List<Notes> notes;
    List<Notes> allNotesItem;

    // Interface để giao tiếp với Activity khi bấm nút pin
    public interface OnPinClickListener {
        void onPinClick(Notes note, int position);
    }

    private OnPinClickListener pinClickListener;

    // Constructor mới cho tính năng ghim (nhận listener)
    public NotesAdapter(MainActivity mainActivity, List<Notes> notes, OnPinClickListener listener) {
        this.mainActivity = mainActivity;
        this.notes = notes;
        this.pinClickListener = listener;
        this.allNotesItem = new ArrayList<>(notes);
    }

    // Phương thức tìm kiếm (giữ nguyên từ code cũ)
    public void searchNotes(List<Notes> filteredNotesName) {
        this.notes = filteredNotesName;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NotesViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new NotesViewHolder(LayoutInflater.from(mainActivity).inflate(R.layout.notes_recycleview_layoutscreen, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull NotesViewHolder holder, int position) {
        Notes currentNote = notes.get(position);
        holder.title.setText(currentNote.notesTitle);
        holder.subTitle.setText(currentNote.notesSubTitle);
        holder.date.setText(currentNote.notesDate);

        // Set màu priority
        if (currentNote.notesPriority.equals("1")) {
            holder.priority.setBackgroundResource(R.drawable.green_shape);
        } else if (currentNote.notesPriority.equals("2")) {
            holder.priority.setBackgroundResource(R.drawable.yellow_shape);
        } else if (currentNote.notesPriority.equals("3")) {
            holder.priority.setBackgroundResource(R.drawable.red_shape);
        }

        // Set icon pin dựa trên trạng thái isPinned
        if (currentNote.isPinned) {
            holder.btnPin.setImageResource(R.drawable.ic_pin_filled);
        } else {
            holder.btnPin.setImageResource(R.drawable.ic_pin_outline);
        }

        // Xử lý click vào nút pin
        holder.btnPin.setOnClickListener(v -> {
            if (pinClickListener != null) {
                pinClickListener.onPinClick(currentNote, position);
            }
        });

        // Xử lý click vào item (mở màn hình sửa)
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(mainActivity, UpdateNotesActivity.class);
            intent.putExtra("ID", currentNote.id);
            intent.putExtra("TITLE", currentNote.notesTitle);
            intent.putExtra("SUBTITLE", currentNote.notesSubTitle);
            intent.putExtra("PRIORITY", currentNote.notesPriority);
            intent.putExtra("NOTE", currentNote.notes);
            intent.putExtra("DATE", currentNote.notesDate); // Thêm DATE để backup
            mainActivity.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    public static class NotesViewHolder extends RecyclerView.ViewHolder {
        TextView title, subTitle, date;
        View priority;
        ImageButton btnPin;

        public NotesViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.notesTitleShow);
            subTitle = itemView.findViewById(R.id.notesSubtitleShow);
            date = itemView.findViewById(R.id.notesDateShow);
            priority = itemView.findViewById(R.id.notesPriority);
            btnPin = itemView.findViewById(R.id.btnPin);
        }
    }
}