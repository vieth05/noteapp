package com.example.mynoteskeepingapp.Adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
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

    // Pin callback
    public interface OnPinClickListener {
        void onPinClick(Notes note, int position);
    }
    private OnPinClickListener pinClickListener;

    // Multi-select
    private boolean isMultiSelectMode = false;
    private android.util.SparseBooleanArray selectedItems = new android.util.SparseBooleanArray();

    public interface OnSelectionChangedListener {
        void onSelectionChanged(int count);
    }
    private OnSelectionChangedListener selectionChangedListener;

    public NotesAdapter(MainActivity mainActivity, List<Notes> notes, OnPinClickListener listener) {
        this.mainActivity = mainActivity;
        this.notes = notes;
        this.pinClickListener = listener;
        this.allNotesItem = new ArrayList<>(notes);
    }

    public void setOnSelectionChangedListener(OnSelectionChangedListener listener) {
        this.selectionChangedListener = listener;
    }

    public void setMultiSelectMode(boolean enabled) {
        if (this.isMultiSelectMode == enabled) return;
        this.isMultiSelectMode = enabled;
        if (!enabled) {
            clearSelection();
        }
        notifyDataSetChanged();
    }

    public void clearSelection() {
        selectedItems.clear();
        if (selectionChangedListener != null) selectionChangedListener.onSelectionChanged(0);
    }

    public void selectAll() {
        for (int i = 0; i < notes.size(); i++) {
            selectedItems.put(i, true);
        }
        notifyDataSetChanged();
        if (selectionChangedListener != null) selectionChangedListener.onSelectionChanged(selectedItems.size());
    }

    public List<Notes> getSelectedNotes() {
        List<Notes> selected = new ArrayList<>();
        for (int i = 0; i < selectedItems.size(); i++) {
            int key = selectedItems.keyAt(i);
            if (selectedItems.valueAt(i)) {
                selected.add(notes.get(key));
            }
        }
        return selected;
    }

    public void toggleSelection(int position) {
        if (selectedItems.get(position, false)) {
            selectedItems.delete(position);
        } else {
            selectedItems.put(position, true);
        }
        notifyItemChanged(position);
        if (selectionChangedListener != null) selectionChangedListener.onSelectionChanged(selectedItems.size());
    }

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

        // Priority
        if (currentNote.notesPriority.equals("1")) {
            holder.priority.setBackgroundResource(R.drawable.green_shape);
        } else if (currentNote.notesPriority.equals("2")) {
            holder.priority.setBackgroundResource(R.drawable.yellow_shape);
        } else if (currentNote.notesPriority.equals("3")) {
            holder.priority.setBackgroundResource(R.drawable.red_shape);
        }

        // Pin icon
        if (currentNote.isPinned) {
            holder.btnPin.setImageResource(R.drawable.ic_pin_filled);
        } else {
            holder.btnPin.setImageResource(R.drawable.ic_pin_outline);
        }

        if (isMultiSelectMode) {
            holder.checkBox.setVisibility(View.VISIBLE);
            holder.checkBox.setChecked(selectedItems.get(position, false));
            holder.checkBox.setOnCheckedChangeListener(null);
            holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    selectedItems.put(position, true);
                } else {
                    selectedItems.delete(position);
                }
                if (selectionChangedListener != null) selectionChangedListener.onSelectionChanged(selectedItems.size());
            });
            holder.itemView.setOnClickListener(v -> toggleSelection(position));
            holder.btnPin.setVisibility(View.GONE);
        } else {
            holder.checkBox.setVisibility(View.GONE);
            holder.btnPin.setVisibility(View.VISIBLE);
            holder.btnPin.setOnClickListener(v -> {
                if (pinClickListener != null) pinClickListener.onPinClick(currentNote, position);
            });
            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(mainActivity, UpdateNotesActivity.class);
                intent.putExtra("ID", currentNote.id);
                intent.putExtra("TITLE", currentNote.notesTitle);
                intent.putExtra("SUBTITLE", currentNote.notesSubTitle);
                intent.putExtra("PRIORITY", currentNote.notesPriority);
                intent.putExtra("NOTE", currentNote.notes);
                intent.putExtra("DATE", currentNote.notesDate);
                mainActivity.startActivity(intent);
            });
            holder.itemView.setOnLongClickListener(v -> {
                ((MainActivity) mainActivity).startActionMode();
                toggleSelection(position);
                return true;
            });
        }
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    public static class NotesViewHolder extends RecyclerView.ViewHolder {
        TextView title, subTitle, date;
        View priority;
        ImageButton btnPin;
        CheckBox checkBox;
        public NotesViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.notesTitleShow);
            subTitle = itemView.findViewById(R.id.notesSubtitleShow);
            date = itemView.findViewById(R.id.notesDateShow);
            priority = itemView.findViewById(R.id.notesPriority);
            btnPin = itemView.findViewById(R.id.btnPin);
            checkBox = itemView.findViewById(R.id.checkBoxSelect);
        }
    }
}