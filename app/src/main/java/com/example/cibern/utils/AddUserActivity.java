package com.example.cibern.utils;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.cibern.R;
import com.example.cibern.network.ApiClient;
import org.json.JSONException;
import org.json.JSONObject;

public class AddUserActivity extends AppCompatActivity {

    private static final String TAG = "AddUserActivity";
    private EditText editTextUsername, editTextEmail, editTextPassword;
    private Spinner spinnerRole;
    private Button buttonSave, buttonCancel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate iniciado");
        setContentView(R.layout.activity_add_user);

        initViews();
        setupClickListeners();

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Agregar Usuario");
        }

        Log.d(TAG, "onCreate finalizado");
    }

    private void initViews() {
        try {
            editTextUsername = findViewById(R.id.editTextAddUsername);
            editTextEmail = findViewById(R.id.editTextAddEmail);
            editTextPassword = findViewById(R.id.editTextAddPassword);
            spinnerRole = findViewById(R.id.spinnerAddRole);
            buttonSave = findViewById(R.id.buttonSaveUser);
            buttonCancel = findViewById(R.id.buttonCancelAdd);
            Log.d(TAG, "Vistas inicializadas correctamente");
        } catch (Exception e) {
            Log.e(TAG, "Error al inicializar vistas: " + e.getMessage(), e);
            Toast.makeText(this, "Error al cargar la pantalla", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupClickListeners() {
        if (buttonSave != null) {
            buttonSave.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "Botón Guardar presionado");
                    saveUser();
                }
            });
        }

        if (buttonCancel != null) {
            buttonCancel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "Botón Cancelar presionado");
                    finish();
                }
            });
        }
    }

    private boolean validateInput() {
        String username = editTextUsername.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        Log.d(TAG, "Validando input: username=" + username + ", email=" + email);

        if (username.isEmpty()) {
            editTextUsername.setError("Ingrese nombre de usuario");
            return false;
        }

        if (email.isEmpty()) {
            editTextEmail.setError("Ingrese email");
            return false;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            editTextEmail.setError("Email inválido");
            return false;
        }

        if (password.isEmpty()) {
            editTextPassword.setError("Ingrese contraseña");
            return false;
        }

        if (password.length() < 6) {
            editTextPassword.setError("La contraseña debe tener al menos 6 caracteres");
            return false;
        }

        return true;
    }

    private void saveUser() {
        if (!validateInput()) {
            Log.d(TAG, "Validación fallida");
            return;
        }

        String username = editTextUsername.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();
        String role = spinnerRole.getSelectedItem().toString();

        Log.d(TAG, "Guardando usuario: " + username + ", role: " + role);

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("username", username);
            jsonBody.put("email", email);
            jsonBody.put("password", password);
            jsonBody.put("role", role);

            String url = ApiClient.getBaseUrl() + "add_user.php";
            Log.d(TAG, "URL: " + url);

            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                    Request.Method.POST, url, jsonBody,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            try {
                                Log.d(TAG, "Respuesta recibida: " + response.toString());
                                boolean success = response.getBoolean("success");
                                if (success) {
                                    Toast.makeText(AddUserActivity.this, "Usuario agregado correctamente", Toast.LENGTH_SHORT).show();
                                    setResult(RESULT_OK);
                                    finish();
                                } else {
                                    String message = response.getString("message");
                                    Toast.makeText(AddUserActivity.this, message, Toast.LENGTH_LONG).show();
                                    Log.e(TAG, "Error del servidor: " + message);
                                }
                            } catch (JSONException e) {
                                Log.e(TAG, "Error al procesar JSON: " + e.getMessage(), e);
                                Toast.makeText(AddUserActivity.this, "Error en la respuesta: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Log.e(TAG, "Error de red: " + error.getMessage(), error);
                            Toast.makeText(AddUserActivity.this, "Error de conexión: " + error.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
            );

            // Agregar timeout
            jsonObjectRequest.setRetryPolicy(new com.android.volley.DefaultRetryPolicy(
                    10000, // 10 segundos de timeout
                    com.android.volley.DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    com.android.volley.DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
            ));

            ApiClient.getInstance(this).addToRequestQueue(jsonObjectRequest);
            Log.d(TAG, "Petición enviada");

        } catch (JSONException e) {
            Log.e(TAG, "Error al crear JSON: " + e.getMessage(), e);
            Toast.makeText(this, "Error al procesar datos: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}