// activities/CartActivity.java
package com.example.cibern.utils;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.cibern.R;
import com.example.cibern.adapter.CartAdapter;
import com.example.cibern.model.CartItem;
import com.example.cibern.model.Product;
import com.example.cibern.network.ApiClient;
import com.example.cibern.utils.CartManager;
import com.example.cibern.utils.LoginActivity;
import com.example.cibern.utils.SessionManager;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.List;

public class CartActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private CartAdapter cartAdapter;
    private CartManager cartManager;
    private TextView totalText;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        sessionManager = new SessionManager(this);

        if (!sessionManager.isLoggedIn()) {
            Toast.makeText(this, "Por favor inicia sesión", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(CartActivity.this, LoginActivity.class));
            finish();
            return;
        }

        recyclerView = findViewById(R.id.recyclerView);
        totalText = findViewById(R.id.totalText);
        Button btnCheckout = findViewById(R.id.btnCheckout);
        Button btnClearCart = findViewById(R.id.btnClearCart);

        cartManager = CartManager.getInstance();

        setupRecyclerView();
        setupTotal();
        loadCartFromServer();

        btnCheckout.setOnClickListener(v -> proceedToCheckout());
        btnClearCart.setOnClickListener(v -> clearCartOnServer());
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        List<CartItem> cartItems = cartManager.getCartItems();

        cartAdapter = new CartAdapter(cartItems, new CartAdapter.OnItemClickListener() {
            @Override
            public void onQuantityChanged(CartItem item, int quantity) {
                updateCartItemOnServer(item.getProduct().getId(), quantity);
            }

            @Override
            public void onRemoveItemClick(CartItem item) {
                removeItemFromServer(item.getProduct().getId());
            }
        });
        recyclerView.setAdapter(cartAdapter);
    }

    private void setupTotal() {
        double total = cartManager.getTotalPrice();
        totalText.setText("Total: $" + String.format("%.2f", total));
    }

    private void loadCartFromServer() {
        ApiClient.getInstance(this).getCart(
                sessionManager.getUserId(),
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        try {
                            cartManager.clearCart();
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject itemJson = response.getJSONObject(i);
                                Product product = new Product();
                                product.setId(itemJson.getInt("product_id"));
                                product.setName(itemJson.getString("name"));
                                product.setPrice(itemJson.getDouble("price"));
                                product.setDescription(itemJson.getString("description"));
                                product.setImageUrl(itemJson.getString("image_url"));
                                product.setStock(itemJson.getInt("stock"));

                                int quantity = itemJson.getInt("quantity");
                                // Agregar la cantidad correcta
                                for (int j = 0; j < quantity; j++) {
                                    cartManager.addToCart(product);
                                }
                            }
                            cartAdapter.notifyDataSetChanged();
                            setupTotal();
                        } catch (JSONException e) {
                            Toast.makeText(CartActivity.this, "Error al cargar carrito: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(CartActivity.this, "Error de conexión al cargar carrito", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void updateCartItemOnServer(int productId, int quantity) {
        try {
            JSONObject updateData = new JSONObject();
            updateData.put("user_id", sessionManager.getUserId());
            updateData.put("product_id", productId);
            updateData.put("quantity", quantity);

            ApiClient.getInstance(this).updateCartItem(
                    updateData,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            try {
                                if (response.getBoolean("success")) {
                                    // Actualizar carrito local
                                    Product productToUpdate = null;
                                    CartItem cartItemToUpdate = null;

                                    for (CartItem item : cartManager.getCartItems()) {
                                        if (item.getProduct().getId() == productId) {
                                            productToUpdate = item.getProduct();
                                            cartItemToUpdate = item;
                                            break;
                                        }
                                    }

                                    if (productToUpdate != null && cartItemToUpdate != null) {
                                        cartManager.updateQuantity(productToUpdate, quantity);
                                        cartAdapter.notifyDataSetChanged();
                                        setupTotal();
                                        Toast.makeText(CartActivity.this, "Cantidad actualizada", Toast.LENGTH_SHORT).show();
                                    }
                                } else {
                                    String message = response.getString("message");
                                    Toast.makeText(CartActivity.this, "Error: " + message, Toast.LENGTH_SHORT).show();
                                }
                            } catch (Exception e) {
                                Toast.makeText(CartActivity.this, "Error al procesar respuesta", Toast.LENGTH_SHORT).show();
                            }
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Toast.makeText(CartActivity.this, "Error al actualizar item: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
            );
        } catch (Exception e) {
            Toast.makeText(this, "Error al preparar datos: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void removeItemFromServer(int productId) {
        try {
            JSONObject removeData = new JSONObject();
            removeData.put("user_id", sessionManager.getUserId());
            removeData.put("product_id", productId);

            ApiClient.getInstance(this).removeFromCart(
                    removeData,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            try {
                                if (response.getBoolean("success")) {
                                    // Eliminar del carrito local
                                    Product productToRemove = null;
                                    for (CartItem item : cartManager.getCartItems()) {
                                        if (item.getProduct().getId() == productId) {
                                            productToRemove = item.getProduct();
                                            break;
                                        }
                                    }

                                    if (productToRemove != null) {
                                        cartManager.removeFromCart(productToRemove);
                                        cartAdapter.notifyDataSetChanged();
                                        setupTotal();
                                        Toast.makeText(CartActivity.this, "Producto eliminado", Toast.LENGTH_SHORT).show();
                                    }
                                } else {
                                    String message = response.getString("message");
                                    Toast.makeText(CartActivity.this, "Error: " + message, Toast.LENGTH_SHORT).show();
                                }
                            } catch (Exception e) {
                                Toast.makeText(CartActivity.this, "Error al procesar respuesta", Toast.LENGTH_SHORT).show();
                            }
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Toast.makeText(CartActivity.this, "Error al eliminar item: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
            );
        } catch (Exception e) {
            Toast.makeText(this, "Error al preparar datos: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void clearCartOnServer() {
        try {
            JSONObject clearData = new JSONObject();
            clearData.put("user_id", sessionManager.getUserId());

            ApiClient.getInstance(this).clearCart(
                    clearData,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            try {
                                if (response.getBoolean("success")) {
                                    cartManager.clearCart();
                                    cartAdapter.notifyDataSetChanged();
                                    setupTotal();
                                    Toast.makeText(CartActivity.this, "Carrito vaciado", Toast.LENGTH_SHORT).show();
                                } else {
                                    String message = response.getString("message");
                                    Toast.makeText(CartActivity.this, "Error: " + message, Toast.LENGTH_SHORT).show();
                                }
                            } catch (JSONException e) {
                                Toast.makeText(CartActivity.this, "Error al procesar respuesta", Toast.LENGTH_SHORT).show();
                            }
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Toast.makeText(CartActivity.this, "Error al vaciar carrito: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
            );
        } catch (Exception e) {
            Toast.makeText(this, "Error al preparar datos: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void proceedToCheckout() {
        if (cartManager.getCartItems().isEmpty()) {
            Toast.makeText(this, "El carrito está vacío", Toast.LENGTH_SHORT).show();
            return;
        }

        // Preparar datos para checkout
        try {
            JSONObject checkoutData = new JSONObject();
            checkoutData.put("user_id", sessionManager.getUserId());

            JSONArray cartItems = new JSONArray();
            for (CartItem item : cartManager.getCartItems()) {
                JSONObject itemObj = new JSONObject();
                itemObj.put("product_id", item.getProduct().getId());
                itemObj.put("quantity", item.getQuantity());
                cartItems.put(itemObj);
            }
            checkoutData.put("cart_items", cartItems);

            // Mostrar diálogo de confirmación
            new AlertDialog.Builder(this)
                    .setTitle("Confirmar Compra")
                    .setMessage("¿Deseas proceder con la compra por $" + String.format("%.2f", cartManager.getTotalPrice()) + "?")
                    .setPositiveButton("Confirmar", (dialog, which) -> {
                        performCheckout(checkoutData);
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();

        } catch (Exception e) {
            Toast.makeText(this, "Error al preparar datos de compra: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void performCheckout(JSONObject checkoutData) {
        ApiClient.getInstance(this).checkoutSimple(
                checkoutData,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            if (response.getBoolean("success")) {
                                // Limpiar carrito local
                                cartManager.clearCart();
                                cartAdapter.notifyDataSetChanged();
                                setupTotal();

                                Toast.makeText(CartActivity.this, "¡Compra realizada exitosamente!", Toast.LENGTH_LONG).show();

                                // ✅ Redirigir a ProductsActivity1 después de 2 segundos
                                new android.os.Handler().postDelayed(new Runnable() {
                                    @Override
                                    public void run() {
                                        Intent intent = new Intent(CartActivity.this, ProductsActivity1.class);
                                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                                        startActivity(intent);
                                        finish();
                                    }
                                }, 2000); // 2 segundos de espera para que el usuario vea el mensaje

                            } else {
                                String message = response.getString("message");
                                Toast.makeText(CartActivity.this, "Error: " + message, Toast.LENGTH_LONG).show();
                            }
                        } catch (Exception e) {
                            Toast.makeText(CartActivity.this, "Error al procesar respuesta: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        String errorMsg = "Error al procesar compra";
                        if (error != null && error.networkResponse != null) {
                            errorMsg += " (Código: " + error.networkResponse.statusCode + ")";
                        }
                        Toast.makeText(CartActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                    }
                }
        );
    }
}