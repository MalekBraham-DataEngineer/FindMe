package malek.braham.findme;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import malek.braham.findme.databinding.ActivityRequestLocationBinding;

public class RequestLocationActivity extends AppCompatActivity {

    private ActivityRequestLocationBinding binding;
    private String friendPhone;
    private String friendName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRequestLocationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        friendName = getIntent().getStringExtra("friend_name");
        friendPhone = getIntent().getStringExtra("friend_phone");

        binding.tvFriendName.setText("Request location from " + friendName);
        binding.tvFriendPhone.setText(friendPhone);

        binding.btnSendRequest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // METHOD 1: Direct notification (GUARANTEED TO WORK)
                sendDirectNotification();

                // METHOD 2: Broadcast (optional)
                // sendBroadcastNotification();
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

        // Test notification permission
        checkAndRequestNotificationPermission();
    }

    private void checkAndRequestNotificationPermission() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        100);
            }
        }
    }

    private void sendDirectNotification() {
        // This directly shows a notification without using broadcasts
        NotificationHelper.showLocationRequestNotification(this, friendName);

        Toast.makeText(this, "Notification sent! Swipe down to see it.", Toast.LENGTH_LONG).show();

        // Show waiting dialog
        showWaitingDialog();
    }

    private void sendBroadcastNotification() {
        // Send broadcast that SMSReceiver should catch
        Intent smsIntent = new Intent("malek.braham.findme.SEND_SMS");
        smsIntent.putExtra("sender", friendPhone);
        smsIntent.putExtra("message", "FINDME_REQUEST:Please share your location");
        sendBroadcast(smsIntent);

        Toast.makeText(this, "Broadcast sent. Check if notification appears.", Toast.LENGTH_SHORT).show();
        showWaitingDialog();
    }

    private void showWaitingDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Waiting for Response");
        builder.setMessage("A notification should appear. Swipe down from top to see it.\n\n" +
                "Click the notification to send your location back.");
        builder.setCancelable(false);

        builder.setNegativeButton("OK", (dialog, which) -> {
            dialog.dismiss();
            finish();
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }
}