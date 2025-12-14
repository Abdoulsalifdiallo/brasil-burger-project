package com.brasilburger.entities;

import java.math.BigDecimal;

public class Order {
    private long id;
    private long clientId;
    private String orderType;   // ON_SITE, PICKUP, DELIVERY
    private String status;      // DRAFT, VALIDATED, ...
    private Long zoneId;        // nullable
    private Long districtId;    // nullable
    private BigDecimal totalAmount;
    private boolean isPaid;

    public Order() {}

    public Order(long id, long clientId, String orderType, String status,
                 Long zoneId, Long districtId, BigDecimal totalAmount, boolean isPaid) {
        this.id = id;
        this.clientId = clientId;
        this.orderType = orderType;
        this.status = status;
        this.zoneId = zoneId;
        this.districtId = districtId;
        this.totalAmount = totalAmount;
        this.isPaid = isPaid;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getClientId() { return clientId; }
    public void setClientId(long clientId) { this.clientId = clientId; }

    public String getOrderType() { return orderType; }
    public void setOrderType(String orderType) { this.orderType = orderType; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Long getZoneId() { return zoneId; }
    public void setZoneId(Long zoneId) { this.zoneId = zoneId; }

    public Long getDistrictId() { return districtId; }
    public void setDistrictId(Long districtId) { this.districtId = districtId; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public boolean isPaid() { return isPaid; }
    public void setPaid(boolean paid) { isPaid = paid; }

    @Override
    public String toString() {
        return String.format("#%d | client=%d | %s | %s | total=%s | paid=%s",
                id, clientId, orderType, status, totalAmount, isPaid);
    }
}
