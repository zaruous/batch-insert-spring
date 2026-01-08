package com.example.iot.service;

import com.example.iot.domain.IoTData;
import com.example.iot.dto.IoTDataRequestDto;
import com.example.iot.repository.IoTDataRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IoTDataServiceTest {

    @Mock
    private IoTDataRepository repository;

    @InjectMocks
    private IoTDataService service;

    @Test
    @DisplayName("단일 데이터 저장 성공")
    void saveData() {
        // given
        IoTDataRequestDto dto = new IoTDataRequestDto();
        dto.setDeviceId("TEST-001");
        dto.setSensorValue(10.5);
        dto.setStatus("OK");
        dto.setCollectedAt(LocalDateTime.now());

        IoTData entity = dto.toEntity();
        when(repository.save(any(IoTData.class))).thenReturn(entity);

        // when
        IoTData result = service.saveData(dto);

        // then
        assertThat(result.getDeviceId()).isEqualTo(dto.getDeviceId());
        verify(repository).save(any(IoTData.class));
    }

    @Test
    @DisplayName("배치 데이터 저장 성공")
    void saveBatchData() {
        // given
        IoTDataRequestDto dto1 = new IoTDataRequestDto();
        dto1.setDeviceId("TEST-001");
        IoTDataRequestDto dto2 = new IoTDataRequestDto();
        dto2.setDeviceId("TEST-002");
        List<IoTDataRequestDto> dtos = Arrays.asList(dto1, dto2);

        List<IoTData> entities = Arrays.asList(dto1.toEntity(), dto2.toEntity());
        when(repository.saveAll(anyList())).thenReturn(entities);

        // when
        List<IoTData> result = service.saveBatchData(dtos);

        // then
        assertThat(result).hasSize(2);
        verify(repository).saveAll(anyList());
    }

    @Test
    @DisplayName("비동기 데이터 저장 성공")
    void saveDataAsync() throws ExecutionException, InterruptedException {
        // given
        IoTDataRequestDto dto = new IoTDataRequestDto();
        dto.setDeviceId("ASYNC-001");
        List<IoTDataRequestDto> dtos = Arrays.asList(dto);

        List<IoTData> entities = Arrays.asList(dto.toEntity());
        when(repository.saveAll(anyList())).thenReturn(entities);

        // when
        CompletableFuture<List<IoTData>> future = service.saveDataAsync(dtos);

        // then
        List<IoTData> result = future.get();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getDeviceId()).isEqualTo("ASYNC-001");
        verify(repository).saveAll(anyList());
    }
}
