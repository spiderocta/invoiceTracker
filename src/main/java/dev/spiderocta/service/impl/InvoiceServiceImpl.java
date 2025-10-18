package dev.spiderocta.service.impl;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import dev.spiderocta.exceptions.UserServiceException;
import dev.spiderocta.io.entity.InvoiceEntity;
import dev.spiderocta.io.entity.InvoiceStatus;
import dev.spiderocta.io.entity.UserEntity;
import dev.spiderocta.io.repository.InvoiceRepository;
import dev.spiderocta.io.repository.UserRepository;
import dev.spiderocta.service.InvoiceService;
import dev.spiderocta.shared.Utils;
import dev.spiderocta.shared.dto.InvoiceDto;
import dev.spiderocta.ui.model.response.AgingReport;
import dev.spiderocta.ui.model.response.ErrorMessages;
import dev.spiderocta.ui.model.response.InvoiceRest;
import dev.spiderocta.ui.model.response.OverdueReport;

@Service
public class InvoiceServiceImpl implements InvoiceService {

    @Autowired
    InvoiceRepository invoiceRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    Utils utils; 

    @Override
    public InvoiceDto createInvoice(InvoiceDto invoiceDto, String userId) {
        UserEntity user = getUserEntity(userId);
        InvoiceEntity invoiceEntity = new InvoiceEntity();
        BeanUtils.copyProperties(invoiceDto, invoiceEntity);
        invoiceEntity.setUser(user);
        if (invoiceDto.getInvoiceNumber() == null) {
            invoiceEntity.setInvoiceNumber("INV-" + utils.generateRandomString(8).toUpperCase());
        }
        invoiceEntity.setStatus(InvoiceStatus.valueOf(invoiceDto.getStatus() != null ? invoiceDto.getStatus() : "UNPAID"));
        InvoiceEntity saved = invoiceRepository.save(invoiceEntity);
        InvoiceDto returnValue = new InvoiceDto();
        BeanUtils.copyProperties(saved, returnValue);
        returnValue.setUserId(userId);
        return returnValue;
    }

    @Override
    public InvoiceDto getInvoiceByNumber(String invoiceNumber, String userId) {
        UserEntity user = getUserEntity(userId);
        InvoiceEntity invoice = invoiceRepository.findByInvoiceNumber(invoiceNumber);
        if (invoice == null || !invoice.getUser().getUserId().equals(userId)) {
            throw new UserServiceException(ErrorMessages.NO_RECORD_FOUND.getErrorMessage());
        }
        InvoiceDto returnValue = new InvoiceDto();
        BeanUtils.copyProperties(invoice, returnValue);
        returnValue.setUserId(userId);
        returnValue.setStatus(invoice.getStatus().name());
        return returnValue;
    }

    @Override
    public List<InvoiceDto> getInvoices(String userId, int page, int limit) {
        UserEntity user = getUserEntity(userId);
        if (page > 0) page--;
        Pageable pageable = PageRequest.of(page, limit);
        Page<InvoiceEntity> invoicesPage = invoiceRepository.findByUser(user, pageable);
        return invoicesPage.getContent().stream().map(this::entityToDto).collect(Collectors.toList());
    }

    @Override
    public InvoiceDto updateInvoice(String invoiceNumber, InvoiceDto invoiceDto, String userId) {
        UserEntity user = getUserEntity(userId);
        InvoiceEntity invoice = invoiceRepository.findByInvoiceNumber(invoiceNumber);
        if (invoice == null || !invoice.getUser().getUserId().equals(userId)) {
            throw new UserServiceException(ErrorMessages.NO_RECORD_FOUND.getErrorMessage());
        }
        // Update fields
        if (invoiceDto.getAmount() != null) invoice.setAmount(invoiceDto.getAmount());
        if (invoiceDto.getDueDate() != null) invoice.setDueDate(invoiceDto.getDueDate());
        if (invoiceDto.getPaidDate() != null) invoice.setPaidDate(invoiceDto.getPaidDate());
        if (invoiceDto.getStatus() != null) invoice.setStatus(InvoiceStatus.valueOf(invoiceDto.getStatus()));
        InvoiceEntity updated = invoiceRepository.save(invoice);
        InvoiceDto returnValue = new InvoiceDto();
        BeanUtils.copyProperties(updated, returnValue);
        returnValue.setUserId(userId);
        returnValue.setStatus(updated.getStatus().name());
        return returnValue;
    }

