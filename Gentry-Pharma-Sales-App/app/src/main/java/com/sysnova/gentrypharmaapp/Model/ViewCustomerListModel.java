package com.sysnova.gentrypharmaapp.Model;

public class ViewCustomerListModel {
    String customer_id,customer,code,customer_phone, customer_address , contact_person , due, c_bpartner_id;

    public ViewCustomerListModel(String customer_id, String customer, String code,String customer_phone, String customer_address, String contact_person, String due, String c_bpartner_id) {
        this.customer_id = customer_id;
        this.customer = customer;
        this.contact_person = contact_person;
        this.due = due;
        this.code = code;
        this.c_bpartner_id = c_bpartner_id;
        this.customer_phone = customer_phone;
        this.customer_address = customer_address;
    }

    public String getCustomer_id() {
        return customer_id;
    }

    public void setCustomer_id(String customer_id) {
        this.customer_id = customer_id;
    }

    public String getCustomer() {
        return customer;
    }

    public void setCustomer(String customer) {
        this.customer = customer;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getCustomer_phone() {
        return customer_phone;
    }

    public void setCustomer_phone(String customer_phone) {
        this.customer_phone = customer_phone;
    }

    public String getCustomer_address() {
        return customer_address;
    }

    public void setCustomer_address(String customer_address) {
        this.customer_address = customer_address;
    }

    public String getContact_person() {
        return contact_person;
    }

    public void setContact_person(String contact_person) {
        this.contact_person = contact_person;
    }

    public String getDue() {
        return due;
    }

    public void setDue(String due) {
        this.due = due;
    }

    public String getC_bpartner_id() {
        return c_bpartner_id;
    }

    public void setC_bpartner_id(String c_bpartner_id) {
        this.c_bpartner_id = c_bpartner_id;
    }
}
