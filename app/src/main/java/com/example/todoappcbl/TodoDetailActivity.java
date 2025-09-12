package com.example.todoappcbl;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.todoappcbl.model.Todo;
import com.example.todoappcbl.repository.TodoRepository;
import com.example.todoappcbl.repository.UserRepository;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/*

TodoDetailActivity is used to add or edit a task

* Screen for adding or editing a todo.
Fields: title, description, due date, tags, completed checkbox.
Uses ChipGroup for tags and DatePickerDialog for due date.
Saves data via TodoRepository.
Role: Manages individual task details.
* */

public class TodoDetailActivity extends AppCompatActivity {

    public static final String EXTRA_TODO_ID = "todo_id";
    
    private TextInputEditText titleEditText;
    private TextInputEditText descriptionEditText;
    private TextInputEditText tagEditText;
    private Button dueDateButton;
    private Button addTagButton;
    private ChipGroup tagsChipGroup;
    private CheckBox completedCheckBox;
    private FloatingActionButton saveFab;
    
    private TodoRepository todoRepository;
    private UserRepository userRepository;
    private Todo currentTodo;
    private Date selectedDueDate;
    private List<String> tags;
    private SimpleDateFormat dateFormat;
    private boolean isEditMode;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_todo_detail);
        
        // Initialize repositories
        todoRepository = new TodoRepository(this);
        userRepository = new UserRepository(this);
        
        // Initialize views
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        
        titleEditText = findViewById(R.id.edit_title);
        descriptionEditText = findViewById(R.id.edit_description);
        tagEditText = findViewById(R.id.edit_tag);
        dueDateButton = findViewById(R.id.button_due_date);
        addTagButton = findViewById(R.id.button_add_tag);
        tagsChipGroup = findViewById(R.id.chip_group_tags);
        completedCheckBox = findViewById(R.id.checkbox_completed);
        saveFab = findViewById(R.id.fab_save);
        
        // Set up date format
        dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        
        // Check if we're editing an existing todo
        String todoId = getIntent().getStringExtra(EXTRA_TODO_ID);
        isEditMode = todoId != null;
        
        if (isEditMode) {
            // Edit mode
            setTitle(R.string.edit_todo);
            currentTodo = todoRepository.getTodoById(todoId);
            if (currentTodo != null) {
                populateFields(currentTodo);
            } else {
                Toast.makeText(this, "Todo not found", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
        } else {
            // Create mode
            setTitle(R.string.add_todo);
            currentTodo = new Todo();
            currentTodo.setId(UUID.randomUUID().toString());
            currentTodo.setUsername(userRepository.getCurrentUser().getUsername());
            currentTodo.setCreatedAt(new Date());
            tags = new ArrayList<>();
        }
        
        // Set up click listeners
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
        
        dueDateButton.setOnClickListener(v -> showDatePicker());
        
        addTagButton.setOnClickListener(v -> addTag());
        
        saveFab.setOnClickListener(v -> saveTodo());
    }
    
    private void populateFields(Todo todo) {
        titleEditText.setText(todo.getTitle());
        descriptionEditText.setText(todo.getDescription());
        selectedDueDate = todo.getDueDate();
        if (selectedDueDate != null) {
            dueDateButton.setText(dateFormat.format(selectedDueDate));
        }
        completedCheckBox.setChecked(todo.isCompleted());
        
        // Set up tags
        tags = new ArrayList<>();
        if (todo.getTags() != null) {
            tags.addAll(todo.getTags());
            for (String tag : tags) {
                addChip(tag);
            }
        }
    }
    
    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        if (selectedDueDate != null) {
            calendar.setTime(selectedDueDate);
        }
        
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    calendar.set(Calendar.YEAR, selectedYear);
                    calendar.set(Calendar.MONTH, selectedMonth);
                    calendar.set(Calendar.DAY_OF_MONTH, selectedDay);
                    selectedDueDate = calendar.getTime();
                    dueDateButton.setText(dateFormat.format(selectedDueDate));
                },
                year, month, day);
        datePickerDialog.show();
    }
    
    private void addTag() {
        String tag = tagEditText.getText().toString().trim();
        if (!tag.isEmpty() && !tags.contains(tag)) {
            tags.add(tag);
            addChip(tag);
            tagEditText.setText("");
        }
    }
    
    private void addChip(final String tag) {
        Chip chip = new Chip(this);
        chip.setText(tag);
        chip.setCloseIconVisible(true);
        chip.setClickable(false);
        chip.setCheckable(false);
        
        chip.setOnCloseIconClickListener(v -> {
            tagsChipGroup.removeView(chip);
            tags.remove(tag);
        });
        
        tagsChipGroup.addView(chip);
    }
    
    private void saveTodo() {
        String title = titleEditText.getText().toString().trim();
        String description = descriptionEditText.getText().toString().trim();
        
        if (title.isEmpty()) {
            titleEditText.setError("Title cannot be empty");
            return;
        }
        
        currentTodo.setTitle(title);
        currentTodo.setDescription(description);
        currentTodo.setDueDate(selectedDueDate);
        currentTodo.setCompleted(completedCheckBox.isChecked());
        currentTodo.setTags(tags);
        
        boolean success;
        if (isEditMode) {
            success = todoRepository.updateTodo(currentTodo);
        } else {
            success = todoRepository.addTodo(currentTodo);
        }
        
        if (success) {
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Failed to save todo", Toast.LENGTH_SHORT).show();
        }
    }
}