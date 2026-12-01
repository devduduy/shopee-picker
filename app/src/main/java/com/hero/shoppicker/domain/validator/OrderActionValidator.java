package com.hero.shoppicker.domain.validator;

import com.hero.shoppicker.domain.model.DeviceConfig;
import com.hero.shoppicker.domain.model.HhtPickingStatus;
import com.hero.shoppicker.domain.model.Order;
import com.hero.shoppicker.domain.model.OrderItem;
import com.hero.shoppicker.domain.model.OrderStatus;
import com.hero.shoppicker.domain.model.Result;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Pure domain guardrails enforcing Hero Shop Picker state transitions, quantity rules, and delete protection.
 */
public final class OrderActionValidator {

    private OrderActionValidator() {
    }

    public static final class CompleteHandoverInput {
        private final String invoiceNo;
        private final String cardNo;

        public CompleteHandoverInput(String invoiceNo, String cardNo) {
            this.invoiceNo = invoiceNo;
            this.cardNo = cardNo;
        }

        public String getInvoiceNo() {
            return invoiceNo;
        }

        public String getCardNo() {
            return cardNo;
        }
    }

    public static Result<Void> validateCanCreateOrder(Order order, DeviceConfig deviceConfig) {
        if (order == null) {
            return Result.error("Order tidak ditemukan.");
        }
        if (deviceConfig == null || !deviceConfig.isComplete()) {
            return Result.error("Machine Number dan Cashier belum diatur. Lengkapi di Pengaturan HHT.");
        }
        Result<String> machineCheck = DeviceConfigValidator.validateMachineNumber(deviceConfig.getMachineNumber());
        if (!machineCheck.isSuccess()) {
            return Result.error("Konfigurasi Machine Number tidak valid. Perbarui di Pengaturan HHT.");
        }
        if (order.getPickingSession().getHhtStatus() != HhtPickingStatus.PENDING) {
            return Result.error("Create Order hanya dapat dilakukan untuk pesanan berstatus Pending.");
        }
        if (order.isShopeeCancelled()) {
            return Result.error("Pesanan sudah dibatalkan di Shopee dan tidak dapat diproses. Silakan hapus dari daftar.");
        }
        return Result.success(null);
    }

    public static Result<BigDecimal> validateShippedQtyInput(OrderItem item, String rawQtyInput) {
        if (item == null) {
            return Result.error("Item pesanan tidak valid.");
        }
        if (rawQtyInput == null || rawQtyInput.trim().isEmpty()) {
            return Result.error("Shipped Qty wajib diisi (minimal 0).");
        }
        String trimmed = rawQtyInput.trim();
        BigDecimal parsed;
        try {
            parsed = new BigDecimal(trimmed);
        } catch (NumberFormatException ex) {
            return Result.error("Shipped Qty harus berupa angka yang valid.");
        }
        return validateShippedQty(item, parsed);
    }

    public static Result<BigDecimal> validateShippedQty(OrderItem item, BigDecimal shippedQty) {
        if (item == null) {
            return Result.error("Item pesanan tidak valid.");
        }
        if (shippedQty == null) {
            return Result.error("Shipped Qty tidak boleh kosong.");
        }
        if (shippedQty.compareTo(BigDecimal.ZERO) < 0) {
            return Result.error("Shipped Qty untuk " + item.getProductNameSnapshot() + " tidak boleh negatif.");
        }
        if (shippedQty.compareTo(item.getQuantity()) > 0) {
            return Result.error("Shipped Qty untuk " + item.getProductNameSnapshot()
                    + " tidak boleh melebihi Ordered Qty (" + formatQty(item.getQuantity()) + ").");
        }
        return Result.success(shippedQty);
    }

    public static Result<Void> validateShippedQtyMap(
            Order order,
            Map<String, BigDecimal> shippedQtyByItemId,
            boolean requirePositiveTotal
    ) {
        if (order == null) {
            return Result.error("Order tidak ditemukan.");
        }
        if (order.getPickingSession().getHhtStatus() != HhtPickingStatus.DRAFT) {
            return Result.error("Perubahan kuantiti hanya diperbolehkan saat status order masih Draft.");
        }
        if (shippedQtyByItemId == null) {
            return Result.error("Data kuantiti picking tidak valid.");
        }

        BigDecimal totalShipped = BigDecimal.ZERO;
        for (OrderItem item : order.getItems()) {
            BigDecimal qty = shippedQtyByItemId.getOrDefault(item.getId(), item.getShippedQty());
            Result<BigDecimal> itemCheck = validateShippedQty(item, qty);
            if (!itemCheck.isSuccess()) {
                return Result.error(itemCheck.getErrorMessage());
            }
            totalShipped = totalShipped.add(itemCheck.getData());
        }

        if (requirePositiveTotal && totalShipped.compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error("Minimal 1 item harus memiliki Shipped Qty lebih dari 0 sebelum Save (Ready).");
        }

        return Result.success(null);
    }

