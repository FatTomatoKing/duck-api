package com.ebusiness.config.base;

import com.ebusiness.config.base.properties.BaseProperties;
import com.ebusiness.util.HttpsUtils;
import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorConfig;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.RestTemplate;

import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;

/**
 * @author suyh
 * @since 2024-08-28
 */
@EnableConfigurationProperties(BaseProperties.class)
@Configuration
public class BaseConfiguration {
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public RestTemplate restTemplate() {
        try {
            return HttpsUtils.httpsRestTemplate(null);
        } catch (NoSuchAlgorithmException | KeyStoreException | KeyManagementException e) {
            throw new RuntimeException(e);
        }
    }

    @Bean
    public GoogleAuthenticator googleAuthenticator(BaseProperties properties) {
        int googleAuthWindowSize = properties.getCaptcha().getGoogleAuthWindowSize();
        GoogleAuthenticatorConfig.GoogleAuthenticatorConfigBuilder builder
                = new GoogleAuthenticatorConfig.GoogleAuthenticatorConfigBuilder();
        builder.setWindowSize(googleAuthWindowSize * 2);
        GoogleAuthenticatorConfig config = builder.build();
        return new GoogleAuthenticator(config);
    }
}
