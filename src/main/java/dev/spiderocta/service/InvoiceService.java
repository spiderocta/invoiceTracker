package dev.spiderocta.service;

import dev.spiderocta.shared.dto.InvoiceDto;
import dev.spiderocta.ui.model.response.AgingReport;
import dev.spiderocta.ui.model.response.OverdueReport;

import java.util.List;

public interface InvoiceService {
    InvoiceDto createInvoice(InvoiceDto invoiceDto, String userId);
    InvoiceDto getInvoiceByNumber(String invoiceNumber, String userId);
    List<InvoiceDto> getInvoices(String userId, int page, int limit);
    InvoiceDto updateInvoice(String invoiceNumber, InvoiceDto invoiceDto, String userId);
    void deleteInvoice(String invoiceNumber, String userId);
    AgingReport getAgingReport(String userId);
    OverdueReport getOverdueReport(String userId);
}