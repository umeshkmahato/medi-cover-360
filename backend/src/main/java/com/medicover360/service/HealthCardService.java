package com.medicover360.service;

import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import com.medicover360.domain.Employee;
import com.medicover360.domain.HealthCard;
import com.medicover360.dto.ViewDtos;
import com.medicover360.exception.ApiException;
import com.medicover360.repository.EmployeeRepository;
import com.medicover360.repository.HealthCardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class HealthCardService {

    private final EmployeeRepository employeeRepository;
    private final HealthCardRepository healthCardRepository;
    private final ObjectStorageService objectStorageService;

    public ViewDtos.HealthCardView generate(java.util.UUID employeeId) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ApiException("Employee not found"));

        byte[] pdfBytes = createPdf(employee);
        String key = "health-cards/" + employee.getInsuranceId() + ".pdf";
        String s3Url = objectStorageService.upload(key, pdfBytes, "application/pdf");

        HealthCard card = healthCardRepository.findByEmployeeId(employee.getId()).orElse(new HealthCard());
        card.setEmployee(employee);
        card.setS3Key(key);
        card.setS3Url(s3Url);
        card.setUploadedAt(Instant.now());
        card = healthCardRepository.save(card);

        return ViewDtos.HealthCardView.builder()
                .employeeId(employee.getId())
                .insuranceId(employee.getInsuranceId())
                .s3Url(card.getS3Url())
                .shareUrl(objectStorageService.presignedGetUrl(card.getS3Key()))
                .build();
    }

    public ViewDtos.HealthCardView getByEmployee(java.util.UUID employeeId) {
        HealthCard card = healthCardRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new ApiException("Health card not generated"));
        return ViewDtos.HealthCardView.builder()
                .employeeId(employeeId)
                .insuranceId(card.getEmployee().getInsuranceId())
                .s3Url(card.getS3Url())
                .shareUrl(objectStorageService.presignedGetUrl(card.getS3Key()))
                .build();
    }

    private byte[] createPdf(Employee employee) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document document = new Document();
            PdfWriter.getInstance(document, out);
            document.open();
            document.add(new Paragraph("MediCover360 Digital Health Card"));
            document.add(new Paragraph("Employee Name: " + employee.getUser().getFirstName() + " " + employee.getUser().getLastName()));
            document.add(new Paragraph("Employee ID: " + employee.getEmployeeId()));
            document.add(new Paragraph("Insurance ID: " + employee.getInsuranceId()));
            document.add(new Paragraph("Company: " + employee.getCompany().getName()));
            document.add(new Paragraph("Package: " + employee.getInsurancePackage().getPackageName()));
            document.add(new Paragraph("QR Data: INSURANCE:" + employee.getInsuranceId()));
            document.close();
            return out.toByteArray();
        } catch (Exception ex) {
            throw new ApiException("Failed to create health card PDF");
        }
    }
}

