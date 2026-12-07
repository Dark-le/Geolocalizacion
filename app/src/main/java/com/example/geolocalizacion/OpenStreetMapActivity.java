
package com.example.geolocalizacion;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.webkit.WebViewAssetLoader;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

public class OpenStreetMapActivity extends AppCompatActivity {

    private WebView webMapa;

    private FusedLocationProviderClient fusedLocationClient;

    private static final int PERMISO_UBICACION = 200;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_open_street_map);

        fusedLocationClient =
                LocationServices.getFusedLocationProviderClient(this);

        webMapa = findViewById(R.id.webMapa);

        // Configurar el acceso a los archivos assets
        WebViewAssetLoader loader =
                new WebViewAssetLoader.Builder()
                        .addPathHandler(
                                "/assets/",
                                new WebViewAssetLoader.AssetsPathHandler(this)
                        )
                        .build();

        // Activar JavaScript
        webMapa.getSettings().setJavaScriptEnabled(true);

        // Conectar Java con JavaScript
        webMapa.addJavascriptInterface(
                new PuenteMapa(this),
                "Android"
        );

        // Configurar WebView
        webMapa.setWebViewClient(new WebViewClient() {

            @Override
            public WebResourceResponse shouldInterceptRequest(
                    WebView view,
                    WebResourceRequest request) {

                return loader.shouldInterceptRequest(
                        request.getUrl()
                );
            }
        });

        // Cargar mapa.html
        webMapa.loadUrl(
                "https://appassets.androidplatform.net/assets/mapa.html"
        );

        Button btn = findViewById(R.id.btnUbicarme);

        btn.setOnClickListener(v -> pedirPermiso());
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

    @SuppressLint("MissingPermission")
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

            if (location != null) {

                double lat = location.getLatitude();
                double lng = location.getLongitude();

                mostrarEnMapa(lat, lng);

            } else {

                Toast.makeText(this,
                        "No se pudo obtener la ubicación",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Enviar la ubicación de Java hacia JavaScript
    private void mostrarEnMapa(double lat, double lng) {

        String js = "moverA(" + lat + "," + lng + ");";

        webMapa.evaluateJavascript(js, null);
    }

    // Recibir coordenadas desde el mapa HTML
    public class PuenteMapa {

        private final Activity activity;

        public PuenteMapa(Activity activity) {
            this.activity = activity;
        }

        @JavascriptInterface
        public void alTocarMapa(double lat, double lng) {

            activity.runOnUiThread(() -> {

                Toast.makeText(
                        activity,
                        "Latitud: " + lat +
                                "\nLongitud: " + lng,
                        Toast.LENGTH_LONG
                ).show();

            });
        }
    }
}
