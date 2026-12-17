package com.prince.market.controller;

import com.prince.market.dto.StockPrice;
import com.prince.market.enitity.Stock;
import com.prince.market.service.MarketDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/market")
public class MarketDataController {
    private final MarketDataService marketDataService;

    /**
     * Get all stocks with current prices
     */
    @GetMapping("/stocks")
    public ResponseEntity<List<StockPrice>> getAllStocks() {
        return ResponseEntity.ok(marketDataService.getAllPrices());
    }

    /**
     * Get current price for specific stock
     */
    @GetMapping("/stocks/{symbol}")
    public ResponseEntity<StockPrice> getStockPrice(@PathVariable String symbol) {
        return ResponseEntity.ok(marketDataService.getPrice(symbol.toUpperCase()));
    }

    /**
     * Get all stocks
     * Shows which stocks are available for trading
     * @return
     */
    @GetMapping("/stocks/list")
    public ResponseEntity<List<Stock>> getStockList() {
        return ResponseEntity.ok(marketDataService.getAllStocks());
    }
}
