package com.example.mynoteskeepingapp.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mynoteskeepingapp.R;
import com.example.mynoteskeepingapp.model.BackupNote;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TrashNotesAdapter extends RecyclerView.Adapter<TrashNotesAdapter.TrashViewHolder> {

    private List<BackupNote> backupList;
    private OnTrashItemClickListener listener;

    public interface OnTrashItemClickListener {
        void onRestoreClick(BackupNote backupNote);
        void onDeletePermanentClick(BackupNote backupNote);
    }

    public TrashNotesAdapter(List<BackupNote> backupList, OnTrashItemClickListener listener) {
        this.backupList = backupList;
        this.listener = listener;
    }

    public void updateList(List<BackupNote> newList) {
        this.backupList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TrashViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_trash_note, parent, false);
        return new TrashViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TrashViewHolder holder, int position) {
        BackupNote note = backupList.get(position);
        holder.title.setText(note.notesTitle);
        holder.subtitle.setText(note.notesSubTitle);
        holder.date.setText(note.notesDate);

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        holder.deletedTime.setText("Đã xoá: " + sdf.format(new Date(note.deletedTime)));

        if (note.notesPriority.equals("1")) {
            holder.priority.setBackgroundResource(R.drawable.green_shape);
        } else if (note.notesPriority.equals("2")) {
            holder.priority.setBackgroundResource(R.drawable.yellow_shape);
        } else {
            holder.priority.setBackgroundResource(R.drawable.red_shape);
        }

        holder.btnRestore.setOnClickListener(v -> listener.onRestoreClick(note));
        holder.btnDeletePermanent.setOnClickListener(v -> listener.onDeletePermanentClick(note));
    }

    @Override
    public int getItemCount() {
        return backupList == null ? 0 : backupList.size();
    }

    static class TrashViewHolder extends RecyclerView.ViewHolder {
        TextView title, subtitle, date, deletedTime;
        View priority;
        Button btnRestore, btnDeletePermanent;

        public TrashViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.trashTitle);
            subtitle = itemView.findViewById(R.id.trashSubtitle);
            date = itemView.findViewById(R.id.trashDate);
            deletedTime = itemView.findViewById(R.id.trashDeletedTime);
            priority = itemView.findViewById(R.id.trashPriority);
            btnRestore = itemView.findViewById(R.id.btnRestore);
            btnDeletePermanent = itemView.findViewById(R.id.btnDeletePermanent);
        }
    }
}