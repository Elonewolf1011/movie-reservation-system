package movie_reservation_system.movie;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/movies")
@RequiredArgsConstructor
public class MovieController {

    private final MovieService movieService;

    @GetMapping
    public PagedModel<MovieResponse> list(@RequestParam(required = false) String genre,
                                          @PageableDefault(size = 10, sort = "title") Pageable pageable) {
        return new PagedModel<>(movieService.list(genre, pageable));
    }

    @GetMapping("/{id}")
    public MovieResponse get(@PathVariable Long id) {
        return movieService.get(id);
    }
}