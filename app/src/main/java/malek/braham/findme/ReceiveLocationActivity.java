package malek.braham.findme;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import malek.braham.findme.databinding.ActivityReceiveLocationBinding;

public class ReceiveLocationActivity extends AppCompatActivity {

    private static final String TAG = "ReceiveLocationActivity";
    private double latitude;
    private double longitude;
    private String friendName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Get intent data
        Intent intent = getIntent();
        latitude = intent.getDoubleExtra("latitude", 0);
        longitude = intent.getDoubleExtra("longitude", 0);
        friendName = intent.getStringExtra("friend_name");

        // Log for debugging
        Log.d(TAG, "Received location: " + latitude + ", " + longitude);

        if (latitude == 0 && longitude == 0) {
            // No valid location received
            Toast.makeText(this, "No location received", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Open MapsActivity with the received location
        Intent mapIntent = new Intent(this, MapsActivity.class);
        mapIntent.putExtra("view_only", true);
        mapIntent.putExtra("latitude", latitude);
        mapIntent.putExtra("longitude", longitude);
        mapIntent.putExtra("marker_title", friendName != null ? friendName + "'s Location" : "Friend's Location");

        // Clear back stack
        mapIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);

        startActivity(mapIntent);

        Toast.makeText(this, "Showing location on map", Toast.LENGTH_SHORT).show();

        // Finish this activity
        finish();
    }
}