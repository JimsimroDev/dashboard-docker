package com.dashboarddocker.infrastructure.input.rest;

import com.dashboarddocker.application.dto.response.ImagesResponseDto;
import com.dashboarddocker.application.dto.response.ImageResponseDto;
import com.dashboarddocker.application.handler.IImageHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/images")
public class ImageController {

    private final IImageHandler imageHandler;

    public ImageController(IImageHandler imageHandler) {
        this.imageHandler = imageHandler;
    }

    @GetMapping
    @Operation(summary = "List images", description = "Returns a list of all images")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "List of images")
    })
    public ImagesResponseDto listImages() {
        return imageHandler.listImages();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Inspect image", description = "Returns detailed information about an image")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Image details"),
        @ApiResponse(responseCode = "404", description = "Image not found")
    })
    public ImageResponseDto getImage(
            @Parameter(description = "Image ID") @PathVariable String id) {
        return imageHandler.getImage(id);
    }
}