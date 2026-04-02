package com.churchdevinearch.controller;

import com.churchdevinearch.dto.LibraryDtos;
import com.churchdevinearch.service.LibraryService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/library")
public class LibraryController {

    private final LibraryService libraryService;

    public LibraryController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @GetMapping("/songs")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR','ROLE_VOLUNTEER','ROLE_MEMBER')")
    public List<LibraryDtos.LibrarySongResponse> getSongs(@RequestParam(required = false) String source) {
        return libraryService.getSongs(source);
    }

    @PostMapping("/songs")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR')")
    public LibraryDtos.LibrarySongResponse createSong(@Valid @RequestBody LibraryDtos.LibrarySongRequest request) {
        return libraryService.createSong(request);
    }

    @PutMapping("/songs/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR')")
    public LibraryDtos.LibrarySongResponse updateSong(@PathVariable Long id, @Valid @RequestBody LibraryDtos.LibrarySongRequest request) {
        return libraryService.updateSong(id, request);
    }

    @DeleteMapping("/songs/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN')")
    public void deleteSong(@PathVariable Long id) {
        libraryService.deleteSong(id);
    }
}
