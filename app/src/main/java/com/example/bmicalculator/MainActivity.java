package com.example.bmicalculator;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.slider.Slider;

public class MainActivity extends AppCompatActivity {

    // Views
    private MaterialCardView cardMale, cardFemale;
    private MaterialButtonToggleGroup toggleHeightUnit;
    private Slider sliderHeight;
    private LinearLayout layoutInputCm, layoutInputImperial;
    private EditText etFeet, etInches;
    private TextView tvHeightCm, tvWeight, tvAge;
    private TextView tvResultScore, tvResultCategory, tvHealthTip;
    private MaterialCardView cardResult;
    private View layoutResult;
    private MaterialButton btnCalculate, btnRecalculate, btnShare;

    // Data/State
    private boolean isMale = true; // Default
    private boolean isMetric = true; // Default
    private int currentHeightCm = 170;
    private int currentWeightKg = 60;
    private int currentAge = 25;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupListeners();
        updateGenderSelection(); // Set default state

        // Handle back press
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {

                // লজিক: যদি Result Layout দেখা যায়, তাহলে ব্যাক বাটনে সেটা আগে হাইড হবে
                if (layoutResult.getVisibility() == android.view.View.VISIBLE) {
                    layoutResult.setVisibility(android.view.View.GONE);
                }
                // অন্যথায় (যদি মেইন স্ক্রিনে থাকে), তখন Exit Dialog দেখাবে
                else {
                    new android.app.AlertDialog.Builder(MainActivity.this)
                            .setTitle("Exit App")           // টাইটেল
                            .setMessage("Are you sure you want to exit?") // মেসেজ
                            .setCancelable(false)           // বাইরে ক্লিক করলে বন্ধ হবে না
                            .setPositiveButton("Yes", (dialog, which) -> {
                                finish(); // অ্যাপ বন্ধ করে দেবে
                            })
                            .setNegativeButton("No", (dialog, which) -> {
                                dialog.dismiss(); // ডায়ালগ সরিয়ে দেবে
                            })
                            .show();
                }
            }
        });
    }

    private void initViews() {
        cardMale = findViewById(R.id.card_male);
        cardFemale = findViewById(R.id.card_female);
        toggleHeightUnit = findViewById(R.id.toggle_height_unit);
        sliderHeight = findViewById(R.id.slider_height);
        layoutInputCm = findViewById(R.id.layout_input_cm);
        layoutInputImperial = findViewById(R.id.layout_input_imperial);
        etFeet = findViewById(R.id.et_feet);
        etInches = findViewById(R.id.et_inches);
        tvHeightCm = findViewById(R.id.tv_height_cm);
        tvWeight = findViewById(R.id.tv_weight);
        tvAge = findViewById(R.id.tv_age);
        btnCalculate = findViewById(R.id.btn_calculate);
        layoutResult = findViewById(R.id.layout_result); // FrameLayout overlay
        tvResultScore = findViewById(R.id.tv_result_score);
        tvResultCategory = findViewById(R.id.tv_result_category);
        tvHealthTip = findViewById(R.id.tv_health_tip);
        btnRecalculate = findViewById(R.id.btn_recalculate);
        btnShare = findViewById(R.id.btn_share);
    }

    private void setupListeners() {
        // Gender Selection
        cardMale.setOnClickListener(v -> {
            isMale = true;
            updateGenderSelection();
        });

        cardFemale.setOnClickListener(v -> {
            isMale = false;
            updateGenderSelection();
        });

        // Unit Toggle
        toggleHeightUnit.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.btn_cm) {
                    isMetric = true;
                    layoutInputCm.setVisibility(View.VISIBLE);
                    layoutInputImperial.setVisibility(View.GONE);
                    sliderHeight.setVisibility(View.VISIBLE);
                } else if (checkedId == R.id.btn_ft) {
                    isMetric = false;
                    layoutInputCm.setVisibility(View.GONE);
                    layoutInputImperial.setVisibility(View.VISIBLE);
                    sliderHeight.setVisibility(View.GONE);
                }
            }
        });

        // Height Slider (Metric)
        sliderHeight.addOnChangeListener((slider, value, fromUser) -> {
            currentHeightCm = (int) value;
            tvHeightCm.setText(String.valueOf(currentHeightCm));
        });

        // Weight Buttons
        findViewById(R.id.btn_weight_minus).setOnClickListener(v -> {
            if (currentWeightKg > 1) {
                currentWeightKg--;
                tvWeight.setText(String.valueOf(currentWeightKg));
            }
        });
        findViewById(R.id.btn_weight_plus).setOnClickListener(v -> {
            if (currentWeightKg < 500) {
                currentWeightKg++;
                tvWeight.setText(String.valueOf(currentWeightKg));
            }
        });

        // Age Buttons
        findViewById(R.id.btn_age_minus).setOnClickListener(v -> {
            if (currentAge > 1) {
                currentAge--;
                tvAge.setText(String.valueOf(currentAge));
            }
        });
        findViewById(R.id.btn_age_plus).setOnClickListener(v -> {
            if (currentAge < 120) {
                currentAge++;
                tvAge.setText(String.valueOf(currentAge));
            }
        });

        // Calculate
        btnCalculate.setOnClickListener(v -> calculateBMI());

        // Recalculate (Reset)
        btnRecalculate.setOnClickListener(v -> {
            layoutResult.setVisibility(View.GONE);
            // Optional: Reset inputs or keep them for reference
        });

        // Share
        btnShare.setOnClickListener(v -> shareResult());
    }

    private void updateGenderSelection() {
        int selectedColor = ContextCompat.getColor(this, R.color.card_background_selected);
        int unselectedColor = ContextCompat.getColor(this, R.color.card_background);

        if (isMale) {
            cardMale.setCardBackgroundColor(selectedColor);
            cardFemale.setCardBackgroundColor(unselectedColor);
        } else {
            cardMale.setCardBackgroundColor(unselectedColor);
            cardFemale.setCardBackgroundColor(selectedColor);
        }
    }

    private void calculateBMI() {
        double heightInMeters = 0;

        if (isMetric) {
            heightInMeters = currentHeightCm / 100.0;
        } else {
            String feetStr = etFeet.getText().toString();
            String inchesStr = etInches.getText().toString();

            if (TextUtils.isEmpty(feetStr) || TextUtils.isEmpty(inchesStr)) {
                Toast.makeText(this, R.string.error_input, Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                int feet = Integer.parseInt(feetStr);
                int inches = Integer.parseInt(inchesStr);

                // 1 ft = 30.48 cm, 1 in = 2.54 cm
                double totalCm = (feet * 30.48) + (inches * 2.54);
                heightInMeters = totalCm / 100.0;

            } catch (NumberFormatException e) {
                Toast.makeText(this, R.string.error_input, Toast.LENGTH_SHORT).show();
                return;
            }
        }

        if (heightInMeters <= 0 || currentWeightKg <= 0) {
            Toast.makeText(this, R.string.error_input, Toast.LENGTH_SHORT).show();
            return;
        }

        double bmi = currentWeightKg / (heightInMeters * heightInMeters);
        displayResult(bmi);
    }

    private void displayResult(double bmi) {
        String category;
        int colorResId;
        String tip;

        if (bmi < 18.5) {
            category = "UNDERWEIGHT";
            colorResId = R.color.bmi_underweight;
            tip = "Tip: Focus on nutrient-rich foods like nuts, dairy, and lean meat. Try to eat more frequently.";
        } else if (bmi < 25) {
            category = "NORMAL";
            colorResId = R.color.bmi_normal;
            tip = "Tip: Great job! Maintain a balanced diet and regular exercise to stay fit.";
        } else if (bmi < 30) {
            category = "OVERWEIGHT";
            colorResId = R.color.bmi_overweight;
            tip = "Tip: Try to reduce sugar intake and include 30 minutes of cardio in your daily routine.";
        } else {
            category = "OBESE";
            colorResId = R.color.bmi_obese;
            tip = "Tip: Consult a dietician for a personalized plan. Focus on low-carb vegetables and water intake.";
        }

        tvResultScore.setText(String.format("%.1f", bmi));
        tvResultCategory.setText(category);
        tvHealthTip.setText(tip);

        int color = ContextCompat.getColor(this, colorResId);
        tvResultCategory.setTextColor(color);

        layoutResult.setVisibility(View.VISIBLE);
    }

    private void shareResult() {
        String score = tvResultScore.getText().toString();
        String category = tvResultCategory.getText().toString();
        String tip = tvHealthTip.getText().toString();

        String shareMessage = "I just checked my BMI on BMI Calculator! My Score: " + score + " (" + category + "). "
                + tip;

        android.content.Intent sendIntent = new android.content.Intent();
        sendIntent.setAction(android.content.Intent.ACTION_SEND);
        sendIntent.putExtra(android.content.Intent.EXTRA_TEXT, shareMessage);
        sendIntent.setType("text/plain");

        android.content.Intent shareIntent = android.content.Intent.createChooser(sendIntent, "Share Result");
        startActivity(shareIntent);
    }

}
