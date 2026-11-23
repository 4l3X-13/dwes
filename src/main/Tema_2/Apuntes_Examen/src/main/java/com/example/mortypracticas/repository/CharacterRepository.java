package com.example.mortypracticas.repository;

import com.example.mortypracticas.model.Character;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CharacterRepository extends JpaRepository<Character, Long> {

    @Query("""
            select c from Character c
            left join c.location l
            where (:name is null or lower(c.name) like lower(concat('%', :name, '%')))
              and (:locationName is null or lower(l.name) like lower(concat('%', :locationName, '%')))
            order by c.name
            """)
    List<Character> search(@Param("name") String name, @Param("locationName") String locationName);
}
