package com.monilultramaxp.dayslack;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextPlanned, editTextUsed;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textDaySlackResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextPlanned = findViewById(R.id.editTextPlanned);
        editTextUsed = findViewById(R.id.editTextUsed);
        btnCalculate = findViewById(R.id.btnCalculateDaySlack);
        btnCopy = findViewById(R.id.btnCopyDaySlack);
        btnShare = findViewById(R.id.btnShareDaySlack);
        btnReset = findViewById(R.id.btnResetDaySlack);
        resultCard = findViewById(R.id.resultCardDaySlack);
        textDaySlackResult = findViewById(R.id.textDaySlackResult);

        resultCard.setVisibility(View.VISIBLE);
        textDaySlackResult.setText("Remaining flexible time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateDaySlack());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateDaySlack() {
        String plannedStr = editTextPlanned.getText().toString().trim();
        String usedStr = editTextUsed.getText().toString().trim();

        if (plannedStr.isEmpty() || usedStr.isEmpty()) {
            Toast.makeText(this, "Enter both planned and used hours.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            float planned = Float.parseFloat(plannedStr);
            float used = Float.parseFloat(usedStr);

            if (planned < 0 || used < 0) {
                resultText = "Both hours must be ≥ 0.";
            } else {
                float remain = planned - used;
                if (remain < 0) remain = 0;
                resultText = "Remaining Flexible Time: " + String.format("%.2f", remain) + " hours";
            }

            textDaySlackResult.setText(resultText);
            btnCopy.setVisibility(resultText.startsWith("Remaining Flexible Time:") ? View.VISIBLE : View.GONE);
            btnShare.setVisibility(resultText.startsWith("Remaining Flexible Time:") ? View.VISIBLE : View.GONE);

        } catch (NumberFormatException e) {
            resultText = "Please enter valid numbers.";
            textDaySlackResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Remaining Flexible Time:")) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("DaySlack Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Remaining Flexible Time:")) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextPlanned.setText("");
        editTextUsed.setText("");
        resultText = "";
        textDaySlackResult.setText("Remaining flexible time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}