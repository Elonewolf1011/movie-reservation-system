package movie_reservation_system.reservation;

import movie_reservation_system.showtime.Showtime;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ReservationResponse(Long id, Long showtimeId, String movieTitle, String screenName,
                                  LocalDateTime startTime, List<String> seats,
                                  BigDecimal totalPrice, String status) {

    public static ReservationResponse from(Reservation r, List<String> seats) {
        Showtime s = r.getShowtime();
        return new ReservationResponse(r.getId(), s.getId(), s.getMovie().getTitle(),
                s.getScreen().getName(), s.getStartTime(), seats, r.getTotalPrice(),
                r.getStatus().name());
    }
}