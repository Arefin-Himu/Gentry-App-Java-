package com.sysnova.gentrypharmaapp.Model;

public class ViewOrderHistoryModelView {
    String orderno, dateordered,grandtotal,userid,C_order_id,bpname,customer_address, docstatus;

    public ViewOrderHistoryModelView(String orderno, String dateordered, String grandtotal, String userid, String C_order_id, String bpname, String customer_address, String docstatus) {
        this.orderno= orderno;
        this.dateordered = dateordered;
        this.grandtotal = grandtotal;
        this.userid = userid;
        this.C_order_id = C_order_id;
        this.bpname = bpname;
        this.customer_address = customer_address;
        this.docstatus = docstatus;
    }

    public String getOrderno() {
        return orderno;
    }

    public void setOrderno(String orderno) {
        this.orderno = orderno;
    }

    public String getDateordered() {
        return dateordered;
    }

    public void setDateordered(String dateordered) {
        this.dateordered = dateordered;
    }

    public String getGrandtotal() {
        return grandtotal;
    }

    public void setGrandtotal(String grandtotal) {
        this.grandtotal = grandtotal;
    }

    public String getUserid() {
        return userid;
    }

    public void setUserid(String userid) {
        this.userid = userid;
    }

    public String getC_order_id() {
        return C_order_id;
    }

    public void setC_order_id(String c_order_id) {
        C_order_id = c_order_id;
    }

    public String getBpname() {
        return bpname;
    }

    public void setBpname(String bpname) {
        this.bpname = bpname;
    }

    public String getCustomer_address() {
        return customer_address;
    }

    public void setCustomer_address(String customer_address) {
        this.customer_address = customer_address;
    }

    public String getDocstatus() {
        return docstatus;
    }

    public void setDocstatus(String docstatus) {
        this.docstatus = docstatus;
    }
}
