package movie_reservation_system.reservation;

public record SeatStatusResponse(Long seatId, String label, boolean available) {}