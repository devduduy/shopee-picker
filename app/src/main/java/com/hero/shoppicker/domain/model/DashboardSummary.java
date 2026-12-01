package com.hero.shoppicker.domain.model;

/**
 * Aggregated order queue KPIs rendered on Dashboard and tab counters.
 */
public final class DashboardSummary {
    private final int pendingCount;
    private final int draftCount;
    private final int suspendPickingCount;
    private final int completedCount;

    public DashboardSummary(
            int pendingCount,
            int draftCount,
            int suspendPickingCount,
            int completedCount
    ) {
        this.pendingCount = pendingCount;
        this.draftCount = draftCount;
        this.suspendPickingCount = suspendPickingCount;
        this.completedCount = completedCount;
    }

    public int getPendingCount() {
        return pendingCount;
    }

    public int getDraftCount() {
        return draftCount;
    }

    public int getSuspendPickingCount() {
        return suspendPickingCount;
    }

    public int getCompletedCount() {
        return completedCount;
    }

    public int getTotalOngoingCount() {
        return pendingCount + draftCount + suspendPickingCount;
    }
}
