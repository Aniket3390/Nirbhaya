package com.example.nirbhaya;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class LiveLocationMapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private Marker currentMarker;
    private DatabaseReference locationRef;
    private String trackingUid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home2);


        trackingUid = getIntent().getStringExtra("trackingUid");

        if (trackingUid == null || trackingUid.isEmpty()) {
            Toast.makeText(this, "No UID provided to track", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        Toast.makeText(this, "Tracking UID: " + trackingUid, Toast.LENGTH_SHORT).show();


        locationRef = FirebaseDatabase.getInstance().getReference("LiveLocation").child(trackingUid);


        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.google_map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        } else {
            Toast.makeText(this, "Map fragment not found", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;


        locationRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Double lat = snapshot.child("latitude").getValue(Double.class);
                Double lng = snapshot.child("longitude").getValue(Double.class);

                if (lat != null && lng != null) {
                    LatLng liveLocation = new LatLng(lat, lng);

                    if (currentMarker == null) {
                        currentMarker = mMap.addMarker(new MarkerOptions().position(liveLocation).title("User's Live Location"));
                        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(liveLocation, 17));
                    } else {
                        currentMarker.setPosition(liveLocation);
                        mMap.animateCamera(CameraUpdateFactory.newLatLng(liveLocation));
                    }
                } else {
                    Toast.makeText(LiveLocationMapActivity.this, "User location data is missing", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(LiveLocationMapActivity.this, "Failed to load location: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
