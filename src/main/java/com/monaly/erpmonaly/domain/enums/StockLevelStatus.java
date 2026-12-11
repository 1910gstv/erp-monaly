package com.monaly.erpmonaly.domain.enums;

public enum StockLevelStatus {
    ABOVE_LIMIT("Estoque acima do limite"),
    AT_LIMIT("Estoque no limite"),
    BELOW_LIMIT("Estoque abaixo do limite"),
    NO_MINIMUM_CONFIGURED("Sem limite definido");


    private final String description;

    StockLevelStatus(String description){
        this.description = description;
    }
    
    public String getDescription(){
        return description;
    }

    public static StockLevelStatus fromQuantity(
            int quantity,
            Integer minimumQuantity
    ) {
        if(minimumQuantity == null){
            return NO_MINIMUM_CONFIGURED;
        }
        if (quantity > minimumQuantity) return ABOVE_LIMIT;
        if (quantity == minimumQuantity) return AT_LIMIT;

        return BELOW_LIMIT;
    }
}
