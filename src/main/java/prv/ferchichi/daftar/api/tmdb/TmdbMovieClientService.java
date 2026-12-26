package prv.ferchichi.daftar.api.tmdb;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import prv.ferchichi.daftar.api.errors.ServerErrorException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class TmdbMovieClientService {

	private static final String SEARCH_MOVIE_PATH = "/search/movie";
	private static final String MOVIE_DETAILS_PATH = "/movie/{movieId}";
	private static final String APPEND_CREDITS = "credits";

	private final WebClient.Builder webClientBuilder;
	private final String tmdbApiBaseUrl;
	private final String tmdbApiToken;
	private final String tmdbApiLanguage;

	public TmdbMovieClientService(
			WebClient.Builder webClientBuilder,
			@Value("${tmdb.api.base-url:https://api.themoviedb.org/3}") String tmdbApiBaseUrl,
			@Value("${tmdb.api.token:}") String tmdbApiToken,
			@Value("${tmdb.api.language:en-US}") String tmdbApiLanguage) {
		this.webClientBuilder = webClientBuilder;
		this.tmdbApiBaseUrl = tmdbApiBaseUrl;
		this.tmdbApiToken = tmdbApiToken;
		this.tmdbApiLanguage = tmdbApiLanguage;
	}

	public Flux<TmdbMovieSearchResultDTO> searchMoviesByTitle(String title) {
		final String normalizedTitle = requireText(title, "title");

		return tmdbWebClient()
				.get()
				.uri(uriBuilder -> uriBuilder
						.path(SEARCH_MOVIE_PATH)
						.queryParam("query", normalizedTitle)
						.queryParam("include_adult", false)
						.queryParam("language", tmdbApiLanguage)
						.build())
				.retrieve()
				.onStatus(HttpStatusCode::isError, this::mapError)
				.bodyToMono(TmdbMovieSearchResponse.class)
				.flatMapMany(response -> Flux.fromIterable(response.results()))
				.map(this::toSearchResult);
	}

	public Mono<TmdbMovieDetailsDTO> getMovieDetailsById(Long movieId) {
		if (movieId == null) {
			return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "movieId is required"));
		}

		return tmdbWebClient()
				.get()
				.uri(uriBuilder -> uriBuilder
						.path(MOVIE_DETAILS_PATH)
						.queryParam("append_to_response", APPEND_CREDITS)
						.queryParam("language", tmdbApiLanguage)
						.build(movieId))
				.retrieve()
				.onStatus(HttpStatusCode::isError, this::mapError)
				.bodyToMono(TmdbMovieDetailsResponse.class)
				.map(this::toMovieDetails);
	}

	public Mono<TmdbMovieDetailsDTO> getMovieDetailsByTitle(String title) {
		final String normalizedTitle = requireText(title, "title");

		return searchMoviesByTitle(normalizedTitle)
				.next()
				.switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND,
						"No movie found for title: " + normalizedTitle)))
				.flatMap(movie -> getMovieDetailsById(movie.id()));
	}

	private WebClient tmdbWebClient() {
		if (tmdbApiToken == null || tmdbApiToken.isBlank()) {
			throw new ServerErrorException("TMDB API token is not configured. Set TMDB_API_TOKEN or tmdb.api.token.");
		}

		return webClientBuilder
				.clone()
				.baseUrl(tmdbApiBaseUrl)
				.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + tmdbApiToken)
				.defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
				.build();
	}

	private Mono<? extends Throwable> mapError(ClientResponse response) {
		return response.bodyToMono(TmdbErrorResponse.class)
				.defaultIfEmpty(new TmdbErrorResponse("TMDB request failed", response.statusCode().value(), false))
				.map(error -> new ResponseStatusException(response.statusCode(), error.statusMessage()));
	}

	private String requireText(String value, String fieldName) {
		if (value == null || value.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " is required");
		}

		return value.trim();
	}

	private TmdbMovieSearchResultDTO toSearchResult(TmdbMovieResponse response) {
		return new TmdbMovieSearchResultDTO(
				response.id(),
				response.title(),
				response.originalTitle(),
				response.overview(),
				response.releaseDate(),
				response.originalLanguage(),
				response.voteAverage(),
				response.voteCount(),
				response.popularity(),
				response.posterPath(),
				response.backdropPath());
	}

	private TmdbMovieDetailsDTO toMovieDetails(TmdbMovieDetailsResponse response) {
		return new TmdbMovieDetailsDTO(
				response.id(),
				response.title(),
				response.originalTitle(),
				response.overview(),
				response.releaseDate(),
				response.runtime(),
				response.status(),
				response.tagline(),
				response.originalLanguage(),
				response.voteAverage(),
				response.voteCount(),
				response.popularity(),
				response.posterPath(),
				response.backdropPath(),
				mapNames(response.genres()),
				mapNames(response.productionCountries()),
				mapDirectors(response.credits()),
				mapCast(response.credits()));
	}

	private List<String> mapNames(List<TmdbNamedResponse> values) {
		if (values == null || values.isEmpty()) {
			return List.of();
		}

		return values.stream()
				.map(TmdbNamedResponse::name)
				.toList();
	}

	private List<String> mapDirectors(TmdbCreditsResponse credits) {
		if (credits == null || credits.crew() == null || credits.crew().isEmpty()) {
			return List.of();
		}

		return credits.crew().stream()
				.filter(member -> "Director".equalsIgnoreCase(member.job()))
				.map(TmdbCrewResponse::name)
				.distinct()
				.toList();
	}

	private List<String> mapCast(TmdbCreditsResponse credits) {
		if (credits == null || credits.cast() == null || credits.cast().isEmpty()) {
			return List.of();
		}

		return credits.cast().stream()
				.map(TmdbCastResponse::name)
				.limit(10)
				.toList();
	}
}

