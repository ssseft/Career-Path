package com.example.wpqkf;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.Map;

public class Fragment4 extends Fragment {

    private DatabaseReference mDatabase;

    public Fragment4() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fag4, container, false);
        LinearLayout linearLayoutForCourses = view.findViewById(R.id.linearLayoutForCourses);
        Button navigateButton = view.findViewById(R.id.btn_page_chaange);
        Button btn_go_to_page = view.findViewById(R.id.btn_go_to_test_page);
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String currentUserId = currentUser.getUid();


        navigateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // NewActivity로 이동하는 인텐트 생성
                Intent intent = new Intent(getActivity(), lec_page_test01.class);
                startActivity(intent);
            }
        });

        btn_go_to_page.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent2 = new Intent(getActivity(), test_with_openAi_api.class);
                startActivity(intent2);

            }
        });


        // Firebase 인스턴스 초기화
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("test123");
//        databaseReference.addValueEventListener(new ValueEventListener() {
//            @Override
//            public void onDataChange(DataSnapshot dataSnapshot) {
//                // dataSnapshot contains the data under "test123"
//                // Iterate through the children to read individual items
//
//
//
//                for (DataSnapshot childSnapshot : dataSnapshot.getChildren()) {
//                    // Example: Read the "교과목명" of each child
//                    String courseName = childSnapshot.child("교과목명").getValue(String.class);
//
//
//                    // 여기에서 TextView를 생성하고 LinearLayout에 추가합니다.
//                    TextView textView = new TextView(getContext());
//                    textView.setText(courseName);
//                    textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30);
//                    textView.setLayoutParams(new ViewGroup.LayoutParams(
//                            ViewGroup.LayoutParams.MATCH_PARENT,
//                            ViewGroup.LayoutParams.WRAP_CONTENT));
//                    linearLayoutForCourses.addView(textView);
//                }
//            }
//
//            @Override
//            public void onCancelled(DatabaseError databaseError) {
//                Log.w("DatabaseError", "loadPost:onCancelled", databaseError.toException());
//            }
//        });

        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                // dataSnapshot contains the data under "test123"
                // Iterate through the children to read individual items

                for (DataSnapshot childSnapshot : dataSnapshot.getChildren()) {
                    // Example: Read the "교과목명" of each child
                    String courseName = childSnapshot.child("교과목명").getValue(String.class);

                    // 여기에서 TextView를 생성하고 LinearLayout에 추가하는 코드를 주석 처리합니다.

//            TextView textView = new TextView(getContext());
//            textView.setText(courseName);
//            textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30);
//            textView.setLayoutParams(new ViewGroup.LayoutParams(
//                    ViewGroup.LayoutParams.MATCH_PARENT,
//                    ViewGroup.LayoutParams.WRAP_CONTENT));
//            linearLayoutForCourses.addView(textView);

                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.w("DatabaseError", "loadPost:onCancelled", databaseError.toException());
            }
        });


        return view;
    }
}