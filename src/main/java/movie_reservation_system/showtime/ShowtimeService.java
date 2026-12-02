package movie_reservation_system.showtime;

import lombok.RequiredArgsConstructor;
import movie_reservation_system.common.ConflictException;
import movie_reservation_system.common.ResourceNotFoundException;
import movie_reservation_system.movie.Movie;
import movie_reservation_system.movie.MovieRepository;
import movie_reservation_system.screen.Screen;
import movie_reservation_system.screen.ScreenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShowtimeService {

    private final ShowtimeRepository showtimeRepository;
    private final MovieRepository movieRepository;
    private final ScreenRepository screenRepository;

    @Transactional
    public ShowtimeResponse create(ShowtimeRequest request) {
        Movie movie = movieRepository.findById(request.movieId())
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found: " + request.movieId()));
        Screen screen = screenRepository.findById(request.screenId())
                .orElseThrow(() -> new ResourceNotFoundException("Screen not found: " + request.screenId()));

        LocalDateTime start = request.startTime();
        LocalDateTime end = start.plusMinutes(movie.getDurationMinutes());

        if (showtimeRepository.existsOverlap(screen.getId(), start, end)) {
            throw new ConflictException(screen.getName() + " already has a showtime between " + start + " and " + end);
        }

        Showtime showtime = new Showtime();
        showtime.setMovie(movie);
        showtime.setScreen(screen);
        showtime.setStartTime(start);
        showtime.setEndTime(end);
        showtime.setPrice(request.price());
        return ShowtimeResponse.from(showtimeRepository.save(showtime));
    }

    @Transactional(readOnly = true)
    public List<ShowtimeResponse> list(Long movieId, LocalDate date) {
        LocalDateTime from = (date != null) ? date.atStartOfDay() : LocalDateTime.now();
        LocalDateTime to = (date != null) ? from.plusDays(1) : from.plusDays(30);

        List<Showtime> showtimes = (movieId != null)
                ? showtimeRepository.findByMovieIdAndStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTime(movieId, from, to)
                : showtimeRepository.findByStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTime(from, to);

        return showtimes.stream().map(ShowtimeResponse::from).toList();
    }

    @Transactional
    public void delete(Long id) {
        if (!showtimeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Showtime not found: " + id);
        }
        showtimeRepository.deleteById(id);
    }
}