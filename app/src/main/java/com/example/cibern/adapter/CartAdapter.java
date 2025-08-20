// adapter/CartAdapter.java
package com.example.cibern.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.cibern.R;
import com.example.cibern.model.CartItem;
import com.example.cibern.model.Product;
import com.example.cibern.network.ApiClient;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {
    private List<CartItem> cartItems;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onQuantityChanged(CartItem item, int quantity);
        void onRemoveItemClick(CartItem item);
    }

    public CartAdapter(List<CartItem> cartItems, OnItemClickListener listener) {
        this.cartItems = cartItems;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CartItem item = cartItems.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewProduct;
        TextView productName, price, quantity;
        Button btnMinus, btnPlus, btnRemove;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewProduct = itemView.findViewById(R.id.imageViewProduct);
            productName = itemView.findViewById(R.id.productName);
            price = itemView.findViewById(R.id.price);
            quantity = itemView.findViewById(R.id.quantity);
            btnMinus = itemView.findViewById(R.id.btnMinus);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnRemove = itemView.findViewById(R.id.btnRemove);
        }

        public void bind(CartItem item) {
            Product product = item.getProduct();

            productName.setText(product.getName());
            price.setText("$" + String.format("%.2f", product.getPrice()));
            quantity.setText(String.valueOf(item.getQuantity()));

            // Cargar imagen con Glide
            Glide.with(itemView.getContext())
                    .load(ApiClient.getBaseUrl() + product.getImageUrl())
                    .placeholder(R.drawable.ic_image_placeholder)
                    .error(R.drawable.ic_image_error)
                    .into(imageViewProduct);

            // Configurar botones
            btnPlus.setOnClickListener(v -> {
                int newQuantity = item.getQuantity() + 1;
                if (newQuantity <= product.getStock() + item.getQuantity()) { // Permite aumentar hasta el stock original
                    listener.onQuantityChanged(item, newQuantity);
                } else {
                    Toast.makeText(itemView.getContext(), "No hay suficiente stock", Toast.LENGTH_SHORT).show();
                }
            });

            btnMinus.setOnClickListener(v -> {
                int newQuantity = item.getQuantity() - 1;
                if (newQuantity > 0) {
                    listener.onQuantityChanged(item, newQuantity);
                } else {
                    listener.onRemoveItemClick(item);
                }
            });

            btnRemove.setOnClickListener(v -> {
                listener.onRemoveItemClick(item);
            });
        }
    }
}