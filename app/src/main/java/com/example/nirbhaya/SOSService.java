package com.example.nirbhaya;

import android.Manifest;
import android.app.Service;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.IBinder;
import android.telephony.SmsManager;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class SOSService extends Service {

    private FusedLocationProviderClient fusedLocationClient;
    private String uid;
    private String emergencyNumber = "9322583390";

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        uid = FirebaseAuth.getInstance().getUid();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {

            Toast.makeText(this, "Permissions not granted", Toast.LENGTH_SHORT).show();
            stopSelf();
            return START_NOT_STICKY;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null && uid != null) {
                sendSOSWithLocation(location);
            } else {
                Toast.makeText(this, "Location not found", Toast.LENGTH_SHORT).show();
                stopSelf();
            }
        });

        return START_NOT_STICKY;
    }

    private void sendSOSWithLocation(Location location) {
        double lat = location.getLatitude();
        double lng = location.getLongitude();

        String message = "SOS! I need help. My location: https://maps.google.com/?q=" + lat + "," + lng + "\nUID: " + uid;

        try {
            SmsManager.getDefault().sendTextMessage(emergencyNumber, null, message, null, null);
        } catch (Exception e) {
            Toast.makeText(this, "Failed to send SMS: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }


        HashMap<String, Object> data = new HashMap<>();
        data.put("latitude", lat);
        data.put("longitude", lng);
        data.put("timestamp", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));

        FirebaseDatabase.getInstance()
                .getReference("SOSLocations")
                .child(uid)
                .push()
                .setValue(data);


        Intent trackingIntent = new Intent(this, LocationUpdateService.class);
        startForegroundService(trackingIntent);


        stopSelf();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
