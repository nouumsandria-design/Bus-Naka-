package com.busnaka.app;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {
    private static final int LOCATION_REQUEST = 41;
    private GoogleMap map;
    private FusedLocationProviderClient locationClient;
    private TextView statusText;
    private EditText destinationInput;

    // Centre approximatif d'Antananarivo pour l'ouverture initiale de la carte.
    private final LatLng tana = new LatLng(-18.8792, 47.5079);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        locationClient = LocationServices.getFusedLocationProviderClient(this);
        statusText = findViewById(R.id.statusText);
        destinationInput = findViewById(R.id.destinationInput);

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) mapFragment.getMapAsync(this);

        Button searchButton = findViewById(R.id.searchButton);
        searchButton.setOnClickListener(v -> {
            String destination = destinationInput.getText().toString().trim();
            if (destination.isEmpty()) {
                destinationInput.setError("Saisissez une destination");
                return;
            }
            // Le moteur d'itinéraires taxi-be sera connecté après collecte/validation
            // des lignes, arrêts et tarifs réels d'Antananarivo.
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Recherche BUS NAKA")
                    .setMessage("Destination demandée : " + destination +
                            "\n\nLa carte satellite est active. Les itinéraires taxi-be réels " +
                            "seront ajoutés lorsque les lignes et arrêts auront été vérifiés. " +
                            "Aucun trajet ni tarif fictif ne sera affiché.")
                    .setPositiveButton("OK", null)
                    .show();
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        map = googleMap;
        map.setMapType(GoogleMap.MAP_TYPE_SATELLITE);
        map.getUiSettings().setCompassEnabled(true);
        map.getUiSettings().setZoomControlsEnabled(false);
        map.getUiSettings().setTiltGesturesEnabled(true);
        map.getUiSettings().setRotateGesturesEnabled(true);
        map.moveCamera(CameraUpdateFactory.newCameraPosition(
                new CameraPosition.Builder().target(tana).zoom(14.2f).tilt(55f).bearing(0f).build()));
        map.addMarker(new MarkerOptions().position(tana).title("Antananarivo"));
        requestLocation();
    }

    private void requestLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION}, LOCATION_REQUEST);
            statusText.setText("Autorisez la localisation pour afficher votre position.");
            return;
        }
        enableLocation();
    }

    private void enableLocation() {
        if (map == null) return;
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) return;

        map.setMyLocationEnabled(true);
        statusText.setText("Localisation activée — votre position est fournie par le GPS.");
        locationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                LatLng here = new LatLng(location.getLatitude(), location.getLongitude());
                map.animateCamera(CameraUpdateFactory.newLatLngZoom(here, 16f));
            } else {
                statusText.setText("GPS activé — attente d'une position disponible.");
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_REQUEST && grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            enableLocation();
        } else if (requestCode == LOCATION_REQUEST) {
            statusText.setText("Localisation refusée — la carte reste consultable.");
        }
    }
}
