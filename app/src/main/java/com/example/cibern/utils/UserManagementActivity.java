package com.example.cibern.utils;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.cibern.R;
import com.example.cibern.adapter.UserAdapter;
import com.example.cibern.model.User;
import com.example.cibern.network.ApiClient;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class UserManagementActivity extends AppCompatActivity implements UserAdapter.OnUserActionListener {

    private static final String TAG = "UserManagement";
    private static final int ADD_USER_REQUEST = 100;
    private RecyclerView recyclerViewUsers;
    private UserAdapter userAdapter;
    private List<User> userList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_management);

        Log.d(TAG, "onCreate iniciado");
        initViews();
        setupRecyclerView();
        setupClickListeners();
        loadUsers();
    }

    private void initViews() {
        recyclerViewUsers = findViewById(R.id.recyclerViewUsers);
        Button buttonAddUser = findViewById(R.id.buttonAddUser);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Gestión de Usuarios");
        }
    }

    private void setupRecyclerView() {
        userList = new ArrayList<>();
        userAdapter = new UserAdapter(this, userList);
        recyclerViewUsers.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewUsers.setAdapter(userAdapter);

        // Configurar listener para acciones de usuarios
        userAdapter.setOnUserActionListener(this);
        Log.d(TAG, "RecyclerView configurado");
    }

    private void setupClickListeners() {
        Button buttonAddUser = findViewById(R.id.buttonAddUser);
        buttonAddUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "Botón Agregar Usuario presionado");
                try {
                    Intent intent = new Intent(UserManagementActivity.this, AddUserActivity.class);
                    startActivityForResult(intent, ADD_USER_REQUEST);
                    Log.d(TAG, "Intent para AddUserActivity enviado");
                } catch (Exception e) {
                    Log.e(TAG, "Error al iniciar AddUserActivity: " + e.getMessage(), e);
                    Toast.makeText(UserManagementActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void loadUsers() {
        try {
            String url = ApiClient.getBaseUrl() + "get_users.php";
            Log.d(TAG, "Cargando usuarios desde: " + url);

            JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                    Request.Method.GET, url, null,
                    new Response.Listener<JSONArray>() {
                        @Override
                        public void onResponse(JSONArray response) {
                            try {
                                Log.d(TAG, "Respuesta recibida, usuarios: " + response.length());
                                userList.clear();

                                for (int i = 0; i < response.length(); i++) {
                                    JSONObject userJson = response.getJSONObject(i);
                                    User user = new User();
                                    user.setId(userJson.getInt("id"));
                                    user.setUsername(userJson.getString("username"));
                                    user.setRole(userJson.getString("role"));
                                    user.setEmail(userJson.getString("email"));

                                    userList.add(user);
                                }

                                userAdapter.notifyDataSetChanged();
                                Log.d(TAG, "Usuarios actualizados: " + userList.size());

                            } catch (JSONException e) {
                                Log.e(TAG, "Error al procesar JSON: " + e.getMessage(), e);
                                Toast.makeText(UserManagementActivity.this, "Error al procesar datos", Toast.LENGTH_SHORT).show();
                            }
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Log.e(TAG, "Error de red: " + error.getMessage(), error);
                            Toast.makeText(UserManagementActivity.this, "Error de conexión: " + error.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
            );

            ApiClient.getInstance(this).addToRequestQueue(jsonArrayRequest);

        } catch (Exception e) {
            Log.e(TAG, "Error general al cargar usuarios: " + e.getMessage(), e);
            Toast.makeText(this, "Error al cargar usuarios: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    // Implementar métodos del listener
    @Override
    public void onEditUser(User user) {
        Log.d(TAG, "Editar usuario: " + user.getUsername());
        try {
            Intent intent = new Intent(this, EditUserActivity.class);
            intent.putExtra("user", user);
            startActivity(intent);
            Log.d(TAG, "Intent para EditUserActivity enviado");
        } catch (Exception e) {
            Log.e(TAG, "Error al iniciar EditUserActivity: " + e.getMessage(), e);
            Toast.makeText(this, "Error al editar usuario: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDeleteUser(User user) {
        Log.d(TAG, "Eliminar usuario: " + user.getUsername());

        // No permitir eliminar al usuario admin principal
        if (user.getId() == 1) {
            Toast.makeText(this, "No se puede eliminar el usuario administrador principal", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Confirmar Eliminación")
                .setMessage("¿Estás seguro de que deseas eliminar al usuario '" + user.getUsername() + "'?")
                .setPositiveButton("Sí", (dialog, which) -> deleteUser(user))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void deleteUser(User user) {
        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("id", user.getId());

            String url = ApiClient.getBaseUrl() + "delete_user.php";

            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                    Request.Method.POST, url, jsonBody,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            try {
                                boolean success = response.getBoolean("success");
                                if (success) {
                                    Toast.makeText(UserManagementActivity.this, "Usuario eliminado correctamente", Toast.LENGTH_SHORT).show();
                                    loadUsers(); // Recargar la lista de usuarios
                                } else {
                                    String message = response.getString("message");
                                    Toast.makeText(UserManagementActivity.this, message, Toast.LENGTH_SHORT).show();
                                }
                            } catch (JSONException e) {
                                Toast.makeText(UserManagementActivity.this, "Error en la respuesta", Toast.LENGTH_SHORT).show();
                            }
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Toast.makeText(UserManagementActivity.this, "Error de conexión: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
            );

            ApiClient.getInstance(this).addToRequestQueue(jsonObjectRequest);

        } catch (JSONException e) {
            Log.e(TAG, "Error al crear JSON para eliminar: " + e.getMessage(), e);
            Toast.makeText(this, "Error al procesar datos: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d(TAG, "onActivityResult: requestCode=" + requestCode + ", resultCode=" + resultCode);
        if (requestCode == ADD_USER_REQUEST && resultCode == RESULT_OK) {
            Log.d(TAG, "Resultado de AddUserActivity, recargando usuarios");
            loadUsers(); // Recargar la lista de usuarios
        }
    }
}