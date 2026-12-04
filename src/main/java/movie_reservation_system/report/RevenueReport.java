package movie_reservation_system.report;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record RevenueReport(LocalDate from, LocalDate to, long totalReservations,
                            long totalSeatsSold, BigDecimal totalRevenue,
                            List<MovieRevenueRow> movies) {}