package com.sysnova.gentrypharmaapp.Model;

public class ViewOrderListModelView {
    String documentno, c_bpartner_id,customer_name,customer_code,customer_address,remarks,delivery_date;

    public ViewOrderListModelView(String documentno ,String c_bpartner_id ,String customer_name ,
                                  String customer_code,String customer_address ,String remarks ,
                                  String delivery_date) {

        this.documentno = documentno;
        this.c_bpartner_id = c_bpartner_id;
        this.customer_name = customer_name;
        this.customer_code = customer_code;
        this.customer_address = customer_address;
        this.remarks = remarks;
        this.delivery_date = delivery_date;
    }

    public String getDocumentno() {
        return documentno;
    }

    public void setDocumentno(String documentno) {
        this.documentno = documentno;
    }

    public String getC_bpartner_id() {
        return c_bpartner_id;
    }

    public void setC_bpartner_id(String c_bpartner_id) {
        this.c_bpartner_id = c_bpartner_id;
    }

    public String getCustomer_name() {
        return customer_name;
    }

    public void setCustomer_name(String customer_name) {
        this.customer_name = customer_name;
    }

    public String getCustomer_code() {
        return customer_code;
    }

    public void setCustomer_code(String customer_code) {
        this.customer_code = customer_code;
    }

    public String getCustomer_address() {
        return customer_address;
    }

    public void setCustomer_address(String customer_address) {
        this.customer_address = customer_address;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getDelivery_date() {
        return delivery_date;
    }

    public void setDelivery_date(String delivery_date) {
        this.delivery_date = delivery_date;
    }
}
