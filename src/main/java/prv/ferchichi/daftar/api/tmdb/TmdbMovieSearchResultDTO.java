package prv.ferchichi.daftar.api.tmdb;

public record TmdbMovieSearchResultDTO(
		Long id,
		String title,
		String originalTitle,
		String overview,
		String releaseDate,
		String originalLanguage,
		Double voteAverage,
		Integer voteCount,
		Double popularity,
		String posterPath,
		String backdropPath
) {
}
