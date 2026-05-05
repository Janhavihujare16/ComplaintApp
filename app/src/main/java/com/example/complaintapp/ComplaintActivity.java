package com.example.complaintapp;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.*;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import com.google.firebase.auth.FirebaseAuth;

public class ComplaintActivity extends AppCompatActivity {

    TextView categoryText;
    EditText editComplaint;
    Button submitBtn, btnCamera, btnGallery;
    ImageView imagePreview;

    Uri imageUri = null;
    String category;
    String email;

    DatabaseReference ref;

    ActivityResultLauncher<Intent> cameraLauncher;
    ActivityResultLauncher<Intent> galleryLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complaint);

        if(FirebaseAuth.getInstance().getCurrentUser()!=null)
        {
            email=  FirebaseAuth.getInstance().getCurrentUser().getEmail();
        } else {
            email = "";
        }


        // 🔹 Bind UI
        categoryText = findViewById(R.id.categoryText);
        editComplaint = findViewById(R.id.editComplaint);
        submitBtn = findViewById(R.id.submitBtn);
        btnCamera = findViewById(R.id.btnCamera);
        btnGallery = findViewById(R.id.btnGallery);
        imagePreview = findViewById(R.id.imagePreview);

        // 🔹 Get category from previous screen
        category = getIntent().getStringExtra("category");
        categoryText.setText(category);

        // 🔹 Firebase Database
        ref = FirebaseDatabase
                .getInstance("https://complaintapp-4ae4c-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("complaints");


        // 📸 Camera Launcher
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK &&
                            result.getData() != null &&
                            result.getData().getExtras() != null) {

                        Bitmap photo = (Bitmap) result.getData().getExtras().get("data");

                        if (photo != null) {
                            imagePreview.setImageBitmap(photo);
                            imageUri = null; // Not uploading (FREE version)
                            Toast.makeText(this, "Image Captured", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        // 🖼 Gallery Launcher
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK &&
                            result.getData() != null) {

                        imageUri = result.getData().getData();
                        imagePreview.setImageURI(imageUri);

                        Toast.makeText(this, "Image Selected", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        // 📸 Open Camera
        btnCamera.setOnClickListener(v -> {
            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            cameraLauncher.launch(intent);
        });

        // 🖼 Open Gallery
        btnGallery.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            galleryLauncher.launch(intent);
        });

        // ✅ Submit Button
        submitBtn.setOnClickListener(v -> {

            Toast.makeText(this, "Clicked", Toast.LENGTH_SHORT).show();

            String complaint = editComplaint.getText().toString().trim();

            if (complaint.isEmpty()) {
                Toast.makeText(this, "Enter complaint", Toast.LENGTH_SHORT).show();
                return;
            }

            String id = ref.push().getKey();

            if (id == null) {
                Toast.makeText(this, "Error generating ID", Toast.LENGTH_SHORT).show();
                return;
            }

            HashMap<String, Object> map = new HashMap<>();
            map.put("category", category);
            map.put("complaint", complaint);
            map.put("status", "Pending");
            map.put("email",email);

            ref.child(id).setValue(map)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Saved to Firebase", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        });
    }
}