package movie_reservation_system.reservation;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/showtimes")
@RequiredArgsConstructor
public class ShowtimeSeatController {

    private final ReservationService reservationService;

    @GetMapping("/{id}/seats")
    public List<SeatStatusResponse> seats(@PathVariable Long id) {
        return reservationService.seatMap(id);
    }
}