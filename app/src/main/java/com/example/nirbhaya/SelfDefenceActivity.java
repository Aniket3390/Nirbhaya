package com.example.nirbhaya;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class SelfDefenceActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    List<SelfDefenceTip> tipList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.self_defence);

        recyclerView = findViewById(R.id.recyclerViewTips);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        tipList = new ArrayList<>();
        tipList.add(new SelfDefenceTip(R.drawable.wrist, "Wrist Escape", "Twist your wrist to escape grips."));
        tipList.add(new SelfDefenceTip(R.drawable.palm, "Palm Strike", "Strike nose or chin with your palm."));
        tipList.add(new SelfDefenceTip(R.drawable.elbow, "Elbow Jab", "Use elbow at close range for power."));
        tipList.add(new SelfDefenceTip(R.drawable.knee, "Knee Strike", "If your attacker is close, raise your knee sharply to strike their groin or stomach. It’s effective for getting space and escaping quickly."));
        tipList.add(new SelfDefenceTip(R.drawable.shin, " Shin Kick", "Kick the attacker’s shin using the bottom of your foot. It's quick, painful, and can throw them off balance long enough for you to run"));
        tipList.add(new SelfDefenceTip(R.drawable.hammer, " Hammer Fist", "Make a fist and swing downward like a hammer toward the attacker’s nose, collarbone, or arm. Effective when caught off guard."));
        tipList.add(new SelfDefenceTip(R.drawable.hh, " Heel Stomp", "If someone grabs you from behind, lift and forcefully stomp down on their foot using your heel. It can cause serious pain and help you break free."));
        tipList.add(new SelfDefenceTip(R.drawable.foram, " Forearm Block", "Use your forearms to block attacks to your head or chest. Quick, simple, and helps absorb impact."));







        SelfDefenceAdapter adapter = new SelfDefenceAdapter(tipList);
        recyclerView.setAdapter(adapter);
    }
}

