package com.ecommerce.association;

import com.ecommerce.association.services.RuleMiningService;

public class MainApp {
    public static void main(String[] args) {
        RuleMiningService service = new RuleMiningService();
        service.runMining();
    }
}
