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
import com.example.cibern.R;
import com.example.cibern.network.ApiClient;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class AddProductActivity extends AppCompatActivity {

    private static final String TAG = "AddProductActivity";
    private EditText editTextProductName, editTextProductDescription, editTextProductPrice, editTextProductStock;
    private Button buttonSelectImage, buttonSaveProduct, buttonCancelProduct;
    private ImageView imageViewPreview;
    private Uri imageUri; // Almacena la URI de la imagen seleccionada

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product); // Asegúrate de que este sea el layout correcto

        Log.d(TAG, "onCreate iniciado");
        initViews();
        setupClickListeners();
    }

    private void initViews() {
        editTextProductName = findViewById(R.id.editTextProductName);
        editTextProductDescription = findViewById(R.id.editTextProductDescription);
        editTextProductPrice = findViewById(R.id.editTextProductPrice);
        editTextProductStock = findViewById(R.id.editTextProductStock);
        buttonSelectImage = findViewById(R.id.buttonSelectImage);
        buttonSaveProduct = findViewById(R.id.buttonSaveProduct);
        buttonCancelProduct = findViewById(R.id.buttonCancelProduct);
        imageViewPreview = findViewById(R.id.imageViewPreview);
    }

    private void setupClickListeners() {
        buttonSelectImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectImage();
            }
        });

        buttonSaveProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveProduct();
            }
        });

        buttonCancelProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Establecer resultado cancelado si es necesario o simplemente finalizar
                // setResult(Activity.RESULT_CANCELED); // Opcional
                finish();
            }
        });
    }

    private void selectImage() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, 1);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == Activity.RESULT_OK && data != null) {
            imageUri = data.getData();
            try {
                imageViewPreview.setImageURI(imageUri);
            } catch (Exception e) {
                Log.e(TAG, "Error al cargar la imagen", e);
                Toast.makeText(this, "Error al cargar la imagen", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void saveProduct() {
        String name = editTextProductName.getText().toString().trim();
        String description = editTextProductDescription.getText().toString().trim();
        String priceStr = editTextProductPrice.getText().toString().trim();
        String stockStr = editTextProductStock.getText().toString().trim();

        if (name.isEmpty()) {
            editTextProductName.setError("Ingrese nombre del producto");
            editTextProductName.requestFocus();
            return;
        }
        if (priceStr.isEmpty()) {
            editTextProductPrice.setError("Ingrese precio");
            editTextProductPrice.requestFocus();
            return;
        }
        if (stockStr.isEmpty()) {
            editTextProductStock.setError("Ingrese stock");
            editTextProductStock.requestFocus();
            return;
        }

        double price;
        int stock;
        try {
            price = Double.parseDouble(priceStr);
            stock = Integer.parseInt(stockStr);
        } catch (NumberFormatException e) {
            Log.e(TAG, "Error de formato de número", e);
            Toast.makeText(this, "Precio o stock inválido", Toast.LENGTH_SHORT).show();
            return;
        }

        // Convertir la imagen a Base64
        String imageUrl = "";
        if (imageUri != null) {
            try {
                byte[] imageData = getBytesFromUri(imageUri);
                imageUrl = Base64.encodeToString(imageData, Base64.DEFAULT);
            } catch (IOException e) {
                Log.e(TAG, "Error al procesar la imagen", e);
                Toast.makeText(this, "Error al procesar la imagen", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("name", name);
            jsonBody.put("description", description);
            jsonBody.put("price", price);
            jsonBody.put("stock", stock);
            jsonBody.put("image_base64", imageUrl); // Envía la imagen como Base64

            String url = ApiClient.getBaseUrl() + "add_product.php";

            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                    Request.Method.POST, url, jsonBody,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            try {
                                boolean success = response.getBoolean("success");
                                if (success) {
                                    Toast.makeText(AddProductActivity.this, "Producto agregado correctamente", Toast.LENGTH_SHORT).show();
                                    // --- Línea clave añadida ---
                                    // Establece el resultado como OK antes de finalizar
                                    setResult(Activity.RESULT_OK);
                                    // --------------------------
                                    finish(); // Cierra AddProductActivity
                                } else {
                                    String message = response.getString("message");
                                    Toast.makeText(AddProductActivity.this, message, Toast.LENGTH_SHORT).show();
                                }
                            } catch (JSONException e) {
                                Log.e(TAG, "Error en la respuesta JSON", e);
                                Toast.makeText(AddProductActivity.this, "Error en la respuesta del servidor", Toast.LENGTH_SHORT).show();
                            }
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Log.e(TAG, "Error de red al agregar producto: " + error.getMessage(), error);
                            Toast.makeText(AddProductActivity.this, "Error de conexión: " + error.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
            );

            ApiClient.getInstance(this).addToRequestQueue(jsonObjectRequest);

        } catch (JSONException e) {
            Log.e(TAG, "Error al crear JSON para agregar producto", e);
            Toast.makeText(this, "Error al preparar los datos", Toast.LENGTH_SHORT).show();
        }
    }

    private byte[] getBytesFromUri(Uri uri) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        InputStream inputStream = getContentResolver().openInputStream(uri);
        if (inputStream != null) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                baos.write(buffer, 0, bytesRead);
            }
            inputStream.close();
        }
        return baos.toByteArray();
    }
}