    @Override
    public void deleteInvoice(String invoiceNumber, String userId) {
        UserEntity user = getUserEntity(userId);
        InvoiceEntity invoice = invoiceRepository.findByInvoiceNumber(invoiceNumber);
        if (invoice == null || !invoice.getUser().getUserId().equals(userId)) {
            throw new UserServiceException(ErrorMessages.NO_RECORD_FOUND.getErrorMessage());
        }
        invoiceRepository.delete(invoice);
    }

    @Override
    public AgingReport getAgingReport(String userId) {
        UserEntity user = getUserEntity(userId);
        List<InvoiceEntity> invoices = invoiceRepository.findByUser(user).stream()
                .filter(i -> i.getStatus() == InvoiceStatus.UNPAID)
                .collect(Collectors.toList());

        LocalDate today = LocalDate.now();
        Map<String, Double> bucketTotals = new LinkedHashMap<>();
        bucketTotals.put("Current (0-30 days)", 0.0);
        bucketTotals.put("31-60 days", 0.0);
        bucketTotals.put("61-90 days", 0.0);
        bucketTotals.put("90+ days", 0.0);

        List<InvoiceRest> invoiceRests = new ArrayList<>();
        double grandTotal = 0.0;

        for (InvoiceEntity inv : invoices) {
            long daysOverdue = ChronoUnit.DAYS.between(inv.getDueDate(), today);
            String bucket;
            if (daysOverdue <= 30) bucket = "Current (0-30 days)";
            else if (daysOverdue <= 60) bucket = "31-60 days";
            else if (daysOverdue <= 90) bucket = "61-90 days";
            else bucket = "90+ days";

            double amount = inv.getAmount();
            bucketTotals.put(bucket, bucketTotals.get(bucket) + amount);
            grandTotal += amount;

            InvoiceRest rest = new InvoiceRest();
            BeanUtils.copyProperties(inv, rest);
            rest.setStatus(inv.getStatus().name());
            invoiceRests.add(rest);
        }

        AgingReport report = new AgingReport();
        report.setBucketTotals(bucketTotals);
        report.setInvoices(invoiceRests);
        report.setGrandTotal(grandTotal);
        return report;
    }

    @Override
    public OverdueReport getOverdueReport(String userId) {
        UserEntity user = getUserEntity(userId);
        LocalDate today = LocalDate.now();
        List<InvoiceEntity> overdue = invoiceRepository.findByUser(user).stream()
                .filter(i -> i.getStatus() == InvoiceStatus.UNPAID && i.getDueDate().isBefore(today))
                .collect(Collectors.toList());

        double totalOverdue = overdue.stream().mapToDouble(InvoiceEntity::getAmount).sum();

        List<InvoiceRest> invoiceRests = overdue.stream().map(inv -> {
            InvoiceRest rest = new InvoiceRest();
            BeanUtils.copyProperties(inv, rest);
            rest.setStatus(inv.getStatus().name());
            return rest;
        }).collect(Collectors.toList());

        OverdueReport report = new OverdueReport();
        report.setOverdueInvoices(invoiceRests);
        report.setTotalOverdueAmount(totalOverdue);
        return report;
    }

    private UserEntity getUserEntity(String userId) {
        UserEntity user = userRepository.findByUserId(userId);
        if (user == null) throw new UserServiceException(ErrorMessages.NO_RECORD_FOUND.getErrorMessage());
        return user;
    }

    private InvoiceDto entityToDto(InvoiceEntity entity) {
        InvoiceDto dto = new InvoiceDto();
        BeanUtils.copyProperties(entity, dto);
        dto.setUserId(entity.getUser().getUserId());
        dto.setStatus(entity.getStatus().name());
        return dto;
    }
}