package com.example.prifsandroid.activity;

import static com.example.prifsandroid.utils.Constants.GET_ORDERS_BY_DRIVER;
import static com.example.prifsandroid.utils.Constants.GET_ORDERS_BY_USER;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.prifsandroid.R;
import com.example.prifsandroid.model.FoodOrder;
import com.example.prifsandroid.utils.LocalDateAdapter;
import com.example.prifsandroid.utils.RestOperations;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class MyOrders extends AppCompatActivity {

    private int userId;
    private boolean isDriver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_orders);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();
        userId = intent.getIntExtra("id", 0);
        isDriver = getIntent().getBooleanExtra("isDriver", false);

        loadOrders();
        }

    private void loadOrders() {
        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(()->{
            try {
                String url = isDriver ? GET_ORDERS_BY_DRIVER + userId : GET_ORDERS_BY_USER + userId;
                String response = RestOperations.sendGet(url);
                handler.post(()->{
                    try {
                        if (!response.equals("Error")) {
                            GsonBuilder gsonBuilder = new GsonBuilder();
                            gsonBuilder.registerTypeAdapter(LocalDate.class, new LocalDateAdapter());

                            Gson gson = gsonBuilder.setPrettyPrinting().create();
                            Type ordersListType = new TypeToken<List<FoodOrder>>(){}.getType();
                            List<FoodOrder> ordersListFromJson = gson.fromJson(response, ordersListType);

                            ListView ordersListElement = findViewById(R.id.myOrderList);
                            ArrayAdapter adapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, ordersListFromJson);
                            ordersListElement.setAdapter(adapter);

                            ordersListElement.setOnItemClickListener((parent, view, position, id)->{
                                // naujas activity
                                System.out.println(ordersListFromJson.get(position));
                                Intent intentChat = new Intent(MyOrders.this, ChatSystem.class);
                                intentChat.putExtra("orderId", ordersListFromJson.get(position).getId());
                                intentChat.putExtra("userId", userId);
                                intentChat.putExtra("isDriver", isDriver);
                                intentChat.putExtra("orderStatus", ordersListFromJson.get(position).getOrderStatus().name());
                                startActivity(intentChat);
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

    public void backToWoltMain(View view) {
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadOrders();
    }
}