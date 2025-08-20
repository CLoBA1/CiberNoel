package com.example.cibern.utils; // Ajusta el paquete si es necesario

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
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
import com.example.cibern.adapter.ProductGeneralAdapter; // Asegúrate de que este sea el nombre correcto
import com.example.cibern.model.Product;
import com.example.cibern.network.ApiClient;
import com.google.android.material.navigation.NavigationView;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class ProductAdapter1 extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private ActionBarDrawerToggle actionBarDrawerToggle;
    private RecyclerView recyclerViewProducts;
    private ProductGeneralAdapter productAdapter; // Adaptador específico para clientes
    private List<Product> productList;
    private TextView textViewEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products1); // Usamos el nuevo layout

        // Configurar Toolbar
        setSupportActionBar(findViewById(R.id.toolbar));

        setupNavigationDrawer();
        setupRecyclerView();
        loadProducts();
    }

    private void setupNavigationDrawer() {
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
                // Ajusta las opciones del menú según tus necesidades
                switch (item.getItemId()) {
                    case R.id.nav_home:
                        startActivity(new Intent(ProductAdapter1.this, MainActivity.class));
                        finish();
                        break;
                    case R.id.nav_login:
                        startActivity(new Intent(ProductAdapter1.this, LoginActivity.class));
                        break;
                    // Agrega más casos según tu menú
                }
                drawerLayout.closeDrawers();
                return true;
            }
        });
    }

    private void setupRecyclerView() {
        recyclerViewProducts = findViewById(R.id.recyclerViewProducts);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        productList = new ArrayList<>();
        // Usamos el nuevo adaptador
        productAdapter = new ProductGeneralAdapter(this, productList);
        // Puedes usar GridLayoutManager si prefieres una cuadrícula
        recyclerViewProducts.setLayoutManager(new GridLayoutManager(this, 1)); // 1 columna
        recyclerViewProducts.setAdapter(productAdapter);
    }

    private void loadProducts() {
        String url = ApiClient.getBaseUrl() + "get_products.php"; // Asegúrate de la URL correcta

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
                                // Añade más campos si los necesitas para mostrar en la tarjeta general

                                productList.add(product);
                            }
                            productAdapter.notifyDataSetChanged();

                            // Mostrar/ocultar mensaje vacío
                            if (productList.isEmpty()) {
                                textViewEmpty.setVisibility(android.view.View.VISIBLE);
                                recyclerViewProducts.setVisibility(android.view.View.GONE);
                            } else {
                                textViewEmpty.setVisibility(android.view.View.GONE);
                                recyclerViewProducts.setVisibility(android.view.View.VISIBLE);
                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(ProductAdapter1.this, "Error al procesar datos", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(ProductAdapter1.this, "Error al cargar productos: " + error.getMessage(), Toast.LENGTH_LONG).show();
                        // Mostrar mensaje vacío en caso de error también
                        textViewEmpty.setVisibility(android.view.View.VISIBLE);
                        recyclerViewProducts.setVisibility(android.view.View.GONE);
                    }
                }
        );

        ApiClient.getInstance(this).addToRequestQueue(jsonArrayRequest);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (actionBarDrawerToggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}