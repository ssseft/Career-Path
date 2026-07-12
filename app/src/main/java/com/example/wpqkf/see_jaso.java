package com.example.wpqkf;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class see_jaso extends AppCompatActivity implements MyAdapter2_to_jaso_see.OnUpdateDataListener {

    private DatabaseReference mDatabase;
    private RecyclerView recyclerView;
    private Spinner spinnerKeys;
    private ArrayAdapter<String> spinnerAdapter;
    private MyAdapter2_to_jaso_see adapter;
    private List<String> dataList = new ArrayList<>();
    private List<String> keyList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_see_jaso);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        spinnerKeys = findViewById(R.id.spinnerKeys);
        spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, keyList);
        spinnerKeys.setAdapter(spinnerAdapter);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String userId = user.getUid();
            mDatabase = FirebaseDatabase.getInstance().getReference("UserAccount").child(userId).child("jasosu");

            mDatabase.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    keyList.clear();
                    for (DataSnapshot keyNode : dataSnapshot.getChildren()) {
                        keyList.add(keyNode.getKey());
                    }
                    spinnerAdapter.notifyDataSetChanged();

                    spinnerKeys.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                            loadDataForSelectedKey(keyList.get(position));
                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> parent) {
                            // Optional: Handle the case where no item is selected
                        }
                    });
                }

                @Override
                public void onCancelled(DatabaseError databaseError) {
                    Log.w("Firebase", "loadPost:onCancelled", databaseError.toException());
                }
            });
        }
    }

    private void loadDataForSelectedKey(String key) {
        mDatabase.child(key).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                dataList.clear();
                String data = dataSnapshot.getValue(String.class);
                if (data != null) {
                    dataList.add(data);
                } else {
                    dataList.add("No data available for this key.");
                }
                adapter = new MyAdapter2_to_jaso_see(dataList, keyList, see_jaso.this);
                recyclerView.setAdapter(adapter);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.w("Firebase", "loadDataForSelectedKey:onCancelled", databaseError.toException());
            }
        });
    }

    @Override
    public void updateFirebaseData(String key, String newData) {
        mDatabase.child(key).setValue(newData).addOnSuccessListener(aVoid -> {
            Log.d("Firebase", "Data updated successfully!");
        }).addOnFailureListener(e -> {
            Log.d("Firebase", "Failed to update data.", e);
        });
    }
}
