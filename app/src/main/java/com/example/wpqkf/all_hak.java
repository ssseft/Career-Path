package com.example.wpqkf;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class all_hak extends AppCompatActivity {

    private TableLayout tableLayout;  // 클래스 멤버 변수로 TableLayout 선언

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_hak);

        tableLayout = findViewById(R.id.tableCourses);  // ID를 통해 TableLayout 초기화
        initializeTableHeader();  // 테이블 헤더 초기화

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            // 현재 사용자의 UID를 가져옵니다.
            String currentUserId = currentUser.getUid();
            // Firebase에서 데이터를 불러와 TableLayout에 추가하는 메소드 호출
            loadLectures();
        } else {
            // 사용자가 로그인하지 않았을 경우의 처리
            Toast.makeText(this, "사용자가 로그인하지 않았습니다.", Toast.LENGTH_LONG).show();
        }
    }

    private void initializeTableHeader() {
        TableRow headerRow = new TableRow(this);
        headerRow.setBackgroundColor(Color.GRAY);

        TextView headerUnit = new TextView(this);
        headerUnit.setText("단원");
        headerUnit.setPadding(8, 8, 8, 8);
        headerUnit.setTextColor(Color.WHITE);

        TextView headerCourse = new TextView(this);
        headerCourse.setText("과목명");
        headerCourse.setPadding(8, 8, 8, 8);
        headerCourse.setTextColor(Color.WHITE);

        headerRow.addView(headerUnit);
        headerRow.addView(headerCourse);

        tableLayout.addView(headerRow);
    }

    private void loadLectures() {
        final String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("UserAccount").child(userId);
        TreeMap<String, List<String>> courseMap = new TreeMap<>(new Comparator<String>() {
            @Override
            public int compare(String unit1, String unit2) {
                // 단원을 숫자 부분과 문자 부분으로 분리
                String[] parts1 = unit1.split("-");
                String[] parts2 = unit2.split("-");
                // 숫자를 비교하여 오름차순으로 정렬
                int compareNumbers = Integer.compare(Integer.parseInt(parts1[0]), Integer.parseInt(parts2[0]));
                if (compareNumbers != 0) {
                    return compareNumbers;
                }
                // 숫자가 같으면 문자 부분을 비교하여 오름차순으로 정렬
                return parts1[1].compareTo(parts2[1]);
            }
        });

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for (DataSnapshot semesterSnapshot : dataSnapshot.getChildren()) {
                    String semesterKey = semesterSnapshot.getKey();  // 예: "SelectedCourses_1"
                    if (semesterKey.length() > 15) {
                        String semesterSuffix = semesterKey.substring(15);  // 문자열 길이 확인 후 추출
                        String semester = semesterKey.split("_")[1]; // "SelectedCourses_1"에서 숫자 부분 추출
                        for (DataSnapshot courseSnapshot : semesterSnapshot.getChildren()) {
                            String courseName = courseSnapshot.getValue(String.class);
                            DatabaseReference lectureRef = FirebaseDatabase.getInstance().getReference("uhs_lecture").child(courseName);
                            lectureRef.addListenerForSingleValueEvent(new ValueEventListener() {
                                @Override
                                public void onDataChange(DataSnapshot lectureSnapshot) {
                                    Integer semesterNumber = lectureSnapshot.child("학기").getValue(Integer.class);
                                    // 문자와 숫자가 혼합된 단원에서 숫자 부분과 문자 부분을 분리
                                    String unitNumber = semesterSuffix.replaceAll("[^0-9]", "");
                                    String unitLetter = semesterSuffix.replaceAll("[^a-zA-Z]", "");
                                    // "숫자-문자" 형식으로 단원 구성
                                    String unit = semesterNumber + "-" + unitNumber + "-" + unitLetter;
                                    courseMap.putIfAbsent(unit, new ArrayList<>());
                                    courseMap.get(unit).add(lectureSnapshot.child("교과목명").getValue(String.class));
                                    updateTable(courseMap);
                                }

                                @Override
                                public void onCancelled(DatabaseError databaseError) {
                                    Log.w("DatabaseError", "Failed to read lecture details", databaseError.toException());
                                }
                            });
                        }
                    } else {
                        Log.e("InvalidKeyError", "The semester key is too short: " + semesterKey);
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.w("DatabaseError", "Failed to read courses", databaseError.toException());
            }
        });
    }


    private void updateTable(TreeMap<String, List<String>> courseMap) {
        tableLayout.removeAllViews();  // 테이블 뷰를 초기화
        initializeTableHeader();  // 테이블 헤더를 다시 추가
        for (Map.Entry<String, List<String>> entry : courseMap.entrySet()) {
            addRowToTable(tableLayout, entry.getKey(), String.join(", ", entry.getValue()));  // 쉼표로 강의 이름을 연결
        }
    }

    private void addRowToTable(TableLayout table, String unit, String courseNames) {
        TableRow row = new TableRow(this);
        TextView unitView = new TextView(this);
        unitView.setText(unit);
        unitView.setPadding(8, 8, 8, 8);
        unitView.setBackgroundColor(Color.WHITE);
        unitView.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.WRAP_CONTENT, 1f));

        TextView courseView = new TextView(this);
        courseView.setText(courseNames);
        courseView.setPadding(8, 8, 8, 8);
        courseView.setBackgroundColor(Color.WHITE);
        courseView.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.WRAP_CONTENT, 1f));

        row.addView(unitView);
        row.addView(courseView);

        table.addView(row);
    }
}
