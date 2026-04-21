package com.example.prifsandroid.activity;

import static com.example.prifsandroid.utils.Constants.CREATE_CHAT_URL;
import static com.example.prifsandroid.utils.Constants.DELIVER_ORDER_URL;
import static com.example.prifsandroid.utils.Constants.GET_CHAT_BY_ORDER;
import static com.example.prifsandroid.utils.Constants.GET_MESSAGES_BY_ORDER;
import static com.example.prifsandroid.utils.Constants.GET_ORDER_URL;
import static com.example.prifsandroid.utils.Constants.SEND_MESSAGE_URL;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.prifsandroid.R;
import com.example.prifsandroid.model.Chat;
import com.example.prifsandroid.model.Review;
import com.example.prifsandroid.utils.LocalDateAdapter;
import com.example.prifsandroid.utils.RestOperations;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class ChatSystem extends AppCompatActivity {

    private int orderId;
    private int userId;
    private ListView messageList;
    private EditText messageBody;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_chat_system);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();
        orderId = intent.getIntExtra("orderId", 0);
        userId = intent.getIntExtra("userId", 0);
        boolean isDriver = getIntent().getBooleanExtra("isDriver", false);
        String orderStatus = intent.getStringExtra("orderStatus");

        Button deliverOrderButton = findViewById(R.id.deliverOrderButton);
        Button clientButton = findViewById(R.id.reviewClientButton);
        Button driverButton = findViewById(R.id.reviewDriverButton);
        Button restaurantButton = findViewById(R.id.reviewRestaurantButton);

        messageList = findViewById(R.id.messageList);
        messageBody = findViewById(R.id.messageBody);
        Button sendMessageButton = findViewById(R.id.sendMessageButton);

        if (isDriver && "IN_DELIVERY".equals(orderStatus)) {
            deliverOrderButton.setVisibility(View.VISIBLE);
        } else {
            deliverOrderButton.setVisibility(View.GONE);
        }

        if (!"COMPLETED".equals(orderStatus)) {
            clientButton.setVisibility(View.GONE);
            driverButton.setVisibility(View.GONE);
            restaurantButton.setVisibility(View.GONE);
        } else {
            messageBody.setVisibility(View.GONE);
            sendMessageButton.setVisibility(View.GONE);
        }

        if (isDriver) {
            driverButton.setVisibility(View.GONE);
        } else {
            clientButton.setVisibility(View.GONE);
        }

        checkForChat();
    }

    private void checkForChat() {
        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                String response = RestOperations.sendGet(GET_CHAT_BY_ORDER + orderId);

                Integer chatId = null;
                if (!response.equals("null") && !response.equals("Error")) {
                    chatId = Integer.parseInt(response);
                }

                int finalChatId = chatId != null ? chatId : -1;

                handler.post(() -> {
                   if (finalChatId == -1) {
                       ArrayAdapter emptyAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1);
                       messageList.setAdapter(emptyAdapter);
                       return;
                   }

                   loadMessages();
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void loadMessages() {
        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                String response = RestOperations.sendGet(GET_MESSAGES_BY_ORDER + orderId);

                handler.post(() -> {
                   if (!response.equals("Error")) {
                       GsonBuilder builder = new GsonBuilder();
                       builder.registerTypeAdapter(LocalDate.class, new LocalDateAdapter());
                       Gson gson = builder.setPrettyPrinting().create();

                       Type listType = new TypeToken<List<Review>>(){}.getType();
                       List<Review> reviews = gson.fromJson(response, listType);

                       ArrayAdapter adapter = new ArrayAdapter(ChatSystem.this, android.R.layout.simple_list_item_1, reviews);
                       messageList.setAdapter(adapter);

                       if (adapter.getCount() > 0) {
                           messageList.setSelection(adapter.getCount() - 1);
                       }
                   }
                });

            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    public void sendMessage(View view) {
        String text = messageBody.getText().toString().trim();
        if (text.isEmpty()) return;

        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                int chatId = getOrCreateChat();

                JsonObject json = new JsonObject();
                json.addProperty("reviewText", text);

                String response = RestOperations.sendPost(SEND_MESSAGE_URL + chatId + "/" + userId, json.toString());
                handler.post(() -> {
                    if (!response.equals("Error") && !response.isEmpty()) {
                        messageBody.setText("");
                        loadMessages();
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private int getOrCreateChat() throws IOException {
        String response = RestOperations.sendGet(GET_CHAT_BY_ORDER + orderId);
        if (isInt(response)) {
            return Integer.parseInt(response);
        }

        String chatResponse = RestOperations.sendPost(CREATE_CHAT_URL + orderId, "");
        Chat chat = new Gson().fromJson(chatResponse, Chat.class);
        return chat.getId();
    }

    public void backToMyOrders(View view) {
        finish();
    }

    private boolean isInt(String s) {
        try {
            Integer.parseInt(s);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void deliverOrder(View view) {
        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                String response = RestOperations.sendPut(DELIVER_ORDER_URL + orderId, "");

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

    public void reviewRestaurant(View view) {
        prepareForReview("restaurant");
    }

    public void reviewDriver(View view) {
        prepareForReview("driver");
    }

    public void reviewClient(View view) {
        prepareForReview("client");
    }

    private void openReviewSystem(int feedBackId, String feedBackName) {
        Intent intentReview = new Intent(ChatSystem.this, ReviewSystem.class);
        intentReview.putExtra("ownerId", userId);
        intentReview.putExtra("feedBackOwnerId", feedBackId);
        intentReview.putExtra("feedBackOwnerName", feedBackName);
        startActivity(intentReview);
    }

    private void prepareForReview(String target) {
        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                String response = RestOperations.sendGet(GET_ORDER_URL + orderId);

                if (response.equals("Error") || response.isEmpty()) return;

                Gson gson = new Gson();
                JsonObject object = gson.fromJson(response, JsonObject.class);

                JsonObject user;

                switch(target) {
                    case "client":
                        user = object.getAsJsonObject("buyer");
                        break;

                    case "restaurant":
                        user = object.getAsJsonObject("restaurant");
                        break;

                    case "driver":
                        if (!object.has("driver") || object.get("driver").isJsonNull()) return;
                        user = object.getAsJsonObject("driver");
                        break;

                    default:
                        return;
                }

                int id = user.get("id").getAsInt();
                String name = user.get("name").getAsString();

                handler.post(() -> openReviewSystem(id, name));

            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }
}