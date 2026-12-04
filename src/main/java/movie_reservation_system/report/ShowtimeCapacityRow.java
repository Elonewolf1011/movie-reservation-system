package movie_reservation_system.report;

import java.time.LocalDateTime;

public record ShowtimeCapacityRow(Long showtimeId, String movieTitle, String screenName,
                                  LocalDateTime startTime, int totalSeats, long bookedSeats,
                                  long availableSeats, double occupancyPercent) {}