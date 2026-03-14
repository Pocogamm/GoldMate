package com.pritam.goldmate;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ValuesActivity extends AppCompatActivity {


    EditText vcEdit;
    Button saveBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_values);

        vcEdit = findViewById(R.id.vcEdit);
        saveBtn = findViewById(R.id.saveBtn);

        SharedPreferences prefs = getSharedPreferences("GoldMatePrefs", MODE_PRIVATE);

        float vc = prefs.getFloat("vc_value", 750);
        vcEdit.setText(String.valueOf(vc));

        saveBtn.setOnClickListener(v -> {

            String value = vcEdit.getText().toString().trim();

            if(value.isEmpty()){
                Toast.makeText(this,"Enter VC value",Toast.LENGTH_SHORT).show();
                return;
            }

            float newVc = Float.parseFloat(value);

            SharedPreferences.Editor editor = prefs.edit();
            editor.putFloat("vc_value", newVc);
            editor.apply();

            Toast.makeText(this,"VC Updated",Toast.LENGTH_SHORT).show();
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_values);

        bottomNav.setOnItemSelectedListener(item -> {

            if(item.getItemId()==R.id.nav_calculator){
                startActivity(new Intent(getApplicationContext(), MainActivity.class));
                overridePendingTransition(0,0);
                return true;
            }

            if(item.getItemId()==R.id.nav_form){
                startActivity(new Intent(getApplicationContext(), FormActivity.class));
                overridePendingTransition(0,0);
                return true;
            }

            if(item.getItemId()==R.id.nav_values){
                return true;
            }

            return false;
        });
    }

}
