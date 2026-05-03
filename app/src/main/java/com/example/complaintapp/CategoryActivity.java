package com.example.complaintapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class CategoryActivity extends AppCompatActivity {

    Button btnClean, btnFaculty, btnInfra, btnOther, viewBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        // Initialize buttons
        btnClean = findViewById(R.id.btnClean);
        btnFaculty = findViewById(R.id.btnFaculty);
        btnInfra = findViewById(R.id.btnInfra);
        btnOther = findViewById(R.id.btnOther);
        viewBtn = findViewById(R.id.viewComplaintsBtn);

        // Category buttons
        btnClean.setOnClickListener(v -> openComplaint("Cleanliness"));
        btnFaculty.setOnClickListener(v -> openComplaint("Faculty"));
        btnInfra.setOnClickListener(v -> openComplaint("Infrastructure"));
        btnOther.setOnClickListener(v -> openComplaint("Others"));

        // ✅ View complaints button
        viewBtn.setOnClickListener(v -> {
            startActivity(new Intent(CategoryActivity.this, StudentActivity.class));
        });
    }

    // Open complaint screen
    private void openComplaint(String category) {
        Intent intent = new Intent(CategoryActivity.this, ComplaintActivity.class);
        intent.putExtra("category",category);
        startActivity(intent);
    }
}