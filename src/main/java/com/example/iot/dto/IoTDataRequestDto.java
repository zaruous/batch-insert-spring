package com.example.iot.dto;

import com.example.iot.domain.IoTData;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class IoTDataRequestDto {

    @NotNull(message = "Device ID cannot be null")
    @Size(min = 1, max = 50, message = "Device ID must be between 1 and 50 characters")
    private String deviceId;

    @NotNull(message = "Sensor value cannot be null")
    private Double sensorValue;

    @NotNull(message = "Status cannot be null")
    private String status;

    @NotNull(message = "Collected time cannot be null")
    @PastOrPresent(message = "Collected time cannot be in the future")
    private LocalDateTime collectedAt;

    public IoTData toEntity() {
        return IoTData.builder()
                .deviceId(this.deviceId)
                .sensorValue(this.sensorValue)
                .status(this.status)
                .collectedAt(this.collectedAt)
                .build();
    }
}
