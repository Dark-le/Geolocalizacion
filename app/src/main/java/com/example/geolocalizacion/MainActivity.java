
package com.example.geolocalizacion;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Button btnGoogle, btnOSM;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        btnGoogle = findViewById(R.id.btnGoogle);
        btnOSM = findViewById(R.id.btnOSM);

        // Abrir Google Maps
        btnGoogle.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    GoogleMapActivity.class
            );

            startActivity(intent);
        });

        // Abrir OpenStreetMap
        btnOSM.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    OpenStreetMapActivity.class
            );

            startActivity(intent);
        });
    }
}
