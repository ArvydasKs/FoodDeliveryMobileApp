package com.example.prifsandroid.activity;

import static com.example.prifsandroid.utils.Constants.CLAIM_ORDER_URL;
import static com.example.prifsandroid.utils.Constants.GET_ALL_RESTAURANTS_URL;
import static com.example.prifsandroid.utils.Constants.GET_READY_ORDERS;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.prifsandroid.R;
import com.example.prifsandroid.model.Driver;
import com.example.prifsandroid.model.FoodOrder;
import com.example.prifsandroid.model.Restaurant;
import com.example.prifsandroid.model.User;
import com.example.prifsandroid.utils.LocalDateAdapter;
import com.example.prifsandroid.utils.RestOperations;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class WoltMain extends AppCompatActivity {
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_wolt_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //Priejimas prie duomenu is praeitos Activity

        Intent intent = getIntent();
        String userInfo = intent.getStringExtra("userJsonObject");

        System.out.println(userInfo);
        GsonBuilder build = new GsonBuilder();
        build.registerTypeAdapter(LocalDate.class, new LocalDateAdapter());
        Gson gson = build.setPrettyPrinting().create();

        JsonObject obj = new JsonParser().parse(userInfo).getAsJsonObject();
        if (obj.has("licence")) {
            currentUser = gson.fromJson(userInfo, Driver.class);
        } else {
            currentUser = gson.fromJson(userInfo, User.class);
        }

        TextView helloText = findViewById(R.id.helloText);
        helloText.setText("Hello, " + currentUser.getName() + "!");

        if (currentUser instanceof Driver) {
            TextView restaurantListLabel = findViewById(R.id.restaurantListLabel);
            restaurantListLabel.setText("Orders ready for pickup");

            loadReadyOrderList();

        } else {
            Button claimOrderButton = findViewById(R.id.claimOrderButton);
            claimOrderButton.setVisibility(View.GONE);

            Executor executor = Executors.newSingleThreadExecutor();
            Handler handler = new Handler(Looper.getMainLooper());

            executor.execute(()->{
                try {
                    String response = RestOperations.sendGet(GET_ALL_RESTAURANTS_URL);
                    handler.post(()->{
                        try {
                            if (!response.equals("Error")) {
                                GsonBuilder gsonBuilder = new GsonBuilder();
                                gsonBuilder.registerTypeAdapter(LocalDate.class, new LocalDateAdapter());
                                Gson gsonRestaurants = gsonBuilder.setPrettyPrinting().create();
                                Type restaurantListType = new TypeToken<List<Restaurant>>(){}.getType();
                                List<Restaurant> restaurantListFromJson = gsonRestaurants.fromJson(response, restaurantListType);

                                ListView restaurantListElement = findViewById(R.id.restaurantList);
                                ArrayAdapter adapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, restaurantListFromJson);
                                restaurantListElement.setAdapter(adapter);

                                restaurantListElement.setOnItemClickListener((parent, view, position, id)->{
                                    // naujas activity
                                    Restaurant selected = restaurantListFromJson.get(position);
                                    Intent intentMenu = new Intent(WoltMain.this, MenuActivity.class);
                                    intentMenu.putExtra("restaurantId", selected.getId());
                                    intentMenu.putExtra("userId", currentUser.getId());
                                    startActivity(intentMenu);
                                });
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
        }
    }

    private void loadReadyOrderList() {
        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                String response = RestOperations.sendGet(GET_READY_ORDERS);
                handler.post(() -> {
                    try {
                        if (!response.equals("Error")) {
                            GsonBuilder gsonBuilder = new GsonBuilder();
                            gsonBuilder.registerTypeAdapter(LocalDate.class, new LocalDateAdapter());
                            Gson gsonOrders = gsonBuilder.setPrettyPrinting().create();
                            Type orderListType = new TypeToken<List<FoodOrder>>(){}.getType();
                            List<FoodOrder> orderListFromJson = gsonOrders.fromJson(response, orderListType);

                            ListView orderListElement = findViewById(R.id.restaurantList);
                            orderListElement.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
                            ArrayAdapter adapter = new ArrayAdapter(this, android.R.layout.simple_list_item_single_choice, orderListFromJson);
                            orderListElement.setAdapter(adapter);

                            if (orderListFromJson.isEmpty())
                            {
                                Button claimOrderButton = findViewById(R.id.claimOrderButton);
                                claimOrderButton.setVisibility(View.GONE);
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    public void viewPurchaseHistory(View view) {
        Intent intent = new Intent(WoltMain.this, MyOrders.class);
        intent.putExtra("id", currentUser.getId());
        intent.putExtra("isDriver", currentUser instanceof Driver);
        startActivity(intent);
    }

    public void viewMyAccount(View view) {
        Intent intent = new Intent(WoltMain.this, UpdateInfo.class);
        intent.putExtra("id", currentUser.getId());
        startActivity(intent);
    }

    public void logOut(View view) {
        finish();
    }

    public void claimOrder(View view) {
        ListView orderList = findViewById(R.id.restaurantList);
        int pos = orderList.getCheckedItemPosition();

        if (pos == ListView.INVALID_POSITION) {
            return;
        }

        FoodOrder selectedOrder = (FoodOrder) orderList.getAdapter().getItem(pos);

        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                String url = CLAIM_ORDER_URL + selectedOrder.getId() + "/" + currentUser.getId();
                String response = RestOperations.sendPut(url, "");

                handler.post(() -> {
                    if (!response.equals("Error") && !response.isEmpty()) {
                        loadReadyOrderList();
                    }
                });

            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    public void viewReviews(View view) {
        Intent intent = new Intent(WoltMain.this, MyReviews.class);
        intent.putExtra("id", currentUser.getId());
        startActivity(intent);
    }
}