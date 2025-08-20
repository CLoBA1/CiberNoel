package com.example.cibern.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.bumptech.glide.Glide;
import com.example.cibern.R;
import com.example.cibern.model.Product;
import com.example.cibern.network.ApiClient;
import com.example.cibern.utils.CartActivity;
import com.example.cibern.utils.LoginActivity;
import com.example.cibern.utils.SessionManager;
import org.json.JSONObject;
import java.util.List;

public class ProductGeneralAdapter1 extends RecyclerView.Adapter<ProductGeneralAdapter1.ProductViewHolder> {

    private Context context;
    private List<Product> productList;
    private SessionManager sessionManager;

    public ProductGeneralAdapter1(Context context, List<Product> productList) {
        this.context = context;
        this.productList = productList;
        this.sessionManager = new SessionManager(context);
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product3, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);
        holder.bind(product);
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewProduct;
        TextView textViewProductName, textViewProductDescription, textViewProductPrice, textViewProductStock;
        ImageButton buttonAddToCart;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewProduct = itemView.findViewById(R.id.imageViewProduct);
            textViewProductName = itemView.findViewById(R.id.textViewProductName);
            textViewProductDescription = itemView.findViewById(R.id.textViewProductDescription);
            textViewProductPrice = itemView.findViewById(R.id.textViewProductPrice);
            textViewProductStock = itemView.findViewById(R.id.textViewProductStock);
            buttonAddToCart = itemView.findViewById(R.id.buttonAddToCart);
        }

        public void bind(Product product) {
            textViewProductName.setText(product.getName());
            textViewProductDescription.setText(product.getDescription());
            textViewProductPrice.setText(String.format("$%.2f", product.getPrice()));
            textViewProductStock.setText("Stock: " + product.getStock());

            // Cargar imagen con Glide
            Glide.with(context)
                    .load(ApiClient.getBaseUrl() + product.getImageUrl())
                    .placeholder(R.drawable.ic_image_placeholder)
                    .error(R.drawable.ic_image_error)
                    .into(imageViewProduct);

            // Manejar clic en el botón de carrito
            buttonAddToCart.setOnClickListener(v -> {
                if (sessionManager.isLoggedIn()) {
                    addToCart(product);
                } else {
                    // Redirigir al login si no está logueado
                    Intent intent = new Intent(context, LoginActivity.class);
                    if (!(context instanceof AppCompatActivity)) {
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    }
                    context.startActivity(intent);
                }
            });

            // Manejar clic en la tarjeta para mostrar detalles
            itemView.setOnClickListener(v -> {
                showProductDetailsDialog(product);
            });
        }

        private void addToCart(Product product) {
            try {
                JSONObject cartData = new JSONObject();
                cartData.put("user_id", sessionManager.getUserId());
                cartData.put("product_id", product.getId());
                cartData.put("quantity", 1);

                ApiClient.getInstance(context).addToCart(
                        cartData,
                        new Response.Listener<JSONObject>() {
                            @Override
                            public void onResponse(JSONObject response) {
                                try {
                                    if (response.getBoolean("success")) {
                                        Toast.makeText(context, "Producto agregado al carrito", Toast.LENGTH_SHORT).show();
                                    } else {
                                        String message = response.getString("message");
                                        Toast.makeText(context, "Error: " + message, Toast.LENGTH_SHORT).show();
                                    }
                                } catch (Exception e) {
                                    Toast.makeText(context, "Error al procesar respuesta", Toast.LENGTH_SHORT).show();
                                }
                            }
                        },
                        new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                Toast.makeText(context, "Error de conexión al agregar al carrito", Toast.LENGTH_SHORT).show();
                            }
                        }
                );
            } catch (Exception e) {
                Toast.makeText(context, "Error al preparar datos", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showProductDetailsDialog(Product product) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(product.getName())
                .setMessage("Descripción: " + product.getDescription() + "\n\n" +
                        "Precio: $" + String.format("%.2f", product.getPrice()) + "\n" +
                        "Stock: " + product.getStock())
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .show();
    }
}