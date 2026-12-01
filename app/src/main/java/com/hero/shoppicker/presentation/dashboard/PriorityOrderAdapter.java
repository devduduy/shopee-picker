package com.hero.shoppicker.presentation.dashboard;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.hero.shoppicker.databinding.ItemPriorityOrderBinding;
import com.hero.shoppicker.domain.model.Order;
import com.hero.shoppicker.presentation.common.CurrencyFormatter;
import com.hero.shoppicker.presentation.common.StatusBadgeBinder;

/**
 * Compact priority order card adapter rendered on the Dashboard.
 */
public final class PriorityOrderAdapter extends ListAdapter<Order, PriorityOrderAdapter.ViewHolder> {

    public interface OnOrderClickListener {
        void onOrderClicked(Order order);
    }

    private final OnOrderClickListener listener;

    public PriorityOrderAdapter(OnOrderClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPriorityOrderBinding binding = ItemPriorityOrderBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new ViewHolder(binding, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static final class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemPriorityOrderBinding binding;
        private final OnOrderClickListener listener;

        ViewHolder(ItemPriorityOrderBinding binding, OnOrderClickListener listener) {
            super(binding.getRoot());
            this.binding = binding;
            this.listener = listener;
        }

        void bind(Order order) {
            binding.tvOrderNumber.setText(order.getOrderNumber());
            binding.tvCancelledTag.setVisibility(order.isShopeeCancelled() ? View.VISIBLE : View.GONE);

            String courier = order.getPickingSession().getCourierService();
            String meta = (courier != null ? courier : "Instant")
                    + " • " + order.getTotalItemLines() + " Item"
                    + " • " + CurrencyFormatter.formatRupiah(order.getTotalAmount());
            binding.tvMeta.setText(meta);

            StatusBadgeBinder.bindHhtStatus(
                    binding.tvStatusBadge,
                    binding.cardPriorityOrder,
                    order.getPickingSession().getHhtStatus(),
                    order.isShopeeCancelled()
            );

            binding.cardPriorityOrder.setOnClickListener(v -> listener.onOrderClicked(order));
        }
    }

    private static final DiffUtil.ItemCallback<Order> DIFF_CALLBACK = new DiffUtil.ItemCallback<Order>() {
        @Override
        public boolean areItemsTheSame(@NonNull Order oldItem, @NonNull Order newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Order oldItem, @NonNull Order newItem) {
            return oldItem.getPickingSession().getHhtStatus() == newItem.getPickingSession().getHhtStatus()
                    && oldItem.getOrderStatus() == newItem.getOrderStatus()
                    && oldItem.getTotalShippedQty().compareTo(newItem.getTotalShippedQty()) == 0;
        }
    };
}
