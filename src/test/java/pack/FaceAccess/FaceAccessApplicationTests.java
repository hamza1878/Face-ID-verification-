package pack.FaceAccess;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;

@SpringBootTest
@ComponentScan(basePackages = {
		"pack.FaceAccess",      // Package principal
		"pack.devtask.model"    // Package additionnel pour BlockController
})
class FaceAccessApplicationTests {


	public static void main(String[] args) {
		SpringApplication.run(FaceAccessApplication.class, args);
	}
}