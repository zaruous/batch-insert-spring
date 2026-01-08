package com.example.iot.controller;

import com.example.iot.domain.IoTData;
import com.example.iot.dto.IoTDataRequestDto;
import com.example.iot.service.IoTDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/iot")
@RequiredArgsConstructor
public class IoTDataController {

    private final IoTDataService service;

    @PostMapping("/data")
    public ResponseEntity<IoTData> receiveData(@Valid @RequestBody IoTDataRequestDto requestDto) {
        IoTData savedData = service.saveData(requestDto);
        return ResponseEntity.ok(savedData);
    }

    @PostMapping("/data/batch")
    public ResponseEntity<List<IoTData>> receiveBatchData(@Valid @RequestBody List<IoTDataRequestDto> requestDtos) {
        List<IoTData> savedData = service.saveBatchData(requestDtos);
        return ResponseEntity.ok(savedData);
    }

    @PostMapping("/data/async")
    public CompletableFuture<ResponseEntity<List<IoTData>>> receiveAsyncData(@Valid @RequestBody List<IoTDataRequestDto> requestDtos) {
        return service.saveDataAsync(requestDtos)
                .thenApply(ResponseEntity::ok);
    }
}
