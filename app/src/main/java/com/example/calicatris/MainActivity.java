package com.example.calicatris;


import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Recuperer les elements XML
        EditText username = findViewById(R.id.username);
        EditText password = findViewById(R.id.password);
        Button loginButton = findViewById(R.id.loginButton);

        // Action du bouton Login
        loginButton.setOnClickListener(v -> {

            String user = username.getText().toString().trim();
            String pass = password.getText().toString();

            if (user.equals("smartcalc") && pass.equals("2026")) {


                Intent intent = new Intent(
                        MainActivity.this,
                        MainActivity2.class
                );

                startActivity(intent);
                finish();


            } else {

                Toast.makeText(this,
                        "Incorrect username or password!",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}

