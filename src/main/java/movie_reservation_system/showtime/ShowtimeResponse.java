package movie_reservation_system.showtime;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ShowtimeResponse(Long id, Long movieId, String movieTitle, Long screenId,
                               String screenName, LocalDateTime startTime, LocalDateTime endTime,
                               BigDecimal price) {

    public static ShowtimeResponse from(Showtime s) {
        return new ShowtimeResponse(s.getId(), s.getMovie().getId(), s.getMovie().getTitle(),
                s.getScreen().getId(), s.getScreen().getName(), s.getStartTime(), s.getEndTime(),
                s.getPrice());
    }
}