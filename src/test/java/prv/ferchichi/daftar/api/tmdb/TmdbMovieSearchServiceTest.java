package prv.ferchichi.daftar.api.tmdb;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TmdbMovieSearchServiceTest {

	@Mock
	private TmdbMovieClientService tmdbMovieClientService;

	@InjectMocks
	private TmdbMovieSearchService tmdbMovieSearchService;

	@Test
	void shouldDelegateTitleSearchToClient() {
		TmdbMovieSearchResultDTO result = new TmdbMovieSearchResultDTO(
				1L,
				"Dune",
				"Dune",
				"Sci-fi epic",
				"2021-09-15",
				"en",
				8.2,
				1000,
				12.4,
				"/poster.jpg",
				"/backdrop.jpg");

		when(tmdbMovieClientService.searchMoviesByTitle("dun")).thenReturn(Flux.just(result));

		StepVerifier.create(tmdbMovieSearchService.searchByTitle("dun"))
				.expectNext(result)
				.verifyComplete();
	}

	@Test
	void shouldGetMovieDetailsByMovieIdWhenProvided() {
		TmdbMovieDetailsDTO details = movieDetails();
		when(tmdbMovieClientService.getMovieDetailsById(42L)).thenReturn(Mono.just(details));

		StepVerifier.create(tmdbMovieSearchService.getMovieDetails(null, 42L))
				.expectNext(details)
				.verifyComplete();
	}

	@Test
	void shouldGetMovieDetailsByTitleWhenMovieIdMissing() {
		TmdbMovieDetailsDTO details = movieDetails();
		when(tmdbMovieClientService.getMovieDetailsByTitle("dune")).thenReturn(Mono.just(details));

		StepVerifier.create(tmdbMovieSearchService.getMovieDetails("dune", null))
				.expectNext(details)
				.verifyComplete();
	}

	@Test
	void shouldRejectLookupWithoutTitleOrMovieId() {
		StepVerifier.create(tmdbMovieSearchService.getMovieDetails(" ", null))
				.expectErrorMatches(error -> error instanceof ResponseStatusException responseStatusException
						&& responseStatusException.getStatusCode().value() == 400
						&& "Either title or movieId must be provided".equals(responseStatusException.getReason()))
				.verify();
	}

	private TmdbMovieDetailsDTO movieDetails() {
		return new TmdbMovieDetailsDTO(
				42L,
				"Dune",
				"Dune",
				"Sci-fi epic",
				"2021-09-15",
				155,
				"Released",
				"Beyond fear, destiny awaits.",
				"en",
				8.2,
				1000,
				12.4,
				"/poster.jpg",
				"/backdrop.jpg",
				List.of("Science Fiction", "Adventure"),
				List.of("United States of America"),
				List.of("Denis Villeneuve"),
				List.of("Timothee Chalamet", "Rebecca Ferguson"));
	}
}
