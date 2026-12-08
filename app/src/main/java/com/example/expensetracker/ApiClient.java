package com.example.expensetracker;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ApiClient {

    private static final String BASE_URL = "http://192.168.1.7:8080";

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private static String authToken = null;

    private static final OkHttpClient client = new OkHttpClient.Builder()
            .addInterceptor(chain -> {
                Request original = chain.request();
                Request.Builder builder = original.newBuilder();
                if (authToken != null && !original.url().encodedPath().contains("/api/auth/")) {
                    builder.header("Authorization", "Bearer " + authToken);
                }
                return chain.proceed(builder.build());
            })
            .build();

    public interface ApiCallback {
        void onSuccess(String response);
        void onError(String error);
    }

    public static void setAuthToken(String token) {
        authToken = token;
    }
    
    public static void register(String email, String password, ApiCallback callback) {
        JSONObject json = new JSONObject();
        try {
            json.put("email", email);
            json.put("password", password);
        } catch (Exception ignored) {}
        
        RequestBody body = RequestBody.create(json.toString(), JSON);
        Request request = new Request.Builder()
                .url(BASE_URL + "/api/auth/register")
                .post(body)
                .build();
        executeRequest(request, callback);
    }
    
    public static void login(String email, String password, ApiCallback callback) {
        JSONObject json = new JSONObject();
        try {
            json.put("email", email);
            json.put("password", password);
        } catch (Exception ignored) {}
        
        RequestBody body = RequestBody.create(json.toString(), JSON);
        Request request = new Request.Builder()
                .url(BASE_URL + "/api/auth/login")
                .post(body)
                .build();
        executeRequest(request, callback);
    }

    public static void checkHealth(ApiCallback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "/api/transactions/health")
                .get()
                .build();
        executeRequest(request, callback);
    }

    public static void addTransaction(JSONObject transaction, ApiCallback callback) {
        RequestBody body = RequestBody.create(transaction.toString(), JSON);
        Request request = new Request.Builder()
                .url(BASE_URL + "/api/transactions")
                .post(body)
                .build();
        executeRequest(request, callback);
    }

    public static void getTransactions(ApiCallback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "/api/transactions")
                .get()
                .build();
        executeRequest(request, callback);
    }

    public static void getTransactionById(String id, ApiCallback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "/api/transactions/" + id)
                .get()
                .build();
        executeRequest(request, callback);
    }

    public static void updateTransaction(String id, JSONObject transaction, ApiCallback callback) {
        RequestBody body = RequestBody.create(transaction.toString(), JSON);
        Request request = new Request.Builder()
                .url(BASE_URL + "/api/transactions/" + id)
                .put(body)
                .build();
        executeRequest(request, callback);
    }

    public static void deleteTransaction(String id, ApiCallback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "/api/transactions/" + id)
                .delete()
                .build();
        executeRequest(request, callback);
    }

    public static void getSummary(ApiCallback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "/api/transactions/summary")
                .get()
                .build();
        executeRequest(request, callback);
    }

    public static void getMonthlyChartData(ApiCallback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "/api/transactions/charts/monthly")
                .get()
                .build();
        executeRequest(request, callback);
    }

    public static void getCategoryChartData(ApiCallback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "/api/transactions/charts/category")
                .get()
                .build();
        executeRequest(request, callback);
    }

    // Categories
    public static void getCategories(ApiCallback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "/api/categories")
                .get()
                .build();
        executeRequest(request, callback);
    }

    public static void addCategory(JSONObject category, ApiCallback callback) {
        RequestBody body = RequestBody.create(category.toString(), JSON);
        Request request = new Request.Builder()
                .url(BASE_URL + "/api/categories")
                .post(body)
                .build();
        executeRequest(request, callback);
    }

    // Budgets
    public static void getBudgets(ApiCallback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "/api/budgets")
                .get()
                .build();
        executeRequest(request, callback);
    }

    public static void addBudget(JSONObject budget, ApiCallback callback) {
        RequestBody body = RequestBody.create(budget.toString(), JSON);
        Request request = new Request.Builder()
                .url(BASE_URL + "/api/budgets")
                .post(body)
                .build();
        executeRequest(request, callback);
    }

    // Friends & Debts
    public static void getFriends(ApiCallback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "/api/friends")
                .get()
                .build();
        executeRequest(request, callback);
    }

    public static void addFriend(JSONObject friend, ApiCallback callback) {
        RequestBody body = RequestBody.create(friend.toString(), JSON);
        Request request = new Request.Builder()
                .url(BASE_URL + "/api/friends")
                .post(body)
                .build();
        executeRequest(request, callback);
    }

    public static void getDebts(String friendId, ApiCallback callback) {
        String url = BASE_URL + "/api/debts" + (friendId != null ? "?friendId=" + friendId : "");
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();
        executeRequest(request, callback);
    }

    public static void addDebt(JSONObject debt, ApiCallback callback) {
        RequestBody body = RequestBody.create(debt.toString(), JSON);
        Request request = new Request.Builder()
                .url(BASE_URL + "/api/debts")
                .post(body)
                .build();
        executeRequest(request, callback);
    }

    public static void settleDebt(String debtId, ApiCallback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "/api/debts/" + debtId + "/settle")
                .put(RequestBody.create(new byte[0], null))
                .build();
        executeRequest(request, callback);
    }

    private static void executeRequest(Request request, ApiCallback callback) {
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onError(e.getMessage() != null ? e.getMessage() : "Network error occurred");
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try (Response res = response) {
                    String result = res.body() != null ? res.body().string() : "";
                    if (res.isSuccessful()) {
                        callback.onSuccess(result);
                    } else {
                        if (res.code() == 401) {
                             callback.onError("HTTP 401: Unauthorized");
                        } else {
                             callback.onError("HTTP " + res.code() + (result.isEmpty() ? "" : ": " + result));
                        }
                    }
                }
            }
        });
    }
}