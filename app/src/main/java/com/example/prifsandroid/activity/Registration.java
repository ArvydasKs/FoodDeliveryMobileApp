package com.example.prifsandroid.activity;

import static com.example.prifsandroid.utils.Constants.CREATE_BASIC_USER_URL;
import static com.example.prifsandroid.utils.Constants.CREATE_DRIVER_URL;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.prifsandroid.R;
import com.example.prifsandroid.model.BasicUser;
import com.example.prifsandroid.model.Driver;
import com.example.prifsandroid.model.VehicleType;
import com.example.prifsandroid.utils.LocalDateAdapter;
import com.example.prifsandroid.utils.RestOperations;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.time.LocalDate;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class Registration extends AppCompatActivity {

    private EditText username, password, name, surname, phoneNum, address;
    private EditText licence, bDate;
    private Spinner vehicleTypeSpinner;
    private CheckBox driverCheck;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registration);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        username = findViewById(R.id.regLoginField);
        password = findViewById(R.id.regPswField);
        name = findViewById(R.id.regNameField);
        surname = findViewById(R.id.regSurnameField);
        phoneNum = findViewById(R.id.regPhoneNumField);
        address = findViewById(R.id.regAddressField);

        driverCheck = findViewById(R.id.regIsDriver);
        licence = findViewById(R.id.regLicenceField);
        bDate = findViewById(R.id.regBDateField);
        vehicleTypeSpinner = findViewById(R.id.regVehicleTypeField);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"CAR", "SCOOTER", "BIKE", "BY_FOOT"}
        );
        vehicleTypeSpinner.setAdapter(adapter);

        driverCheck.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                licence.setVisibility(View.VISIBLE);
                bDate.setVisibility(View.VISIBLE);
                vehicleTypeSpinner.setVisibility(View.VISIBLE);
            } else {
                licence.setVisibility(View.GONE);
                bDate.setVisibility(View.GONE);
                vehicleTypeSpinner.setVisibility(View.GONE);
            }
        });
    }

    public void createBasicUser(View view) {
        if (!validateFields()) {
            return;
        }

        Gson gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .create();
        String jsonPayload;
        String url;

        String hashedPassword = BCrypt.hashpw(password.getText().toString(), BCrypt.gensalt());

        boolean isDriver = driverCheck.isChecked();
        if (isDriver) {
            String birthDateInput = bDate.getText().toString();
            LocalDate parsedDate;

            try {
                parsedDate = LocalDate.parse(birthDateInput);
            } catch (Exception e) {
                bDate.setError("Use format yyyy-MM-dd");
                return;
            }

            String vehicleTypeStr = vehicleTypeSpinner.getSelectedItem().toString();

            Driver driver = new Driver(
                    username.getText().toString(),
                    hashedPassword,
                    name.getText().toString(),
                    surname.getText().toString(),
                    phoneNum.getText().toString(),
                    address.getText().toString(),
                    licence.getText().toString(),
                    parsedDate,
                    VehicleType.valueOf(vehicleTypeStr)
            );

            jsonPayload = gson.toJson(driver);
            url = CREATE_DRIVER_URL;

        } else {
            BasicUser basicUser = new BasicUser(
                    username.getText().toString(),
                    hashedPassword,
                    name.getText().toString(),
                    surname.getText().toString(),
                    phoneNum.getText().toString(),
                    address.getText().toString()
            );

            jsonPayload = gson.toJson(basicUser);
            url = CREATE_BASIC_USER_URL;
        }

        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                String response = RestOperations.sendPost(url, jsonPayload);

                handler.post(() -> {
                   if (!response.equals("Error") && !response.isEmpty())  {
                       startActivity(new Intent(Registration.this, MainActivity.class));
                   }
                });
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    private boolean validateFields() {
        boolean ok = true;

        if (username.getText().toString().trim().isEmpty()) {
            username.setError("Field cannot be empty");
            ok = false;
        }

        if (password.getText().toString().trim().isEmpty()) {
            password.setError("Field cannot be empty");
            ok = false;
        }

        if (name.getText().toString().trim().isEmpty()) {
            name.setError("Field cannot be empty");
            ok = false;
        }

        if (surname.getText().toString().trim().isEmpty()) {
            surname.setError("Field cannot be empty");
            ok = false;
        }

        if (phoneNum.getText().toString().trim().isEmpty()) {
            phoneNum.setError("Field cannot be empty");
            ok = false;
        }

        if (address.getText().toString().trim().isEmpty()) {
            address.setError("Field cannot be empty");
            ok = false;
        }

        if (driverCheck.isChecked()) {
            if (licence.getText().toString().trim().isEmpty()) {
                licence.setError("Field cannot be empty");
                ok = false;
            }

            if (bDate.getText().toString().trim().isEmpty()) {
                bDate.setError("Field cannot be empty");
                ok = false;
            }
        }
        return ok;
    }
}