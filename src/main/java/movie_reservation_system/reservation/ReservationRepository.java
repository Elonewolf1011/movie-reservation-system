package movie_reservation_system.reservation;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @EntityGraph(attributePaths = {"showtime", "showtime.movie", "showtime.screen"})
    List<Reservation> findByUserIdAndStatusAndShowtimeStartTimeAfterOrderByShowtimeStartTime(
            Long userId, ReservationStatus status, LocalDateTime now);
}