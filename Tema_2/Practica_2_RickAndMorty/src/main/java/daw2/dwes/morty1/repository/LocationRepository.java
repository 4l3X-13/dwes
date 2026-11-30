package daw2.dwes.morty1.repository;

import daw2.dwes.morty1.model.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface LocationRepository extends JpaRepository<Location, Long> {

    Optional<Location> findFirstByOrderByIdAsc();
    Optional<Location> findFirstByIdNotOrderByIdAsc(Long id);

    @Query("select distinct l from Location l left join fetch l.characters where l.id = :id")
    Optional<Location> findWithCharactersById(@Param("id") Long id);
}
