package com.example.todoappcbl.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todoappcbl.R;
import com.example.todoappcbl.model.Todo;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/*
binds each todo item to the list and
            allows users to edit, delete, or mark tasks as complete
* Binds todos to the RecyclerView in MainActivity.
Handles click events:
Open details on click.
Mark complete/incomplete.
Show options (Edit/Delete).
Uses ChipGroup for tags and CheckBox for completion.
* */
public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.TodoViewHolder> {

    private List<Todo> todoList;
    private final Context context;
    private final TodoItemListener listener;
    private final SimpleDateFormat dateFormat;

    public interface TodoItemListener {
        void onTodoClicked(Todo todo);
        void onTodoCompleted(Todo todo, boolean isCompleted);
        void onTodoOptionsClicked(View view, Todo todo);
    }

    public TodoAdapter(Context context, TodoItemListener listener) {
        this.context = context;
        this.listener = listener;
        this.todoList = new ArrayList<>();
        this.dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    }

    @NonNull
    @Override
    public TodoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_todo, parent, false);
        return new TodoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TodoViewHolder holder, int position) {
        Todo todo = todoList.get(position);
        holder.bind(todo);
    }

    @Override
    public int getItemCount() {
        return todoList.size();
    }

    public void setTodoList(List<Todo> todoList) {
        this.todoList = todoList;
        notifyDataSetChanged();
    }

    public void addTodo(Todo todo) {
        todoList.add(todo);
        notifyItemInserted(todoList.size() - 1);
    }

    public void updateTodo(Todo todo) {
        for (int i = 0; i < todoList.size(); i++) {
            if (todoList.get(i).getId().equals(todo.getId())) {
                todoList.set(i, todo);
                notifyItemChanged(i);
                break;
            }
        }
    }

    public void removeTodo(Todo todo) {
        for (int i = 0; i < todoList.size(); i++) {
            if (todoList.get(i).getId().equals(todo.getId())) {
                todoList.remove(i);
                notifyItemRemoved(i);
                break;
            }
        }
    }

    class TodoViewHolder extends RecyclerView.ViewHolder {
        private final TextView titleTextView;
        private final TextView descriptionTextView;
        private final TextView dueDateTextView;
        private final CheckBox completedCheckBox;
        private final ImageButton optionsButton;
        private final ChipGroup tagsChipGroup;

        public TodoViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.text_title);
            descriptionTextView = itemView.findViewById(R.id.text_description);
            dueDateTextView = itemView.findViewById(R.id.text_due_date);
            completedCheckBox = itemView.findViewById(R.id.checkbox_completed);
            optionsButton = itemView.findViewById(R.id.button_options);
            tagsChipGroup = itemView.findViewById(R.id.chip_group_tags);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onTodoClicked(todoList.get(position));
                }
            });

            completedCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && buttonView.isPressed()) {
                    listener.onTodoCompleted(todoList.get(position), isChecked);
                }
            });

            optionsButton.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onTodoOptionsClicked(v, todoList.get(position));
                }
            });
        }

        public void bind(Todo todo) {
            titleTextView.setText(todo.getTitle());
            descriptionTextView.setText(todo.getDescription());
            
            // Set completed status
            completedCheckBox.setChecked(todo.isCompleted());
            
            // Set due date if available
            if (todo.getDueDate() != null) {
                dueDateTextView.setVisibility(View.VISIBLE);
                dueDateTextView.setText(String.format("Due: %s", dateFormat.format(todo.getDueDate())));
            } else {
                dueDateTextView.setVisibility(View.GONE);
            }
            
            // Set tags if available
            tagsChipGroup.removeAllViews();
            if (todo.getTags() != null && !todo.getTags().isEmpty()) {
                tagsChipGroup.setVisibility(View.VISIBLE);
                for (String tag : todo.getTags()) {
                    Chip chip = new Chip(context);
                    chip.setText(tag);
                    chip.setClickable(false);
                    chip.setCheckable(false);
                    tagsChipGroup.addView(chip);
                }
            } else {
                tagsChipGroup.setVisibility(View.GONE);
            }
        }
    }
}