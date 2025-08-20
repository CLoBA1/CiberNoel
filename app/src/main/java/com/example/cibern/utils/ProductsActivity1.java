// ProductsActivity1.java (versión con manejo de errores)
package com.example.cibern.utils;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.example.cibern.R;
import com.example.cibern.adapter.ProductGeneralAdapter;
import com.example.cibern.model.Product;
import com.example.cibern.network.ApiClient;
import com.example.cibern.utils.CartActivity;
import com.example.cibern.utils.LoginActivity;
import com.example.cibern.utils.SessionManager;
import com.google.android.material.navigation.NavigationView;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class ProductsActivity1 extends AppCompatActivity {
    private static final String TAG = "ProductsActivity1";
    private DrawerLayout drawerLayout;
    private ActionBarDrawerToggle actionBarDrawerToggle;
    private RecyclerView recyclerViewProducts;
    private ProductGeneralAdapter productAdapter;
    private List<Product> productList;
    private TextView textViewEmpty;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate iniciado");

        try {
            setContentView(R.layout.activity_products1);
            Log.d(TAG, "Layout cargado");

            // Inicializar SessionManager
            sessionManager = new SessionManager(this);
            Log.d(TAG, "SessionManager inicializado");

            // Configurar Toolbar
            setSupportActionBar(findViewById(R.id.toolbar));
            Log.d(TAG, "Toolbar configurado");

            setupNavigationDrawer();
            setupRecyclerView();
            loadProducts();

            Log.d(TAG, "onCreate completado");

        } catch (Exception e) {
            Log.e(TAG, "Error en onCreate: " + e.getMessage(), e);
            Toast.makeText(this, "Error al iniciar: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void setupNavigationDrawer() {
        try {
            drawerLayout = findViewById(R.id.drawer_layout);
            actionBarDrawerToggle = new ActionBarDrawerToggle(
                    this, drawerLayout, R.string.nav_open, R.string.nav_close
            );
            drawerLayout.addDrawerListener(actionBarDrawerToggle);
            actionBarDrawerToggle.syncState();

            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            }

            NavigationView navigationView = findViewById(R.id.nav_view);
            navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
                @Override
                public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                    try {
                        switch (item.getItemId()) {
                            case R.id.nav_home:
                                startActivity(new Intent(ProductsActivity1.this, MainActivity.class));
                                finish();
                                break;
                            case R.id.nav_login:
                                startActivity(new Intent(ProductsActivity1.this, LoginActivity.class));
                                break;
                        }
                        drawerLayout.closeDrawers();
                        return true;
                    } catch (Exception e) {
                        Log.e(TAG, "Error en navegación: " + e.getMessage());
                        return false;
                    }
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error en setupNavigationDrawer: " + e.getMessage());
        }
    }

    private void setupRecyclerView() {
        try {
            recyclerViewProducts = findViewById(R.id.recyclerViewProducts);
            textViewEmpty = findViewById(R.id.textViewEmpty);
            productList = new ArrayList<>();
            productAdapter = new ProductGeneralAdapter(this, productList);
            recyclerViewProducts.setLayoutManager(new GridLayoutManager(this, 1));
            recyclerViewProducts.setAdapter(productAdapter);
            Log.d(TAG, "RecyclerView configurado");
        } catch (Exception e) {
            Log.e(TAG, "Error en setupRecyclerView: " + e.getMessage());
        }
    }

    private void loadProducts() {
        try {
            String url = ApiClient.getBaseUrl() + "get_products.php";

            JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                    Request.Method.GET, url, null,
                    new Response.Listener<JSONArray>() {
                        @Override
                        public void onResponse(JSONArray response) {
                            try {
                                productList.clear();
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

                                if (productList.isEmpty()) {
                                    textViewEmpty.setVisibility(View.VISIBLE);
                                    recyclerViewProducts.setVisibility(View.GONE);
                                } else {
                                    textViewEmpty.setVisibility(View.GONE);
                                    recyclerViewProducts.setVisibility(View.VISIBLE);
                                }
                            } catch (JSONException e) {
                                Log.e(TAG, "Error al procesar datos: " + e.getMessage());
                                Toast.makeText(ProductsActivity1.this, "Error al procesar datos", Toast.LENGTH_SHORT).show();
                            }
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Log.e(TAG, "Error al cargar productos: " + error.getMessage());
                            Toast.makeText(ProductsActivity1.this, "Error al cargar productos: " + error.getMessage(), Toast.LENGTH_LONG).show();
                            textViewEmpty.setVisibility(View.VISIBLE);
                            recyclerViewProducts.setVisibility(View.GONE);
                        }
                    }
            );

            ApiClient.getInstance(this).addToRequestQueue(jsonArrayRequest);
        } catch (Exception e) {
            Log.e(TAG, "Error en loadProducts: " + e.getMessage());
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (actionBarDrawerToggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}