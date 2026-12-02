package movie_reservation_system.user;

public record UserResponse(Long id, String email, String fullName, Role role) {}