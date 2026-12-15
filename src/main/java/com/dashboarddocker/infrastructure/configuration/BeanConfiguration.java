package com.dashboarddocker.infrastructure.configuration;

import com.dashboarddocker.domain.spi.*;
import com.dashboarddocker.domain.usecase.*;
import com.dashboarddocker.infrastructure.out.docker.*;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public DockerClientFactory dockerClientFactory() {
        return new DockerClientFactory();
    }

    @Bean
    public DockerHealthAdapter dockerHealthAdapter() {
        return new DockerHealthAdapter();
    }

    @Bean
    public DockerContainerAdapter dockerContainerAdapter(com.github.dockerjava.api.DockerClient dockerClient) {
        return new DockerContainerAdapter(dockerClient);
    }

    @Bean
    public DockerImageAdapter dockerImageAdapter(com.github.dockerjava.api.DockerClient dockerClient) {
        return new DockerImageAdapter(dockerClient);
    }

    @Bean
    public DockerVolumeAdapter dockerVolumeAdapter(com.github.dockerjava.api.DockerClient dockerClient) {
        return new DockerVolumeAdapter(dockerClient);
    }

    @Bean
    public DockerNetworkAdapter dockerNetworkAdapter(com.github.dockerjava.api.DockerClient dockerClient) {
        return new DockerNetworkAdapter(dockerClient);
    }

    @Bean
    public HealthUseCase healthUseCase(IHealthPersistencePort healthPersistencePort) {
        return new HealthUseCase();
    }

    @Bean
    public ContainerUseCase containerUseCase(IContainerPersistencePort containerPersistencePort,
                                              IImagePersistencePort imagePersistencePort) {
        return new ContainerUseCase(containerPersistencePort, imagePersistencePort);
    }

    @Bean
    public ImageUseCase imageUseCase(IImagePersistencePort imagePersistencePort) {
        return new ImageUseCase(imagePersistencePort);
    }

    @Bean
    public VolumeUseCase volumeUseCase(IVolumePersistencePort volumePersistencePort) {
        return new VolumeUseCase(volumePersistencePort);
    }

    @Bean
    public NetworkUseCase networkUseCase(INetworkPersistencePort networkPersistencePort) {
        return new NetworkUseCase(networkPersistencePort);
    }
}