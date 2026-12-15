package com.dashboarddocker.domain.spi;

import com.dashboarddocker.domain.model.Image;

import java.util.List;

public interface IImagePersistencePort {
    List<Image> listImages();
    Image getImage(String id);
}