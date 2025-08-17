package com.example.nirbhaya;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.telephony.SmsManager;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class Home extends AppCompatActivity {

    Button button1, button2, button3, btnRecord, forwardBtn, trackUidBtn;
    FusedLocationProviderClient fusedLocationClient;
    LocationCallback locationCallback;

    String emergencyNumber = "9322583390";
    private static final int PERMISSION_REQUEST_CODE = 101;
    private static final int VIDEO_REQUEST_CODE = 201;
    private Uri videoUri = null;

    DatabaseReference locationRef;
    String uid;
    boolean isSosActive = false;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        button1 = findViewById(R.id.dial);
        button2 = findViewById(R.id.sos);
        button3 = findViewById(R.id.police_station);
        btnRecord = findViewById(R.id.record);
        forwardBtn = findViewById(R.id.button);
        trackUidBtn = findViewById(R.id.track_uid);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        uid = auth.getCurrentUser().getUid();
        locationRef = FirebaseDatabase.getInstance().getReference("LiveLocation").child(uid);

        checkAndRequestLocationPermission();

        button1.setOnClickListener(v -> showDialOptions());
        button2.setOnClickListener(v -> checkAndRequestSOSPermissions());
        button3.setOnClickListener(v -> findNearbyPoliceStation());
        btnRecord.setOnClickListener(v -> checkAndRequestVideoPermissions());
        forwardBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Home.this, Second.class);
            startActivity(intent);
            finish();
        });
        trackUidBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Home.this, TrackByUIDActivity.class);
            startActivity(intent);
        });
    }

    private void checkAndRequestLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    PERMISSION_REQUEST_CODE);
        } else {
            startLiveLocationUpdates();
        }
    }

    private void startLiveLocationUpdates() {
        LocationRequest locationRequest = LocationRequest.create();
        locationRequest.setInterval(5000);
        locationRequest.setFastestInterval(3000);
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                Location location = locationResult.getLastLocation();
                if (location != null) {
                    HashMap<String, Object> liveData = new HashMap<>();
                    liveData.put("latitude", location.getLatitude());
                    liveData.put("longitude", location.getLongitude());
                    liveData.put("timestamp", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));

                    Log.d("LiveLocation", "Updating Firebase for UID: " + uid);
                    locationRef.setValue(liveData);

                    if (isSosActive) {
                        DatabaseReference sosRef = FirebaseDatabase.getInstance()
                                .getReference("SOSLocations")
                                .child(uid)
                                .push();
                        sosRef.setValue(liveData);
                    }
                }
            }
        };

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null);
        }
    }

    private void checkAndRequestSOSPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.SEND_SMS, Manifest.permission.ACCESS_FINE_LOCATION},
                    PERMISSION_REQUEST_CODE);
        } else {
            sendSOSWithLocation();
        }
    }

    private void sendSOSWithLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Location permission missing", Toast.LENGTH_SHORT).show();
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                double lat = location.getLatitude();
                double lng = location.getLongitude();
                String message = "SOS! I need help. My location: https://maps.google.com/?q=" + lat + "," + lng + "\nUID: " + uid;

                try {
                    SmsManager.getDefault().sendTextMessage(emergencyNumber, null, message, null, null);
                    Toast.makeText(Home.this, "SOS sent with location", Toast.LENGTH_SHORT).show();

                    isSosActive = true;

                } catch (Exception e) {
                    Toast.makeText(Home.this, "Failed to send SMS: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            } else {
                Toast.makeText(Home.this, "Failed to get location", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
    }

    private void showDialOptions() {
        final String[] numbers = {"Call 100", "Call 112", "Call 1098"};
        AlertDialog.Builder builder = new AlertDialog.Builder(Home.this);
        builder.setTitle("Choose Helpline")
                .setItems(numbers, (dialog, which) -> {
                    String number = which == 0 ? "100" : (which == 1 ? "112" : "1098");
                    dialNumber(number);
                });
        builder.show();
    }

    @SuppressLint("MissingPermission")
    private void dialNumber(String number) {
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + number));
        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(Home.this, "Dialer not available", Toast.LENGTH_SHORT).show();
        }
    }

    private void checkAndRequestVideoPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA, Manifest.permission.READ_MEDIA_VIDEO},
                    PERMISSION_REQUEST_CODE);
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA, Manifest.permission.READ_EXTERNAL_STORAGE},
                    PERMISSION_REQUEST_CODE);
        }
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                openVideoRecorder();
            } else {
                Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void openVideoRecorder() {
        Intent intent = new Intent(MediaStore.ACTION_VIDEO_CAPTURE);
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(intent, VIDEO_REQUEST_CODE);
        } else {
            Toast.makeText(this, "No video recorder available", Toast.LENGTH_SHORT).show();
        }
    }

    private void findNearbyPoliceStation() {
        String geoUri = "geo:0,0?q=police station";
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(geoUri));
        intent.setPackage("com.google.android.apps.maps");

        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        } else {
            Toast.makeText(this, "Google Maps not found", Toast.LENGTH_SHORT).show();
        }
    }
}
