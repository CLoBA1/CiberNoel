package com.example.cibern.utils;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.cibern.R;
import com.example.cibern.network.ApiClient;
import org.json.JSONException;
import org.json.JSONObject;

// Asegúrate de tener estas importaciones
import com.example.cibern.utils.AdminActivity;
import com.example.cibern.utils.ProductsActivity2;

public class LoginActivity extends AppCompatActivity {
    private EditText editTextUsername;
    private EditText editTextPassword;
    private Button buttonLogin;
    private Toolbar toolbar;
    private static final String TAG = "LoginActivity"; // Para logs

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        Log.d(TAG, "onCreate iniciado");
        initViews();
        setupToolbar();
        setupClickListeners();
    }

    private void initViews() {
        try {
            editTextUsername = findViewById(R.id.editTextUsername);
            editTextPassword = findViewById(R.id.editTextPassword);
            buttonLogin = findViewById(R.id.buttonLogin);
            toolbar = findViewById(R.id.toolbar);
            Log.d(TAG, "Vistas inicializadas correctamente");
        } catch (Exception e) {
            Log.e(TAG, "Error al inicializar vistas: " + e.getMessage());
        }
    }

    private void setupToolbar() {
        try {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setDisplayShowTitleEnabled(false);
            }
            Log.d(TAG, "Toolbar configurado");
        } catch (Exception e) {
            Log.e(TAG, "Error al configurar toolbar: " + e.getMessage());
        }
    }

    private void setupClickListeners() {
        try {
            buttonLogin.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "Botón login presionado");
                    String username = editTextUsername.getText().toString().trim();
                    String password = editTextPassword.getText().toString().trim();

                    if (validateInput(username, password)) {
                        authenticateUser(username, password);
                    }
                }
            });
            Log.d(TAG, "Listeners configurados");
        } catch (Exception e) {
            Log.e(TAG, "Error al configurar listeners: " + e.getMessage());
        }
    }

    private boolean validateInput(String username, String password) {
        try {
            if (username.isEmpty()) {
                editTextUsername.setError("Ingrese nombre de usuario");
                return false;
            }
            if (password.isEmpty()) {
                editTextPassword.setError("Ingrese contraseña");
                return false;
            }
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error en validación: " + e.getMessage());
            return false;
        }
    }

    private void authenticateUser(String username, String password) {
        try {
            Log.d(TAG, "Iniciando autenticación para: " + username);

            JSONObject jsonBody = new JSONObject();
            jsonBody.put("username", username);
            jsonBody.put("password", password);

            String url = ApiClient.getBaseUrl() + "login.php";
            Log.d(TAG, "URL de login: " + url);

            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                    Request.Method.POST, url, jsonBody,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            try {
                                Log.d(TAG, "Respuesta recibida: " + response.toString());
                                boolean success = response.getBoolean("success");
                                if (success) {
                                    JSONObject userJson = response.getJSONObject("user");
                                    int userId = userJson.getInt("id");
                                    String username = userJson.getString("username");
                                    String role = userJson.getString("role");

                                    Log.d(TAG, "Usuario autenticado - ID: " + userId + ", Role: " + role);

                                    // Guardar sesión
                                    SessionManager sessionManager = new SessionManager(LoginActivity.this);
                                    sessionManager.createLoginSession(userId, username);

                                    // Redirigir según el rol
                                    if ("admin".equals(role)) {
                                        Log.d(TAG, "Redirigiendo a AdminActivity");
                                        Intent intent = new Intent(LoginActivity.this, AdminActivity.class);
                                        startActivity(intent);
                                        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                                    } else {
                                        Log.d(TAG, "Redirigiendo a ProductsActivity2");
                                        Intent intent = new Intent(LoginActivity.this, ProductsActivity2.class);
                                        startActivity(intent);
                                        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                                    }
                                    finish();
                                } else {
                                    String message = response.getString("message");
                                    Log.w(TAG, "Login fallido: " + message);
                                    Toast.makeText(LoginActivity.this, message, Toast.LENGTH_SHORT).show();
                                }
                            } catch (JSONException e) {
                                Log.e(TAG, "Error al procesar respuesta JSON: " + e.getMessage());
                                Toast.makeText(LoginActivity.this, "Error en la respuesta del servidor", Toast.LENGTH_SHORT).show();
                            }
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Log.e(TAG, "Error de red: " + error.getMessage(), error);
                            String errorMsg = "Error de conexión";
                            if (error.getMessage() != null) {
                                errorMsg += ": " + error.getMessage();
                            }
                            Toast.makeText(LoginActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                        }
                    }
            );

            ApiClient.getInstance(this).addToRequestQueue(jsonObjectRequest);

        } catch (JSONException e) {
            Log.e(TAG, "Error al preparar datos JSON: " + e.getMessage());
            Toast.makeText(this, "Error al preparar datos de login", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e(TAG, "Error general en autenticación: " + e.getMessage(), e);
            Toast.makeText(this, "Error inesperado: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    public void onForgotPasswordClick(View view) {
        Toast.makeText(this, "Función de recuperación de contraseña próximamente", Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}