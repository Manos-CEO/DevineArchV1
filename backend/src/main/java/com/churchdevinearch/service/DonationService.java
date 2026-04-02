package com.churchdevinearch.service;

import com.churchdevinearch.dto.DonationDtos;
import com.churchdevinearch.dto.FinanceDtos;
import com.churchdevinearch.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@Service
public class DonationService {

    private final FinanceService financeService;

    public DonationService(FinanceService financeService) {
        this.financeService = financeService;
    }

    public List<DonationDtos.DonationResponse> getAllDonations() {
        return financeService.getDonationVouchers().stream()
                .map(this::toDonationResponse)
                .toList();
    }

    public List<DonationDtos.DonationResponse> getDonationsByMember(Long memberId) {
        return financeService.getDonationVouchers().stream()
                .filter(voucher -> voucher.member() != null && memberId.equals(voucher.member().id()))
                .map(this::toDonationResponse)
                .toList();
    }

    public List<DonationDtos.DonationResponse> getDonationsByDateRange(LocalDate startDate, LocalDate endDate) {
        return financeService.getDonationVouchers().stream()
                .filter(voucher -> !voucher.voucherDate().isBefore(startDate) && !voucher.voucherDate().isAfter(endDate))
                .map(this::toDonationResponse)
                .toList();
    }

    public DonationDtos.DonationResponse getDonationById(Long id) {
        return toDonationResponse(resolveDonation(id));
    }

    public DonationDtos.DonationResponse createDonation(DonationDtos.DonationRequest request) {
        return toDonationResponse(financeService.createDonationVoucher(request));
    }

    public void deleteDonation(Long id) {
        resolveDonation(id);
        financeService.deleteVoucher(id);
    }

    public byte[] generateReceiptPdf(Long id) {
        DonationDtos.DonationResponse donation = toDonationResponse(resolveDonation(id));
        String text = "Donation Receipt #" + donation.id() + "\n"
                + "Date: " + donation.date() + "\n"
                + "Amount: " + donation.amount() + "\n"
                + "Type: " + donation.type() + "\n"
                + "Member: " + (donation.member() != null ? donation.member().name() : "Anonymous");

        String escaped = text.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)").replace("\n", ") Tj 0 -18 Td (");
        String pdf = "%PDF-1.4\n"
                + "1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n"
                + "2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n"
                + "3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 300 300] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >> endobj\n"
                + "4 0 obj << /Length 120 >> stream\n"
                + "BT /F1 12 Tf 20 260 Td (" + escaped + ") Tj ET\n"
                + "endstream endobj\n"
                + "5 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\n"
                + "xref\n0 6\n0000000000 65535 f \n0000000010 00000 n \n0000000063 00000 n \n0000000122 00000 n \n0000000249 00000 n \n0000000438 00000 n \n"
                + "trailer << /Size 6 /Root 1 0 R >>\nstartxref\n508\n%%EOF";
        return pdf.getBytes(StandardCharsets.UTF_8);
    }

    private FinanceDtos.VoucherResponse resolveDonation(Long id) {
        return financeService.getDonationVouchers().stream()
                .filter(voucher -> voucher.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Donation not found."));
    }

    private DonationDtos.DonationResponse toDonationResponse(FinanceDtos.VoucherResponse voucher) {
        return new DonationDtos.DonationResponse(
                voucher.id(),
                voucher.member(),
                voucher.totalAmount(),
                voucher.category(),
                voucher.paymentMethod(),
                voucher.voucherDate(),
                voucher.auditInfo());
    }
}
