package com.pritam.goldmate;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class FormActivity extends AppCompatActivity {


    EditText linkEdit;
    Button saveLinkBtn;
    TextView openLink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form);

        linkEdit = findViewById(R.id.linkEdit);
        saveLinkBtn = findViewById(R.id.saveLinkBtn);
        openLink = findViewById(R.id.openLink);

        SharedPreferences prefs = getSharedPreferences("GoldMatePrefs", MODE_PRIVATE);

        String savedLink = prefs.getString("saved_link", "");

        if(!savedLink.isEmpty()){
            openLink.setText(savedLink);
        }

        saveLinkBtn.setOnClickListener(v -> {

            String link = linkEdit.getText().toString().trim();

            if(link.isEmpty()){
                Toast.makeText(this,"Enter a link",Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("saved_link", link);
            editor.apply();

            openLink.setText(link);

            Toast.makeText(this,"Link Saved",Toast.LENGTH_SHORT).show();
        });

        openLink.setOnClickListener(v -> {

            String link = openLink.getText().toString();

            if(!link.equals("No link saved")){
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(link));
                startActivity(browserIntent);
            }

        });

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_form);

        bottomNav.setOnItemSelectedListener(item -> {

            if(item.getItemId()==R.id.nav_calculator){
                startActivity(new Intent(getApplicationContext(), MainActivity.class));
                overridePendingTransition(0,0);
                return true;
            }

            if(item.getItemId()==R.id.nav_form){
                return true;
            }

            if(item.getItemId()==R.id.nav_values){
                startActivity(new Intent(getApplicationContext(), ValuesActivity.class));
                overridePendingTransition(0,0);
                return true;
            }

            return false;
        });
    }

}
