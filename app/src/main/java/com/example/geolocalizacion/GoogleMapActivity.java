
package com.example.geolocalizacion;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class GoogleMapActivity extends AppCompatActivity
        implements OnMapReadyCallback {

    private GoogleMap mapa;
    private FusedLocationProviderClient fusedLocationClient;

    private static final int PERMISO_UBICACION = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_google_map);

        fusedLocationClient =
                LocationServices.getFusedLocationProviderClient(this);

        SupportMapFragment fragment =
                (SupportMapFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.map);

        if (fragment != null) {
            fragment.getMapAsync(this);
        }

        Button btn = findViewById(R.id.btnUbicarGoogle);

        btn.setOnClickListener(v -> pedirPermiso());
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {

        mapa = googleMap;

        // Coordenadas de Santa Cruz
        LatLng santaCruz =
                new LatLng(-17.7834, -63.1821);

        // Marcador inicial
        mapa.addMarker(new MarkerOptions()
                .position(santaCruz)
                .title("Santa Cruz de la Sierra"));

        // Centrar cámara
        mapa.moveCamera(
                CameraUpdateFactory.newLatLngZoom(santaCruz, 15)
        );

        // Controles de zoom
        mapa.getUiSettings()
                .setZoomControlsEnabled(true);

        pedirPermiso();
    }

    private void pedirPermiso() {

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED) {

            obtenerUbicacion();

        } else {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    },
                    PERMISO_UBICACION
            );
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode, permissions, grantResults);

        if (requestCode == PERMISO_UBICACION) {

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(
                            this,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED) {

                obtenerUbicacion();

            } else {
                Toast.makeText(this,
                        "Permiso de ubicación denegado",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void obtenerUbicacion() {

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                null
        ).addOnSuccessListener(this, location -> {

            if (location != null && mapa != null) {

                double lat = location.getLatitude();
                double lng = location.getLongitude();

                LatLng posicion = new LatLng(lat, lng);

                mapa.clear();

                mapa.addMarker(new MarkerOptions()
                        .position(posicion)
                        .title("Mi ubicación actual"));

                mapa.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(posicion, 17)
                );

                Toast.makeText(this,
                        "Latitud: " + lat +
                                "\nLongitud: " + lng,
                        Toast.LENGTH_LONG).show();

            } else {

                Toast.makeText(this,
                        "No se pudo obtener la ubicación",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}
