// network/ApiClient.java
package com.example.cibern.network;

import android.content.Context;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.android.volley.AuthFailureError;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;

public class ApiClient {
    private static ApiClient instance;
    private RequestQueue requestQueue;

    private ApiClient(Context context) {
        requestQueue = Volley.newRequestQueue(context.getApplicationContext());
    }

    public static synchronized ApiClient getInstance(Context context) {
        if (instance == null) {
            instance = new ApiClient(context);
        }
        return instance;
    }

    public void addToRequestQueue(Request<?> req) {
        requestQueue.add(req);
    }

    public static String getBaseUrl() {
        return "http://192.168.1.80/Papeleria/"; // Para emulador
    }

    // Agregar producto al carrito
    public void addToCart(JSONObject cartData, Response.Listener<JSONObject> successListener, Response.ErrorListener errorListener) {
        String url = getBaseUrl() + "add_to_cart.php";
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, cartData, successListener, errorListener) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };
        addToRequestQueue(request);
    }

    // Obtener carrito completo
    public void getCart(int userId, Response.Listener<org.json.JSONArray> successListener, Response.ErrorListener errorListener) {
        String url = getBaseUrl() + "get_cart.php?user_id=" + userId;
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null, successListener, errorListener);
        addToRequestQueue(request);
    }

    // Actualizar cantidad de item
    public void updateCartItem(JSONObject updateData, Response.Listener<JSONObject> successListener, Response.ErrorListener errorListener) {
        String url = getBaseUrl() + "update_cart_item.php";
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, updateData, successListener, errorListener) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };
        addToRequestQueue(request);
    }

    // Eliminar item del carrito
    public void removeFromCart(JSONObject removeData, Response.Listener<JSONObject> successListener, Response.ErrorListener errorListener) {
        String url = getBaseUrl() + "remove_from_cart.php";
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, removeData, successListener, errorListener) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };
        addToRequestQueue(request);
    }

    // Vaciar carrito
    public void clearCart(JSONObject clearData, Response.Listener<JSONObject> successListener, Response.ErrorListener errorListener) {
        String url = getBaseUrl() + "clear_cart.php";
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, clearData, successListener, errorListener) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };
        addToRequestQueue(request);
    }

    // Obtener conteo de items en carrito
    public void getCartCount(int userId, Response.Listener<JSONObject> successListener, Response.ErrorListener errorListener) {
        String url = getBaseUrl() + "get_cart_count.php?user_id=" + userId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null, successListener, errorListener);
        addToRequestQueue(request);
    }

    // ✅ Checkout simple (versión básica)
    public void checkoutSimple(JSONObject checkoutData, Response.Listener<JSONObject> successListener, Response.ErrorListener errorListener) {
        String url = getBaseUrl() + "checkout_simple.php";
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, checkoutData, successListener, errorListener) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };
        addToRequestQueue(request);
    }
}