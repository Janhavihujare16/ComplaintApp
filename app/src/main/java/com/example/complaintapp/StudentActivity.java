package com.example.complaintapp;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.HashMap;


public class StudentActivity extends AppCompatActivity {

    ListView listView;
    ArrayList<HashMap<String, String>> list;
    DatabaseReference ref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student);

        listView = findViewById(R.id.listView);
        list = new ArrayList<>();

        ref = FirebaseDatabase
                .getInstance("https://complaintapp-4ae4c-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("complaints");

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                list.clear();

                String currentUserEmail = FirebaseAuth.getInstance().getCurrentUser().getEmail();

                for (DataSnapshot data : snapshot.getChildren()) {

                    String dbEmail = data.child("email").getValue(String.class);

                    if (currentUserEmail != null && currentUserEmail.equals(dbEmail)) {

                        HashMap<String, String> map = new HashMap<>();

                        map.put("category", data.child("category").getValue(String.class));
                        map.put("complaint", data.child("complaint").getValue(String.class));
                        map.put("status", data.child("status").getValue(String.class));

                        list.add(map);

                    }
                }
                listView.setAdapter(new StudentAdapter()

                );
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(StudentActivity.this, "Error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    class StudentAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return list.size();
        }

        @Override
        public Object getItem(int position) {
            return list.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View view, ViewGroup parent) {

            view = getLayoutInflater().inflate(R.layout.item_student_complaint, null);

            TextView category = view.findViewById(R.id.categoryText);
            TextView complaint = view.findViewById(R.id.complaintText);
            TextView status = view.findViewById(R.id.statusText);

            HashMap<String, String> item = list.get(position);

            category.setText(item.get("category"));
            complaint.setText(item.get("complaint"));
            status.setText(item.get("status"));

            return view;
        }
    }
}