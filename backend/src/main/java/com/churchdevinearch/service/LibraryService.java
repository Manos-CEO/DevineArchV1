package com.churchdevinearch.service;

import com.churchdevinearch.dto.LibraryDtos;
import com.churchdevinearch.entity.LibrarySong;
import com.churchdevinearch.entity.Tenant;
import com.churchdevinearch.exception.ResourceNotFoundException;
import com.churchdevinearch.repository.LibrarySongRepository;
import com.churchdevinearch.repository.TenantRepository;
import com.churchdevinearch.service.support.AuditService;
import com.churchdevinearch.service.support.CurrentRequestService;
import com.churchdevinearch.service.support.DtoMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LibraryService {

    private final LibrarySongRepository librarySongRepository;
    private final TenantRepository tenantRepository;
    private final CurrentRequestService currentRequestService;
    private final DtoMapper dtoMapper;
    private final AuditService auditService;

    public LibraryService(
            LibrarySongRepository librarySongRepository,
            TenantRepository tenantRepository,
            CurrentRequestService currentRequestService,
            DtoMapper dtoMapper,
            AuditService auditService) {
        this.librarySongRepository = librarySongRepository;
        this.tenantRepository = tenantRepository;
        this.currentRequestService = currentRequestService;
        this.dtoMapper = dtoMapper;
        this.auditService = auditService;
    }

    public List<LibraryDtos.LibrarySongResponse> getSongs(String source) {
        List<LibrarySong> songs = source == null || source.isBlank() || "All".equalsIgnoreCase(source)
                ? librarySongRepository.findByTenantIdOrderBySourceAscNumberAsc(currentRequestService.currentTenantId())
                : librarySongRepository.findByTenantIdAndSourceIgnoreCaseOrderByNumberAsc(currentRequestService.currentTenantId(), source);
        return songs.stream().map(dtoMapper::librarySongResponse).toList();
    }

    public LibraryDtos.LibrarySongResponse createSong(LibraryDtos.LibrarySongRequest request) {
        Tenant tenant = tenantRepository.findById(currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found."));

        LibrarySong song = new LibrarySong();
        song.setTenant(tenant);
        applyRequest(song, request);
        LibrarySong saved = librarySongRepository.save(song);
        auditService.record("CREATE", "LibrarySong", saved.getId(), "Created song " + saved.getTitle(), null);
        return dtoMapper.librarySongResponse(saved);
    }

    public LibraryDtos.LibrarySongResponse updateSong(Long id, LibraryDtos.LibrarySongRequest request) {
        LibrarySong song = resolveSong(id);
        applyRequest(song, request);
        LibrarySong saved = librarySongRepository.save(song);
        auditService.record("UPDATE", "LibrarySong", saved.getId(), "Updated song " + saved.getTitle(), null);
        return dtoMapper.librarySongResponse(saved);
    }

    public void deleteSong(Long id) {
        LibrarySong song = resolveSong(id);
        librarySongRepository.delete(song);
        auditService.record("DELETE", "LibrarySong", id, "Deleted song " + song.getTitle(), null);
    }

    private void applyRequest(LibrarySong song, LibraryDtos.LibrarySongRequest request) {
        song.setNumber(request.number().trim());
        song.setTitle(request.title().trim());
        song.setSource(request.source().trim());
        song.setMusicalKey(request.musicalKey().trim());
        song.setTempo(request.tempo().trim());
        song.setMeter(request.meter().trim());
        song.setTags(request.tags());
        song.setLyrics(request.lyrics().trim());
        song.setAudioUrl(request.audioUrl());
    }

    private LibrarySong resolveSong(Long id) {
        return librarySongRepository.findByIdAndTenantId(id, currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Library song not found."));
    }
}
