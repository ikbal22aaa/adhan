package com.salah.awkat;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class MedicationManagerActivity extends AppCompatActivity {

    private static final String PREF_MANUAL_MEDS = "manual_meds.json";
    private static final String PREF_KEY = "medications_list";

    private RecyclerView rvMedications;
    private MedicationListAdapter adapter;
    private List<ManualMedication> medicationList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_med_manager);

        rvMedications = findViewById(R.id.rvMedications);
        rvMedications.setLayoutManager(new LinearLayoutManager(this));

        medicationList = loadMedications();
        adapter = new MedicationListAdapter(medicationList, position -> {
            medicationList.remove(position);
            adapter.notifyItemRemoved(position);
            saveMedications(medicationList);
            MedicationScheduler.scheduleMedications(this); // Reschedule alarms
        });
        rvMedications.setAdapter(adapter);

        findViewById(R.id.btnAddMed).setOnClickListener(v -> showAddMedicationDialog());
    }

    private void showAddMedicationDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_add_medication);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.9),
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }

        EditText etMedName = dialog.findViewById(R.id.etMedName);
        Spinner spinnerPrayer = dialog.findViewById(R.id.spinnerPrayer);
        EditText etOffsetMinutes = dialog.findViewById(R.id.etOffsetMinutes);
        Spinner spinnerBeforeAfter = dialog.findViewById(R.id.spinnerBeforeAfter);

        // Populate Prayers (Fajr, Dhuhr, Asr, Maghrib, Isha)
        ArrayAdapter<String> prayerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, PrayerCalculator.PRAYER_NAMES);
        prayerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPrayer.setAdapter(prayerAdapter);

        // Populate Before/After
        String[] beforeAfterOptions = {"قبل", "بعد"};
        ArrayAdapter<String> beforeAfterAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, beforeAfterOptions);
        beforeAfterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBeforeAfter.setAdapter(beforeAfterAdapter);

        dialog.findViewById(R.id.btnCancel).setOnClickListener(v -> dialog.dismiss());
        dialog.findViewById(R.id.btnSave).setOnClickListener(v -> {
            String name = etMedName.getText().toString().trim();
            if (name.isEmpty()) {
                etMedName.setError("أدخل إسم الدواء");
                return;
            }

            int prayerIndex = spinnerPrayer.getSelectedItemPosition();
            int minutes = 0;
            try {
                minutes = Integer.parseInt(etOffsetMinutes.getText().toString());
            } catch (NumberFormatException ignored) {}

            // If "قبل" (Before) is selected, offset is negative
            if (spinnerBeforeAfter.getSelectedItemPosition() == 0) {
                minutes = -Math.abs(minutes);
            } else {
                minutes = Math.abs(minutes);
            }

            ManualMedication newMed = new ManualMedication(name, prayerIndex, minutes);
            medicationList.add(newMed);
            adapter.notifyItemInserted(medicationList.size() - 1);
            saveMedications(medicationList);
            
            // Reschedule alarms after adding
            MedicationScheduler.scheduleMedications(this);

            dialog.dismiss();
            Toast.makeText(this, "تمت الإضافة", Toast.LENGTH_SHORT).show();
        });

        dialog.show();
    }

    private List<ManualMedication> loadMedications() {
        List<ManualMedication> list = new ArrayList<>();
        SharedPreferences prefs = getSharedPreferences(PREF_MANUAL_MEDS, Context.MODE_PRIVATE);
        String jsonStr = prefs.getString(PREF_KEY, "[]");
        try {
            JSONArray arr = new JSONArray(jsonStr);
            for (int i = 0; i < arr.length(); i++) {
                list.add(ManualMedication.fromJson(arr.getJSONObject(i)));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return list;
    }

    private void saveMedications(List<ManualMedication> list) {
        JSONArray arr = new JSONArray();
        try {
            for (ManualMedication med : list) {
                arr.put(med.toJson());
            }
            SharedPreferences prefs = getSharedPreferences(PREF_MANUAL_MEDS, Context.MODE_PRIVATE);
            prefs.edit().putString(PREF_KEY, arr.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
