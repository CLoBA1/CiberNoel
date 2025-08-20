package com.example.cibern.utils;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.example.cibern.R;
import com.example.cibern.adapter.ProductAdapter;
import com.example.cibern.model.Product;
import com.example.cibern.network.ApiClient;
import com.example.cibern.utils.CartManager;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class UserActivity extends AppCompatActivity {

    private RecyclerView recyclerViewProducts;
    private ProductAdapter productAdapter;
    private List<Product> productList;
    private TextView textViewWelcome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);

        initViews();
        setupRecyclerView();
        loadProducts();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_user, menu);
        // Actualizar el contador del carrito
        MenuItem cartItem = menu.findItem(R.id.action_cart);
        updateCartIcon(cartItem);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case R.id.action_cart:
                Intent intent = new Intent(this, CartActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                return true;
            case android.R.id.home:
                finish();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Actualizar el ícono del carrito cuando se regresa a esta actividad
        invalidateOptionsMenu();
    }

    private void updateCartIcon(MenuItem cartItem) {
        int cartCount = CartManager.getInstance().getTotalItems();
        if (cartCount > 0) {
            cartItem.setTitle("Carrito (" + cartCount + ")");
        } else {
            cartItem.setTitle("Carrito");
        }
    }

    private void initViews() {
        textViewWelcome = findViewById(R.id.textViewWelcome);
        textViewWelcome.setText("¡Bienvenido a Ciber NOEL!");

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Panel de Usuario");
        }
    }

    private void setupRecyclerView() {
        recyclerViewProducts = findViewById(R.id.recyclerViewUserProducts);
        productList = new ArrayList<>();
        productAdapter = new ProductAdapter(this, productList);
        recyclerViewProducts.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewProducts.setAdapter(productAdapter);

        // Configurar click en productos para agregar al carrito
        productAdapter.setOnProductClickListener(new ProductAdapter.OnProductClickListener() {
            @Override
            public void onProductClick(Product product) {
                CartManager.getInstance().addToCart(product);
                Toast.makeText(UserActivity.this, product.getName() + " agregado al carrito", Toast.LENGTH_SHORT).show();
                invalidateOptionsMenu(); // Actualizar el ícono del carrito
            }
        });
    }

    private void loadProducts() {
        String url = ApiClient.getBaseUrl() + "get_products.php";

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        productList.clear();
                        try {
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject productJson = response.getJSONObject(i);
                                Product product = new Product();
                                product.setId(productJson.getInt("id"));
                                product.setName(productJson.getString("name"));
                                product.setDescription(productJson.getString("description"));
                                product.setPrice(productJson.getDouble("price"));
                                product.setStock(productJson.getInt("stock"));
                                product.setImageUrl(productJson.getString("image_url"));

                                productList.add(product);
                            }
                            productAdapter.notifyDataSetChanged();
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(UserActivity.this, "Error al cargar productos", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        ApiClient.getInstance(this).addToRequestQueue(jsonArrayRequest);
    }
}