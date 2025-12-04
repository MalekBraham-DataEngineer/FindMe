package malek.braham.findme;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;

import malek.braham.findme.databinding.ActivitySendLocationBinding;

public class SendLocationActivity extends AppCompatActivity {

    private ActivitySendLocationBinding binding;
    private FusedLocationProviderClient fusedLocationClient;
    private String requesterPhone;
    private static final int LOCATION_PERMISSION_CODE = 1003;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySendLocationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        requesterPhone = getIntent().getStringExtra("requester_phone");

        if (requesterPhone == null || requesterPhone.isEmpty()) {
            requesterPhone = "Test Friend";
        }

        binding.btnSendLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getAndSendLocationSimple();
            }
        });

        binding.btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        binding.btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

// Update the requester text
        String requesterName = getIntent().getStringExtra("requester_phone");
        if (requesterName != null && !requesterName.isEmpty()) {
            binding.tvRequester.setText(requesterName + " wants to know your location");
        }
    }

    // Add these log statements
    private void getAndSendLocationSimple() {
        Log.d("SendLocation", "Button clicked");

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            Log.d("SendLocation", "Requesting permission");
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_CODE);
            return;
        }

        Log.d("SendLocation", "Getting location...");
        binding.btnSendLocation.setEnabled(false);
        binding.btnSendLocation.setText("Getting location...");

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, new OnSuccessListener<Location>() {
                    @Override
                    public void onSuccess(Location location) {
                        Log.d("SendLocation", "Location success: " + (location != null));
                        if (location != null) {
                            Log.d("SendLocation", "Lat: " + location.getLatitude() + ", Lng: " + location.getLongitude());
                            sendLocationToRequester(location.getLatitude(), location.getLongitude());
                        } else {
                            Log.d("SendLocation", "Location is null, using default");
                            Toast.makeText(SendLocationActivity.this,
                                    "Using default location for testing", Toast.LENGTH_SHORT).show();
                            sendLocationToRequester(36.8065, 10.1815);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("SendLocation", "Location failed: " + e.getMessage());
                    Toast.makeText(SendLocationActivity.this,
                            "Failed to get location. Using default.", Toast.LENGTH_SHORT).show();
                    sendLocationToRequester(36.8065, 10.1815);
                })
                .addOnCompleteListener(task -> {
                    Log.d("SendLocation", "Location task complete: " + task.isSuccessful());
                });
    }
    private void sendLocationToRequester(double latitude, double longitude) {
        // Reset button
        binding.btnSendLocation.setEnabled(true);
        binding.btnSendLocation.setText("Send My Location");

        // Create intent for ReceiveLocationActivity
        Intent receiveIntent = new Intent(this, ReceiveLocationActivity.class);
        receiveIntent.putExtra("latitude", latitude);
        receiveIntent.putExtra("longitude", longitude);
        receiveIntent.putExtra("friend_name", "You");

        // Start the activity
        startActivity(receiveIntent);

        Toast.makeText(this, "Location sent successfully!", Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getAndSendLocationSimple();
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
                binding.btnSendLocation.setEnabled(true);
                binding.btnSendLocation.setText("Send My Location");
            }
        }
    }

}