@JsonIgnoreProperties(ignoreUnknown = true)
record TmdbMovieSearchResponse(List<TmdbMovieResponse> results) {

	TmdbMovieSearchResponse {
		results = results == null ? List.of() : results;
	}
}

@JsonIgnoreProperties(ignoreUnknown = true)
record TmdbMovieResponse(
		Long id,
		String title,
		@JsonProperty("original_title") String originalTitle,
		String overview,
		@JsonProperty("release_date") String releaseDate,
		@JsonProperty("original_language") String originalLanguage,
		@JsonProperty("vote_average") Double voteAverage,
		@JsonProperty("vote_count") Integer voteCount,
		Double popularity,
		@JsonProperty("poster_path") String posterPath,
		@JsonProperty("backdrop_path") String backdropPath
) {
}

@JsonIgnoreProperties(ignoreUnknown = true)
record TmdbMovieDetailsResponse(
		Long id,
		String title,
		@JsonProperty("original_title") String originalTitle,
		String overview,
		@JsonProperty("release_date") String releaseDate,
		Integer runtime,
		String status,
		String tagline,
		@JsonProperty("original_language") String originalLanguage,
		@JsonProperty("vote_average") Double voteAverage,
		@JsonProperty("vote_count") Integer voteCount,
		Double popularity,
		@JsonProperty("poster_path") String posterPath,
		@JsonProperty("backdrop_path") String backdropPath,
		List<TmdbNamedResponse> genres,
		@JsonProperty("production_countries") List<TmdbNamedResponse> productionCountries,
		TmdbCreditsResponse credits
) {
}

@JsonIgnoreProperties(ignoreUnknown = true)
record TmdbNamedResponse(String name) {
}

@JsonIgnoreProperties(ignoreUnknown = true)
record TmdbCreditsResponse(List<TmdbCrewResponse> crew, List<TmdbCastResponse> cast) {
}

@JsonIgnoreProperties(ignoreUnknown = true)
record TmdbCrewResponse(String name, String job) {
}

@JsonIgnoreProperties(ignoreUnknown = true)
record TmdbCastResponse(String name) {
}

@JsonIgnoreProperties(ignoreUnknown = true)
record TmdbErrorResponse(
		@JsonProperty("status_message") String statusMessage,
		@JsonProperty("status_code") Integer statusCode,
		Boolean success
) {
}
