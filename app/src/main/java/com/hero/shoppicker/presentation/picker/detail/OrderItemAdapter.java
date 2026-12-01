package com.hero.shoppicker.presentation.picker.detail;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.hero.shoppicker.R;
import com.hero.shoppicker.databinding.ItemOrderLineBinding;
import com.hero.shoppicker.domain.model.HhtPickingStatus;
import com.hero.shoppicker.domain.model.OrderItem;
import com.hero.shoppicker.domain.model.Result;
import com.hero.shoppicker.domain.validator.OrderActionValidator;
import com.hero.shoppicker.presentation.common.CurrencyFormatter;
import com.hero.shoppicker.presentation.common.StatusBadgeBinder;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Renders order line items with an ergonomic Hero numeric stepper in DRAFT mode and read-only view otherwise.
 */
public final class OrderItemAdapter extends ListAdapter<OrderItem, OrderItemAdapter.ViewHolder> {

    public interface QuantityChangeListener {
        void onQuantityChanged(String itemId, BigDecimal newQty);
    }

    private final QuantityChangeListener listener;
    private HhtPickingStatus currentOrderStatus = HhtPickingStatus.PENDING;
    private Map<String, BigDecimal> draftQuantities = new LinkedHashMap<>();

    public OrderItemAdapter(QuantityChangeListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    public void updateState(HhtPickingStatus orderStatus, Map<String, BigDecimal> draftQuantities) {
        boolean statusChanged = this.currentOrderStatus != orderStatus;
        this.currentOrderStatus = orderStatus;
        this.draftQuantities = draftQuantities != null ? new LinkedHashMap<>(draftQuantities) : new LinkedHashMap<>();
        if (statusChanged) {
            notifyItemRangeChanged(0, getItemCount());
        } else {
            for (int i = 0; i < getItemCount(); i++) {
                notifyItemChanged(i, PAYLOAD_QTY_ONLY);
            }
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemOrderLineBinding binding = ItemOrderLineBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new ViewHolder(binding, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        OrderItem item = getItem(position);
        BigDecimal effectiveQty = getEffectiveShippedQty(item);
        holder.bind(item, currentOrderStatus, effectiveQty);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position, @NonNull java.util.List<Object> payloads) {
        if (payloads.contains(PAYLOAD_QTY_ONLY)) {
            OrderItem item = getItem(position);
            holder.bindQuantityOnly(item, currentOrderStatus, getEffectiveShippedQty(item));
            return;
        }
        onBindViewHolder(holder, position);
    }

    private BigDecimal getEffectiveShippedQty(OrderItem item) {
        if (currentOrderStatus == HhtPickingStatus.DRAFT) {
            BigDecimal draft = draftQuantities.get(item.getId());
            if (draft != null) {
                return draft;
            }
        }
        return item.getShippedQty();
    }

    private static final String PAYLOAD_QTY_ONLY = "payload_qty_only";

    static final class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemOrderLineBinding binding;
        private final QuantityChangeListener listener;
        private TextWatcher activeWatcher;
        private OrderItem boundItem;
        private BigDecimal lastValidQty = BigDecimal.ZERO;
        private boolean suppressTextWatcher = false;

        ViewHolder(ItemOrderLineBinding binding, QuantityChangeListener listener) {
            super(binding.getRoot());
            this.binding = binding;
            this.listener = listener;
        }

        void bind(OrderItem item, HhtPickingStatus orderStatus, BigDecimal shippedQty) {
            this.boundItem = item;
            this.lastValidQty = shippedQty;

            binding.tvProductName.setText(item.getProductNameSnapshot());
            binding.tvSkuVariant.setText(
                    "SKU: " + item.getSkuSnapshot() + " • Model: " + item.getDisplayVariantName()
            );
            binding.tvBarcode.setText("Barcode: " + item.getBarcode());
            binding.tvShopeePrice.setText("Shopee: " + CurrencyFormatter.formatRupiah(item.getUnitPrice()));
            binding.tvStorePrice.setText("Store: " + CurrencyFormatter.formatRupiah(item.getStorePrice()));
            binding.tvOrderedQty.setText("Ordered Qty: " + OrderActionValidator.formatQty(item.getQuantity()));

            bindModeAndQuantities(item, orderStatus, shippedQty, true);
        }

        void bindQuantityOnly(OrderItem item, HhtPickingStatus orderStatus, BigDecimal shippedQty) {
            this.boundItem = item;
            this.lastValidQty = shippedQty;
            boolean shouldUpdateEditText = !binding.etShippedQty.hasFocus();
            bindModeAndQuantities(item, orderStatus, shippedQty, shouldUpdateEditText);
        }

        private void bindModeAndQuantities(
                OrderItem item,
                HhtPickingStatus orderStatus,
                BigDecimal shippedQty,
                boolean syncEditText
        ) {
            boolean showPickBadge = orderStatus != HhtPickingStatus.PENDING;
            StatusBadgeBinder.bindItemPickBadge(
                    binding.tvItemPickStatus,
                    binding.cardItem,
                    shippedQty,
                    item.getQuantity(),
                    showPickBadge
            );

            if (orderStatus == HhtPickingStatus.PENDING) {
                binding.layoutStepperContainer.setVisibility(View.GONE);
                binding.layoutReadOnlyShipped.setVisibility(View.GONE);
                binding.tvQtyError.setVisibility(View.GONE);
                return;
            }

            if (orderStatus == HhtPickingStatus.DRAFT) {
                binding.layoutStepperContainer.setVisibility(View.VISIBLE);
                binding.layoutReadOnlyShipped.setVisibility(View.GONE);
                setupStepper(item, shippedQty, syncEditText);
                return;
            }

            // SUSPEND_PICKING or COMPLETED -> read-only shipped qty summary
            binding.layoutStepperContainer.setVisibility(View.GONE);
            binding.tvQtyError.setVisibility(View.GONE);
            binding.layoutReadOnlyShipped.setVisibility(View.VISIBLE);
            String shippedText = OrderActionValidator.formatQty(shippedQty)
                    + " / " + OrderActionValidator.formatQty(item.getQuantity());
            binding.tvReadOnlyShippedQty.setText(shippedText);
            int qtyColor = shippedQty.compareTo(item.getQuantity()) == 0
                    ? R.color.hero_green
                    : R.color.hero_amber;
            binding.tvReadOnlyShippedQty.setTextColor(
                    ContextCompat.getColor(binding.getRoot().getContext(), qtyColor)
            );
        }

        private void setupStepper(OrderItem item, BigDecimal shippedQty, boolean syncEditText) {
            if (activeWatcher != null) {
                binding.etShippedQty.removeTextChangedListener(activeWatcher);
            }

            if (syncEditText) {
                suppressTextWatcher = true;
                binding.etShippedQty.setText(OrderActionValidator.formatQty(shippedQty));
                binding.tvQtyError.setVisibility(View.GONE);
                suppressTextWatcher = false;
            }

            binding.btnQtyMinus.setOnClickListener(v -> {
                BigDecimal next = lastValidQty.subtract(BigDecimal.ONE);
                if (next.compareTo(BigDecimal.ZERO) < 0) {
                    showInlineError("Shipped Qty minimal 0.");
                    return;
                }
                applyValidStepperValue(item, next);
            });

            binding.btnQtyPlus.setOnClickListener(v -> {
                BigDecimal next = lastValidQty.add(BigDecimal.ONE);
                if (next.compareTo(item.getQuantity()) > 0) {
                    showInlineError("Shipped Qty tidak boleh melebihi Ordered Qty ("
                            + OrderActionValidator.formatQty(item.getQuantity()) + ").");
                    return;
                }
                applyValidStepperValue(item, next);
            });

            activeWatcher = new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    if (suppressTextWatcher || boundItem == null) {
                        return;
                    }
                    String raw = s == null ? "" : s.toString().trim();
                    if (raw.isEmpty()) {
                        showInlineError("Shipped Qty wajib diisi (minimal 0).");
                        return;
                    }
                    Result<BigDecimal> check = OrderActionValidator.validateShippedQtyInput(boundItem, raw);
                    if (!check.isSuccess()) {
                        showInlineError(check.getErrorMessage());
                        return;
                    }
                    binding.tvQtyError.setVisibility(View.GONE);
                    lastValidQty = check.getData();
                    StatusBadgeBinder.bindItemPickBadge(
                            binding.tvItemPickStatus,
                            binding.cardItem,
                            lastValidQty,
                            boundItem.getQuantity(),
                            true
                    );
                    listener.onQuantityChanged(boundItem.getId(), lastValidQty);
                }
            };
            binding.etShippedQty.addTextChangedListener(activeWatcher);

            binding.etShippedQty.setOnFocusChangeListener((v, hasFocus) -> {
                if (!hasFocus && boundItem != null) {
                    reconcileInputOrRestore();
                }
            });

            binding.etShippedQty.setOnEditorActionListener((v, actionId, event) -> {
                if (actionId == EditorInfo.IME_ACTION_DONE) {
                    reconcileInputOrRestore();
                    binding.etShippedQty.clearFocus();
                    return true;
                }
                return false;
            });
        }

        private void applyValidStepperValue(OrderItem item, BigDecimal nextQty) {
            binding.tvQtyError.setVisibility(View.GONE);
            lastValidQty = nextQty;
            suppressTextWatcher = true;
            binding.etShippedQty.setText(OrderActionValidator.formatQty(nextQty));
            binding.etShippedQty.setSelection(binding.etShippedQty.getText().length());
            suppressTextWatcher = false;
            StatusBadgeBinder.bindItemPickBadge(
                    binding.tvItemPickStatus,
                    binding.cardItem,
                    nextQty,
                    item.getQuantity(),
                    true
            );
            listener.onQuantityChanged(item.getId(), nextQty);
        }

        private void reconcileInputOrRestore() {
            String raw = binding.etShippedQty.getText() != null
                    ? binding.etShippedQty.getText().toString().trim()
                    : "";
            Result<BigDecimal> check = OrderActionValidator.validateShippedQtyInput(boundItem, raw);
            if (!check.isSuccess()) {
                suppressTextWatcher = true;
                binding.etShippedQty.setText(OrderActionValidator.formatQty(lastValidQty));
                suppressTextWatcher = false;
                binding.tvQtyError.setVisibility(View.GONE);
            }
        }

        private void showInlineError(String error) {
            binding.tvQtyError.setText(error);
            binding.tvQtyError.setVisibility(View.VISIBLE);
        }
    }

    private static final DiffUtil.ItemCallback<OrderItem> DIFF_CALLBACK = new DiffUtil.ItemCallback<OrderItem>() {
        @Override
        public boolean areItemsTheSame(@NonNull OrderItem oldItem, @NonNull OrderItem newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull OrderItem oldItem, @NonNull OrderItem newItem) {
            return oldItem.getShippedQty().compareTo(newItem.getShippedQty()) == 0
                    && oldItem.getQuantity().compareTo(newItem.getQuantity()) == 0
                    && oldItem.getFulfillmentStatus() == newItem.getFulfillmentStatus();
        }
    };
}
