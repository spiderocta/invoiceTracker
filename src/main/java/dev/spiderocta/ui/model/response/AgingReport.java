package dev.spiderocta.ui.model.response;

import java.util.List;
import java.util.Map;

public class AgingReport {
	private Map<String, Double> bucketTotals;

	public Map<String, Double> getBucketTotals() {
		return bucketTotals;
	}

	public void setBucketTotals(Map<String, Double> bucketTotals) {
		this.bucketTotals = bucketTotals;
	}

	public List<InvoiceRest> getInvoices() {
		return invoices;
	}

	public void setInvoices(List<InvoiceRest> invoices) {
		this.invoices = invoices;
	}

	public Double getGrandTotal() {
		return grandTotal;
	}

	public void setGrandTotal(Double grandTotal) {
		this.grandTotal = grandTotal;
	}

	private List<InvoiceRest> invoices;
	private Double grandTotal;
}