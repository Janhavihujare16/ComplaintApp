package com.example.complaintapp;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import com.bumptech.glide.Glide;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.HashMap;

public class AdminActivity extends AppCompatActivity {

    ListView listView;
    ArrayList<HashMap<String, String>> list;
    DatabaseReference ref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        listView = findViewById(R.id.listView);
        list = new ArrayList<>();

        ref = FirebaseDatabase
                .getInstance("https://complaintapp-4ae4c-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("complaints");

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {

                list.clear();

                for (DataSnapshot data : snapshot.getChildren()) {

                    HashMap<String, String> map = new HashMap<>();
                    map.put("id", data.getKey()); // ⭐ IMPORTANT
                    map.put("category", data.child("category").getValue(String.class));
                    map.put("complaint", data.child("complaint").getValue(String.class));
                    map.put("status", data.child("status").getValue(String.class));

                    list.add(map);
                }

                listView.setAdapter(new AdminAdapter());
            }

            @Override
            public void onCancelled(DatabaseError error) {}
        });
    }

    class AdminAdapter extends BaseAdapter {

        @Override
        public int getCount() { return list.size(); }

        @Override
        public Object getItem(int position) { return list.get(position); }

        @Override
        public long getItemId(int position) { return position; }

        @Override
        public View getView(int position, View view, ViewGroup parent) {

            view = getLayoutInflater().inflate(R.layout.item_admin_complaint, null);

            TextView category = view.findViewById(R.id.categoryText);
            TextView complaint = view.findViewById(R.id.complaintText);
            TextView status = view.findViewById(R.id.statusText);

            Button workingBtn = view.findViewById(R.id.btnWorking);
            Button resolvedBtn = view.findViewById(R.id.btnResolved);

            HashMap<String, String> item = list.get(position);

            category.setText("Category: " + item.get("category"));
            complaint.setText("Complaint: " + item.get("complaint"));
            status.setText("Status: " + item.get("status"));

            String id = item.get("id");
            ImageView img=view.findViewById(R.id.imageComplaint);
            String imageUrl = item.get("imageUrl");
            Glide.with(img.getContext()).load(imageUrl).into(img);

            // 🔵 Working
            workingBtn.setOnClickListener(v -> {
                ref.child(id).child("status").setValue("Working");
            });

            // 🟢 Resolved
            resolvedBtn.setOnClickListener(v -> {
                ref.child(id).child("status").setValue("Resolved");
            });

            return view;
        }
    }
}