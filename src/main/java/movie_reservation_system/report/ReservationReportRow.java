package movie_reservation_system.report;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ReservationReportRow(Long id, String userEmail, String movieTitle, String screenName,
                                   LocalDateTime showtimeStart, List<String> seats,
                                   BigDecimal totalPrice, String status, LocalDateTime createdAt) {}