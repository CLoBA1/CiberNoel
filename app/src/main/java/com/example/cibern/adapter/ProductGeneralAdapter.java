package com.example.cibern.adapter; // Ajusta el paquete

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide; // Asegúrate de tener Glide en tus dependencias
import com.example.cibern.R;
import com.example.cibern.model.Product;
import com.example.cibern.network.ApiClient;
import com.example.cibern.utils.LoginActivity; // Asegúrate de la ruta correcta
import java.util.List;

public class ProductGeneralAdapter extends RecyclerView.Adapter<ProductGeneralAdapter.ProductViewHolder> {

    private Context context;
    private List<Product> productList;

    public ProductGeneralAdapter(Context context, List<Product> productList) {
        this.context = context;
        this.productList = productList;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product1, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);
        holder.textViewProductName.setText(product.getName());
        holder.textViewProductDescription.setText(product.getDescription());
        holder.textViewProductPrice.setText(String.format("$%.2f", product.getPrice()));
        holder.textViewProductStock.setText("Stock: " + product.getStock());

        // Cargar imagen con Glide
        Glide.with(context)
                .load(ApiClient.getBaseUrl() + product.getImageUrl())
                .placeholder(R.drawable.ic_image_placeholder) // Asegúrate de tener este drawable
                .error(R.drawable.ic_image_error) // Imagen en caso de error, asegúrate de tenerlo
                .into(holder.imageViewProduct);

        // Manejar clic en el botón de carrito
        holder.buttonAddToCart.setOnClickListener(v -> {
            // Aquí puedes verificar si el usuario está logueado
            // Por ahora, simplemente redirigimos al login
            Intent intent = new Intent(context, LoginActivity.class);
            // Si el contexto no es una Activity, necesitas banderas
            if (!(context instanceof AppCompatActivity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
        });

        // Manejar clic en la tarjeta para mostrar detalles
        holder.itemView.setOnClickListener(v -> {
            showProductDetailsDialog(product);
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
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
    }

    private void showProductDetailsDialog(Product product) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        // Crear un layout para el diálogo o usar uno existente
        // Por simplicidad, mostramos un mensaje básico.
        builder.setTitle(product.getName())
                .setMessage("Descripción: " + product.getDescription() + "\n\n" +
                        "Precio: $" + String.format("%.2f", product.getPrice()) + "\n" +
                        "Stock: " + product.getStock())
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .show();
        // Para una ventana modal más avanzada (BottomSheetDialog, etc.), necesitarías crear un layout XML
        // y una clase DialogFragment o BottomSheetDialogFragment.
    }
}