package com.example.bankcards.config;

import com.example.bankcards.security.CryptoProperties;
import com.example.bankcards.util.PanCryptoService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppBeansConfig {

    @Bean
    public PanCryptoService panCryptoService(CryptoProperties cryptoProperties) {
        return new PanCryptoService(cryptoProperties);
    }
}
