package com.example.mortypracticas.repository;

import com.example.mortypracticas.model.Location;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LocationRepository extends JpaRepository<Location, Long> {
}
