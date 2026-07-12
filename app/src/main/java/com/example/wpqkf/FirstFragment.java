package com.example.wpqkf;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link FirstFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class FirstFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private LinearLayout linearLayoutForCourses;
    // 삭제할 강의의 Key를 저장하는 리스트
    private List<String> selectedLectureKeys = new ArrayList<>();

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public FirstFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment FirstFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static FirstFragment newInstance(String param1, String param2) {
        FirstFragment fragment = new FirstFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // FirstFragment 인스턴스 생성
        FirstFragment firstFragment = FirstFragment.newInstance("파라미터1 값", "파라미터2 값");


        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }


    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_first, container, false);
        linearLayoutForCourses = view.findViewById(R.id.linearLayoutForCourses);
        Button deleteButton = view.findViewById(R.id.deleteButton);
        Button btn_good_job  = view.findViewById(R.id.btn_good_job);

        final String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String uid = user.getUid();

        DatabaseReference userAccountRef = FirebaseDatabase.getInstance().getReference().child("UserAccount").child(uid);



        // btn_good_job 버튼에 클릭 리스너 설정
        btn_good_job.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // 사용자 ID를 인자로 전달

                fetchAndDisplayLecturesBasedOnUserJob(userId);

            }
        });


        //추천 직업 가져오기 로직부분


        loadLectures();
        deleteButton.setOnClickListener(new View.OnClickListener() {public void onClick(View v) {
            // 선택된 강의 삭제 로직
            final String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
            DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("UserAccount").child(userId).child("SelectedCourses_1");
            for (String key : selectedLectureKeys) {
                userRef.child(key).removeValue();
            }
            selectedLectureKeys.clear(); // 선택된 강의 목록을 비웁니다.
            loadLectures(); // 강의 목록을 다시 로드합니다.
        }
        });


                selectedLectureKeys.clear(); // 선택된 강의 목록을 비웁니다.
                // 사용자의 선택한 강의 목록을 저장하는 경로

                DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("UserAccount").child(userId).child("SelectedCourses_1");
                userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        // 기존에 표시된 강의 목록을 제거
                        linearLayoutForCourses.removeAllViews();

                        // 이전에 선택한 강의 목록을 가져온 후 UI에 표시
                        for (DataSnapshot courseSnapshot : dataSnapshot.getChildren()) {
                            String courseKey = courseSnapshot.getKey(); // 강의 키
                            String courseName = courseSnapshot.getValue(String.class); // 강의 이름

                            // 각 강의에 대한 카드뷰 생성 및 UI에 추가
                            CardView cardView = createCardView(courseName, getContext());

                            linearLayoutForCourses.addView(cardView);
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        // 데이터 조회 실패 시 처리
                        Log.w("DatabaseError", "loadPost:onCancelled", databaseError.toException());
                    }
                });





        ////추가버튼 로직
        Button button = view.findViewById(R.id.buttonAddLecture);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("test123");
                Query query = databaseReference.orderByChild("학년").equalTo(1);

                query.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        final ArrayList<String> courseNames = new ArrayList<>();
                        final ArrayList<Boolean> selectedCourses = new ArrayList<>();
                        ArrayList<String> courseKeys = new ArrayList<>(); // 각각의 과목에 대한 Key 값을 저장할 배열

                        for (DataSnapshot childSnapshot : dataSnapshot.getChildren()) {
                            String courseName = childSnapshot.child("교과목명").getValue(String.class);
                            if (courseName != null) {
                                courseNames.add(courseName);
                                selectedCourses.add(false);
                                courseKeys.add(childSnapshot.getKey()); // Key 값을 저장
                            }
                        }

                        CharSequence[] courseItems = courseNames.toArray(new CharSequence[0]);
                        boolean[] selectedItems = new boolean[courseNames.size()];

                        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
                        builder.setTitle("강의 선택");
                        builder.setMultiChoiceItems(courseItems, selectedItems, new DialogInterface.OnMultiChoiceClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which, boolean isChecked) {
                                selectedCourses.set(which, isChecked);
                            }
                        });

                        builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                               final String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
                                // 선택한 강의 정보를 저장할 경로 설정
                               final DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("UserAccount").child(userId).child("SelectedCourses_1");

                                // 선택한 강의의 키(Key) 값을 저장할 리스트 생성
                                final List<String> selectedCourseKeys = new ArrayList<>();
                                for (int i = 0; i < selectedCourses.size(); i++) {
                                    if (selectedCourses.get(i)) {
                                        // 선택된 강의의 Key를 리스트에 추가
                                        selectedCourseKeys.add(courseKeys.get(i));

                                    }}

                                userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                                        // 기존 선택된 강의가 있다면, 리스트에 추가
                                        for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                                            String existingCourseKey = snapshot.getValue(String.class);
                                            if (!selectedCourseKeys.contains(existingCourseKey)) {
                                                selectedCourseKeys.add(existingCourseKey);
                                            }
                                        }


                                        userRef.setValue(selectedCourseKeys)
                                                .addOnSuccessListener(new OnSuccessListener<Void>() {
                                                    @Override
                                                    public void onSuccess(Void aVoid) {
                                                        // 데이터 저장 성공 시 처리
                                                        Toast.makeText(getContext(), "강의가 성공적으로 추가되었습니다.", Toast.LENGTH_SHORT).show();
                                                    }
                                                }).addOnFailureListener(new OnFailureListener() {
                                                    @Override
                                                    public void onFailure(@NonNull Exception e) {
                                                        // 데이터 저장 실패 시 처리
                                                        Toast.makeText(getContext(), "강의 추가에 실패했습니다.", Toast.LENGTH_SHORT).show();
                                                    }
                                                });
                                    }

                                    @Override
                                    public void onCancelled(@NonNull DatabaseError databaseError) {
                                        // 데이터 불러오기 실패 시 처리
                                        Toast.makeText(getContext(), "데이터 불러오기 실패: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
                                    }
                                });
                                ////// 가으이 선택 및 ui에 보여주기
                                linearLayoutForCourses.removeAllViews();
                                final String userId1 = FirebaseAuth.getInstance().getCurrentUser().getUid();
                                DatabaseReference selectedCoursesRef = FirebaseDatabase.getInstance().getReference("UserAccount").child(userId1).child("SelectedCourses_1");
                                selectedCoursesRef.addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                                        for (DataSnapshot selectedCourseSnapshot : dataSnapshot.getChildren()) {
                                            String lectureKey = selectedCourseSnapshot.getKey();

                                            DatabaseReference lectureRef = FirebaseDatabase.getInstance().getReference("test123").child(lectureKey);
                                            lectureRef.addListenerForSingleValueEvent(new ValueEventListener() {
                                                @Override
                                                public void onDataChange(@NonNull DataSnapshot lectureSnapshot) {
                                                    String lectureName = lectureSnapshot.child("교과목명").getValue(String.class);

                                                    CardView cardView = new CardView(getContext());
                                                    LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                                                            LinearLayout.LayoutParams.MATCH_PARENT,
                                                            LinearLayout.LayoutParams.WRAP_CONTENT);
                                                    layoutParams.setMargins(16, 16, 16, 16);
                                                    cardView.setLayoutParams(layoutParams);
                                                    cardView.setRadius(16);

                                                    TextView textView = new TextView(getContext());
                                                    textView.setText(lectureName != null ? lectureName : "강의 이름이 설정되지 않음");
                                                    textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                                                    textView.setPadding(16, 16, 16, 16);
                                                    cardView.addView(textView);
                                                    userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                                                        @Override
                                                        public void onDataChange(DataSnapshot dataSnapshot) {
                                                            // 기존에 표시된 강의 목록을 제거
                                                            linearLayoutForCourses.removeAllViews();

                                                            // 이전에 선택한 강의 목록을 가져온 후 UI에 표시
                                                            for (DataSnapshot courseSnapshot : dataSnapshot.getChildren()) {
                                                                String courseKey = courseSnapshot.getKey(); // 강의 키
                                                                String courseName = courseSnapshot.getValue(String.class); // 강의 이름

                                                                // 각 강의에 대한 카드뷰 생성 및 UI에 추가
                                                                CardView cardView = createCardView(courseName, getContext());

                                                                linearLayoutForCourses.addView(cardView);
                                                            }
                                                        }

                                                        @Override
                                                        public void onCancelled(DatabaseError databaseError) {
                                                            // 데이터 조회 실패 시 처리
                                                            Log.w("DatabaseError", "loadPost:onCancelled", databaseError.toException());
                                                        }
                                                    });



                                                }

                                                @Override
                                                public void onCancelled(@NonNull DatabaseError databaseError) {
                                                    Log.w("Database Read", "loadLecture:onCancelled", databaseError.toException());
                                                }
                                            });
                                        }
                                    }


                                    @Override
                                    public void onCancelled(@NonNull DatabaseError error) {

                                    }
                                });
                            }
                        });
                        builder.setNegativeButton("취소", null);
                        AlertDialog dialog = builder.create();
                        dialog.show();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                        Log.w("Database Read", "loadPost:onCancelled", databaseError.toException());
                    }
                });
            }
        });

        return view;
    }


    private void fetchAndDisplayLecturesBasedOnUserJob(String uid) {
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference().child("UserAccount").child(uid);
        DatabaseReference goodLecRef = FirebaseDatabase.getInstance().getReference().child("good_lec");
        DatabaseReference uhsLectureRef = FirebaseDatabase.getInstance().getReference().child("uhs_lecture");

        userRef.child("user_job").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                String userJob = dataSnapshot.getValue(String.class);
                goodLecRef.child(userJob).addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        ArrayList<String> lectureNames = new ArrayList<>();
                        for (DataSnapshot lectureSnapshot : dataSnapshot.getChildren()) {
                            lectureNames.add(lectureSnapshot.getValue(String.class));
                        }
                        showLectureListDialog(lectureNames, uid);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                        Log.e("FetchGoodLec", "Database error", databaseError.toException());
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("FetchUserJob", "Database error", databaseError.toException());
            }
        });
    }

    private void showLectureListDialog(ArrayList<String> lectureNames, String uid) {
        Context context = getContext();  // 현재 프래그먼트의 컨텍스트를 가져옵니다.
        if (context == null) return;  // 컨텍스트가 null일 경우 함수 종료

        String[] lecturesArray = lectureNames.toArray(new String[0]);
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("강의 선택");
        builder.setItems(lecturesArray, (dialog, which) -> {
            String selectedLecture = lecturesArray[which];
            DatabaseReference uhsLectureRef = FirebaseDatabase.getInstance().getReference().child("uhs_lecture");

            uhsLectureRef.orderByChild("교과목명").equalTo(selectedLecture).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    Log.d("QueryLog", "Query for lecture: " + selectedLecture);
                    if (!dataSnapshot.exists()) {
                        Log.e("LectureNotFound", "The selected lecture '" + selectedLecture + "' does not exist in the database.");
                        Toast.makeText(context, "Selected lecture not found in the database.", Toast.LENGTH_LONG).show();
                        return;
                    }
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        Log.d("LectureFound", "Found lecture: " + snapshot.getKey());
                        Integer grade = snapshot.child("학년").getValue(Integer.class);
                        DatabaseReference selectedCoursesRef = FirebaseDatabase.getInstance().getReference()
                                .child("UserAccount").child(uid).child("SelectedCourses_" + grade);
                        addLectureIfNotExists(selectedCoursesRef, selectedLecture);
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    Log.e("DatabaseError", "Failed to fetch lecture grade", databaseError.toException());
                }
            });

        });
        builder.show();
    }



    private void addLectureIfNotExists(DatabaseReference selectedCoursesRef, String lectureName) {
        selectedCoursesRef.orderByValue().equalTo(lectureName).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot existingSnapshot) {
                Context context = getContext();
                if (!existingSnapshot.exists()) {

                    selectedCoursesRef.push().setValue(lectureName)
                            .addOnSuccessListener(aVoid -> Toast.makeText(context, "Lecture saved successfully.", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> Log.e("SaveLecture", "Failed to save lecture", e));
                } else {
                    Toast.makeText(context, "Lecture already exists, not saved again.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("CheckExistingLecture", "Failed to check if lecture is existing", databaseError.toException());
            }
        });
    }




    private void addSelectedCourseToCardView(String selectedLectureKey, String selectedLectureName) {
        ViewGroup parentLayout = (ViewGroup) getView().findViewById(R.id.linearLayoutForCourses);

        boolean isExisting = false;
        for (int i = 0; i < parentLayout.getChildCount(); i++) {
            View child = parentLayout.getChildAt(i);
            if (child instanceof CardView) {
                CardView cardView = (CardView) child;
                TextView textView = (TextView) cardView.getChildAt(0);
                if (textView.getText().toString().equals(selectedLectureName)) {
                    isExisting = true;
                    break;
                }
            }
        }

        if (!isExisting) {
            saveSelectedLecture(selectedLectureKey, selectedLectureName);
        } else {
            Toast.makeText(getContext(), "이미 있는 강의입니다", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveSelectedLecture(String lectureKey, String lectureName) {
        DatabaseReference uhsLectureRef = FirebaseDatabase.getInstance().getReference().child("uhs_lecture").child(lectureKey);

        uhsLectureRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    Integer grade = dataSnapshot.child("학년").getValue(Integer.class);
                    String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
                    DatabaseReference userLectureRef = FirebaseDatabase.getInstance().getReference()
                            .child("UserAccount").child(userId).child("SelectedCourses_" + grade);

                    userLectureRef.child(lectureKey).setValue(lectureName)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(getContext(), "강의가 성공적으로 추가되었습니다.", Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(getContext(), "강의 추가에 실패했습니다: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                } else {
                    Toast.makeText(getContext(), "선택한 강의가 데이터베이스에 존재하지 않습니다.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(getContext(), "데이터베이스 오류: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }






















    private void loadLectures() {
        final String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("UserAccount").child(userId).child("SelectedCourses_1");
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                linearLayoutForCourses.removeAllViews();
                for (DataSnapshot courseSnapshot : dataSnapshot.getChildren()) {
                    String courseKey = courseSnapshot.getKey();
                    String courseName = courseSnapshot.getValue(String.class);

                    // 각 강의에 대한 카드뷰 생성
                    CardView cardView = createCardView2(courseName, courseKey, getActivity());
                    linearLayoutForCourses.addView(cardView);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.w("DatabaseError", "loadPost:onCancelled", databaseError.toException());
            }
        });
    }


    @Override
    public void onStart() {
        super.onStart();

        // 사용자가 로그인했는지 확인
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {


            // 로그인한 사용자의 고유 ID를 가져옴
            String userId = currentUser.getUid();
            // 사용자의 선택한 강의 목록을 저장하는 경로
            DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("UserAccount").child(userId).child("SelectedCourses_1");

            userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    // 기존에 표시된 강의 목록을 제거
                    linearLayoutForCourses.removeAllViews();

                    // 이전에 선택한 강의 목록을 가져온 후 UI에 표시
                    for (DataSnapshot courseSnapshot : dataSnapshot.getChildren()) {
                        String courseKey = courseSnapshot.getKey(); // 강의 키
                        String courseName = courseSnapshot.getValue(String.class); // 강의 이름

                        // 각 강의에 대한 카드뷰 생성 및 UI에 추가
                        CardView cardView = createCardView(courseName, getContext());

                        linearLayoutForCourses.addView(cardView);
                    }
                }

                @Override
                public void onCancelled(DatabaseError databaseError) {
                    // 데이터 조회 실패 시 처리
                    Log.w("DatabaseError", "loadPost:onCancelled", databaseError.toException());
                }
            });


        }
    }

    private CardView createCardView(final String courseName, Context context) {
        // CardView 생성
        CardView cardView = new CardView(context);
        // CardView의 레이아웃 파라미터 설정
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        layoutParams.setMargins(16, 16, 16, 16); // 마진 설정
        cardView.setLayoutParams(layoutParams);

        // CardView의 스타일 설정
        cardView.setRadius(15); // 모서리 둥글기
        cardView.setCardElevation(8); // 그림자 깊이

        // TextView 생성 및 설정
        TextView textView = new TextView(context);
        textView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        textView.setText(courseName); // 과목 이름 설정
        textView.setTextSize(20); // 텍스트 크기
        textView.setPadding(16, 16, 16, 16); // 패딩 설정

        // TextView를 CardView에 추가
        cardView.addView(textView);

        // 카드뷰 클릭 리스너 추가
        cardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // 여기서는 예시로 courseName을 사용하지만, 실제 구현에서는 적절한 키 값을 사용해야 합니다.
                DatabaseReference detailRef = FirebaseDatabase.getInstance().getReference("uhs_lecture").child(courseName);

                detailRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        StringBuilder detailsBuilder = new StringBuilder();

                        // 모든 하위 데이터를 순회
                        for (DataSnapshot detailSnapshot : dataSnapshot.getChildren()) {
                            String key = detailSnapshot.getKey();
                            Object value = detailSnapshot.getValue();
                            detailsBuilder.append(key).append(": ").append(value.toString()).append("\n");
                        }

                        // 상세 정보를 다이얼로그에 표시
                        AlertDialog.Builder detailBuilder = new AlertDialog.Builder(context);
                        detailBuilder.setTitle(courseName + " 상세 정보");
                        detailBuilder.setMessage(detailsBuilder.toString());
                        detailBuilder.setPositiveButton("닫기", null);
                        AlertDialog detailDialog = detailBuilder.create();
                        detailDialog.show();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                        Log.w("Database Read", "loadPost:onCancelled", databaseError.toException());
                    }
                });
            }
        });

        return cardView;
    }



    private CardView createCardView2(final String courseName, final String courseKey, Context context) {
        // CardView 생성
        CardView cardView = new CardView(context);
        // CardView의 레이아웃 파라미터 설정
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        layoutParams.setMargins(16, 16, 16, 16); // 마진 설정
        cardView.setLayoutParams(layoutParams);

        // CardView의 스타일 설정
        cardView.setRadius(15); // 모서리 둥글기
        cardView.setCardElevation(8); // 그림자 깊이

        // TextView 생성 및 설정
        TextView textView = new TextView(context);
        textView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        textView.setText(courseName); // 과목 이름 설정
        textView.setTextSize(20); // 텍스트 크기
        textView.setPadding(16, 16, 16, 16); // 패딩 설정

        // TextView를 CardView에 추가
        cardView.addView(textView);

        // CardView에 대한 LongClickListener 설정
        cardView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                boolean isSelected = selectedLectureKeys.contains(courseKey);
                if (isSelected) {
                    // 이미 선택된 경우, 선택 해제
                    selectedLectureKeys.remove(courseKey);
                    cardView.setCardBackgroundColor(Color.WHITE); // 배경색을 원래대로 설정
                } else {
                    // 선택되지 않은 경우, 선택
                    selectedLectureKeys.add(courseKey);
                    cardView.setCardBackgroundColor(Color.LTGRAY); // 배경색을 선택됨으로 설정
                }
                return true;
            }
        });

        cardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Firebase에서 상세 정보를 조회
                DatabaseReference detailRef = FirebaseDatabase.getInstance().getReference("uhs_lecture").child(courseKey);

                detailRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        StringBuilder detailsBuilder = new StringBuilder();

                        // 모든 하위 데이터를 순회
                        for (DataSnapshot detailSnapshot : dataSnapshot.getChildren()) {
                            String key = detailSnapshot.getKey();
                            Object value = detailSnapshot.getValue();
                            detailsBuilder.append(key).append(": ").append(value.toString()).append("\n");
                        }

                        // 상세 정보를 다이얼로그에 표시
                        AlertDialog.Builder detailBuilder = new AlertDialog.Builder(context);
                        detailBuilder.setTitle(courseName + " 상세 정보");
                        detailBuilder.setMessage(detailsBuilder.toString());
                        detailBuilder.setPositiveButton("닫기", null);
                        AlertDialog detailDialog = detailBuilder.create();
                        detailDialog.show();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                        Log.w("Database Read", "loadPost:onCancelled", databaseError.toException());
                    }
                });
            }
        });

        return cardView;





    }

}