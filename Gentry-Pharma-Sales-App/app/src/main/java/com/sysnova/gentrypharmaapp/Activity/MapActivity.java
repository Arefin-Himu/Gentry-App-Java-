package com.sysnova.gentrypharmaapp.Activity;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.sysnova.gentrypharmaapp.R;

public class MapActivity extends AppCompatActivity {

    Button mapbtn;
    TextView txtfile;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        mapbtn = findViewById(R.id.map_btn);
        txtfile = findViewById(R.id.location);

        OpenMapMethod();
    }

    public void OpenMapMethod(){
        mapbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Uri gmmIntentUri = Uri.parse("geo:37.7749,-122.4192q=" + Uri.encode("1st & Pike, Seattle"));
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                mapIntent.setPackage("com.google.android.apps.maps");
                startActivity(mapIntent);

            }
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(MapActivity.this, Home.class);
        startActivity(intent);
    }
}