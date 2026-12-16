package com.dashboarddocker.infrastructure.out.docker;

import com.dashboarddocker.domain.api.IImageServicePort;
import com.dashboarddocker.domain.model.Image;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ImageServicePort implements IImageServicePort {

    private final DockerRestClient dockerRestClient;

    public ImageServicePort(DockerRestClient dockerRestClient) {
        this.dockerRestClient = dockerRestClient;
    }

    @Override
    public java.util.List<Image> listImages() {
        return dockerRestClient.listImages();
    }

    @Override
    public Image getImage(String id) {
        return dockerRestClient.getImage(id);
    }
}