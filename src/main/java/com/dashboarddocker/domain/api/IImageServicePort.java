package com.dashboarddocker.domain.api;

import com.dashboarddocker.domain.model.Image;

import java.util.List;

public interface IImageServicePort {
    List<Image> listImages();
    Image getImage(String id);
}