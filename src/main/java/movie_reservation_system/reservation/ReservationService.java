package movie_reservation_system.reservation;

import movie_reservation_system.common.ConflictException;
import movie_reservation_system.common.ResourceNotFoundException;
import movie_reservation_system.screen.Seat;
import movie_reservation_system.screen.SeatRepository;
import movie_reservation_system.showtime.Showtime;
import movie_reservation_system.showtime.ShowtimeRepository;
import movie_reservation_system.user.User;
import movie_reservation_system.user.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ReservationSeatRepository reservationSeatRepository;
    private final ShowtimeRepository showtimeRepository;
    private final SeatRepository seatRepository;
    private final UserRepository userRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              ReservationSeatRepository reservationSeatRepository,
                              ShowtimeRepository showtimeRepository,
                              SeatRepository seatRepository,
                              UserRepository userRepository) {
        this.reservationRepository = reservationRepository;
        this.reservationSeatRepository = reservationSeatRepository;
        this.showtimeRepository = showtimeRepository;
        this.seatRepository = seatRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<SeatStatusResponse> seatMap(Long showtimeId) {
        Showtime showtime = showtimeRepository.findById(showtimeId)
                .orElseThrow(() -> new ResourceNotFoundException("Showtime not found: " + showtimeId));

        Set<Long> booked = new HashSet<>(reservationSeatRepository.findBookedSeatIds(showtimeId));
        List<Seat> seats = seatRepository
                .findByScreenIdOrderByRowLabelAscSeatNumberAsc(showtime.getScreen().getId());

        List<SeatStatusResponse> result = new ArrayList<>();
        for (Seat seat : seats) {
            result.add(new SeatStatusResponse(seat.getId(), label(seat), !booked.contains(seat.getId())));
        }
        return result;
    }

    @Transactional
    public ReservationResponse book(String email, ReservationRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Showtime showtime = showtimeRepository.findById(request.showtimeId())
                .orElseThrow(() -> new ResourceNotFoundException("Showtime not found: " + request.showtimeId()));

        if (!showtime.getStartTime().isAfter(LocalDateTime.now())) {
            throw new ConflictException("Showtime has already started");
        }

        List<Long> seatIds = new ArrayList<>(new LinkedHashSet<>(request.seatIds()));
        List<Seat> seats = seatRepository.findAllById(seatIds);
        if (seats.size() != seatIds.size()) {
            throw new ResourceNotFoundException("One or more seats do not exist");
        }

        Long screenId = showtime.getScreen().getId();
        for (Seat seat : seats) {
            if (!seat.getScreen().getId().equals(screenId)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Seat " + label(seat) + " does not belong to this showtime's screen");
            }
        }

        Set<Long> taken = new HashSet<>(reservationSeatRepository.findBookedSeatIds(showtime.getId()));
        List<String> clashes = new ArrayList<>();
        for (Seat seat : seats) {
            if (taken.contains(seat.getId())) {
                clashes.add(label(seat));
            }
        }
        if (!clashes.isEmpty()) {
            Collections.sort(clashes);
            throw new ConflictException("Seats already booked: " + String.join(", ", clashes));
        }

        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setShowtime(showtime);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setTotalPrice(showtime.getPrice().multiply(BigDecimal.valueOf(seats.size())));
        reservationRepository.save(reservation);

        List<ReservationSeat> rows = new ArrayList<>();
        for (Seat seat : seats) {
            ReservationSeat rs = new ReservationSeat();
            rs.setReservation(reservation);
            rs.setShowtime(showtime);
            rs.setSeat(seat);
            rows.add(rs);
        }
        try {
            reservationSeatRepository.saveAll(rows);
            reservationSeatRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("Some seats were just booked by someone else. Please choose different seats.");
        }

        return ReservationResponse.from(reservation, sortedLabels(seats));
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> myUpcoming(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        List<Reservation> reservations = reservationRepository
                .findByUserIdAndStatusAndShowtimeStartTimeAfterOrderByShowtimeStartTime(
                        user.getId(), ReservationStatus.CONFIRMED, LocalDateTime.now());

        List<ReservationResponse> result = new ArrayList<>();
        if (reservations.isEmpty()) {
            return result;
        }

        List<Long> ids = new ArrayList<>();
        for (Reservation r : reservations) {
            ids.add(r.getId());
        }

        Map<Long, List<Seat>> seatsByReservation = new HashMap<>();
        for (ReservationSeat rs : reservationSeatRepository.findByReservationIdIn(ids)) {
            seatsByReservation
                    .computeIfAbsent(rs.getReservation().getId(), k -> new ArrayList<>())
                    .add(rs.getSeat());
        }

        for (Reservation r : reservations) {
            List<Seat> seats = seatsByReservation.getOrDefault(r.getId(), new ArrayList<>());
            result.add(ReservationResponse.from(r, sortedLabels(seats)));
        }
        return result;
    }

    @Transactional
    public void cancel(String email, Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found: " + reservationId));

        if (!reservation.getUser().getEmail().equals(email)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You can only cancel your own reservations");
        }
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("Reservation is already cancelled");
        }
        if (!reservation.getShowtime().getStartTime().isAfter(LocalDateTime.now())) {
            throw new ConflictException("Showtime has already started; reservation cannot be cancelled");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation.setCancelledAt(LocalDateTime.now());
        reservationRepository.save(reservation);
        reservationSeatRepository.deleteByReservationId(reservationId);
    }

    private String label(Seat seat) {
        return seat.getRowLabel() + seat.getSeatNumber();
    }

    private List<String> sortedLabels(Collection<Seat> seats) {
        List<Seat> sorted = new ArrayList<>(seats);
        sorted.sort((a, b) -> {
            int byRow = a.getRowLabel().compareTo(b.getRowLabel());
            if (byRow != 0) {
                return byRow;
            }
            return Integer.compare(a.getSeatNumber(), b.getSeatNumber());
        });

        List<String> labels = new ArrayList<>();
        for (Seat seat : sorted) {
            labels.add(label(seat));
        }
        return labels;
    }
}