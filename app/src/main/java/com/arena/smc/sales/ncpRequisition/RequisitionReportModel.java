package com.arena.smc.sales.ncpRequisition;

public class RequisitionReportModel {
    String outlet;
    String product_name;
    String collection_qty;
    String issue_qty;

    public RequisitionReportModel(String outlet, String product_name, String collection_qty, String issue_qty) {
        this.outlet = outlet;
        this.product_name = product_name;
        this.collection_qty = collection_qty;
        this.issue_qty = issue_qty;
    }

    public String getOutlet() {
        return outlet;
    }

    public String getProduct_name() {
        return product_name;
    }

    public String getCollection_qty() {
        return collection_qty;
    }

    public String getIssue_qty() {
        return issue_qty;
    }
}
