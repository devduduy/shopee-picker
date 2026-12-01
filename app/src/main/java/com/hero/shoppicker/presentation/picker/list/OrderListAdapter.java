package com.hero.shoppicker.presentation.picker.list;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.hero.shoppicker.databinding.ItemOrderBinding;
import com.hero.shoppicker.domain.model.HhtPickingSession;
import com.hero.shoppicker.domain.model.HhtPickingStatus;
import com.hero.shoppicker.domain.model.Order;
import com.hero.shoppicker.domain.validator.OrderActionValidator;
import com.hero.shoppicker.presentation.common.CurrencyFormatter;
import com.hero.shoppicker.presentation.common.DateTimeFormatterUtil;
import com.hero.shoppicker.presentation.common.StatusBadgeBinder;

/**
 * RecyclerView ListAdapter rendering marketplace orders with zero-elevation semantic cards.
 */
public final class OrderListAdapter extends ListAdapter<Order, OrderListAdapter.ViewHolder> {

    public interface OnOrderClickListener {
        void onOrderClicked(Order order);
    }

    private final OnOrderClickListener listener;

    public OrderListAdapter(OnOrderClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemOrderBinding binding = ItemOrderBinding.inflate(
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
        private final ItemOrderBinding binding;
        private final OnOrderClickListener listener;

        ViewHolder(ItemOrderBinding binding, OnOrderClickListener listener) {
            super(binding.getRoot());
            this.binding = binding;
            this.listener = listener;
        }

        void bind(Order order) {
            HhtPickingSession session = order.getPickingSession();
            HhtPickingStatus hhtStatus = session.getHhtStatus();

            binding.tvChannelBadge.setText(order.getOrderSource());
            binding.tvOrderNumber.setText(order.getOrderNumber());
            binding.tvCancelledBadge.setVisibility(order.isShopeeCancelled() ? View.VISIBLE : View.GONE);

            String courier = session.getCourierService() != null ? session.getCourierService() : "Instant";
            String orderedTime = DateTimeFormatterUtil.formatDisplay(order.getOrderedAtIso());
            binding.tvCourierAndTime.setText(courier + " • " + orderedTime);

            binding.tvTotalItems.setText(order.getTotalItemLines() + " Item");
            if (hhtStatus == HhtPickingStatus.PENDING) {
                binding.tvQtyStatLabel.setText("TOTAL QTY");
                binding.tvQtyStatValue.setText(OrderActionValidator.formatQty(order.getTotalOrderedQty()));
            } else {
                binding.tvQtyStatLabel.setText("PICKED QTY");
                binding.tvQtyStatValue.setText(
                        OrderActionValidator.formatQty(order.getTotalShippedQty())
                                + " / " + OrderActionValidator.formatQty(order.getTotalOrderedQty())
                );
            }

            binding.tvOrderTotal.setText(CurrencyFormatter.formatRupiah(order.getTotalAmount()));
            if (hhtStatus == HhtPickingStatus.COMPLETED && session.getInvoiceNo() != null) {
                binding.tvTerminalMeta.setText(
                        "Inv: " + session.getInvoiceNo() + " • " + session.getMachineNumber()
                );
            } else if (session.hasAssignedTerminal()) {
                binding.tvTerminalMeta.setText(
                        session.getMachineNumber() + " • " + session.getCashierDisplay()
                );
            } else {
                binding.tvTerminalMeta.setText("Belum diklaim HHT");
            }

            StatusBadgeBinder.bindHhtStatus(
                    binding.tvStatusBadge,
                    binding.cardOrder,
                    hhtStatus,
                    order.isShopeeCancelled()
            );

            binding.cardOrder.setOnClickListener(v -> listener.onOrderClicked(order));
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
                    && oldItem.getTotalShippedQty().compareTo(newItem.getTotalShippedQty()) == 0
                    && oldItem.getTotalAmount().compareTo(newItem.getTotalAmount()) == 0
                    && java.util.Objects.equals(oldItem.getUpdatedAtIso(), newItem.getUpdatedAtIso());
        }
    };
}
