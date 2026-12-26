package prv.ferchichi.daftar.api.tmdb;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class TmdbMovieSearchService {

	private final TmdbMovieClientService tmdbMovieClientService;

	public Flux<TmdbMovieSearchResultDTO> searchByTitle(String title) {
		return tmdbMovieClientService.searchMoviesByTitle(title);
	}

	public Mono<TmdbMovieDetailsDTO> getMovieDetailsById(Long movieId) {
		return tmdbMovieClientService.getMovieDetailsById(movieId);
	}

	public Mono<TmdbMovieDetailsDTO> getMovieDetails(String title, Long movieId) {
		if (movieId != null) {
			return getMovieDetailsById(movieId);
		}

		if (title != null && !title.isBlank()) {
			return tmdbMovieClientService.getMovieDetailsByTitle(title);
		}

		return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST,
				"Either title or movieId must be provided"));
	}
}
