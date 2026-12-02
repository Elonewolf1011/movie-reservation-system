package movie_reservation_system.screen;

import lombok.RequiredArgsConstructor;
import movie_reservation_system.common.ConflictException;
import movie_reservation_system.common.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ScreenService {

    private final ScreenRepository screenRepository;
    private final SeatRepository seatRepository;

    @Transactional
    public ScreenResponse create(ScreenRequest request) {
        String name = request.name().trim();
        if (screenRepository.existsByName(name)) {
            throw new ConflictException("Screen already exists: " + name);
        }

        Screen screen = new Screen();
        screen.setName(name);
        screen.setTotalRows(request.totalRows());
        screen.setSeatsPerRow(request.seatsPerRow());
        screenRepository.save(screen);

        List<Seat> seats = new ArrayList<>();
        for (int r = 0; r < request.totalRows(); r++) {
            String rowLabel = String.valueOf((char) ('A' + r));
            for (int n = 1; n <= request.seatsPerRow(); n++) {
                Seat seat = new Seat();
                seat.setScreen(screen);
                seat.setRowLabel(rowLabel);
                seat.setSeatNumber(n);
                seats.add(seat);
            }
        }
        seatRepository.saveAll(seats);

        return ScreenResponse.from(screen);
    }

    @Transactional(readOnly = true)
    public List<ScreenResponse> list() {
        return screenRepository.findAll().stream().map(ScreenResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<String> seatLabels(Long screenId) {
        if (!screenRepository.existsById(screenId)) {
            throw new ResourceNotFoundException("Screen not found: " + screenId);
        }
        return seatRepository.findByScreenIdOrderByRowLabelAscSeatNumberAsc(screenId).stream()
                .map(s -> s.getRowLabel() + s.getSeatNumber())
                .toList();
    }
}