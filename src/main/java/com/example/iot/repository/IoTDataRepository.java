package com.example.iot.repository;

import com.example.iot.domain.IoTData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IoTDataRepository extends JpaRepository<IoTData, Long> {
}
