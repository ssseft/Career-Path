package com.example.wpqkf;

import static androidx.databinding.DataBindingUtil.setContentView;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import android.util.Log;
import android.widget.Toast;


public class Fragment1 extends Fragment {


    private TextView U_name,U_dep,U_hak_num,U_job,U_email,U_dep_information;
    private DatabaseReference mDatabase;

    public Fragment1() {


    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {



        return inflater.inflate(R.layout.fag1,container,false);



    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);


        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String currentUserId = currentUser.getUid();
        mDatabase = FirebaseDatabase.getInstance().getReference(); // 클래스 레벨 변수 초기화
        Button btn_go_jaso = view.findViewById(R.id.btn_go_jaso);
        Button btn_go_to_all_hak = view.findViewById(R.id.btn_go_all_hak);


        btn_go_jaso.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getActivity(), see_jaso.class);
                startActivity(intent);
            }
        });

        btn_go_to_all_hak.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getActivity(), all_hak.class);
                startActivity(intent);
            }
        });

        String[] U_job_items = {"데이터 과학자", "보안 분석가", "소프트웨어 개발자", "시스템 엔지니어", "웹 개발자", "클라우드 엔지니어",
                "앱 개발자"};

        //0514추가
        String[] semesterItems = {"1학년 1학기", "1학년 2학기", "2학년 1학기", "2학년 2학기", "3학년 1학기", "3학년 2학기", "4학년 1학기", "4학년 2학기"};

        ArrayAdapter<String> semesterAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_dropdown_item_1line, semesterItems);

        AutoCompleteTextView U_Semester = view.findViewById(R.id.U_Semester);
        U_Semester.setAdapter(semesterAdapter);

        U_Semester.setOnItemClickListener((parent, itemview, position, id) -> {
            String selectedSemester = (String) parent.getItemAtPosition(position);

            // 현재 사용자의 Firebase Realtime Database 경로에 선택된 학기 정보 저장
            if (currentUser != null) {
                mDatabase.child("UserAccount").child(currentUserId).child("selected_semester").setValue(selectedSemester)
                        .addOnSuccessListener(aVoid -> {
                            Log.d("FirebaseData", "Semester successfully saved to the database");
                        })
                        .addOnFailureListener(e -> {
                            Log.d("FirebaseData", "Failed to save semester to the database", e);
                        });
            }
        });
        DatabaseReference userRef = mDatabase.child("UserAccount").child(currentUserId);
        userRef.child("selected_semester").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                String savedSemester = dataSnapshot.getValue(String.class);
                if (savedSemester != null) {
                    U_Semester.setText(savedSemester, false); // 두 번째 인자는 필터링 여부입니다.
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.d("FirebaseData", "Failed to read semester from the database");
            }
        });
        //여기까지 추가


        // UI 컴포넌트 초기화
        U_name = view.findViewById(R.id.U_name);
        U_dep = view.findViewById(R.id.U_dep);
        //0514추가된내용
        U_dep_information = view.findViewById(R.id.U_dep_information);
        U_hak_num = view.findViewById(R.id.U_hak_num);
        U_email = view.findViewById(R.id.U_email);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_dropdown_item_1line, U_job_items);

        // AutoCompleteTextView 찾기
        AutoCompleteTextView autoCompleteTextView = view.findViewById(R.id.U_job);


        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String userId = user.getUid(); // 현재 사용자의 UID 가져오기

            // 현재 사용자의 UserAccount 밑에 있는 user_job 값 가져오기
            DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("UserAccount").child(userId).child("user_job");

            databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    // user_job 값을 dd_da 변수에 저장
                    String dd_da = dataSnapshot.getValue(String.class);

                    // TODO: dd_da 변수를 사용하는 로직 추가
                    autoCompleteTextView.setText(dd_da);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    // 오류 처리
                    System.out.println("데이터베이스에서 데이터를 가져오는데 실패했습니다.");
                }
            });
        }


        // AutoCompleteTextView에 ArrayAdapter 설정
        autoCompleteTextView.setAdapter(adapter);

        autoCompleteTextView.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    autoCompleteTextView.showDropDown();
                }
            }
        });

        autoCompleteTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                autoCompleteTextView.showDropDown();
            }
        });


        autoCompleteTextView.setOnItemClickListener((parent, view1, position, id) -> {
            String job = (String) parent.getItemAtPosition(position);
            // 선택된 항목을 Firebase Realtime Database에 저장
            if (currentUser != null) {
                mDatabase.child("UserAccount").child(currentUserId).child("user_job").setValue(job)
                        .addOnSuccessListener(aVoid -> {
                            // 성공적으로 데이터를 저장했을 때
                            Log.d("FirebaseData", "Job successfully saved to the database");
                        })
                        .addOnFailureListener(e -> {
                            // 데이터 저장에 실패했을 때
                            Log.d("FirebaseData", "Failed to save job to the database", e);
                        });
            }
        });


        // Firebase 인스턴스 초기화
        DatabaseReference mDatabase = FirebaseDatabase.getInstance().getReference();

        // 사용자 정보 읽기
        userRef = mDatabase.child("UserAccount").child(currentUserId);

        userRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                // 데이터가 변경되면 이 메소드가 호출됩니다.
                String userName = dataSnapshot.child("user_name").getValue(String.class);
                String userDepartment = dataSnapshot.child("user_department").getValue(String.class);
                Log.d("FirebaseData", "UserName: " + userName);

                // 텍스트뷰에 사용자 정보를 설정합니다.
                U_name.setText(userName);
                U_dep.setText(userDepartment);
                String schoolNumber = dataSnapshot.child("user_school_number").getValue(String.class);
                String semester = dataSnapshot.child("selected_semester").getValue(String.class);
                String email = dataSnapshot.child("user_email").getValue(String.class);

                U_dep_information.setText(schoolNumber);
                U_hak_num.setText(semester);
                U_email.setText(email);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // 데이터베이스에서 데이터를 읽는 중 에러가 발생하면 이 메소드가 호출됩니다.
                System.out.println("데이터 로드 실패: " + databaseError.getCode());
            }
        });
    }


}





