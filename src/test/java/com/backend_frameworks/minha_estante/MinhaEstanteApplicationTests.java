package com.backend_frameworks.minha_estante;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(initializers = TestDatabaseInitializer.class)
class MinhaEstanteApplicationTests {

	@Test
	void contextLoads() {
	}

}
