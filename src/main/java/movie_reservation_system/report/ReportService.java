package movie_reservation_system.report;

import movie_reservation_system.reservation.Reservation;
import movie_reservation_system.reservation.ReservationSeat;
import movie_reservation_system.reservation.ReservationSeatRepository;
import movie_reservation_system.reservation.ReservationStatus;
import movie_reservation_system.screen.Seat;
import movie_reservation_system.showtime.Showtime;
import movie_reservation_system.showtime.ShowtimeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final ShowtimeRepository showtimeRepository;
    private final ReservationSeatRepository reservationSeatRepository;

    public ReportService(ReportRepository reportRepository,
                         ShowtimeRepository showtimeRepository,
                         ReservationSeatRepository reservationSeatRepository) {
        this.reportRepository = reportRepository;
        this.showtimeRepository = showtimeRepository;
        this.reservationSeatRepository = reservationSeatRepository;
    }

    @Transactional(readOnly = true)
    public Page<ReservationReportRow> reservations(ReservationStatus status, Long movieId,
                                                   LocalDate from, LocalDate to,
                                                   int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "page must be 0 or more and size must be between 1 and 100");
        }
        LocalDate end = (to != null) ? to : LocalDate.now();
        LocalDate start = (from != null) ? from : end.minusDays(29);
        checkRange(start, end);

        LocalDateTime fromTime = start.atStartOfDay();
        LocalDateTime toTime = end.plusDays(1).atStartOfDay();

        long total = reportRepository.countReservations(status, movieId, fromTime, toTime);
        List<Reservation> reservations = reportRepository.findReservations(
                status, movieId, fromTime, toTime, page * size, size);

        Map<Long, List<Seat>> seatsByReservation = new HashMap<>();
        if (!reservations.isEmpty()) {
            List<Long> ids = new ArrayList<>();
            for (Reservation r : reservations) {
                ids.add(r.getId());
            }
            for (ReservationSeat rs : reservationSeatRepository.findByReservationIdIn(ids)) {
                seatsByReservation
                        .computeIfAbsent(rs.getReservation().getId(), k -> new ArrayList<>())
                        .add(rs.getSeat());
            }
        }

        List<ReservationReportRow> rows = new ArrayList<>();
        for (Reservation r : reservations) {
            List<Seat> seats = seatsByReservation.getOrDefault(r.getId(), new ArrayList<>());
            Showtime s = r.getShowtime();
            rows.add(new ReservationReportRow(r.getId(), r.getUser().getEmail(),
                    s.getMovie().getTitle(), s.getScreen().getName(), s.getStartTime(),
                    labels(seats), r.getTotalPrice(), r.getStatus().name(), r.getCreatedAt()));
        }
        return new PageImpl<>(rows, PageRequest.of(page, size), total);
    }

    @Transactional(readOnly = true)
    public List<ShowtimeCapacityRow> capacity(LocalDate date) {
        LocalDateTime from = (date != null) ? date.atStartOfDay() : LocalDateTime.now();
        LocalDateTime to = (date != null) ? from.plusDays(1) : from.plusDays(30);

        List<Showtime> showtimes = showtimeRepository
                .findByStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTime(from, to);

        List<Long> ids = new ArrayList<>();
        for (Showtime s : showtimes) {
            ids.add(s.getId());
        }
        Map<Long, Long> booked = reportRepository.bookedSeatCounts(ids);

        List<ShowtimeCapacityRow> rows = new ArrayList<>();
        for (Showtime s : showtimes) {
            int totalSeats = s.getScreen().getTotalRows() * s.getScreen().getSeatsPerRow();
            long bookedSeats = booked.getOrDefault(s.getId(), 0L);
            double occupancy = (totalSeats == 0)
                    ? 0.0
                    : Math.round(bookedSeats * 1000.0 / totalSeats) / 10.0;
            rows.add(new ShowtimeCapacityRow(s.getId(), s.getMovie().getTitle(),
                    s.getScreen().getName(), s.getStartTime(), totalSeats, bookedSeats,
                    totalSeats - bookedSeats, occupancy));
        }
        return rows;
    }

    @Transactional(readOnly = true)
    public RevenueReport revenue(LocalDate from, LocalDate to) {
        LocalDate end = (to != null) ? to : LocalDate.now();
        LocalDate start = (from != null) ? from : end.minusDays(29);
        checkRange(start, end);

        List<Object[]> data = reportRepository.revenueByMovie(
                start.atStartOfDay(), end.plusDays(1).atStartOfDay());

        List<MovieRevenueRow> movies = new ArrayList<>();
        long totalReservations = 0;
        long totalSeats = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;

        for (Object[] row : data) {
            long movieId = ((Number) row[0]).longValue();
            String title = (String) row[1];
            long reservations = ((Number) row[2]).longValue();
            long seats = ((Number) row[3]).longValue();
            BigDecimal revenue = (BigDecimal) row[4];

            movies.add(new MovieRevenueRow(movieId, title, reservations, seats, revenue));
            totalReservations += reservations;
            totalSeats += seats;
            totalRevenue = totalRevenue.add(revenue);
        }
        return new RevenueReport(start, end, totalReservations, totalSeats, totalRevenue, movies);
    }

    private void checkRange(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "'from' must not be after 'to'");
        }
    }

    private List<String> labels(List<Seat> seats) {
        List<Seat> sorted = new ArrayList<>(seats);
        sorted.sort((a, b) -> {
            int byRow = a.getRowLabel().compareTo(b.getRowLabel());
            if (byRow != 0) {
                return byRow;
            }
            return Integer.compare(a.getSeatNumber(), b.getSeatNumber());
        });
        List<String> result = new ArrayList<>();
        for (Seat seat : sorted) {
            result.add(seat.getRowLabel() + seat.getSeatNumber());
        }
        return result;
    }
}