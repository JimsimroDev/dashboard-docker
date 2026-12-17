package com.dashboarddocker.infrastructure.input.rest;

import com.dashboarddocker.application.dto.response.ContainersResponseDto;
import com.dashboarddocker.application.dto.response.ContainerResponseDto;
import com.dashboarddocker.application.dto.response.LogEntriesResponseDto;
import com.dashboarddocker.application.handler.IContainerHandler;
import com.dashboarddocker.infrastructure.exceptionhandler.InvalidRequestException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/containers")
public class ContainerController {

    private final IContainerHandler containerHandler;

    public ContainerController(IContainerHandler containerHandler) {
        this.containerHandler = containerHandler;
    }

    @GetMapping
    @Operation(summary = "List containers", description = "Returns a list of all containers")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of containers")
    })
    public ContainersResponseDto listContainers() {
        return containerHandler.listContainers();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Inspect container", description = "Returns detailed information about a container")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Container details"),
            @ApiResponse(responseCode = "404", description = "Container not found")
    })
    public ContainerResponseDto getContainer(
            @Parameter(description = "Container ID") @PathVariable String id) {
        return containerHandler.getContainer(id);
    }

    @GetMapping("/{id}/logs")
    @Operation(summary = "Get container logs", description = "Returns logs for a container with optional tail limit")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Log entries"),
            @ApiResponse(responseCode = "404", description = "Container not found")
    })
    public LogEntriesResponseDto getContainerLogs(
            @Parameter(description = "Container ID") @PathVariable String id,
            @Parameter(description = "Number of lines to tail") @RequestParam(defaultValue = "200") int tail) {
        if (tail <= 0) {
            throw new InvalidRequestException("Parameter 'tail' must be a positive integer, got: " + tail);
        }
        return containerHandler.getContainerLogs(id, tail);
    }

    @PostMapping("/{id}/start")
    @Operation(summary = "Start container", description = "Starts a stopped container")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Container started successfully"),
            @ApiResponse(responseCode = "404", description = "Container not found"),
            @ApiResponse(responseCode = "422", description = "Container cannot be started")
    })
    public ContainerResponseDto startContainer(
            @Parameter(description = "Container ID") @PathVariable String id) {
        return containerHandler.startContainer(id);
    }

    @PostMapping("/{id}/stop")
    @Operation(summary = "Start container", description = "Starts a stopped container")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Container started successfully"),
            @ApiResponse(responseCode = "404", description = "Container not found"),
            @ApiResponse(responseCode = "422", description = "Container cannot be started")
    })
    public ContainerResponseDto stopContainer(
            @Parameter(description = "Container ID") @PathVariable String id) {
        return containerHandler.stopContainer(id);
    }

    @PostMapping("/{id}/unpause")
    @Operation(summary = "Unpause container", description = "Resumes a paused container")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Container resumed successfully"),
            @ApiResponse(responseCode = "404", description = "Container not found"),
            @ApiResponse(responseCode = "422", description = "Container is not paused")
    })
    public ContainerResponseDto unpauseContainer(
            @Parameter(description = "Container ID") @PathVariable String id) {
        return containerHandler.unpauseContainer(id);
    }
}