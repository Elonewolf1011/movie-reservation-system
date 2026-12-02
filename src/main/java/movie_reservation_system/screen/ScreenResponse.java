package movie_reservation_system.screen;

public record ScreenResponse(Long id, String name, int totalRows, int seatsPerRow, int totalSeats) {

    public static ScreenResponse from(Screen s) {
        return new ScreenResponse(s.getId(), s.getName(), s.getTotalRows(), s.getSeatsPerRow(),
                s.getTotalRows() * s.getSeatsPerRow());
    }
}