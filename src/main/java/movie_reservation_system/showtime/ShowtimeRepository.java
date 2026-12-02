package movie_reservation_system.showtime;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {

    @Query("select count(s) > 0 from Showtime s "
            + "where s.screen.id = :screenId and s.startTime < :end and s.endTime > :start")
    boolean existsOverlap(@Param("screenId") Long screenId,
                          @Param("start") LocalDateTime start,
                          @Param("end") LocalDateTime end);

    @EntityGraph(attributePaths = {"movie", "screen"})
    List<Showtime> findByStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTime(
            LocalDateTime from, LocalDateTime to);

    @EntityGraph(attributePaths = {"movie", "screen"})
    List<Showtime> findByMovieIdAndStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTime(
            Long movieId, LocalDateTime from, LocalDateTime to);
}