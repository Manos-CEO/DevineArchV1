package com.churchdevinearch.controller;

import com.churchdevinearch.dto.DonationDtos;
import com.churchdevinearch.service.DonationService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/donations")
public class DonationController {

    private final DonationService donationService;

    public DonationController(DonationService donationService) {
        this.donationService = donationService;
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR')")
    public List<DonationDtos.DonationResponse> getAllDonations() {
        return donationService.getAllDonations();
    }

    @GetMapping("/member/{memberId}")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR')")
    public List<DonationDtos.DonationResponse> getDonationsByMember(@PathVariable Long memberId) {
        return donationService.getDonationsByMember(memberId);
    }

    @GetMapping("/range")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR')")
    public List<DonationDtos.DonationResponse> getDonationsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return donationService.getDonationsByDateRange(startDate, endDate);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR')")
    public DonationDtos.DonationResponse getDonationById(@PathVariable Long id) {
        return donationService.getDonationById(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR')")
    public DonationDtos.DonationResponse createDonation(@Valid @RequestBody DonationDtos.DonationRequest request) {
        return donationService.createDonation(request);
    }

    @GetMapping("/{id}/receipt")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR')")
    public ResponseEntity<byte[]> downloadReceipt(@PathVariable Long id) {
        byte[] pdfBytes = donationService.generateReceiptPdf(id);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "receipt_" + id + ".pdf");
        return new ResponseEntity<>(pdfBytes, headers, 200);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN')")
    public void deleteDonation(@PathVariable Long id) {
        donationService.deleteDonation(id);
    }
}
