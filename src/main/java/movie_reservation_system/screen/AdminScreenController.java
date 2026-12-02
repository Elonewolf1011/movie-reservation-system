package movie_reservation_system.screen;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/screens")
@RequiredArgsConstructor
public class AdminScreenController {

    private final ScreenService screenService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ScreenResponse create(@Valid @RequestBody ScreenRequest request) {
        return screenService.create(request);
    }

    @GetMapping
    public List<ScreenResponse> list() {
        return screenService.list();
    }

    @GetMapping("/{id}/seats")
    public List<String> seats(@PathVariable Long id) {
        return screenService.seatLabels(id);
    }
}