package com.example.cibern.utils;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.bumptech.glide.Glide;
import com.example.cibern.R;
import com.example.cibern.model.Product;
import com.example.cibern.network.ApiClient;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class EditProductActivity extends AppCompatActivity {

    private static final String TAG = "EditProductActivity";
    private EditText editTextProductName, editTextProductDescription, editTextProductPrice, editTextProductStock;
    private Button buttonSaveProduct, buttonDeleteProduct;
    private ImageView imageViewProduct;
    private Product product;
    private Uri imageUri; // Almacena la URI de la imagen seleccionada

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_product);

        Log.d(TAG, "onCreate iniciado");
        initViews();
        setupClickListeners();

        // Obtener el producto enviado desde AdminActivity
        product = (Product) getIntent().getSerializableExtra("product");

        if (product != null) {
            Log.d(TAG, "Producto recibido: " + product.getName() + " (ID: " + product.getId() + ")");
            editTextProductName.setText(product.getName());
            editTextProductDescription.setText(product.getDescription());
            editTextProductPrice.setText(String.valueOf(product.getPrice()));
            editTextProductStock.setText(String.valueOf(product.getStock()));

            // Mostrar la imagen actual
            Glide.with(this)
                    .load(ApiClient.getBaseUrl() + product.getImageUrl())
                    .placeholder(R.drawable.ic_image_placeholder)
                    .error(R.drawable.ic_image_error)
                    .into(imageViewProduct);
        } else {
            Log.w(TAG, "No se recibió ningún producto en el Intent");
            Toast.makeText(this, "Error: Producto no encontrado", Toast.LENGTH_SHORT).show();
            finish(); // Cierra la actividad si no hay producto
        }
    }

    private void initViews() {
        editTextProductName = findViewById(R.id.editTextProductName);
        editTextProductDescription = findViewById(R.id.editTextProductDescription);
        editTextProductPrice = findViewById(R.id.editTextProductPrice);
        editTextProductStock = findViewById(R.id.editTextProductStock);
        buttonSaveProduct = findViewById(R.id.buttonSaveProduct);
        buttonDeleteProduct = findViewById(R.id.buttonDeleteProduct);
        imageViewProduct = findViewById(R.id.imageViewProduct);
        // Asegúrate de que el botón de seleccionar imagen también esté en el layout
        // findViewById(R.id.buttonSelectImage); // Si lo necesitas para referencia futura
    }

    private void setupClickListeners() {
        buttonSaveProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "Botón Guardar presionado");
                updateProduct();
            }
        });

        buttonDeleteProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "Botón Eliminar presionado");
                // Mostrar diálogo de confirmación antes de eliminar
                new androidx.appcompat.app.AlertDialog.Builder(EditProductActivity.this)
                        .setTitle("Confirmar Eliminación")
                        .setMessage("¿Estás seguro de que deseas eliminar el producto '" + product.getName() + "'?")
                        .setPositiveButton("Sí", (dialog, which) -> {
                            Log.d(TAG, "Confirmación de eliminación aceptada por el usuario");
                            deleteProduct();
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
            }
        });

        // Listener para el botón de seleccionar imagen (asegúrate de que exista en el layout)
        View selectImageButton = findViewById(R.id.buttonSelectImage);
        if (selectImageButton != null) {
            selectImageButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "Botón Seleccionar Imagen presionado");
                    selectImage();
                }
            });
        } else {
            Log.w(TAG, "Botón buttonSelectImage no encontrado en el layout");
        }
    }

    private void selectImage() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, 1);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d(TAG, "onActivityResult: requestCode=" + requestCode + ", resultCode=" + resultCode);
        if (requestCode == 1 && resultCode == Activity.RESULT_OK && data != null) {
            imageUri = data.getData();
            Log.d(TAG, "Imagen seleccionada: " + imageUri.toString());
            try {
                imageViewProduct.setImageURI(imageUri);
                Toast.makeText(this, "Imagen seleccionada", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Log.e(TAG, "Error al cargar la imagen seleccionada", e);
                Toast.makeText(this, "Error al cargar la imagen", Toast.LENGTH_SHORT).show();
            }
        }
        // Manejar caso de cancelación o error si es necesario
        // else if (resultCode == Activity.RESULT_CANCELED) { ... }
    }

    private void updateProduct() {
        Log.d(TAG, "Iniciando actualización de producto...");
        String name = editTextProductName.getText().toString().trim();
        String description = editTextProductDescription.getText().toString().trim();
        String priceStr = editTextProductPrice.getText().toString().trim();
        String stockStr = editTextProductStock.getText().toString().trim();

        if (name.isEmpty()) {
            editTextProductName.setError("Ingrese nombre del producto");
            editTextProductName.requestFocus();
            Log.w(TAG, "Validación fallida: Nombre del producto vacío");
            return;
        }
        if (priceStr.isEmpty()) {
            editTextProductPrice.setError("Ingrese precio");
            editTextProductPrice.requestFocus();
            Log.w(TAG, "Validación fallida: Precio vacío");
            return;
        }
        if (stockStr.isEmpty()) {
            editTextProductStock.setError("Ingrese stock");
            editTextProductStock.requestFocus();
            Log.w(TAG, "Validación fallida: Stock vacío");
            return;
        }

        double price;
        int stock;
        try {
            price = Double.parseDouble(priceStr);
            stock = Integer.parseInt(stockStr);
            Log.d(TAG, "Datos validados: Nombre=" + name + ", Precio=" + price + ", Stock=" + stock);
        } catch (NumberFormatException e) {
            Log.e(TAG, "Error de formato de número al validar datos", e);
            Toast.makeText(this, "Precio o stock inválido", Toast.LENGTH_SHORT).show();
            return;
        }

        // Convertir la imagen a Base64 si se seleccionó una nueva imagen
        String imageUrlBase64 = "";
        if (imageUri != null) {
            try {
                Log.d(TAG, "Convirtiendo imagen seleccionada a Base64...");
                byte[] imageData = getBytesFromUri(imageUri);
                imageUrlBase64 = Base64.encodeToString(imageData, Base64.DEFAULT);
                Log.d(TAG, "Imagen convertida a Base64 exitosamente (tamaño: " + imageData.length + " bytes)");
            } catch (IOException e) {
                Log.e(TAG, "Error al procesar la imagen seleccionada", e);
                Toast.makeText(this, "Error al procesar la imagen", Toast.LENGTH_SHORT).show();
                return;
            }
        } else {
            Log.d(TAG, "No se seleccionó una nueva imagen, se mantendrá la existente.");
        }

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("id", product.getId());
            jsonBody.put("name", name);
            jsonBody.put("description", description);
            jsonBody.put("price", price);
            jsonBody.put("stock", stock);
            // Siempre enviar el campo, incluso si está vacío (significa mantener la imagen actual)
            jsonBody.put("image_base64", imageUrlBase64);

            String url = ApiClient.getBaseUrl() + "update_product.php";
            Log.d(TAG, "Enviando solicitud PUT/POST a: " + url);

            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                    Request.Method.POST, url, jsonBody, // Usualmente es POST para actualizaciones
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            Log.d(TAG, "Respuesta de actualización recibida: " + response.toString());
                            try {
                                boolean success = response.getBoolean("success");
                                if (success) {
                                    String message = response.optString("message", "Producto actualizado correctamente");
                                    Toast.makeText(EditProductActivity.this, message, Toast.LENGTH_SHORT).show();
                                    Log.i(TAG, "Producto actualizado exitosamente: " + name);
                                    // --- Línea clave añadida ---
                                    // Establece el resultado como OK antes de finalizar
                                    setResult(Activity.RESULT_OK);
                                    // --------------------------
                                    finish(); // Cierra EditProductActivity
                                } else {
                                    String message = response.getString("message");
                                    Log.w(TAG, "Error del servidor al actualizar: " + message);
                                    Toast.makeText(EditProductActivity.this, message, Toast.LENGTH_SHORT).show();
                                }
                            } catch (JSONException e) {
                                Log.e(TAG, "Error al procesar la respuesta JSON de actualización", e);
                                Toast.makeText(EditProductActivity.this, "Error en la respuesta del servidor", Toast.LENGTH_SHORT).show();
                            }
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Log.e(TAG, "Error de red al actualizar producto: " + error.getMessage(), error);
                            Toast.makeText(EditProductActivity.this, "Error de conexión: " + error.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
            );

            ApiClient.getInstance(this).addToRequestQueue(jsonObjectRequest);

        } catch (JSONException e) {
            Log.e(TAG, "Error al crear JSON para actualizar producto", e);
            Toast.makeText(this, "Error al preparar los datos", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteProduct() {
        Log.d(TAG, "Iniciando eliminación de producto: " + product.getName() + " (ID: " + product.getId() + ")");
        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("id", product.getId());

            String url = ApiClient.getBaseUrl() + "delete_product.php";
            Log.d(TAG, "Enviando solicitud DELETE a: " + url);

            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                    Request.Method.POST, url, jsonBody, // Usualmente es POST para eliminaciones
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            Log.d(TAG, "Respuesta de eliminación recibida: " + response.toString());
                            try {
                                boolean success = response.getBoolean("success");
                                if (success) {
                                    String message = response.optString("message", "Producto eliminado correctamente");
                                    Toast.makeText(EditProductActivity.this, message, Toast.LENGTH_SHORT).show();
                                    Log.i(TAG, "Producto eliminado exitosamente: " + product.getName());
                                    // --- Línea clave añadida ---
                                    // Establece el resultado como OK antes de finalizar
                                    setResult(Activity.RESULT_OK);
                                    // --------------------------
                                    finish(); // Cierra EditProductActivity
                                } else {
                                    String message = response.getString("message");
                                    Log.w(TAG, "Error del servidor al eliminar: " + message);
                                    Toast.makeText(EditProductActivity.this, message, Toast.LENGTH_SHORT).show();
                                }
                            } catch (JSONException e) {
                                Log.e(TAG, "Error al procesar la respuesta JSON de eliminación", e);
                                Toast.makeText(EditProductActivity.this, "Error en la respuesta del servidor", Toast.LENGTH_SHORT).show();
                            }
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Log.e(TAG, "Error de red al eliminar producto: " + error.getMessage(), error);
                            Toast.makeText(EditProductActivity.this, "Error de conexión al eliminar: " + error.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
            );

            ApiClient.getInstance(this).addToRequestQueue(jsonObjectRequest);

        } catch (JSONException e) {
            Log.e(TAG, "Error al crear JSON para eliminar producto", e);
            Toast.makeText(this, "Error al preparar los datos para eliminar", Toast.LENGTH_SHORT).show();
        }
    }

    private byte[] getBytesFromUri(Uri uri) throws IOException {
        Log.d(TAG, "Leyendo bytes desde URI: " + uri.toString());
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        getContentResolver().openInputStream(uri).transferTo(baos);
        byte[] bytes = baos.toByteArray();
        Log.d(TAG, "Bytes leídos exitosamente: " + bytes.length + " bytes");
        return bytes;
    }
}