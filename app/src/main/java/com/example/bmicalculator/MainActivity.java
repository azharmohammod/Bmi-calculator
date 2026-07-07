package com.example.bmicalculator;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

/**
 * MainActivity - The single screen of the BMI Calculator app.
 *
 * This activity handles:
 * 1. User input for height and weight (with metric/imperial unit toggle)
 * 2. BMI calculation using the standard formula: BMI = weight(kg) / height(m)^2
 * 3. BMI category classification and color-coded result display
 * 4. Input validation with user-friendly error messages
 */
public class MainActivity extends AppCompatActivity {

    // ── UI References ────────────────────────────────────────────────────────
    private EditText editTextHeight;
    private EditText editTextWeight;
    private RadioGroup radioGroupUnits;
    private RadioButton radioMetric;
    private RadioButton radioImperial;
    private Button buttonCalculate;
    private CardView cardResult;
    private TextView textViewBMIValue;
    private TextView textViewBMICategory;
    private TextView textViewBMIDescription;
    private TextView textViewHeightLabel;
    private TextView textViewWeightLabel;

    // ── State ─────────────────────────────────────────────────────────────────
    /** True = metric (kg / cm), False = imperial (lbs / inches) */
    private boolean isMetric = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bindViews();
        setupUnitToggle();
        setupCalculateButton();

