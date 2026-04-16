package com.example.mad_project;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class TaskActivity extends AppCompatActivity {

    private TextInputEditText etTaskTitle;
    private MaterialButton btnPickDate, btnAddTask;
    private RecyclerView rvTasks;
    private DatabaseHelper dbHelper;
    private List<Task> taskList;
    private TaskAdapter taskAdapter;
    private String selectedDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task);

        dbHelper = new DatabaseHelper(this);
        taskList = new ArrayList<>();

        etTaskTitle = findViewById(R.id.etTaskTitle);
        btnPickDate = findViewById(R.id.btnPickDate);
        btnAddTask = findViewById(R.id.btnAddTask);
        rvTasks = findViewById(R.id.rvTasks);

        btnPickDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year1, month1, dayOfMonth) -> {
                selectedDate = dayOfMonth + "/" + (month1 + 1) + "/" + year1;
                btnPickDate.setText(selectedDate);
            }, year, month, day);
            datePickerDialog.show();
        });

        btnAddTask.setOnClickListener(v -> {
            String title = etTaskTitle.getText().toString().trim();
            if (title.isEmpty() || selectedDate.isEmpty()) {
                Toast.makeText(this, "Enter title and pick date", Toast.LENGTH_SHORT).show();
            } else {
                dbHelper.addTask(title, selectedDate);
                etTaskTitle.setText("");
                btnPickDate.setText("Select Deadline");
                selectedDate = "";
                loadTasks();
            }
        });

        rvTasks.setLayoutManager(new LinearLayoutManager(this));
        loadTasks();
    }

    private void loadTasks() {
        taskList.clear();
        Cursor cursor = dbHelper.getTasks();
        if (cursor.moveToFirst()) {
            do {
                taskList.add(new Task(
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_DEADLINE)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TASK_STATUS))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();

        taskAdapter = new TaskAdapter(taskList, (task, isChecked) -> {
            dbHelper.updateTaskStatus(task.getId(), isChecked ? 1 : 0);
            loadTasks(); // Reload to apply visual changes
        });
        rvTasks.setAdapter(taskAdapter);
    }
}
