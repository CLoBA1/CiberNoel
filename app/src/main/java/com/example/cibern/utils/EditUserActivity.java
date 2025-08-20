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
import com.example.cibern.model.User;
import com.example.cibern.network.ApiClient;
import org.json.JSONException;
import org.json.JSONObject;

public class EditUserActivity extends AppCompatActivity {

    private static final String TAG = "EditUserActivity";
    private EditText editTextUsername, editTextEmail, editTextPassword;
    private Spinner spinnerRole;
    private Button buttonSave, buttonCancel;
    private User user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_user);

        Log.d(TAG, "onCreate iniciado");

        // Obtener el usuario del intent
        user = (User) getIntent().getSerializableExtra("user");

        if (user == null) {
            Log.e(TAG, "Usuario no encontrado en el intent");
            Toast.makeText(this, "Error: Usuario no encontrado", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        fillUserData();
        setupClickListeners();

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Editar Usuario");
        }

        Log.d(TAG, "onCreate finalizado");
    }

    private void initViews() {
        try {
            editTextUsername = findViewById(R.id.editTextEditUsername);
            editTextEmail = findViewById(R.id.editTextEditEmail);
            editTextPassword = findViewById(R.id.editTextEditPassword);
            spinnerRole = findViewById(R.id.spinnerEditRole);
            buttonSave = findViewById(R.id.buttonUpdateUser);
            buttonCancel = findViewById(R.id.buttonCancelEdit);
            Log.d(TAG, "Vistas inicializadas correctamente");
        } catch (Exception e) {
            Log.e(TAG, "Error al inicializar vistas: " + e.getMessage(), e);
            Toast.makeText(this, "Error al cargar la pantalla", Toast.LENGTH_SHORT).show();
        }
    }

    private void fillUserData() {
        if (user != null) {
            editTextUsername.setText(user.getUsername());
            editTextEmail.setText(user.getEmail());

            // Seleccionar el rol en el spinner
            String[] roles = {"admin", "user"};
            for (int i = 0; i < roles.length; i++) {
                if (roles[i].equals(user.getRole())) {
                    spinnerRole.setSelection(i);
                    break;
                }
            }
            Log.d(TAG, "Datos de usuario cargados: " + user.getUsername());
        }
    }

    private void setupClickListeners() {
        if (buttonSave != null) {
            buttonSave.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "Botón Guardar presionado");
                    updateUser();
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

        return true;
    }

    private void updateUser() {
        if (!validateInput()) {
            Log.d(TAG, "Validación fallida");
            return;
        }

        String username = editTextUsername.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();
        String role = spinnerRole.getSelectedItem().toString();

        Log.d(TAG, "Actualizando usuario: " + username + ", role: " + role);

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("id", user.getId());
            jsonBody.put("username", username);
            jsonBody.put("email", email);
            jsonBody.put("role", role);

            // Solo enviar contraseña si se ingresó una nueva
            if (!password.isEmpty()) {
                jsonBody.put("password", password);
            }

            String url = ApiClient.getBaseUrl() + "update_user.php";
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
                                    Toast.makeText(EditUserActivity.this, "Usuario actualizado correctamente", Toast.LENGTH_SHORT).show();
                                    setResult(RESULT_OK);
                                    finish();
                                } else {
                                    String message = response.getString("message");
                                    Toast.makeText(EditUserActivity.this, message, Toast.LENGTH_LONG).show();
                                    Log.e(TAG, "Error del servidor: " + message);
                                }
                            } catch (JSONException e) {
                                Log.e(TAG, "Error al procesar JSON: " + e.getMessage(), e);
                                Toast.makeText(EditUserActivity.this, "Error en la respuesta: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Log.e(TAG, "Error de red: " + error.getMessage(), error);
                            Toast.makeText(EditUserActivity.this, "Error de conexión: " + error.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
            );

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