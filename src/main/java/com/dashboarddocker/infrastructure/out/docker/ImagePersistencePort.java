package com.dashboarddocker.infrastructure.out.docker;

import java.util.List;

import com.dashboarddocker.domain.model.Image;
import com.dashboarddocker.domain.spi.IImagePersistencePort;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ImagePersistencePort implements IImagePersistencePort {

    private final DockerRestClient dockerRestClient;

    public ImagePersistencePort(DockerRestClient dockerRestClient) {
        this.dockerRestClient = dockerRestClient;
    }

    @Override
    public List<Image> listImages() {
        return dockerRestClient.listImages();
    }

    @Override
    public Image getImage(String id) {
        return dockerRestClient.getImage(id);
    }
}