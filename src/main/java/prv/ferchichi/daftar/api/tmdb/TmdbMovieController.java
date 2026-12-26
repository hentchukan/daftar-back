package prv.ferchichi.daftar.api.tmdb;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/v1/movies")
@RequiredArgsConstructor
public class TmdbMovieController {

	private final TmdbMovieSearchService tmdbMovieSearchService;

	@GetMapping("/search")
	public Flux<TmdbMovieSearchResultDTO> searchMovies(@RequestParam(name = "title") String title) {
		return tmdbMovieSearchService.searchByTitle(title);
	}

	@GetMapping("/details")
	public Mono<TmdbMovieDetailsDTO> getMovieDetails(
			@RequestParam(name = "title", required = false) String title,
			@RequestParam(name = "movieId", required = false) Long movieId) {
		return tmdbMovieSearchService.getMovieDetails(title, movieId);
	}

	@GetMapping("/{movieId}")
	public Mono<TmdbMovieDetailsDTO> getMovieDetailsById(@PathVariable Long movieId) {
		return tmdbMovieSearchService.getMovieDetailsById(movieId);
	}
}
