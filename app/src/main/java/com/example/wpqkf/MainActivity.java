package com.example.wpqkf;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class MainActivity extends AppCompatActivity {

    private Button log_btn;
    private Button join,btn_log;
    private FirebaseAuth ex_firebase; // 파이어베이스 인증
    private DatabaseReference ex_database;
    private EditText id,pwd;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Button btn_log = findViewById(R.id.log_btn);



        ex_firebase = FirebaseAuth.getInstance();
        ex_database = FirebaseDatabase.getInstance().getReference();

        EditText id = findViewById(R.id.id);
        EditText pwd = findViewById(R.id.pwd);


        btn_log.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String strEmail = id.getText().toString();
                String strpwd = pwd.getText().toString();

                ex_firebase.signInWithEmailAndPassword(strEmail,strpwd).addOnCompleteListener(MainActivity.this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {

                        if(task.isSuccessful()){
                            //로그인 성공
                            Intent intent = new Intent(MainActivity.this,fragment.class);
                            startActivity(intent);
                            finish();;
                        }

                        else {
                            Toast.makeText(MainActivity.this,"xxxx",Toast.LENGTH_SHORT).show();
                        }
                    }
                });




            }
        });

        log_btn = findViewById(R.id.log_btn);
        join = findViewById(R.id.join);


        join.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent join_page = new Intent(MainActivity.this, com.example.wpqkf.join_page.class);
                startActivity(join_page);
            }
        });
    }
}