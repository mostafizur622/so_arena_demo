package com.arena.smc.sales.productRecquisition;

import java.io.Serializable;
import java.util.List;

public class ProductRequisitionModel {
    private String requisition_no;
    private String requisition_date;
    private String status;

    public List<ProductDetails> requisition_details;


    public ProductRequisitionModel(String requisition_no, String requisition_date, String status, List<ProductDetails> requisition_details) {
        this.requisition_no = requisition_no;
        this.requisition_date = requisition_date;
        this.status = status;
        this.requisition_details = requisition_details;
    }

    public String getRequisition_no() {
        return requisition_no;
    }

    public void setRequisition_no(String requisition_no) {
        this.requisition_no = requisition_no;
    }

    public String getRequisition_date() {
        return requisition_date;
    }

    public void setRequisition_date(String requisition_date) {
        this.requisition_date = requisition_date;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<ProductDetails> getRequisition_details() {
        return requisition_details;
    }

    public void setRequisition_details(List<ProductDetails> requisition_details) {
        this.requisition_details = requisition_details;
    }

    public static class ProductDetails implements Serializable {
        public String product_id;
        public String challan_quantity;

        public ProductDetails(String product_id, String challan_quantity) {
            this.product_id = product_id;
            this.challan_quantity = challan_quantity;
        }

        public String getProduct_id() {
            return product_id;
        }

        public void setProduct_id(String product_id) {
            this.product_id = product_id;
        }

        public String getChallan_quantity() {
            return challan_quantity;
        }

        public void setChallan_quantity(String challan_quantity) {
            this.challan_quantity = challan_quantity;
        }
    }


}
