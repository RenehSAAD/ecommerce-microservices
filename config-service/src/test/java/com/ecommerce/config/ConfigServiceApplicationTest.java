package com.ecommerce.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

class ConfigServiceApplicationTest {

    @Test
    void estUneApplicationSpringBoot() {
        assertNotNull(ConfigServiceApplication.class.getAnnotation(SpringBootApplication.class));
    }

    @Test
    void possedeUneMethodeMainStatique() throws Exception {
        Method main = ConfigServiceApplication.class.getMethod("main", String[].class);
        assertTrue(Modifier.isStatic(main.getModifiers()));
    }
}
