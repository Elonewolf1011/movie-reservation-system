package movie_reservation_system.report;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import movie_reservation_system.reservation.Reservation;
import movie_reservation_system.reservation.ReservationStatus;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class ReportRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public List<Reservation> findReservations(ReservationStatus status, Long movieId,
                                              LocalDateTime from, LocalDateTime to,
                                              int offset, int limit) {
        StringBuilder jpql = new StringBuilder(
                "select r from Reservation r "
              + "join fetch r.user "
              + "join fetch r.showtime s "
              + "join fetch s.movie "
              + "join fetch s.screen "
              + "where r.createdAt >= :from and r.createdAt < :to");
        if (status != null) {
            jpql.append(" and r.status = :status");
        }
        if (movieId != null) {
            jpql.append(" and s.movie.id = :movieId");
        }
        jpql.append(" order by r.createdAt desc, r.id desc");

        TypedQuery<Reservation> query = entityManager.createQuery(jpql.toString(), Reservation.class);
        query.setParameter("from", from);
        query.setParameter("to", to);
        if (status != null) {
            query.setParameter("status", status);
        }
        if (movieId != null) {
            query.setParameter("movieId", movieId);
        }
        query.setFirstResult(offset);
        query.setMaxResults(limit);
        return query.getResultList();
    }

    public long countReservations(ReservationStatus status, Long movieId,
                                  LocalDateTime from, LocalDateTime to) {
        StringBuilder jpql = new StringBuilder(
                "select count(r) from Reservation r join r.showtime s "
              + "where r.createdAt >= :from and r.createdAt < :to");
        if (status != null) {
            jpql.append(" and r.status = :status");
        }
        if (movieId != null) {
            jpql.append(" and s.movie.id = :movieId");
        }

        TypedQuery<Long> query = entityManager.createQuery(jpql.toString(), Long.class);
        query.setParameter("from", from);
        query.setParameter("to", to);
        if (status != null) {
            query.setParameter("status", status);
        }
        if (movieId != null) {
            query.setParameter("movieId", movieId);
        }
        return query.getSingleResult();
    }

    public Map<Long, Long> bookedSeatCounts(Collection<Long> showtimeIds) {
        Map<Long, Long> result = new HashMap<>();
        if (showtimeIds.isEmpty()) {
            return result;
        }
        List<Object[]> rows = entityManager.createQuery(
                "select rs.showtime.id, count(rs.id) from ReservationSeat rs "
              + "where rs.showtime.id in :ids group by rs.showtime.id", Object[].class)
                .setParameter("ids", showtimeIds)
                .getResultList();
        for (Object[] row : rows) {
            result.put(((Number) row[0]).longValue(), ((Number) row[1]).longValue());
        }
        return result;
    }

    public List<Object[]> revenueByMovie(LocalDateTime from, LocalDateTime to) {
        return entityManager.createQuery(
                "select m.id, m.title, count(distinct r.id), count(rs.id), sum(s.price) "
              + "from ReservationSeat rs "
              + "join rs.reservation r "
              + "join rs.showtime s "
              + "join s.movie m "
              + "where r.status = :status and r.createdAt >= :from and r.createdAt < :to "
              + "group by m.id, m.title "
              + "order by sum(s.price) desc", Object[].class)
                .setParameter("status", ReservationStatus.CONFIRMED)
                .setParameter("from", from)
                .setParameter("to", to)
                .getResultList();
    }
}