package com.example.prifsandroid.activity;

import static com.example.prifsandroid.utils.Constants.ADD_POINT_URL;
import static com.example.prifsandroid.utils.Constants.CREATE_ORDER_URL;
import static com.example.prifsandroid.utils.Constants.GET_CUISINES_BY_RESTAURANT;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.prifsandroid.R;
import com.example.prifsandroid.model.Cuisine;
import com.example.prifsandroid.utils.RestOperations;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class MenuActivity extends AppCompatActivity {

    private int restaurantId;
    private int userId;

    private List<Cuisine> cuisineList;
    private List<Cuisine> cart = new ArrayList<>();
    private ListView cuisineListView;
    private TextView ingredientsText, allergensText, spicyVeganText, cartPriceText, cartListText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_menu);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();
        restaurantId = intent.getIntExtra("restaurantId", 0);
        userId = intent.getIntExtra("userId", 0);

        cuisineListView = findViewById(R.id.cuisineList);
        ingredientsText = findViewById(R.id.ingredientsText);
        allergensText = findViewById(R.id.allergensText);
        spicyVeganText = findViewById(R.id.spicyVeganText);
        cartPriceText = findViewById(R.id.cartPriceText);
        cartListText = findViewById(R.id.cartList);

        loadMenu();
    }

    private void loadMenu() {
        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                String response = RestOperations.sendGet(GET_CUISINES_BY_RESTAURANT + restaurantId);

                handler.post(() -> {
                    if (!response.equals("Error")) {
                        Gson gson = new Gson();
                        Type listType = new TypeToken<List<Cuisine>>(){}.getType();

                        cuisineList = gson.fromJson(response, listType);
                        ArrayAdapter adapter = new ArrayAdapter(MenuActivity.this, android.R.layout.simple_list_item_single_choice, cuisineList);
                        cuisineListView.setAdapter(adapter);

                        setupItemClick();
                    }
                });

            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    private void setupItemClick() {
        cuisineListView.setOnItemClickListener((parent, view, position, id) -> {
            Cuisine c = cuisineList.get(position);

            ingredientsText.setText("Ingredients: " + c.getIngredients());
            allergensText.setText("Allergens: " + c.getAllergens().toString());
            spicyVeganText.setText("Spicy: " + c.isSpicy() + " | Vegan: " + c.isVegan());
        });
    }

    public void backToWoltMain(View view) {
        finish();
    }

    public void createOrder(View view) {
        if (cart.isEmpty()) return;

        JsonObject json = new JsonObject();

        json.addProperty("name", "Order_" + System.currentTimeMillis());
        json.addProperty("price", calculateTotalPrice());
        json.addProperty("orderStatus", "PENDING");

        JsonObject buyer = new JsonObject();
        buyer.addProperty("id", userId);
        json.add("buyer", buyer);

        JsonObject restaurant = new JsonObject();
        restaurant.addProperty("id", restaurantId);
        json.add("restaurant", restaurant);

        JsonArray cuisineArray = new JsonArray();
        for (Cuisine c: cart) {
            JsonObject cuisine = new JsonObject();
            cuisine.addProperty("id", c.getId());
            cuisineArray.add(cuisine);
        }
        json.add("cuisines", cuisineArray);

        String jsonPayload = json.toString();

        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                System.out.println("ANDROID SENT: " + jsonPayload);
                String response = RestOperations.sendPost(CREATE_ORDER_URL, jsonPayload);

                if (!response.equals("Error") && !response.isEmpty()) {
                    String pointResponse = RestOperations.sendPost(ADD_POINT_URL + userId, "");

                    handler.post(() -> {
                        cart.clear();
                        finish();
                    });
                }

            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    private double calculateTotalPrice() {
        double total = 0;

        for (Cuisine c : cart) {
            total += c.getPrice();
        }

        return total;
    }

    public void addToCart(View view) {
        int pos = cuisineListView.getCheckedItemPosition();
        if (pos == ListView.INVALID_POSITION) return;

        Cuisine selected = cuisineList.get(pos);

        for (Cuisine c : cart) {
            if (c.getId() == selected.getId()) {
                return;
            }
        }
        cart.add(selected);
        updateCartUI();
    }

    private void updateCartUI() {
        double total = 0;
        StringBuilder sb = new StringBuilder();

        for (Cuisine c : cart) {
            total += c.getPrice();
            sb.append(c.getName()).append(", ");
        }

        cartPriceText.setText("Total: " + total);
        cartListText.setText("Cart: " + sb);
    }
}