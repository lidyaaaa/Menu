package com.example.myfifthandroid;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.view.ContextMenu;
import android.widget.AdapterView;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private ListView listFiles;
    private ArrayList<String> fileNames;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.myToolbar);
        setSupportActionBar(toolbar); // untuk menampilkan menu di Toolbar

        // siapkan listView + adapter
        listFiles = findViewById(R.id.listFiles);
        fileNames = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, fileNames);
        listFiles.setAdapter(adapter);

        // load daftar file saat pertama kali
        loadFileList();

        // listener klik item (opsional: bisa dipakai untuk buka file)
        listFiles.setOnItemClickListener((parent, view, position, id) -> {
            String fileName = fileNames.get(position);
            Toast.makeText(this, "Clicked: " + fileName, Toast.LENGTH_SHORT).show();
        });

        // daftar context menu (tekan lama pada item list)
        registerForContextMenu(listFiles);
    }

    /** Tampilkan dialog create file **/
    public void create_new() {
        LayoutInflater inflater = LayoutInflater.from(this);
        View dialogView = inflater.inflate(R.layout.dialog_create_file, null);
        final EditText etFileName = dialogView.findViewById(R.id.etFileName);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Create New File");
        builder.setView(dialogView);

        builder.setPositiveButton("Create", (dialog, which) -> {
            String fileName = etFileName.getText().toString().trim();

            if (!fileName.isEmpty()) {
                createFileInInternalStorage(fileName);
            } else {
                Toast.makeText(this, "File name can't be empty", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        builder.create().show();
    }

    /** Simpan file baru ke internal storage **/
    private void createFileInInternalStorage(String fileName) {
        try {
            File file = new File(getFilesDir(), fileName);

            if (file.exists()) {
                Toast.makeText(this, "File already exists", Toast.LENGTH_SHORT).show();
            } else {
                boolean created = file.createNewFile();
                if (created) {
                    Toast.makeText(this, "File \"" + fileName + "\" created!", Toast.LENGTH_SHORT).show();
                    loadFileList(); // refresh daftar file
                } else {
                    Toast.makeText(this, "Failed to create file", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    /** Ambil daftar file dari internal storage dan tampilkan di ListView **/
    private void loadFileList() {
        fileNames.clear();
        File dir = getFilesDir();
        File[] files = dir.listFiles();

        if (files != null && files.length > 0) {
            for (File f : files) {
                fileNames.add(f.getName());
            }
        } else {
            fileNames.add("(No files created yet)");
        }

        adapter.notifyDataSetChanged();
    }

    /** Context menu untuk tekan lama item list **/
    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        getMenuInflater().inflate(R.menu.context_menu, menu);
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        int position = info.position;
        String selectedFileName = fileNames.get(position);

        if (item.getItemId() == R.id.deleteFile) {
            confirmDeleteFile(selectedFileName);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    /** konfirmasi hapus file **/
    private void confirmDeleteFile(String fileName) {
        new AlertDialog.Builder(this)
                .setTitle("Delete File")
                .setMessage("Are you sure you want to delete \"" + fileName + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> deleteFileFromInternalStorage(fileName))
                .setNegativeButton("Cancel", null)
                .show();
    }

    /** hapus file beneran **/
    private void deleteFileFromInternalStorage(String fileName) {
        File file = new File(getFilesDir(), fileName);
        if (file.exists() && file.delete()) {
            Toast.makeText(this, "File deleted: " + fileName, Toast.LENGTH_SHORT).show();
            loadFileList();
        } else {
            Toast.makeText(this, "Failed to delete file", Toast.LENGTH_SHORT).show();
        }
    }

    /** Menu toolbar **/
    public void open() {
        Toast.makeText(this, "Menu open File Selected", Toast.LENGTH_SHORT).show();
    }

    public void setting() {
        Toast.makeText(this, "Menu setting Selected", Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.createnew) {
            create_new();
            return true;
        } else if (id == R.id.open) {
            open();
            return true;
        } else if (id == R.id.setting) {
            setting();
            return true;
        } else {
            return super.onOptionsItemSelected(item);
        }
    }
}
