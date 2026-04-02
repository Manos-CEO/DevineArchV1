package com.churchdevinearch.service;

import com.churchdevinearch.dto.PhotoDtos;
import com.churchdevinearch.entity.PhotoItem;
import com.churchdevinearch.entity.Tenant;
import com.churchdevinearch.exception.ResourceNotFoundException;
import com.churchdevinearch.repository.PhotoItemRepository;
import com.churchdevinearch.repository.TenantRepository;
import com.churchdevinearch.service.support.AuditService;
import com.churchdevinearch.service.support.CurrentRequestService;
import com.churchdevinearch.service.support.DtoMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PhotoService {

    private final PhotoItemRepository photoItemRepository;
    private final TenantRepository tenantRepository;
    private final CurrentRequestService currentRequestService;
    private final DtoMapper dtoMapper;
    private final AuditService auditService;

    public PhotoService(
            PhotoItemRepository photoItemRepository,
            TenantRepository tenantRepository,
            CurrentRequestService currentRequestService,
            DtoMapper dtoMapper,
            AuditService auditService) {
        this.photoItemRepository = photoItemRepository;
        this.tenantRepository = tenantRepository;
        this.currentRequestService = currentRequestService;
        this.dtoMapper = dtoMapper;
        this.auditService = auditService;
    }

    public List<PhotoDtos.PhotoItemResponse> getPhotos() {
        return photoItemRepository.findByTenantIdOrderByCreatedAtDesc(currentRequestService.currentTenantId()).stream()
                .map(dtoMapper::photoItemResponse)
                .toList();
    }

    public PhotoDtos.PhotoItemResponse createPhoto(PhotoDtos.PhotoItemRequest request) {
        Tenant tenant = tenantRepository.findById(currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found."));

        PhotoItem photoItem = new PhotoItem();
        photoItem.setTenant(tenant);
        photoItem.setTitle(request.title().trim());
        photoItem.setCaption(request.caption());
        photoItem.setTone(request.tone().trim());
        photoItem.setImageUrl(request.imageUrl().trim());
        PhotoItem saved = photoItemRepository.save(photoItem);
        auditService.record("CREATE", "PhotoItem", saved.getId(), "Created photo item " + saved.getTitle(), null);
        return dtoMapper.photoItemResponse(saved);
    }

    public PhotoDtos.PhotoItemResponse updatePhoto(Long id, PhotoDtos.PhotoItemRequest request) {
        PhotoItem photoItem = resolvePhoto(id);
        applyRequest(photoItem, request);
        PhotoItem saved = photoItemRepository.save(photoItem);
        auditService.record("UPDATE", "PhotoItem", saved.getId(), "Updated photo item " + saved.getTitle(), null);
        return dtoMapper.photoItemResponse(saved);
    }

    public void deletePhoto(Long id) {
        PhotoItem photoItem = resolvePhoto(id);
        photoItemRepository.delete(photoItem);
        auditService.record("DELETE", "PhotoItem", id, "Deleted photo item " + photoItem.getTitle(), null);
    }

    private PhotoItem resolvePhoto(Long id) {
        return photoItemRepository.findByIdAndTenantId(id, currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Photo item not found."));
    }

    private void applyRequest(PhotoItem photoItem, PhotoDtos.PhotoItemRequest request) {
        photoItem.setTitle(request.title().trim());
        photoItem.setCaption(request.caption());
        photoItem.setTone(request.tone().trim());
        photoItem.setImageUrl(request.imageUrl().trim());
    }
}
