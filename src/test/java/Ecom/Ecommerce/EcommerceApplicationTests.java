package Ecom.Ecommerce;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:testdb;MODE=MySQL")
class EcommerceApplicationTests {

	@Test
	void contextLoads() {
	}

}
