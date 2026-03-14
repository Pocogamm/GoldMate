package com.pritam.goldmate;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.text.NumberFormat;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {


    EditText amountInput, cpInput;
    TextView resultText, emiText, vcText, stampText, pfText, totalChargesText, finalLoanText;
    TextView interestText, grandTotalText;
    Button resetBtn;

    RadioGroup radioGroup;
    RadioButton pslBtn, nonPslBtn;

    double seventyFive = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        amountInput = findViewById(R.id.amountInput);
        cpInput = findViewById(R.id.cpInput);

        resultText = findViewById(R.id.resultText);
        emiText = findViewById(R.id.emiText);
        vcText = findViewById(R.id.vcText);
        stampText = findViewById(R.id.stampText);
        pfText = findViewById(R.id.pfText);
        totalChargesText = findViewById(R.id.totalChargesText);
        finalLoanText = findViewById(R.id.finalLoanText);

        interestText = findViewById(R.id.interestText);
        grandTotalText = findViewById(R.id.grandTotalText);

        resetBtn = findViewById(R.id.resetBtn);

        radioGroup = findViewById(R.id.radioGroup);
        pslBtn = findViewById(R.id.pslBtn);
        nonPslBtn = findViewById(R.id.nonPslBtn);

        // Default UI values
        resultText.setText("75% Amount ---");
        interestText.setText("Interest ---");
        grandTotalText.setText("Grand Total ---");
        emiText.setText("Monthly EMI ---");

        vcText.setText("VC ---");
        stampText.setText("Stamp ---");
        pfText.setText("PF ---");
        totalChargesText.setText("Total Charges ---");

        finalLoanText.setText("Final Loan Amount ₹0");

        // Load saved values
        SharedPreferences prefs = getSharedPreferences("GoldMateData", MODE_PRIVATE);
        amountInput.setText(prefs.getString("amount",""));
        cpInput.setText(prefs.getString("cp",""));

        // Live amount formatting
        amountInput.addTextChangedListener(new TextWatcher() {

            boolean isFormatting;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                if (isFormatting) return;

                isFormatting = true;

                String clean = s.toString()
                        .replace("₹","")
                        .replace(",","");

                if (!clean.isEmpty()) {

                    try {

                        long parsed = Long.parseLong(clean);

                        NumberFormat formatter = NumberFormat.getNumberInstance(new Locale("en","IN"));
                        String formatted = "₹" + formatter.format(parsed);

                        amountInput.setText(formatted);
                        amountInput.setSelection(formatted.length());

                    } catch (Exception ignored){}
                }

                isFormatting = false;

                calculate();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // CP prefix
        cpInput.addTextChangedListener(new TextWatcher() {

            boolean editing;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                if (editing) return;

                editing = true;

                String text = s.toString();

                if (!text.startsWith("CP ")) {
                    text = text.replace("CP ", "");
                    cpInput.setText("CP " + text);
                    cpInput.setSelection(cpInput.getText().length());
                }

                editing = false;

                calculate();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        radioGroup.setOnCheckedChangeListener((group, checkedId) -> calculate());

        // Reset button
        resetBtn.setOnClickListener(v -> {

            amountInput.setText("");
            cpInput.setText("");

            resultText.setText("75% Amount ---");
            interestText.setText("Interest ---");
            grandTotalText.setText("Grand Total ---");

            emiText.setText("Monthly EMI ---");

            vcText.setText("VC ---");
            stampText.setText("Stamp ---");
            pfText.setText("PF ---");

            totalChargesText.setText("Total Charges ---");

            finalLoanText.setText("Final Loan Amount ₹0");

            SharedPreferences prefs1 = getSharedPreferences("GoldMateData", MODE_PRIVATE);
            prefs1.edit().clear().apply();

        });

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_calculator);

        bottomNav.setOnItemSelectedListener(item -> {

            if (item.getItemId() == R.id.nav_calculator) {
                return true;
            }

            if (item.getItemId() == R.id.nav_form) {
                startActivity(new Intent(getApplicationContext(), FormActivity.class));
                overridePendingTransition(0,0);
                return true;
            }

            if (item.getItemId() == R.id.nav_values) {
                startActivity(new Intent(getApplicationContext(), ValuesActivity.class));
                overridePendingTransition(0,0);
                return true;
            }

            return false;
        });

        calculate();
    }

    private String formatCurrency(double value) {

        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("en","IN"));
        return formatter.format(value);

    }

    private void calculate() {

        if (!pslBtn.isChecked()) {
            resultText.setText("NON PSL selected");
            return;
        }

        String amountStr = amountInput.getText().toString()
                .replace("₹","")
                .replace(",","");

        if (amountStr.isEmpty()) {

            finalLoanText.setText("Final Loan Amount ₹0");
            return;

        }

        double amount = Double.parseDouble(amountStr);

        // 75% amount
        seventyFive = amount * 0.75;
        resultText.setText("75% Amount = " + formatCurrency(seventyFive));

        // Interest slabs
        double interestRate;

        if (seventyFive <= 200000) {
            interestRate = 17.85;
        } else if (seventyFive <= 300000) {
            interestRate = 15.85;
        } else if (seventyFive <= 500000) {
            interestRate = 12.50;
        } else if (seventyFive <= 700000) {
            interestRate = 11.25;
        } else if (seventyFive <= 1000000) {
            interestRate = 10.50;
        } else if (seventyFive <= 2000000) {
            interestRate = 9.8;
        } else {
            interestRate = 9.65;
        }

        double interestAmount = seventyFive * (interestRate / 100);

        interestText.setText("Interest (" + interestRate + "%) = " + formatCurrency(interestAmount));

        double grandTotal = seventyFive + interestAmount;

        grandTotalText.setText("Grand Total = " + formatCurrency(grandTotal));

        double emi = grandTotal / 12;

        emiText.setText("Monthly EMI = " + formatCurrency(emi));

        // VC
        SharedPreferences prefs = getSharedPreferences("GoldMatePrefs", MODE_PRIVATE);
        double vc = prefs.getFloat("vc_value", 750);

        double vcGST = vc * 0.18;
        double vcTotal = vc + vcGST;

        vcText.setText("VC = " + formatCurrency(vcTotal));

        // Stamp
        double stamp;

        if (seventyFive <= 100000) {
            stamp = 100;
        } else if (seventyFive <= 1000000) {
            stamp = seventyFive * 0.001;
        } else {
            stamp = seventyFive * 0.002;
        }

        stampText.setText("Stamp = " + formatCurrency(stamp));

        // PF
        double pfRate = 0;

        if (seventyFive >= 200000 && seventyFive <= 300000) {
            pfRate = 0.01;
        } else if (seventyFive <= 500000) {
            pfRate = 0.0055;
        } else if (seventyFive <= 700000) {
            pfRate = 0.005;
        } else if (seventyFive <= 1000000) {
            pfRate = 0.0045;
        } else {
            pfRate = 0.004;
        }

        double pf = seventyFive * pfRate;
        double pfGST = pf * 0.18;
        double pfTotal = pf + pfGST;

        pfText.setText("PF = " + formatCurrency(pfTotal));

        // CP
        String cpStr = cpInput.getText().toString().replace("CP ", "");
        double cp = 0;

        if(!cpStr.isEmpty()){
            try{
                cp = Double.parseDouble(cpStr);
            }catch(Exception ignored){}
        }

        // Total Charges
        double totalCharges = vcTotal + stamp + pfTotal + cp;

        totalChargesText.setText("Total Charges = " + formatCurrency(totalCharges));

        // Final Loan
        double finalLoan = seventyFive - totalCharges;

        finalLoanText.setText("Final Loan Amount " + formatCurrency(finalLoan));

        // Save values
        SharedPreferences prefs2 = getSharedPreferences("GoldMateData", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs2.edit();

        editor.putString("amount", amountInput.getText().toString());
        editor.putString("cp", cpInput.getText().toString());

        editor.apply();
    }

}
