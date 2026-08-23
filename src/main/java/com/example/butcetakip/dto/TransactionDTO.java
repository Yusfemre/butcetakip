package com.example.butcetakip.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

public class TransactionDTO {

    public static class Request {
        @NotNull
        @Positive
        private BigDecimal amount;

        @NotBlank
        private String type; // "GELIR" veya "GIDER"

        @NotBlank
        private String category;

        @NotBlank
        private String description;

        @NotNull
        private LocalDate date;

        private boolean isRecurring;

        public Request() {}

        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public LocalDate getDate() { return date; }
        public void setDate(LocalDate date) { this.date = date; }
        public boolean isRecurring() { return isRecurring; }
        public void setRecurring(boolean recurring) { isRecurring = recurring; }
    }

    public static class Response {
        private Long id;
        private BigDecimal amount;
        private String type;
        private String category;
        private String description;
        private LocalDate date;
        private String username;
        private boolean isRecurring;

        public Response() {}

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public LocalDate getDate() { return date; }
        public void setDate(LocalDate date) { this.date = date; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public boolean isRecurring() { return isRecurring; }
        public void setRecurring(boolean recurring) { isRecurring = recurring; }
    }
}
