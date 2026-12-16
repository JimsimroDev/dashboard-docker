package com.dashboarddocker.domain.usecase;

import com.dashboarddocker.domain.api.IImageServicePort;
import com.dashboarddocker.domain.model.Image;
import com.dashboarddocker.domain.spi.IImagePersistencePort;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ImageUseCaseTest {

    @Test
    void shouldListImages() {
        IImagePersistencePort mockPort = Mockito.mock(IImagePersistencePort.class);

        Image image = new Image(
                "sha256:test",
                "nginx",
                "latest",
                1000000L,
                Instant.now()
        );

        when(mockPort.listImages()).thenReturn(List.of(image));

        IImageServicePort useCase = new ImageUseCase(mockPort);
        List<Image> images = useCase.listImages();

        verify(mockPort, times(1)).listImages();
        assertEquals(1, images.size());
        assertEquals("nginx", images.get(0).name());
    }

    @Test
    void shouldGetImageById() {
        IImagePersistencePort mockPort = Mockito.mock(IImagePersistencePort.class);

        Image image = new Image(
                "sha256:test",
                "nginx",
                "latest",
                1000000L,
                Instant.now()
        );

        when(mockPort.getImage("test-id")).thenReturn(image);

        IImageServicePort useCase = new ImageUseCase(mockPort);
        Image result = useCase.getImage("test-id");

        verify(mockPort, times(1)).getImage("test-id");
        assertNotNull(result);
        assertEquals("nginx", result.name());
    }
}