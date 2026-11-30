package daw2.dwes.morty1.repository;

import daw2.dwes.morty1.model.Character;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CharacterRepository extends JpaRepository<Character, Long> {

    @Query("select distinct c from Character c left join fetch c.location left join fetch c.episodes where c.id = :id")
    Optional<Character> findWithDetailsById(@Param("id") Long id);

    @Query("""
            select distinct c from Character c
            left join c.location l
            where (:name = '' or lower(c.name) like lower(concat('%', :name, '%')))
              and (:locationName = '' or lower(l.name) like lower(concat(:locationName, '%')))
            """)
    List<Character> search(@Param("name") String name, @Param("locationName") String locationName);
}
