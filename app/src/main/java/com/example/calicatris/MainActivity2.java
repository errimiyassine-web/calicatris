package com.example.calicatris;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity2 extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);

        Button standard = findViewById(R.id.standardButton);
        Button scientific = findViewById(R.id.scientificButton);
        Button device = findViewById(R.id.deviceButton);


        standard.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity2.this,
                    StandardActivity.class
            );
            startActivity(intent);
        });



        scientific.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity2.this,
                    ScientificActivity.class
            );
            startActivity(intent);
        });



        device.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity2.this,
                    DeviceActivity.class
            );
            startActivity(intent);
        });

    }
}