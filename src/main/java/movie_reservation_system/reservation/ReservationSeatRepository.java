package movie_reservation_system.reservation;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface ReservationSeatRepository extends JpaRepository<ReservationSeat, Long> {

    @Query("select rs.seat.id from ReservationSeat rs where rs.showtime.id = :showtimeId")
    List<Long> findBookedSeatIds(@Param("showtimeId") Long showtimeId);

    @EntityGraph(attributePaths = {"seat"})
    List<ReservationSeat> findByReservationIdIn(Collection<Long> reservationIds);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from ReservationSeat rs where rs.reservation.id = :reservationId")
    void deleteByReservationId(@Param("reservationId") Long reservationId);
}