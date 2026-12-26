package prv.ferchichi.daftar.api;

import com.google.cloud.storage.Storage;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertTrue;

@ActiveProfiles("prod")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
		"spring.cloud.gcp.core.enabled=false",
		"spring.cloud.gcp.storage.enabled=false",
		"MONGODB_URI=mongodb://127.0.0.1:27017/daftar_test",
		"TMDB_API_TOKEN=test-only"
})
class ProductionStartupIntegrationTest {

	@MockBean
	private Storage storage;

	@Test
	void startsHttpServerWithCloudRunSettings(@LocalServerPort int port) {
		assertTrue(port > 0);
	}
}