        // Hide result card initially
        cardResult.setVisibility(View.GONE);
    }

    // ── View Binding ──────────────────────────────────────────────────────────

    private void bindViews() {
        editTextHeight      = findViewById(R.id.editTextHeight);
        editTextWeight      = findViewById(R.id.editTextWeight);
        radioGroupUnits     = findViewById(R.id.radioGroupUnits);
        radioMetric         = findViewById(R.id.radioMetric);
        radioImperial       = findViewById(R.id.radioImperial);
        buttonCalculate     = findViewById(R.id.buttonCalculate);
        cardResult          = findViewById(R.id.cardResult);
        textViewBMIValue    = findViewById(R.id.textViewBMIValue);
        textViewBMICategory = findViewById(R.id.textViewBMICategory);
        textViewBMIDescription = findViewById(R.id.textViewBMIDescription);
        textViewHeightLabel = findViewById(R.id.textViewHeightLabel);
        textViewWeightLabel = findViewById(R.id.textViewWeightLabel);
    }

    // ── Unit Toggle ───────────────────────────────────────────────────────────

    /**
     * Listens for unit selection changes (Metric ↔ Imperial) and updates
     * the input field labels and hints accordingly.
     */
    private void setupUnitToggle() {
        radioGroupUnits.setOnCheckedChangeListener((group, checkedId) -> {
            isMetric = (checkedId == R.id.radioMetric);
            updateLabels();
            // Clear inputs when unit system changes to avoid confusion
            editTextHeight.setText("");
            editTextWeight.setText("");
            cardResult.setVisibility(View.GONE);
        });
    }

    /**
     * Updates height/weight label and hint text to match the currently
     * selected unit system.
     */
    private void updateLabels() {
        if (isMetric) {
            textViewHeightLabel.setText(R.string.label_height_cm);
            textViewWeightLabel.setText(R.string.label_weight_kg);
            editTextHeight.setHint(R.string.hint_height_cm);
            editTextWeight.setHint(R.string.hint_weight_kg);
        } else {
            textViewHeightLabel.setText(R.string.label_height_in);
            textViewWeightLabel.setText(R.string.label_weight_lbs);
            editTextHeight.setHint(R.string.hint_height_in);
            editTextWeight.setHint(R.string.hint_weight_lbs);
        }
    }

    // ── Calculate Button ──────────────────────────────────────────────────────

    private void setupCalculateButton() {
        buttonCalculate.setOnClickListener(v -> calculateBMI());
    }

    /**
     * Reads, validates, and processes the user's inputs. On success, computes
     * the BMI, classifies it, and shows the animated result card.
     */
    private void calculateBMI() {
        String heightStr = editTextHeight.getText().toString().trim();
        String weightStr = editTextWeight.getText().toString().trim();

        // ── Validation ────────────────────────────────────────────────────────
        if (heightStr.isEmpty()) {
            editTextHeight.setError(getString(R.string.error_empty_height));
            editTextHeight.requestFocus();
            return;
        }
        if (weightStr.isEmpty()) {
            editTextWeight.setError(getString(R.string.error_empty_weight));
            editTextWeight.requestFocus();
            return;
        }

        double height, weight;
        try {
            height = Double.parseDouble(heightStr);
            weight = Double.parseDouble(weightStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.error_invalid_number, Toast.LENGTH_SHORT).show();
            return;
        }

        // Sanity-check: reject non-positive or implausibly large values
        if (!isValidHeight(height) || !isValidWeight(weight)) {
            Toast.makeText(this, R.string.error_invalid_range, Toast.LENGTH_SHORT).show();
            return;
        }

        // ── Unit Conversion ───────────────────────────────────────────────────
        double heightInMeters, weightInKg;
        if (isMetric) {
            // Height in cm → m
            heightInMeters = height / 100.0;
            weightInKg     = weight;
        } else {
            // Height in inches → m  (1 inch = 0.0254 m)
            heightInMeters = height * 0.0254;
            // Weight in lbs → kg   (1 lb = 0.453592 kg)
            weightInKg     = weight * 0.453592;
        }

        // ── BMI Formula: BMI = weight(kg) / height(m)² ───────────────────────
        double bmi = weightInKg / (heightInMeters * heightInMeters);

        // ── Display Result ────────────────────────────────────────────────────
        showResult(bmi);
    }

    // ── Result Display ────────────────────────────────────────────────────────

    /**
     * Formats and displays the BMI value together with its category and a
     * short health description. Animates the result card into view.
     *
     * @param bmi The calculated BMI value
     */
    private void showResult(double bmi) {
        // Round to 2 decimal places
        String bmiFormatted = String.format("%.2f", bmi);
        textViewBMIValue.setText(bmiFormatted);

        // Determine category, colour, and advice text
        BMICategory category = classifyBMI(bmi);
        textViewBMICategory.setText(category.label);
        textViewBMIDescription.setText(category.description);

        // Tint the card background to match the category
        cardResult.setCardBackgroundColor(ContextCompat.getColor(this, category.colorRes));

        // Animate card appearance (fade + slide up)
        animateResultCard();
    }

    /**
     * Slides the result card in from below with a fade, giving the UI a
     * polished, responsive feel.
     */
    private void animateResultCard() {
        cardResult.setVisibility(View.VISIBLE);
        cardResult.setAlpha(0f);
        cardResult.setTranslationY(80f);

        ObjectAnimator fadeIn = ObjectAnimator.ofFloat(cardResult, "alpha", 0f, 1f);
        ObjectAnimator slideUp = ObjectAnimator.ofFloat(cardResult, "translationY", 80f, 0f);

        AnimatorSet set = new AnimatorSet();
        set.playTogether(fadeIn, slideUp);
        set.setDuration(400);
        set.setInterpolator(new DecelerateInterpolator());
        set.start();
    }

    // ── BMI Classification ────────────────────────────────────────────────────

    /**
     * A simple data holder for a BMI category, its display label, a short
     * description, and the card background colour resource.
     */
    private static class BMICategory {
        final String label;
        final String description;
        final int colorRes;

        BMICategory(String label, String description, int colorRes) {
            this.label       = label;
            this.description = description;
            this.colorRes    = colorRes;
        }
    }

    /**
     * Maps a numeric BMI value to a {@link BMICategory} using the standard
     * WHO / CDC cut-off points:
     * <ul>
     *   <li>&lt; 18.5  → Underweight</li>
     *   <li>18.5–24.9 → Normal weight</li>
     *   <li>25–29.9   → Overweight</li>
     *   <li>≥ 30      → Obesity</li>
     * </ul>
     *
     * @param bmi The calculated BMI
     * @return The matching {@link BMICategory}
     */
    private BMICategory classifyBMI(double bmi) {
        if (bmi < 18.5) {
            return new BMICategory(
                getString(R.string.category_underweight),
                getString(R.string.desc_underweight),
                R.color.bmi_underweight
            );
        } else if (bmi < 25.0) {
            return new BMICategory(
                getString(R.string.category_normal),
                getString(R.string.desc_normal),
                R.color.bmi_normal
            );
        } else if (bmi < 30.0) {
            return new BMICategory(
                getString(R.string.category_overweight),
                getString(R.string.desc_overweight),
                R.color.bmi_overweight
            );
        } else {
            return new BMICategory(
                getString(R.string.category_obese),
                getString(R.string.desc_obese),
                R.color.bmi_obese
            );
        }
    }

    // ── Input Validation Helpers ──────────────────────────────────────────────

    /**
     * Returns {@code true} if the height value is within a plausible human
     * range for the currently selected unit system.
     *
     * Metric  : 50 – 300 cm
     * Imperial: 20 – 120 inches (~1.7 ft – 10 ft)
     */
    private boolean isValidHeight(double height) {
        if (isMetric) {
            return height > 50 && height < 300;
        } else {
            return height > 20 && height < 120;
        }
    }

    /**
     * Returns {@code true} if the weight value is within a plausible human
     * range for the currently selected unit system.
     *
     * Metric  :  10 – 500 kg
     * Imperial:  22 – 1100 lbs
     */
    private boolean isValidWeight(double weight) {
        if (isMetric) {
            return weight > 10 && weight < 500;
        } else {
            return weight > 22 && weight < 1100;
        }
    }
}
