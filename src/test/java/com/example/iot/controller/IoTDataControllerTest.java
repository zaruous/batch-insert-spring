package com.example.iot.controller;

import com.example.iot.domain.IoTData;
import com.example.iot.dto.IoTDataRequestDto;
import com.example.iot.service.IoTDataService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(IoTDataController.class)
class IoTDataControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IoTDataService service;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("데이터 수신 성공")
    void receiveData_Success() throws Exception {
        // given
        IoTDataRequestDto requestDto = new IoTDataRequestDto();
        requestDto.setDeviceId("DEVICE-001");
        requestDto.setSensorValue(23.5);
        requestDto.setStatus("NORMAL");
        requestDto.setCollectedAt(LocalDateTime.now().minusMinutes(1));

        IoTData savedData = requestDto.toEntity();
        given(service.saveData(any(IoTDataRequestDto.class))).willReturn(savedData);

        // when & then
        mockMvc.perform(post("/api/iot/data")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deviceId").value("DEVICE-001"))
                .andExpect(jsonPath("$.sensorValue").value(23.5));
    }

    @Test
    @DisplayName("데이터 유효성 검사 실패 - 필수값 누락")
    void receiveData_ValidationFail() throws Exception {
        // given
        IoTDataRequestDto requestDto = new IoTDataRequestDto();
        // deviceId missing

        // when & then
        mockMvc.perform(post("/api/iot/data")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"));
    }

    @Test
    @DisplayName("배치 데이터 수신 성공")
    void receiveBatchData_Success() throws Exception {
        // given
        IoTDataRequestDto dto = new IoTDataRequestDto();
        dto.setDeviceId("BATCH-001");
        dto.setSensorValue(10.0);
        dto.setStatus("OK");
        dto.setCollectedAt(LocalDateTime.now());
        List<IoTDataRequestDto> list = Arrays.asList(dto);

        given(service.saveBatchData(anyList())).willReturn(Arrays.asList(dto.toEntity()));

        // when & then
        mockMvc.perform(post("/api/iot/data/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(list)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].deviceId").value("BATCH-001"));
    }

    @Test
    @DisplayName("비동기 데이터 수신 성공")
    void receiveAsyncData_Success() throws Exception {
        // given
        IoTDataRequestDto dto = new IoTDataRequestDto();
        dto.setDeviceId("ASYNC-001");
        dto.setSensorValue(10.0);
        dto.setStatus("OK");
        dto.setCollectedAt(LocalDateTime.now());
        List<IoTDataRequestDto> list = Arrays.asList(dto);

        CompletableFuture<List<IoTData>> future = CompletableFuture.completedFuture(Arrays.asList(dto.toEntity()));
        given(service.saveDataAsync(anyList())).willReturn(future);

        // when & then
        mockMvc.perform(post("/api/iot/data/async")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(list)))
                .andDo(print())
                .andExpect(status().isOk());
                // Async result handling in mockMvc test usually returns 200 OK immediately if controller returns Future,
                // or requires explicit async dispatch. Here we check basic status.
    }
}