    public static boolean hasPartialPicking(Order order, Map<String, BigDecimal> shippedQtyByItemId) {
        if (order == null || shippedQtyByItemId == null) {
            return false;
        }
        for (OrderItem item : order.getItems()) {
            BigDecimal shipped = shippedQtyByItemId.getOrDefault(item.getId(), item.getShippedQty());
            if (shipped.compareTo(item.getQuantity()) < 0) {
                return true;
            }
        }
        return false;
    }

    public static List<String> findPartialItemDescriptions(Order order, Map<String, BigDecimal> shippedQtyByItemId) {
        List<String> descriptions = new ArrayList<>();
        if (order == null || shippedQtyByItemId == null) {
            return descriptions;
        }
        for (OrderItem item : order.getItems()) {
            BigDecimal shipped = shippedQtyByItemId.getOrDefault(item.getId(), item.getShippedQty());
            if (shipped.compareTo(item.getQuantity()) < 0) {
                descriptions.add(item.getProductNameSnapshot()
                        + " (" + formatQty(shipped) + "/" + formatQty(item.getQuantity()) + ")");
            }
        }
        return descriptions;
    }

    public static Result<Void> validateCanRevertToDraft(Order order) {
        if (order == null) {
            return Result.error("Order tidak ditemukan.");
        }
        if (order.getPickingSession().getHhtStatus() != HhtPickingStatus.SUSPEND_PICKING) {
            return Result.error("Revert to Draft hanya berlaku untuk pesanan berstatus Suspend Picking.");
        }
        return Result.success(null);
    }

    public static Result<CompleteHandoverInput> validateCompleteHandover(
            Order order,
            String rawInvoiceNo,
            String rawCardNo
    ) {
        if (order == null) {
            return Result.error("Order tidak ditemukan.");
        }
        if (order.getPickingSession().getHhtStatus() != HhtPickingStatus.SUSPEND_PICKING) {
            return Result.error("Complete Order hanya dapat dijalankan dari status Suspend Picking.");
        }
        if (order.isShopeeCancelled()) {
            return Result.error("Order berstatus Cancelled di Shopee tidak dapat diselesaikan.");
        }

        String invoiceNo = rawInvoiceNo == null ? "" : rawInvoiceNo.trim().toUpperCase(Locale.ROOT);
        if (invoiceNo.isEmpty()) {
            return Result.error("Invoice No (Kode Pengambilan) wajib diisi.");
        }

        String cardNo = rawCardNo == null ? "" : rawCardNo.trim().toUpperCase(Locale.ROOT);
        if (cardNo.isEmpty()) {
            return Result.error("Card No (Shopee Order No) wajib diisi.");
        }
        if (!cardNo.equalsIgnoreCase(order.getOrderNumber().trim())) {
            return Result.error("Card No tidak sesuai dengan Shopee Order No (" + order.getOrderNumber() + ").");
        }

        return Result.success(new CompleteHandoverInput(invoiceNo, order.getOrderNumber().trim()));
    }

    public static Result<Void> validateCanDelete(Order order) {
        if (order == null) {
            return Result.error("Order tidak ditemukan.");
        }
        if (order.getPickingSession().getHhtStatus() == HhtPickingStatus.COMPLETED
                || order.getOrderStatus() == OrderStatus.COMPLETED) {
            return Result.error("Order yang sudah Completed bersifat terminal dan tidak dapat dihapus.");
        }
        if (order.getOrderStatus() != OrderStatus.CANCELLED) {
            return Result.error("Order tidak dapat dihapus karena status di Shopee belum Cancelled.");
        }
        return Result.success(null);
    }

    public static Result<OrderItem> findItemByScanCode(Order order, String rawCode) {
        if (order == null) {
            return Result.error("Order tidak ditemukan.");
        }
        String code = rawCode == null ? "" : rawCode.trim();
        if (code.isEmpty()) {
            return Result.error("Masukkan atau scan Barcode / SKU produk terlebih dahulu.");
        }
        for (OrderItem item : order.getItems()) {
            if (code.equalsIgnoreCase(item.getSkuSnapshot())
                    || code.equalsIgnoreCase(item.getBarcode())) {
                return Result.success(item);
            }
        }
        return Result.error("SKU/Barcode \"" + code + "\" tidak ditemukan pada pesanan ini.");
    }

    public static String formatQty(BigDecimal qty) {
        if (qty == null) {
            return "0";
        }
        BigDecimal stripped = qty.stripTrailingZeros();
        return stripped.scale() <= 0 ? stripped.toPlainString() : stripped.toPlainString();
    }
}
