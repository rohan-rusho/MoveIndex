package com.andromo.dev832723.app960516;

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

    private EditText editTextSteps, editTextSedentary;
    private AppCompatButton btnCalcIndex, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";


    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextSteps = findViewById(R.id.editTextSteps);
        editTextSedentary = findViewById(R.id.editTextSedentary);
        btnCalcIndex = findViewById(R.id.btnCalcIndex);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Activity index will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalcIndex.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateIndex();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateIndex() {
        String stepsStr = editTextSteps.getText().toString().trim();
        String sedentaryStr = editTextSedentary.getText().toString().trim();

        if (stepsStr.isEmpty() || sedentaryStr.isEmpty()) {
            Toast.makeText(this, "Enter both steps and sedentary hours.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int steps = Integer.parseInt(stepsStr);
            int sedentary = Integer.parseInt(sedentaryStr);

            if (steps < 0 || sedentary < 0) {
                resultText = "Both values must be zero or positive.";
            } else {
                // Simple index: steps minus 500 per sedentary hour, minimum 0.
                int index = steps - sedentary * 500;
                String level;
                if (index < 2000) level = "Low";
                else if (index < 7000) level = "Moderate";
                else level = "High";
                resultText = String.format("Activity Index: %d (%s Activity)", Math.max(index,0), level);
            }
            textResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("MoveIndex Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextSteps.setText("");
        editTextSedentary.setText("");
        resultText = "";
        textResult.setText("Activity index will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}