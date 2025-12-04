package malek.braham.findme;

import android.app.Notification;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.telephony.SmsMessage;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class SMSReceiver extends BroadcastReceiver {

    private static final String TAG = "SMSReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(TAG, "SMS received");

        // For emulator testing, we'll also check for broadcasts from our own app
        if (intent.getAction() != null && intent.getAction().equals("malek.braham.findme.SEND_SMS")) {
            // This is a broadcast from our own app (for emulator testing)
            String sender = intent.getStringExtra("sender");
            String messageBody = intent.getStringExtra("message");
            processMessage(context, sender, messageBody);
            return;
        }

        Bundle bundle = intent.getExtras();
        if (bundle != null) {
            Object[] pdus = (Object[]) bundle.get("pdus");
            if (pdus != null) {
                for (Object pdu : pdus) {
                    SmsMessage smsMessage;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        String format = bundle.getString("format");
                        smsMessage = SmsMessage.createFromPdu((byte[]) pdu, format);
                    } else {
                        smsMessage = SmsMessage.createFromPdu((byte[]) pdu);
                    }

                    String sender = smsMessage.getOriginatingAddress();
                    String messageBody = smsMessage.getMessageBody();

                    processMessage(context, sender, messageBody);
                }
            }
        }
    }

    private void processMessage(Context context, String sender, String messageBody) {
        Log.d(TAG, "Message from: " + sender + ", Body: " + messageBody);

        // Check if it's a location request
        if (messageBody.contains("FINDME_REQUEST")) {
            Log.d(TAG, "Location request received");
            showLocationRequestNotification(context, sender);
        }
        // Check if it's a location response
        else if (messageBody.contains("FINDME_LOCATION:")) {
            Log.d(TAG, "Location response received");
            // Parse location from message
            String[] parts = messageBody.split(":");
            if (parts.length >= 3) {
                String latStr = parts[1];
                String lngStr = parts[2];

                try {
                    double latitude = Double.parseDouble(latStr);
                    double longitude = Double.parseDouble(lngStr);

                    // Open map with received location
                    Intent mapIntent = new Intent(context, ReceiveLocationActivity.class);
                    mapIntent.putExtra("latitude", latitude);
                    mapIntent.putExtra("longitude", longitude);
                    mapIntent.putExtra("friend_phone", sender);
                    mapIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

                    // Create a simple notification to show location received
                    showLocationReceivedNotification(context, sender, mapIntent);

                } catch (NumberFormatException e) {
                    Log.e(TAG, "Error parsing location", e);
                }
            }
        }
    }

    private void showLocationRequestNotification(Context context, String sender) {
        // Create intent for SendLocationActivity
        Intent sendLocationIntent = new Intent(context, SendLocationActivity.class);
        sendLocationIntent.putExtra("requester_phone", sender);
        sendLocationIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                sendLocationIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Create notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, MyApplication.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_location)
                .setContentTitle("Location Request")
                .setContentText(sender + " wants to know your location")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .addAction(R.drawable.ic_location_share, "Send Location", pendingIntent);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }

    private void showLocationReceivedNotification(Context context, String sender, Intent mapIntent) {
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                1,
                mapIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, MyApplication.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_location)
                .setContentTitle("Location Received")
                .setContentText(sender + " shared their location")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        notificationManager.notify((int) System.currentTimeMillis() + 1, builder.build());
    }
}