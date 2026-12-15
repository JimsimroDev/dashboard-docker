package com.dashboarddocker.infrastructure.input.rest;

import com.dashboarddocker.application.dto.response.VolumesResponseDto;
import com.dashboarddocker.application.handler.IVolumeHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/volumes")
public class VolumeController {

    private final IVolumeHandler volumeHandler;

    public VolumeController(IVolumeHandler volumeHandler) {
        this.volumeHandler = volumeHandler;
    }

    @GetMapping
    @Operation(summary = "List volumes", description = "Returns a list of all volumes")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "List of volumes")
    })
    public VolumesResponseDto listVolumes() {
        return volumeHandler.listVolumes();
    }
}