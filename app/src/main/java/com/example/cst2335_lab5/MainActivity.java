package com.example.cst2335_lab5;

import android.content.ContentValues;
import android.content.DialogInterface;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Switch;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "Lab5";

    EditText editText;
    Switch urgentSwitch;
    Button addButton;
    ListView listView;

    ArrayList<TodoItem> todoList = new ArrayList<>();
    TodoAdapter adapter;

    TodoDatabaseHelper dbHelper;
    SQLiteDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editText = findViewById(R.id.inputEditText);
        urgentSwitch = findViewById(R.id.urgentSwitch);
        addButton = findViewById(R.id.addButton);
        listView = findViewById(R.id.todoListView);

        dbHelper = new TodoDatabaseHelper(this);
        db = dbHelper.getWritableDatabase();

        loadFromDatabase();

        adapter = new TodoAdapter(this, todoList);
        listView.setAdapter(adapter);

        addButton.setOnClickListener(v -> {
            String text = editText.getText().toString().trim();
            boolean urgent = urgentSwitch.isChecked();
            if(text.isEmpty()) return;

            ContentValues cv = new ContentValues();
            cv.put(TodoDatabaseHelper.COL_TEXT, text);
            cv.put(TodoDatabaseHelper.COL_URGENT, urgent ? 1 : 0);

            long newId = db.insert(TodoDatabaseHelper.TABLE_NAME, null, cv);

            TodoItem newItem = new TodoItem(newId, text, urgent);
            todoList.add(newItem);
            adapter.notifyDataSetChanged();

            editText.setText("");
        });

        listView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {

                TodoItem selectedItem = todoList.get(position);

                AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
                builder.setTitle(getString(R.string.delete_title));
                builder.setMessage(getString(R.string.delete_message, position));

                builder.setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // delete from DB
                        db.delete(
                                TodoDatabaseHelper.TABLE_NAME,
                                TodoDatabaseHelper.COL_ID + "=?",
                                new String[]{String.valueOf(selectedItem.id)}
                        );

                        // delete from list
                        todoList.remove(position);
                        adapter.notifyDataSetChanged();
                    }
                });

                builder.setNegativeButton(R.string.no, null);
                builder.show();

                return true;
            }
        });
    }

    private void loadFromDatabase() {
        todoList.clear();

        Cursor c = db.query(
                TodoDatabaseHelper.TABLE_NAME,
                null,
                null,
                null,
                null,
                null,
                null
        );

        printCursor(c);

        int idCol = c.getColumnIndex(TodoDatabaseHelper.COL_ID);
        int textCol = c.getColumnIndex(TodoDatabaseHelper.COL_TEXT);
        int urgentCol = c.getColumnIndex(TodoDatabaseHelper.COL_URGENT);

        while (c.moveToNext()) {
            long id = c.getLong(idCol);
            String text = c.getString(textCol);
            boolean urgent = c.getInt(urgentCol) == 1;

            todoList.add(new TodoItem(id, text, urgent));
        }

        c.close();
    }

    private void printCursor(Cursor c) {
        Log.d(TAG, "DB Version: " + db.getVersion());

        Log.d(TAG, "Column count: " + c.getColumnCount());

        StringBuilder colNames = new StringBuilder("Columns: ");
        for (int i = 0; i < c.getColumnCount(); i++) {
            colNames.append(c.getColumnName(i)).append(" ");
        }
        Log.d(TAG, colNames.toString());

        Log.d(TAG, "Row count: " + c.getCount());

        c.moveToPosition(-1);
        while (c.moveToNext()) {
            StringBuilder row = new StringBuilder("Row: ");
            for (int i = 0; i < c.getColumnCount(); i++) {
                row.append(c.getColumnName(i))
                        .append("=")
                        .append(c.getString(i))
                        .append("  ");
            }
            Log.d(TAG, row.toString());
        }
        c.moveToPosition(-1);
    }
}
