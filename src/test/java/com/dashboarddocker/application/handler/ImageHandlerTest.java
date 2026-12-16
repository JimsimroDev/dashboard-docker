package com.dashboarddocker.application.handler;

import com.dashboarddocker.application.dto.response.ImageResponseDto;
import com.dashboarddocker.application.dto.response.ImagesResponseDto;
import com.dashboarddocker.application.handler.impl.ImageHandler;
import com.dashboarddocker.application.mapper.IImageResponseMapper;
import com.dashboarddocker.domain.api.IImageServicePort;
import com.dashboarddocker.domain.model.Image;
import com.dashboarddocker.infrastructure.exceptionhandler.NoDataFoundException;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ImageHandlerTest {

    @Test
    void shouldListImages() {
        IImageServicePort mockServicePort = Mockito.mock(IImageServicePort.class);
        IImageResponseMapper mockResponseMapper = Mockito.mock(IImageResponseMapper.class);

        Image image = new Image(
                "sha256:test",
                "nginx",
                "latest",
                1000000L,
                Instant.now()
        );

        ImageResponseDto dto = new ImageResponseDto(
                "sha256:test",
                "nginx",
                "latest",
                1000000L,
                Instant.now()
        );

        when(mockServicePort.listImages()).thenReturn(List.of(image));
        when(mockResponseMapper.toDtoList(any())).thenReturn(List.of(dto));

        IImageHandler handler = new ImageHandler(mockServicePort, mockResponseMapper);
        ImagesResponseDto result = handler.listImages();

        verify(mockServicePort, times(1)).listImages();
        verify(mockResponseMapper, times(1)).toDtoList(List.of(image));
        assertEquals(1, result.images().size());
        assertEquals("nginx", result.images().get(0).name());
    }

    @Test
    void shouldGetImageById() {
        IImageServicePort mockServicePort = Mockito.mock(IImageServicePort.class);
        IImageResponseMapper mockResponseMapper = Mockito.mock(IImageResponseMapper.class);

        Image image = new Image(
                "sha256:test",
                "nginx",
                "latest",
                1000000L,
                Instant.now()
        );

        ImageResponseDto dto = new ImageResponseDto(
                "sha256:test",
                "nginx",
                "latest",
                1000000L,
                Instant.now()
        );

        when(mockServicePort.getImage("test-id")).thenReturn(image);
        when(mockResponseMapper.toDto(image)).thenReturn(dto);

        IImageHandler handler = new ImageHandler(mockServicePort, mockResponseMapper);
        ImageResponseDto result = handler.getImage("test-id");

        verify(mockServicePort, times(1)).getImage("test-id");
        assertEquals("nginx", result.name());
    }

    @Test
    void shouldThrowExceptionWhenImageNotFound() {
        IImageServicePort mockServicePort = Mockito.mock(IImageServicePort.class);
        IImageResponseMapper mockResponseMapper = Mockito.mock(IImageResponseMapper.class);

        when(mockServicePort.getImage("non-existent")).thenReturn(null);

        IImageHandler handler = new ImageHandler(mockServicePort, mockResponseMapper);

        assertThrows(NoDataFoundException.class, () -> handler.getImage("non-existent"));
    }
}