package com.example.prifsandroid.activity;

import static com.example.prifsandroid.utils.Constants.DELETE_USER_URL;
import static com.example.prifsandroid.utils.Constants.GET_USER_URL;
import static com.example.prifsandroid.utils.Constants.UPDATE_USER_URL;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.prifsandroid.R;
import com.example.prifsandroid.model.BasicUser;
import com.example.prifsandroid.model.Driver;
import com.example.prifsandroid.model.User;
import com.example.prifsandroid.utils.LocalDateAdapter;
import com.example.prifsandroid.utils.RestOperations;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.time.LocalDate;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class UpdateInfo extends AppCompatActivity {

    private User currentUser;
    private int userId;
    private EditText username, password, name, surname, phoneNum, address;
    private EditText licence, bDate;
    private Spinner vehicleTypeSpinner;
    private TextView pointsText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_update_info);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();
        userId = intent.getIntExtra("id", 0);

        username = findViewById(R.id.updLoginField);
        password = findViewById(R.id.updPswField);
        name = findViewById(R.id.updNameField);
        surname = findViewById(R.id.updSurnameField);
        phoneNum = findViewById(R.id.updPhoneNumField);
        address = findViewById(R.id.updAddressField);

        licence = findViewById(R.id.updLicenceField);
        bDate = findViewById(R.id.updBDateField);
        vehicleTypeSpinner = findViewById(R.id.updVehicleTypeField);
        pointsText = findViewById(R.id.pointsText);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"CAR", "SCOOTER", "BIKE", "BY_FOOT"}
        );
        vehicleTypeSpinner.setAdapter(adapter);

        username.setFocusable(false);
        username.setClickable(false);
        username.setLongClickable(false);
        username.setCursorVisible(false);



        loadUserInfo();
    }

    private void loadUserInfo() {
        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() ->{
            try {
                String json = RestOperations.sendGet(GET_USER_URL + userId);

                handler.post(() -> {
                    try {
                        Gson gson = new GsonBuilder()
                                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                                .create();

                        JsonObject obj = new JsonParser().parse(json).getAsJsonObject();
                        boolean isDriver = obj.has("licence");

                        if (isDriver) {
                            currentUser = gson.fromJson(json, Driver.class);
                        } else {
                            currentUser = gson.fromJson(json, BasicUser.class);
                        }

                        fillFields();

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });

            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    private void fillFields() {
        if (currentUser instanceof BasicUser) {
            BasicUser basicUser = (BasicUser) currentUser;

            username.setText(basicUser.getLogin());
            name.setText(basicUser.getName());
            surname.setText(basicUser.getSurname());
            phoneNum.setText(basicUser.getPhoneNumber());
            address.setText(basicUser.getAddress());

            pointsText.setText("My points: " + basicUser.getPoints());
        }

        if (currentUser instanceof Driver) {
            pointsText.setVisibility(View.GONE);

            Driver driver = (Driver) currentUser;

            licence.setText(driver.getLicence());
            bDate.setText(driver.getbDate().toString());

            ArrayAdapter adapter = (ArrayAdapter) vehicleTypeSpinner.getAdapter();
            vehicleTypeSpinner.setSelection(adapter.getPosition(driver.getVehicleType().name()));

        } else {
            licence.setVisibility(View.GONE);
            bDate.setVisibility(View.GONE);
            vehicleTypeSpinner.setVisibility(View.GONE);
        }
    }

    public void backToWoltMain(View view) {
        finish();
    }

    public void updateUser(View view) {
        if (!validateFields()) {
            return;
        }

        Gson gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .create();

        JsonObject obj = new JsonObject();

        obj.addProperty("login", username.getText().toString());
        String pw = password.getText().toString();
        if (!pw.isEmpty()) obj.addProperty("password", pw);
        obj.addProperty("name", name.getText().toString());
        obj.addProperty("surname", surname.getText().toString());
        obj.addProperty("phoneNumber", phoneNum.getText().toString());
        obj.addProperty("address", address.getText().toString());

        if (currentUser instanceof Driver) {
            String birthDateInput = bDate.getText().toString();
            LocalDate parsedDate;

            try {
                parsedDate = LocalDate.parse(birthDateInput);
            } catch (Exception e) {
                bDate.setError("Use format yyyy-MM-dd");
                return;
            }

            obj.addProperty("licence", licence.getText().toString());
            obj.addProperty("bDate", String.valueOf(parsedDate));
            obj.addProperty("vehicleType", vehicleTypeSpinner.getSelectedItem().toString());
        }

        String jsonPayload = gson.toJson(obj);
        String url = UPDATE_USER_URL + currentUser.getId();

        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                String response = RestOperations.sendPut(url, jsonPayload);

                handler.post(() -> {
                   if (!response.equals("Error") && !response.isEmpty()) {
                        finish();
                   }
                });
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    private boolean validateFields() {
        boolean ok = true;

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

        if (currentUser instanceof Driver) {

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

    public void deleteUser(View view) {
        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                String response = RestOperations.sendDelete(DELETE_USER_URL + userId);

                handler.post(() -> {
                    if (!response.equals("Error")) {
                        Intent intentLogin = new Intent(UpdateInfo.this, MainActivity.class);
                        intentLogin.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intentLogin);
                    }
                });
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }
}