package com.hero.shoppicker.presentation.common;

import android.content.Context;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.google.android.material.card.MaterialCardView;
import com.hero.shoppicker.R;
import com.hero.shoppicker.domain.model.HhtPickingStatus;
import com.hero.shoppicker.domain.model.OrderStatus;

import java.math.BigDecimal;

/**
 * Centralizes semantic status coloring for badges and zero-elevation cards across all screens.
 */
public final class StatusBadgeBinder {

    private StatusBadgeBinder() {
    }

    public static void bindHhtStatus(TextView badge, MaterialCardView card, HhtPickingStatus status, boolean shopeeCancelled) {
        Context context = badge.getContext();
        int textColorRes;
        int bgRes;
        int borderColorRes;

        if (shopeeCancelled && status != HhtPickingStatus.COMPLETED) {
            textColorRes = R.color.hero_red;
            bgRes = R.drawable.bg_chip_red;
            borderColorRes = R.color.hero_red;
        } else {
            switch (status) {
                case DRAFT:
                    textColorRes = R.color.hero_amber;
                    bgRes = R.drawable.bg_chip_amber;
                    borderColorRes = R.color.hero_amber;
                    break;
                case SUSPEND_PICKING:
                    textColorRes = R.color.hero_blue;
                    bgRes = R.drawable.bg_chip_blue;
                    borderColorRes = R.color.hero_blue;
                    break;
                case COMPLETED:
                    textColorRes = R.color.hero_green;
                    bgRes = R.drawable.bg_chip_green;
                    borderColorRes = R.color.hero_green;
                    break;
                case PENDING:
                default:
                    textColorRes = R.color.hero_neutral;
                    bgRes = R.drawable.bg_chip_neutral;
                    borderColorRes = R.color.hero_outline;
                    break;
            }
        }

        badge.setText(status.getLabel().toUpperCase(java.util.Locale.ROOT));
        badge.setTextColor(ContextCompat.getColor(context, textColorRes));
        badge.setBackgroundResource(bgRes);
        if (card != null) {
            card.setStrokeColor(ContextCompat.getColor(context, borderColorRes));
        }
    }

    public static void bindShopeeStatus(TextView badge, OrderStatus orderStatus) {
        Context context = badge.getContext();
        int textColorRes;
        int bgRes;
        switch (orderStatus) {
            case CANCELLED:
                textColorRes = R.color.hero_red;
                bgRes = R.drawable.bg_chip_red;
                break;
            case COMPLETED:
                textColorRes = R.color.hero_green;
                bgRes = R.drawable.bg_chip_green;
                break;
            case PROCESSED:
            default:
                textColorRes = R.color.hero_blue;
                bgRes = R.drawable.bg_chip_blue;
                break;
        }
        badge.setText("Shopee: " + orderStatus.getLabel());
        badge.setTextColor(ContextCompat.getColor(context, textColorRes));
        badge.setBackgroundResource(bgRes);
    }

    public static void bindItemPickBadge(
            TextView badge,
            MaterialCardView card,
            BigDecimal shippedQty,
            BigDecimal orderedQty,
            boolean showBadge
    ) {
        Context context = badge.getContext();
        if (!showBadge) {
            badge.setVisibility(android.view.View.GONE);
            if (card != null) {
                card.setStrokeColor(ContextCompat.getColor(context, R.color.hero_card_border));
            }
            return;
        }

        badge.setVisibility(android.view.View.VISIBLE);
        if (shippedQty.compareTo(orderedQty) == 0 && orderedQty.compareTo(BigDecimal.ZERO) > 0) {
            badge.setText("TERPENUHI");
            badge.setTextColor(ContextCompat.getColor(context, R.color.hero_green));
            badge.setBackgroundResource(R.drawable.bg_chip_green);
            if (card != null) {
                card.setStrokeColor(ContextCompat.getColor(context, R.color.hero_green));
            }
        } else if (shippedQty.compareTo(BigDecimal.ZERO) > 0) {
            badge.setText("KURANG");
            badge.setTextColor(ContextCompat.getColor(context, R.color.hero_amber));
            badge.setBackgroundResource(R.drawable.bg_chip_amber);
            if (card != null) {
                card.setStrokeColor(ContextCompat.getColor(context, R.color.hero_amber));
            }
        } else {
            badge.setText("BELUM PICK");
            badge.setTextColor(ContextCompat.getColor(context, R.color.hero_red));
            badge.setBackgroundResource(R.drawable.bg_chip_red);
            if (card != null) {
                card.setStrokeColor(ContextCompat.getColor(context, R.color.hero_red));
            }
        }
    }
}
