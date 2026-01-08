package com.example.iot.service;

import com.example.iot.domain.IoTData;
import com.example.iot.dto.IoTDataRequestDto;
import com.example.iot.repository.IoTDataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class IoTDataService {

    private final IoTDataRepository repository;

    @Transactional
    public IoTData saveData(IoTDataRequestDto requestDto) {
        log.info("Saving single IoT Data from device: {}", requestDto.getDeviceId());
        return repository.save(requestDto.toEntity());
    }

    @Transactional
    public List<IoTData> saveBatchData(List<IoTDataRequestDto> requestDtos) {
        log.info("Saving batch IoT Data. Size: {}", requestDtos.size());
        List<IoTData> dataList = requestDtos.stream()
                .map(IoTDataRequestDto::toEntity)
                .collect(Collectors.toList());
        return repository.saveAll(dataList);
    }

    @Async
    @Transactional
    public CompletableFuture<List<IoTData>> saveDataAsync(List<IoTDataRequestDto> requestDtos) {
        log.info("Processing Async IoT Data batch. Size: {}", requestDtos.size());
        try {
            List<IoTData> savedData = saveBatchData(requestDtos);
            return CompletableFuture.completedFuture(savedData);
        } catch (Exception e) {
            log.error("Error during async processing", e);
            return CompletableFuture.failedFuture(e);
        }
    }
}
