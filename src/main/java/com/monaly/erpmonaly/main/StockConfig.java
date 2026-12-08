package com.monaly.erpmonaly.main;

import com.monaly.erpmonaly.application.gateways.stock.StockEntityMapper;
import com.monaly.erpmonaly.application.gateways.stock.StockGateway;
import com.monaly.erpmonaly.infra.gateways.stock.StockRepositoryGateway;
import com.monaly.erpmonaly.infra.persistence.StockRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StockConfig {
    @Bean
    StockGateway stockGateway(StockRepository stockRepository, StockEntityMapper stockEntityMapper){
        return new StockRepositoryGateway(stockRepository, stockEntityMapper);
    }

    @Bean
    StockEntityMapper stockEntityMapper() {return new StockEntityMapper();}
}
