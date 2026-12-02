package movie_reservation_system.seed;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import movie_reservation_system.movie.Movie;
import movie_reservation_system.movie.MovieRepository;
import movie_reservation_system.screen.ScreenRepository;
import movie_reservation_system.screen.ScreenRequest;
import movie_reservation_system.screen.ScreenService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private final MovieRepository movieRepository;
    private final ScreenRepository screenRepository;
    private final ScreenService screenService;

    @Value("${app.seed.enabled:true}")
    private boolean enabled;

    @Override
    public void run(ApplicationArguments args) {
        if (!enabled) {
            return;
        }
        seedMovies();
        seedScreens();
    }

    private void seedMovies() {
        if (movieRepository.count() > 0) {
            return;
        }
        List<Movie> movies = List.of(
                movie("Avengers: Doomsday", "Action", 165,
                        "Marvel Studios' next Avengers film."),
                movie("Dune: Part Three", "Sci-Fi", 150,
                        "The third chapter of the Dune saga."),
                movie("Spider-Man: Brand New Day", "Action", 150,
                        "Spider-Man returns in a new standalone adventure."),
                movie("Jumanji: Open World", "Adventure", 120,
                        "A new Jumanji adventure."),
                movie("The Angry Birds Movie 3", "Animation", 95,
                        "The birds and pigs are back for another animated adventure."),
                movie("Violent Night 2", "Action", 110,
                        "Santa returns for another action-packed holiday."),
                movie("Toy Story 5", "Animation", 100,
                        "Woody, Buzz and the gang return."),
                movie("The Super Mario Galaxy Movie", "Animation", 100,
                        "Mario and friends head into space."),
                movie("Supergirl", "Action", 125,
                        "Supergirl takes flight on the big screen."),
                movie("The Odyssey", "Adventure", 165,
                        "An epic retelling of the ancient Greek story."));
        movieRepository.saveAll(movies);
        log.info("Seeded {} movies", movies.size());
    }

    private void seedScreens() {
        if (screenRepository.count() > 0) {
            return;
        }
        List<ScreenRequest> screens = List.of(
                new ScreenRequest("Screen 1", 8, 12),
                new ScreenRequest("Screen 2", 8, 12),
                new ScreenRequest("Screen 3", 10, 14),
                new ScreenRequest("Screen 4", 10, 14),
                new ScreenRequest("Screen 5", 6, 10),
                new ScreenRequest("Screen 6", 6, 10),
                new ScreenRequest("Screen 7 (IMAX)", 12, 16),
                new ScreenRequest("Screen 8 (Gold)", 5, 8),
                new ScreenRequest("Screen 9", 7, 12),
                new ScreenRequest("Screen 10", 7, 12),
                new ScreenRequest("Screen 11", 9, 14),
                new ScreenRequest("Screen 12 (Lounge)", 4, 6));
        screens.forEach(screenService::create);
        log.info("Seeded {} screens", screens.size());
    }

    private Movie movie(String title, String genre, int minutes, String description) {
        Movie m = new Movie();
        m.setTitle(title);
        m.setGenre(genre);
        m.setDurationMinutes(minutes);
        m.setDescription(description);
        return m;
    }
}