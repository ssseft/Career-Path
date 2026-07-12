package com.example.wpqkf;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class join_page extends AppCompatActivity {



    private FirebaseAuth ex_firebase; // 파이어베이스 인증
    private DatabaseReference ex_database;
    private EditText user_name, user_department , user_email,user_password , user_school_number;
    private Button join_btn;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_join_page);

        String[] items = {"도시공학과", "건축공학과", "컴퓨터공학과", "보건관리학과", "소프트웨어공학과", "의생명화학과"};

        // ArrayAdapter 생성
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, items);

        // AutoCompleteTextView 찾기

        // AutoCompleteTextView에 ArrayAdapter 설정


        ex_firebase = FirebaseAuth.getInstance();
        ex_database = FirebaseDatabase.getInstance().getReference();

        user_email = findViewById(R.id.user_email);
        user_department = findViewById(R.id.user_department_real);
        join_btn = findViewById(R.id.join_btn);
        user_name = findViewById(R.id.user_name);
        user_password = findViewById(R.id.user_password);
        user_school_number = findViewById(R.id.user_school_number);
        AutoCompleteTextView autoCompleteTextView = findViewById(R.id.user_department_real);

        autoCompleteTextView.setAdapter(adapter);



        //회원가입 버튼 눌렀을때
        join_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String strname = user_name.getText().toString();
                String stremail = user_email.getText().toString();
                String strpwd = user_password.getText().toString();
                String strdptment = autoCompleteTextView.getText().toString();
                String str_school_number = user_school_number.getText().toString();
                //firebase auth 실행
                ex_firebase.createUserWithEmailAndPassword(stremail,strpwd).addOnCompleteListener(join_page.this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {

                        if (task.isSuccessful())
                        {
                            FirebaseUser firebaseUser = ex_firebase.getCurrentUser();
                            UserAccount account = new UserAccount();
                            account.setUser_email(firebaseUser.getEmail());
                            account.setUser_password(strpwd);
                            account.setUser_department(strdptment);
                            account.setUser_name(strname);
                            account.setUser_school_number(str_school_number);


                            ex_database.child("UserAccount").child((firebaseUser.getUid())).setValue(account);

                            Toast.makeText(join_page.this,"회원가입 성공",Toast.LENGTH_SHORT).show();

                            Intent intent = new Intent(join_page.this, MainActivity.class);
                            startActivity(intent);
                            finish();
                        }
                        else {
                            Toast.makeText(join_page.this,"회원가입 실패, 형식을 확인해주세요.",Toast.LENGTH_SHORT).show();


                        }


                    }
                });
            }
        });







    }
}
