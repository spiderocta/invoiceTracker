package dev.spiderocta.ui.model.response;

import java.util.List;

public class OverdueReport {
	private List<InvoiceRest> overdueInvoices;
	private Double totalOverdueAmount;

	public List<InvoiceRest> getOverdueInvoices() {
		return overdueInvoices;
	}

	public void setOverdueInvoices(List<InvoiceRest> overdueInvoices) {
		this.overdueInvoices = overdueInvoices;
	}

	public Double getTotalOverdueAmount() {
		return totalOverdueAmount;
	}

	public void setTotalOverdueAmount(Double totalOverdueAmount) {
		this.totalOverdueAmount = totalOverdueAmount;
	}

}