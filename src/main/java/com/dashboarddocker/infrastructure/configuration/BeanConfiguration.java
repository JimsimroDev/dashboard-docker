package com.dashboarddocker.infrastructure.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import com.dashboarddocker.application.mapper.IContainerResponseMapper;
import com.dashboarddocker.domain.api.IHealthServicePort;
import com.dashboarddocker.domain.api.IImageServicePort;
import com.dashboarddocker.domain.api.INetworkServicePort;
import com.dashboarddocker.domain.api.IVolumeServicePort;
import com.dashboarddocker.domain.spi.IContainerPersistencePort;
import com.dashboarddocker.domain.spi.IImagePersistencePort;
import com.dashboarddocker.infrastructure.out.docker.ContainerServicePort;
import com.dashboarddocker.infrastructure.out.docker.DockerRestClient;
import com.dashboarddocker.infrastructure.out.docker.HealthServicePort;
import com.dashboarddocker.infrastructure.out.docker.ImagePersistencePort;
import com.dashboarddocker.infrastructure.out.docker.ImageServicePort;
import com.dashboarddocker.infrastructure.out.docker.NetworkServicePort;
import com.dashboarddocker.infrastructure.out.docker.VolumeServicePort;
import com.dashboarddocker.infrastructure.out.mapper.ContainerResponseMapper;

/**
 * Configuración Spring beans explícitos.
 *
 * Los beans de implementación se definen aquí usando las interfaces correctas
 * de sus respectivos paquetes (domain.api o domain.spi).
 */
@Configuration
public class BeanConfiguration {

    @Bean
    public DockerRestClient dockerRestClient(RestClient.Builder restClientBuilder,
                                             @Value("${docker.host:}") String dockerHost) {
        return new DockerRestClient(restClientBuilder, dockerHost);
    }

    @Bean
    public IContainerPersistencePort containerPersistencePort(DockerRestClient dockerRestClient) {
        return new ContainerServicePort(dockerRestClient);
    }

    @Bean
    public IHealthServicePort healthServicePort(DockerRestClient dockerRestClient) {
        return new HealthServicePort(dockerRestClient);
    }

    @Bean
    public IImagePersistencePort imagePersistencePort(DockerRestClient dockerRestClient) {
        return new ImagePersistencePort(dockerRestClient);
    }

    @Bean
    public IImageServicePort imageServicePort(DockerRestClient dockerRestClient) {
        return new ImageServicePort(dockerRestClient);
    }

    @Bean
    public INetworkServicePort networkServicePort(DockerRestClient dockerRestClient) {
        return new NetworkServicePort(dockerRestClient);
    }

    @Bean
    public IVolumeServicePort volumeServicePort(DockerRestClient dockerRestClient) {
        return new VolumeServicePort(dockerRestClient);
    }

    @Bean
    public IContainerResponseMapper containerResponseMapper() {
        return new ContainerResponseMapper();
    }
}