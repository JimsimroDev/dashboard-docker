package com.dashboarddocker.domain.usecase;

import com.dashboarddocker.domain.api.IImageServicePort;
import com.dashboarddocker.domain.model.Image;
import com.dashboarddocker.domain.spi.IImagePersistencePort;

import java.util.List;

public class ImageUseCase implements IImageServicePort {

    private final IImagePersistencePort imagePersistencePort;

    public ImageUseCase(IImagePersistencePort imagePersistencePort) {
        this.imagePersistencePort = imagePersistencePort;
    }

    @Override
    public List<Image> listImages() {
        return imagePersistencePort.listImages();
    }

    @Override
    public Image getImage(String id) {
        return imagePersistencePort.getImage(id);
    }
}