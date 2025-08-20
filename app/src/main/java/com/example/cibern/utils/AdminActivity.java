package com.example.cibern.utils; // Ajusta el paquete si es necesario

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences; // Importante para manejar sesiones
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.cibern.R; // Asegúrate de la ruta correcta
import com.example.cibern.adapter.AdminProductAdapter; // Ajusta el paquete si es necesario
import com.example.cibern.model.Product; // Ajusta el paquete si es necesario
import com.example.cibern.network.ApiClient; // Ajusta el paquete si es necesario
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class AdminActivity extends AppCompatActivity {

    private static final String TAG = "AdminActivity";
    private static final int REQUEST_CODE_ADD_PRODUCT = 1001;
    private static final int REQUEST_CODE_EDIT_PRODUCT = 1002;
    private RecyclerView recyclerViewProducts;
    private AdminProductAdapter productAdapter;
    private List<Product> productList;
    private Button buttonAddProduct;
    private Button buttonManageUsers;
    // --- Variable para el botón de cierre de sesión ---
    private Button buttonLogout;
    // ----------------------------------------------------

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin); // Asegúrate de que este sea el layout correcto

        Log.d(TAG, "onCreate iniciado");
        initViews();
        setupRecyclerView();
        setupClickListeners();
        loadProducts();
    }

    private void initViews() {
        buttonAddProduct = findViewById(R.id.buttonAddProduct);
        buttonManageUsers = findViewById(R.id.buttonManageUsers);
        // --- Inicializa el botón de cierre de sesión ---
        buttonLogout = findViewById(R.id.buttonlogout);
        // -----------------------------------------------

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Panel de Administrador");
        }
    }

    private void setupClickListeners() {
        buttonAddProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, AddProductActivity.class);
                startActivityForResult(intent, REQUEST_CODE_ADD_PRODUCT);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }
        });

        buttonManageUsers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, UserManagementActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }
        });

        // --- Configura el listener para el botón de cierre de sesión ---
        if (buttonLogout != null) {
            buttonLogout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "Botón 'Cerrar Sesión' presionado");
                    performLogout();
                }
            });
        } else {
            Log.w(TAG, "Botón buttonlogout no encontrado en el layout");
        }
        // ----------------------------------------------------------------
    }

    private void setupRecyclerView() {
        recyclerViewProducts = findViewById(R.id.recyclerViewAdminProducts);
        productList = new ArrayList<>();
        productAdapter = new AdminProductAdapter(this, productList);
        recyclerViewProducts.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewProducts.setAdapter(productAdapter);

        productAdapter.setOnProductActionListener(new AdminProductAdapter.OnProductActionListener() {
            @Override
            public void onEditProduct(Product product) {
                Intent intent = new Intent(AdminActivity.this, EditProductActivity.class);
                intent.putExtra("product", product);
                startActivityForResult(intent, REQUEST_CODE_EDIT_PRODUCT);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }

            @Override
            public void onDeleteProduct(Product product) {
                new androidx.appcompat.app.AlertDialog.Builder(AdminActivity.this)
                        .setTitle("Confirmar Eliminación")
                        .setMessage("¿Estás seguro de que deseas eliminar el producto '" + product.getName() + "'?")
                        .setPositiveButton("Sí", (dialog, which) -> deleteProduct(product))
                        .setNegativeButton("Cancelar", null)
                        .show();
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
                        Log.d(TAG, "Respuesta de productos recibida, cantidad: " + response.length());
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
                            Log.d(TAG, "Lista de productos actualizada en el adaptador");
                        } catch (JSONException e) {
                            Log.e(TAG, "Error al procesar la respuesta JSON de productos", e);
                            Toast.makeText(AdminActivity.this, "Error al procesar los datos de productos", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e(TAG, "Error de red al cargar productos: " + error.getMessage(), error);
                        Toast.makeText(AdminActivity.this, "Error al cargar productos: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }
        );

        ApiClient.getInstance(this).addToRequestQueue(jsonArrayRequest);
    }

    private void deleteProduct(Product product) {
        try {
            Log.d(TAG, "Eliminando producto: " + product.getName() + " (ID: " + product.getId() + ")");

            JSONObject jsonBody = new JSONObject();
            jsonBody.put("id", product.getId());

            String url = ApiClient.getBaseUrl() + "delete_product.php";

            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                    Request.Method.POST, url, jsonBody,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            try {
                                boolean success = response.getBoolean("success");
                                if (success) {
                                    Toast.makeText(AdminActivity.this, "Producto eliminado correctamente", Toast.LENGTH_SHORT).show();
                                    loadProducts(); // Recargar la lista de productos
                                } else {
                                    String message = response.getString("message");
                                    Toast.makeText(AdminActivity.this, message, Toast.LENGTH_SHORT).show();
                                }
                            } catch (JSONException e) {
                                Log.e(TAG, "Error al procesar respuesta de eliminación: " + e.getMessage(), e);
                                Toast.makeText(AdminActivity.this, "Error en la respuesta del servidor", Toast.LENGTH_SHORT).show();
                            }
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Log.e(TAG, "Error de red al eliminar producto: " + error.getMessage(), error);
                            Toast.makeText(AdminActivity.this, "Error de conexión al eliminar: " + error.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
            );

            ApiClient.getInstance(this).addToRequestQueue(jsonObjectRequest);

        } catch (JSONException e) {
            Log.e(TAG, "Error al crear JSON para eliminar producto: " + e.getMessage(), e);
            Toast.makeText(this, "Error al preparar los datos para eliminar", Toast.LENGTH_SHORT).show();
        }
    }

    // --- Nuevo método para manejar el cierre de sesión ---
    /**
     * Método que realiza las acciones necesarias para cerrar la sesión del usuario.
     * Limpia los datos de sesión y redirige a MainActivity.
     */
    private void performLogout() {
        Log.d(TAG, "Iniciando cierre de sesión...");

        // --- Lógica para cerrar la sesión ---
        // 1. Limpiar datos de sesión almacenados en SharedPreferences.
        //    Asegúrate de usar el mismo nombre de archivo que usaste al guardar la sesión.
        //    Si usaste una clase SessionManager, llámala aquí.
        //
        // Ejemplo usando SharedPreferences directamente:
        // El nombre del archivo debe coincidir con el usado al guardar la sesión.
        // AJUSTA "UserSessionPrefs" AL NOMBRE QUE USASTE TU.
        SharedPreferences prefs = getSharedPreferences("UserSessionPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear(); // Elimina todas las preferencias guardadas para este archivo
        editor.apply(); // O usa commit() para una operación sincrónica
        Log.d(TAG, "Datos de sesión limpiados de SharedPreferences");

        // 2. (Opcional) Si usaste una clase como SessionManager:
        // SessionManager sessionManager = new SessionManager(this);
        // sessionManager.logoutUser();

        // 3. Mostrar mensaje al usuario indicando que la sesión se cerró
        Toast.makeText(this, "Sesión cerrada exitosamente.", Toast.LENGTH_SHORT).show();

        // 4. Redirigir al usuario a la pantalla principal (MainActivity)
        Intent intent = new Intent(AdminActivity.this, MainActivity.class);
        // Flags para limpiar la pila de actividades y evitar volver con "Atrás"
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);

        // 5. Cerrar AdminActivity para que no quede en la pila
        finish();
        Log.d(TAG, "Redirigido a MainActivity y AdminActivity finalizada.");
    }
    // -------------------------------------------------------

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d(TAG, "onActivityResult: requestCode=" + requestCode + ", resultCode=" + resultCode);
        if (requestCode == REQUEST_CODE_ADD_PRODUCT || requestCode == REQUEST_CODE_EDIT_PRODUCT) {
            if (resultCode == Activity.RESULT_OK) {
                Log.d(TAG, "Operación en producto exitosa (RESULT_OK), recargando lista...");
                loadProducts();
                Toast.makeText(this, "Lista de productos actualizada", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // loadProducts(); // Descomenta si quieres recargar cada vez que se reanuda la actividad
    }
}