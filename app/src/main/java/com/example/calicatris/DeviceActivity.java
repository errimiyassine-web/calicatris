
package com.example.calicatris;

import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class DeviceActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_device);

        Button backButton =
                findViewById(R.id.backButton);

        backButton.setOnClickListener(v -> finish());
    }
}
