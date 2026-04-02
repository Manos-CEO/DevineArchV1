package com.churchdevinearch.controller;

import com.churchdevinearch.dto.PhotoDtos;
import com.churchdevinearch.service.PhotoService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/photos")
public class PhotoController {

    private final PhotoService photoService;

    public PhotoController(PhotoService photoService) {
        this.photoService = photoService;
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR','ROLE_VOLUNTEER','ROLE_MEMBER')")
    public List<PhotoDtos.PhotoItemResponse> getPhotos() {
        return photoService.getPhotos();
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR')")
    public PhotoDtos.PhotoItemResponse createPhoto(@Valid @RequestBody PhotoDtos.PhotoItemRequest request) {
        return photoService.createPhoto(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR')")
    public PhotoDtos.PhotoItemResponse updatePhoto(@PathVariable Long id, @Valid @RequestBody PhotoDtos.PhotoItemRequest request) {
        return photoService.updatePhoto(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN')")
    public void deletePhoto(@PathVariable Long id) {
        photoService.deletePhoto(id);
    }
}
