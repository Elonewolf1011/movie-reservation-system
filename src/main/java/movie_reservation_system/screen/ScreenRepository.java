package movie_reservation_system.screen;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ScreenRepository extends JpaRepository<Screen, Long> {
    boolean existsByName(String name);
}