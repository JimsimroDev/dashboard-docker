package com.dashboarddocker.application.handler;

import com.dashboarddocker.application.dto.response.VolumeResponseDto;
import com.dashboarddocker.application.dto.response.VolumesResponseDto;
import com.dashboarddocker.application.handler.impl.VolumeHandler;
import com.dashboarddocker.application.mapper.IVolumeResponseMapper;
import com.dashboarddocker.domain.api.IVolumeServicePort;
import com.dashboarddocker.domain.model.Volume;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class VolumeHandlerTest {

    @Test
    void shouldListVolumes() {
        IVolumeServicePort mockServicePort = Mockito.mock(IVolumeServicePort.class);
        IVolumeResponseMapper mockResponseMapper = Mockito.mock(IVolumeResponseMapper.class);

        Volume volume = new Volume(
                "test-volume",
                "local",
                "local",
                1
        );

        VolumeResponseDto dto = new VolumeResponseDto(
                "test-volume",
                "local",
                "local",
                1
        );

        when(mockServicePort.listVolumes()).thenReturn(List.of(volume));
        when(mockResponseMapper.toDtoList(any())).thenReturn(List.of(dto));

        IVolumeHandler handler = new VolumeHandler(mockServicePort, mockResponseMapper);
        VolumesResponseDto result = handler.listVolumes();

        verify(mockServicePort, times(1)).listVolumes();
        verify(mockResponseMapper, times(1)).toDtoList(List.of(volume));
        assertEquals(1, result.volumes().size());
        assertEquals("test-volume", result.volumes().get(0).name());
    }
}