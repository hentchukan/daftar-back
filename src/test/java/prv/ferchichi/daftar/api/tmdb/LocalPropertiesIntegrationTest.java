package prv.ferchichi.daftar.api.tmdb;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.context.config.ConfigDataEnvironmentPostProcessor;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.SystemEnvironmentPropertySource;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.FileSystemResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocalPropertiesIntegrationTest {

	@TempDir
	Path directory;

	@Test
	void allowsMissingLocalFileWithoutEmbeddingAToken() {
		assertTrue("".equals(loadToken(Map.of(), "local")));
	}

	@Test
	void loadsLocalTokenOnlyWithLocalProfile() throws IOException {
		Files.createDirectory(directory.resolve("config"));
		Files.writeString(directory.resolve("config/application-local.properties"), "tmdb.api.token=local-test");

		assertTrue("".equals(loadToken(Map.of())));
		assertTrue("local-test".equals(loadToken(Map.of(), "local")));
		assertTrue("env-test".equals(loadToken(Map.of("TMDB_API_TOKEN", "env-test"), "local")));
	}

	@ParameterizedTest
	@ValueSource(strings = {"config", "daftar-back/config"})
	void localTemplateResolvesExternalCloudCredentials(String configPath) throws IOException {
		Path config = directory.resolve(configPath);
		Path cloud = Files.createDirectories(config.resolve("cloud"));
		Files.copy(Path.of("config/workspace.properties"), config.resolve("workspace.properties"));
		Path key = Files.createFile(cloud.resolve("service-account.json"));
		Files.copy(Path.of("config/application-local.properties.example"),
				config.resolve("application-local.properties"));

		String property = "spring.cloud.gcp.credentials.location";
		assertNull(loadEnvironment(Map.of()).getProperty(property));
		String location = loadEnvironment(Map.of(), "local").getRequiredProperty(property);
		assertEquals(key.toRealPath(), resourceLoader().getResource(location).getFile().toPath().toRealPath());
	}

	@Test
	void devProfileNoLongerConfiguresCloudCredentials() {
		assertNull(loadEnvironment(Map.of(), "dev").getProperty("spring.cloud.gcp.credentials.location"));
	}

	private String loadToken(Map<String, Object> variables, String... profiles) {
		return loadEnvironment(variables, profiles).getProperty("tmdb.api.token");
	}

	private StandardEnvironment loadEnvironment(Map<String, Object> variables, String... profiles) {
		StandardEnvironment environment = new StandardEnvironment();
		environment.setActiveProfiles(profiles);
		environment.getPropertySources().remove(StandardEnvironment.SYSTEM_PROPERTIES_PROPERTY_SOURCE_NAME);
		String source = StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME;
		environment.getPropertySources().replace(source, new SystemEnvironmentPropertySource(source, variables));

		ConfigDataEnvironmentPostProcessor.applyTo(environment, resourceLoader(), null);
		return environment;
	}

	private DefaultResourceLoader resourceLoader() {
		// Isolate the developer's private file while loading the real application.properties.
		DefaultResourceLoader loader = new DefaultResourceLoader();
		loader.addProtocolResolver((location, ignored) -> location.startsWith("file:")
				? new FileSystemResource(directory.resolve(location.substring("file:".length()))) : null);
		return loader;
	}
}
