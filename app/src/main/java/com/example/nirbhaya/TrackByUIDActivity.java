package com.example.nirbhaya;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class TrackByUIDActivity extends AppCompatActivity {

    EditText uidInput;
    Button trackButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_track_by_uid);

        uidInput = findViewById(R.id.uid_input);
        trackButton = findViewById(R.id.track_button);

        trackButton.setOnClickListener(v -> {
            String enteredUid = uidInput.getText().toString().trim();

            if (TextUtils.isEmpty(enteredUid)) {
                Toast.makeText(this, "Please enter the UID received in SOS message", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent i = new Intent(this, LiveLocationMapActivity.class);
            i.putExtra("trackingUid", enteredUid);
            startActivity(i);
        });
    }
}
