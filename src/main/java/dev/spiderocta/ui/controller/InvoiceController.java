package dev.spiderocta.ui.controller;

import dev.spiderocta.service.InvoiceService;
import dev.spiderocta.service.UserService; 
import dev.spiderocta.shared.dto.InvoiceDto;
import dev.spiderocta.ui.model.request.InvoiceRequestModel;
import dev.spiderocta.ui.model.response.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/invoices")
public class InvoiceController {

    @Autowired
    InvoiceService invoiceService;

    @Autowired
    UserService userService; 


    private String getAuthenticatedUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return userService.getUser(auth.getName()).getUserId(); 
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public InvoiceRest createInvoice(@RequestBody InvoiceRequestModel request) {
        String userId = getAuthenticatedUserId();
        InvoiceDto dto = new InvoiceDto();
        BeanUtils.copyProperties(request, dto);
        InvoiceDto created = invoiceService.createInvoice(dto, userId);
        InvoiceRest response = new InvoiceRest();
        BeanUtils.copyProperties(created, response);
        return response;
    }

    @GetMapping(path = "/{invoiceNumber}", produces = MediaType.APPLICATION_JSON_VALUE)
    public InvoiceRest getInvoice(@PathVariable String invoiceNumber) {
        String userId = getAuthenticatedUserId();
        InvoiceDto dto = invoiceService.getInvoiceByNumber(invoiceNumber, userId);
        InvoiceRest response = new InvoiceRest();
        BeanUtils.copyProperties(dto, response);
        return response;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<InvoiceRest> getInvoices(@RequestParam(value = "page", defaultValue = "0") int page,
                                         @RequestParam(value = "limit", defaultValue = "25") int limit) {
        String userId = getAuthenticatedUserId();
        List<InvoiceDto> dtos = invoiceService.getInvoices(userId, page, limit);
        List<InvoiceRest> response = new ArrayList<>();
        for (InvoiceDto dto : dtos) {
            InvoiceRest rest = new InvoiceRest();
            BeanUtils.copyProperties(dto, rest);
            response.add(rest);
        }
        return response;
    }

    @PutMapping(path = "/{invoiceNumber}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public InvoiceRest updateInvoice(@PathVariable String invoiceNumber, @RequestBody InvoiceRequestModel request) {
        String userId = getAuthenticatedUserId();
        InvoiceDto dto = new InvoiceDto();
        BeanUtils.copyProperties(request, dto);
        InvoiceDto updated = invoiceService.updateInvoice(invoiceNumber, dto, userId);
        InvoiceRest response = new InvoiceRest();
        BeanUtils.copyProperties(updated, response);
        return response;
    }

    @DeleteMapping(path = "/{invoiceNumber}")
    public OperationStatusModel deleteInvoice(@PathVariable String invoiceNumber) {
        String userId = getAuthenticatedUserId();
        invoiceService.deleteInvoice(invoiceNumber, userId);
        OperationStatusModel response = new OperationStatusModel();
        response.setOperationName(RequestOperationName.DELETE.name());
        response.setOperationResult(RequestOperationStatus.SUCCESS.name());
        return response;
    }

    @GetMapping(path = "/reports/aging", produces = MediaType.APPLICATION_JSON_VALUE)
    public AgingReport getAgingReport() {
        String userId = getAuthenticatedUserId();
        return invoiceService.getAgingReport(userId);
    }

    @GetMapping(path = "/reports/overdue", produces = MediaType.APPLICATION_JSON_VALUE)
    public OverdueReport getOverdueReport() {
        String userId = getAuthenticatedUserId();
        return invoiceService.getOverdueReport(userId);
    }
}