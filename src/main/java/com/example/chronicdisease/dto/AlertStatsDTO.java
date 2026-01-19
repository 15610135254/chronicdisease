package com.example.chronicdisease.dto;

public class AlertStatsDTO {
    private long total;
    private long handled;
    private long unhandled;

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public long getHandled() {
        return handled;
    }

    public void setHandled(long handled) {
        this.handled = handled;
    }

    public long getUnhandled() {
        return unhandled;
    }

    public void setUnhandled(long unhandled) {
        this.unhandled = unhandled;
    }
}
