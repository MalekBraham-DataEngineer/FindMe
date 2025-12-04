package malek.braham.findme;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.OnSuccessListener;

import malek.braham.findme.databinding.ActivityMapsBinding;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private ActivityMapsBinding binding;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    private FusedLocationProviderClient fusedLocationClient;

    // Modes
    private boolean isViewOnly = false;
    private double receivedLatitude = 0;
    private double receivedLongitude = 0;
    private String markerTitle = "Location";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMapsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Check intent extras
        Intent intent = getIntent();
        if (intent != null) {
            isViewOnly = intent.getBooleanExtra("view_only", false);
            receivedLatitude = intent.getDoubleExtra("latitude", 0);
            receivedLongitude = intent.getDoubleExtra("longitude", 0);
            markerTitle = intent.getStringExtra("marker_title");

            if (markerTitle == null) {
                markerTitle = "Location";
            }
        }
        // Add to onCreate after binding initialization:
        binding.btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // Enable zoom controls
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setZoomGesturesEnabled(true);
        mMap.getUiSettings().setScrollGesturesEnabled(true);
        mMap.getUiSettings().setMyLocationButtonEnabled(true);

        // Check for location permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            // Enable location layer
            try {
                mMap.setMyLocationEnabled(true);
                Toast.makeText(this, "Location enabled", Toast.LENGTH_SHORT).show();
            } catch (SecurityException e) {
                Toast.makeText(this, "Location permission error", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Request permission
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        }

        if (isViewOnly) {
            // VIEW ONLY MODE: Show the received location
            setupViewOnlyMode();
        } else {
            // DEFAULT MODE: Show current location
            setupCurrentLocationMode();
        }

        if (isViewOnly) {
            binding.tvTitle.setText(markerTitle);

        } else {
            binding.tvTitle.setText("Map");
        }
    }

    private void setupViewOnlyMode() {
        if (receivedLatitude != 0 && receivedLongitude != 0) {
            LatLng receivedLocation = new LatLng(receivedLatitude, receivedLongitude);
            mMap.addMarker(new MarkerOptions()
                    .position(receivedLocation)
                    .title(markerTitle)
                    .snippet("Lat: " + receivedLatitude + ", Lng: " + receivedLongitude));
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(receivedLocation, 15));

            Toast.makeText(this, "Showing " + markerTitle, Toast.LENGTH_SHORT).show();
        } else {
            // Fallback to default location
            LatLng defaultLocation = new LatLng(36.8065, 10.1815); // Tunis
            mMap.addMarker(new MarkerOptions()
                    .position(defaultLocation)
                    .title("Default Location"));
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 10));
        }
    }

    private void setupCurrentLocationMode() {
        // Try to get current location and center map
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {

            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener(this, new OnSuccessListener<Location>() {
                        @Override
                        public void onSuccess(Location location) {
                            if (location != null) {
                                LatLng currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                                mMap.addMarker(new MarkerOptions()
                                        .position(currentLatLng)
                                        .title("My Location")
                                        .snippet("Lat: " + location.getLatitude() + ", Lng: " + location.getLongitude()));
                                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15));

                                Toast.makeText(MapsActivity.this,
                                        "Your location: " + location.getLatitude() + ", " + location.getLongitude(),
                                        Toast.LENGTH_LONG).show();
                            } else {
                                // If no location, show default
                                LatLng defaultLocation = new LatLng(36.8065, 10.1815);
                                mMap.addMarker(new MarkerOptions()
                                        .position(defaultLocation)
                                        .title("Default Location"));
                                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 10));

                                Toast.makeText(MapsActivity.this,
                                        "Could not get current location. Using default.",
                                        Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
        } else {
            // Show default if no permission
            LatLng defaultLocation = new LatLng(36.8065, 10.1815);
            mMap.addMarker(new MarkerOptions()
                    .position(defaultLocation)
                    .title("Default Location"));
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 10));
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED) {
                    try {
                        mMap.setMyLocationEnabled(true);
                        mMap.getUiSettings().setMyLocationButtonEnabled(true);
                        setupCurrentLocationMode();
                    } catch (SecurityException e) {
                        Toast.makeText(this, "Location permission error", Toast.LENGTH_SHORT).show();
                    }
                }
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}