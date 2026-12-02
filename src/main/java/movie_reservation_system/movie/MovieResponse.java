package movie_reservation_system.movie;

public record MovieResponse(Long id, String title, String description, String genre,
                            int durationMinutes, String posterUrl) {

    public static MovieResponse from(Movie m) {
        return new MovieResponse(m.getId(), m.getTitle(), m.getDescription(), m.getGenre(),
                m.getDurationMinutes(), m.getPosterUrl());
    }
}