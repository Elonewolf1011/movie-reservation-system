package movie_reservation_system.movie;

import lombok.RequiredArgsConstructor;
import movie_reservation_system.common.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;

    @Transactional
    public MovieResponse create(MovieRequest request) {
        Movie movie = new Movie();
        apply(movie, request);
        return MovieResponse.from(movieRepository.save(movie));
    }

    @Transactional(readOnly = true)
    public Page<MovieResponse> list(String genre, Pageable pageable) {
        Page<Movie> page = (genre == null || genre.isBlank())
                ? movieRepository.findAll(pageable)
                : movieRepository.findByGenreIgnoreCase(genre.trim(), pageable);
        return page.map(MovieResponse::from);
    }

    @Transactional(readOnly = true)
    public MovieResponse get(Long id) {
        return MovieResponse.from(findOrThrow(id));
    }

    @Transactional
    public MovieResponse update(Long id, MovieRequest request) {
        Movie movie = findOrThrow(id);
        apply(movie, request);
        return MovieResponse.from(movieRepository.save(movie));
    }

    @Transactional
    public void delete(Long id) {
        Movie movie = findOrThrow(id);
        movieRepository.delete(movie);
        movieRepository.flush();
    }

    private Movie findOrThrow(Long id) {
        return movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found: " + id));
    }

    private void apply(Movie movie, MovieRequest r) {
        movie.setTitle(r.title().trim());
        movie.setDescription(r.description());
        movie.setGenre(r.genre().trim());
        movie.setDurationMinutes(r.durationMinutes());
        movie.setPosterUrl(r.posterUrl());
    }
}