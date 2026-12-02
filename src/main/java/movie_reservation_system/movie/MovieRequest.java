package movie_reservation_system.movie;

import jakarta.validation.constraints.*;

public record MovieRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 2000) String description,
        @NotBlank @Size(max = 50) String genre,
        @NotNull @Min(1) @Max(600) Integer durationMinutes,
        @Size(max = 500) String posterUrl) {}