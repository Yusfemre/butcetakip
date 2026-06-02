package com.example.butcetakip.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class IncomeResponse {
    private Long id;
    private BigDecimal amount;
    private String source;
    private String description;
    private LocalDate date;
    private String username;

    public IncomeResponse() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
}
