package movie_reservation_system.report;

import java.math.BigDecimal;

public record MovieRevenueRow(Long movieId, String movieTitle, long reservations,
                              long seatsSold, BigDecimal revenue) {}