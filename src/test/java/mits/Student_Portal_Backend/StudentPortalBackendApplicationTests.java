package mits.Student_Portal_Backend;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(locations = "classpath:application.properties")
public class StudentPortalBackendApplicationTests {
	
	@Autowired(required = false)
	private ProjectService projectService;
	
	@Autowired(required = false)
	private StudentPortalBackendApplication application;

	@Test
	void contextLoads() {
		// Verify Spring context loads successfully
		assertNotNull(application, "Application context should load");
	}
	
	@Test
	void projectServiceLoads() {
		// Verify ProjectService bean is available
		assertNotNull(projectService, "ProjectService bean should be loaded");
	}
	
	@Test
	void applicationStartsSuccessfully() {
		// Verify application can start without errors
		assertDoesNotThrow(() -> {
			StudentPortalBackendApplication.main(new String[] {});
		}, "Application should start without throwing exceptions");
	}

}
