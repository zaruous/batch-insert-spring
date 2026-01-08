package com.example.iot.repository;

import com.example.iot.config.JpaConfig;
import com.example.iot.domain.IoTData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(JpaConfig.class)
class IoTDataRepositoryTest {

    @Autowired
    private IoTDataRepository repository;

    @Test
    @DisplayName("데이터 저장 및 조회")
    void saveAndFind() {
        // given
        IoTData data = IoTData.builder()
                .deviceId("REPO-TEST-001")
                .sensorValue(55.5)
                .status("WARNING")
                .collectedAt(LocalDateTime.now())
                .build();

        // when
        repository.save(data);
        List<IoTData> all = repository.findAll();

        // then
        assertThat(all).hasSize(1);
        assertThat(all.get(0).getDeviceId()).isEqualTo("REPO-TEST-001");
        assertThat(all.get(0).getCreatedAt()).isNotNull(); // Auditing check
    }
}
