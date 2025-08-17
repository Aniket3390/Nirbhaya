package com.example.nirbhaya;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.camera2.CameraManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class Second extends AppCompatActivity {

    Button whatsappBtn, flashlightBtn, button10, button20, button30, button40, button50, logoutButton;
    CameraManager cameraManager;
    String cameraId;
    boolean isBlinking = false;
    Handler handler = new Handler();

    FirebaseAuth firebaseAuth;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.second);


        firebaseAuth = FirebaseAuth.getInstance();


        button10 = findViewById(R.id.back);
        button20 = findViewById(R.id.share);
        button30 = findViewById(R.id.flashlight);
        button40 = findViewById(R.id.defence);
        whatsappBtn = findViewById(R.id.share);
        flashlightBtn = findViewById(R.id.flashlight);
        button50 = findViewById(R.id.defence);
        logoutButton = findViewById(R.id.log);




        button10.setOnClickListener(v -> {
            Intent intent = new Intent(Second.this, Home.class);
            startActivity(intent);
            finish();
        });



        button50.setOnClickListener(v -> {
            Intent intent = new Intent(Second.this, SelfDefenceActivity.class);
            startActivity(intent);
            finish();
        });


        whatsappBtn.setOnClickListener(v -> {
            String number = "+919322583390";
            String message = "I need help. Please respond immediately!";
            try {
                Intent i = new Intent(Intent.ACTION_VIEW);
                i.setData(Uri.parse("https://wa.me/" + number.replace("+", "") + "?text=" + Uri.encode(message)));
                i.setPackage("com.whatsapp");
                startActivity(i);
            } catch (Exception e) {
                Toast.makeText(this, "WhatsApp not installed", Toast.LENGTH_SHORT).show();
            }
        });


        cameraManager = (CameraManager) getSystemService(CAMERA_SERVICE);
        try {
            cameraId = cameraManager.getCameraIdList()[0];
        } catch (Exception e) {
            e.printStackTrace();
        }

        flashlightBtn.setOnClickListener(v -> {
            if (!getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)) {
                Toast.makeText(this, "No flashlight found", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!isBlinking) {
                isBlinking = true;
                startBlinking();
                Toast.makeText(this, "Blinking started", Toast.LENGTH_SHORT).show();
            } else {
                isBlinking = false;
                handler.removeCallbacksAndMessages(null);
                turnOffFlashlight();
                Toast.makeText(this, "Blinking stopped", Toast.LENGTH_SHORT).show();
            }
        });


        logoutButton.setOnClickListener(v -> {
            firebaseAuth.signOut();
            Toast.makeText(Second.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(Second.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    void startBlinking() {
        handler.post(new Runnable() {
            @Override
            public void run() {
                if (!isBlinking) return;
                try {
                    cameraManager.setTorchMode(cameraId, true);
                    handler.postDelayed(() -> {
                        try {
                            cameraManager.setTorchMode(cameraId, false);
                            handler.postDelayed(this, 300);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }, 300);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    void turnOffFlashlight() {
        try {
            cameraManager.setTorchMode(cameraId, false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
