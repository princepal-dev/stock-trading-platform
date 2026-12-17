package com.prince.market.enitity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table (name = "stocks")
public class Stock {
    @Id
    @Column (nullable = false, unique = true)
    private String symbol;
    
    @Column (nullable = false)
    private String companyName;
    
    @Column (nullable = false, precision = 15, scale = 2)
    private BigDecimal initialPrice;
    
    @Column (nullable = false)
    private String exchange; // NSE, NASDAQ
    
    @Column (nullable = false)
    private String currency; // INR, USD, GBP
    
    private boolean active = true;
}
