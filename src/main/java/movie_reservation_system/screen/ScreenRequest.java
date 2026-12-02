package movie_reservation_system.screen;

import jakarta.validation.constraints.*;

public record ScreenRequest(
        @NotBlank @Size(max = 50) String name,
        @NotNull @Min(1) @Max(26) Integer totalRows,
        @NotNull @Min(1) @Max(50) Integer seatsPerRow) {}