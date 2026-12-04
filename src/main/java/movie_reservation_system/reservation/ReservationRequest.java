package movie_reservation_system.reservation;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ReservationRequest(
        @NotNull Long showtimeId,
        @NotEmpty @Size(max = 10) List<@NotNull Long> seatIds) {}