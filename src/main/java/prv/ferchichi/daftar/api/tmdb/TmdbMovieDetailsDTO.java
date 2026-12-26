package prv.ferchichi.daftar.api.tmdb;

import java.util.List;

public record TmdbMovieDetailsDTO(
		Long id,
		String title,
		String originalTitle,
		String overview,
		String releaseDate,
		Integer runtime,
		String status,
		String tagline,
		String originalLanguage,
		Double voteAverage,
		Integer voteCount,
		Double popularity,
		String posterPath,
		String backdropPath,
		List<String> genres,
		List<String> productionCountries,
		List<String> directors,
		List<String> cast
) {
}
