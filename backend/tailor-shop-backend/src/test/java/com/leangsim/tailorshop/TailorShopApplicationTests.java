package com.leangsim.tailorshop;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.liquibase.enabled=false",
        "jwt.secret=testSecretKeyForJWTAtLeast256BitsLongSecretKey!",
        "jwt.access-token-expiration=900000",
        "jwt.refresh-token-expiration=604800000"
})
@ActiveProfiles("test")
class TailorShopApplicationTests {

    @Test
    void contextLoads() {
        // Application context loads successfully
    }
}