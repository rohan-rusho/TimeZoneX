package cf.onescode.eazyfood;

import android.app.TimePickerDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    EditText inputTime;
    Spinner spinnerFromLocation, spinnerToLocation;
    Button btnConvert, btnReset, btnCopy, btnShare;
    TextView textResult;

    int pickedHour = -1, pickedMinute = -1;
    String[] locations;
    int[] gmtOffsets; // in hours

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputTime = findViewById(R.id.inputTime);
        spinnerFromLocation = findViewById(R.id.spinnerFromLocation);
        spinnerToLocation = findViewById(R.id.spinnerToLocation);
        btnConvert = findViewById(R.id.btnConvert);
        btnReset = findViewById(R.id.btnReset);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        textResult = findViewById(R.id.textResult);

        inputTime.setInputType(InputType.TYPE_NULL);
        inputTime.setOnClickListener(v -> showTimePicker());

        // Initialize locations and GMT offsets (must match arrays.xml)
        locations = getResources().getStringArray(R.array.locations);
        gmtOffsets = getResources().getIntArray(R.array.gmt_offsets);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, locations);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFromLocation.setAdapter(adapter);
        spinnerToLocation.setAdapter(adapter);

        btnConvert.setOnClickListener(v -> convertTime());
        btnReset.setOnClickListener(v -> resetAll());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());

        // Hide copy/share initially
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }

    private void showTimePicker() {
        int hour = pickedHour >= 0 ? pickedHour : 12;
        int minute = pickedMinute >= 0 ? pickedMinute : 0;
        TimePickerDialog picker = new TimePickerDialog(this, (view, h, m) -> {
            pickedHour = h;
            pickedMinute = m;

            String amPm;
            int displayHour;
            if (h == 0) {
                displayHour = 12; amPm = "AM";
            } else if (h < 12) {
                displayHour = h; amPm = "AM";
            } else if (h == 12) {
                displayHour = 12; amPm = "PM";
            } else {
                displayHour = h - 12; amPm = "PM";
            }
            String timeString = String.format(Locale.US, "%02d:%02d:00 %s", displayHour, m, amPm);
            inputTime.setText(timeString);
        }, hour, minute, false); // false = 12-hour format
        picker.show();
    }

    private void convertTime() {
        if (pickedHour < 0 || pickedMinute < 0) {
            Toast.makeText(this, "Please select a time.", Toast.LENGTH_SHORT).show();
            return;
        }
        int fromIdx = spinnerFromLocation.getSelectedItemPosition();
        int toIdx = spinnerToLocation.getSelectedItemPosition();
        if (fromIdx < 0 || toIdx < 0) {
            Toast.makeText(this, "Please select both locations.", Toast.LENGTH_SHORT).show();
            return;
        }

        int fromOffset = gmtOffsets[fromIdx];
        int toOffset = gmtOffsets[toIdx];

        int timeInUtc = pickedHour - fromOffset;
        int convertedHour = timeInUtc + toOffset;

        // Adjust for overflow/underflow
        while (convertedHour < 0) convertedHour += 24;
        while (convertedHour >= 24) convertedHour -= 24;

        String amPm;
        int displayHour;
        if (convertedHour == 0) {
            displayHour = 12; amPm = "AM";
        } else if (convertedHour < 12) {
            displayHour = convertedHour; amPm = "AM";
        } else if (convertedHour == 12) {
            displayHour = 12; amPm = "PM";
        } else {
            displayHour = convertedHour - 12; amPm = "PM";
        }
        String result = String.format(Locale.US, "Converted Time in %s:\n%02d:%02d:00 %s",
                locations[toIdx], displayHour, pickedMinute, amPm);

        textResult.setText(result);

        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void resetAll() {
        inputTime.setText("");
        pickedHour = pickedMinute = -1;
        spinnerFromLocation.setSelection(0);
        spinnerToLocation.setSelection(0);
        textResult.setText("");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }

    private void copyResult() {
        String result = textResult.getText().toString();
        if (!result.isEmpty()) {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("TimeZoneX Result", result);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Result copied to clipboard!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Nothing to copy!", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareResult() {
        String result = textResult.getText().toString();
        if (!result.isEmpty()) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, result);
            startActivity(Intent.createChooser(shareIntent, "Share Converted Time"));
        } else {
            Toast.makeText(this, "Nothing to share!", Toast.LENGTH_SHORT).show();
        }
    }
}