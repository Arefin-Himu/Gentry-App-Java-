package com.sysnova.gentrypharmaapp.Model;

public class ViewProductListModel {
    String m_product_id,pro_value,pro_name,pricestd,M_Product_Category_ID,c_uom_id,sku,tax,customer_id, bonus, flat_discount, documentno;
    Double qty, amount, vat, totalprice, totalpricevat;

    public ViewProductListModel(String m_product_id, String pro_value,String pro_name,String pricestd,String M_Product_Category_ID,String c_uom_id,String sku,String tax,String customer_id,Double qty,Double amount, Double vat, Double totalprice, Double totalpricevat, String bonus, String flat_discount, String documentno) {
        this.m_product_id= m_product_id;
        this.pro_value = pro_value;
        this.pro_name = pro_name;
        this.pricestd = pricestd;
        this.M_Product_Category_ID = M_Product_Category_ID;
        this.c_uom_id = c_uom_id;
        this.sku = sku;
        this.tax = tax;
        this.customer_id = customer_id;
        this.qty = qty;
        this.amount = amount;
        this.vat = vat;
        this.totalprice = totalprice;
        this.totalpricevat = totalpricevat;
        this.bonus = bonus;
        this.flat_discount = flat_discount;
        this.documentno = documentno;
    }
    public String getBonus() {
        return bonus;
    }
    public void setBonus(String bonus) {
        this.bonus = bonus;
    }
    public String getM_product_id() {
        return m_product_id;
    }
    public void setM_product_id(String m_product_id) {
        this.m_product_id = m_product_id;
    }
    public String getPro_value() {
        return pro_value;
    }
    public void setPro_value(String pro_value) {
        this.pro_value = pro_value;
    }
    public String getPro_name() {
        return pro_name;
    }
    public void setPro_name(String pro_name) {
        this.pro_name = pro_name;
    }
    public String getPricestd() {
        return pricestd;
    }
    public void setPricestd(String pricestd) {
        this.pricestd = pricestd;
    }
    public String getM_Product_Category_ID() {
        return M_Product_Category_ID;
    }
    public void setM_Product_Category_ID(String m_Product_Category_ID) {
        M_Product_Category_ID = m_Product_Category_ID;
    }
    public String getC_uom_id() {
        return c_uom_id;
    }
    public void setC_uom_id(String c_uom_id) {
        this.c_uom_id = c_uom_id;
    }
    public String getSku() {
        return sku;
    }
    public void setSku(String sku) {
        this.sku = sku;
    }
    public String getTax() {
        return tax;
    }
    public void setTax(String tax) {
        this.tax = tax;
    }
    public String getCustomer_id() {
        return customer_id;
    }
    public void setCustomer_id(String customer_id) {
        this.customer_id = customer_id;
    }
    public Double getQty() {
        return qty;
    }
    public void setQty(Double qty) {
        this.qty = qty;
    }
    public Double getAmount() {
        return amount;
    }
    public void setAmount(Double amount) {
        this.amount = amount;
    }
    public Double getVat() {
        return vat;
    }
    public void setVat(Double vat) {
        this.vat = vat;
    }
    public Double getTotalprice() {
        return totalprice;
    }
    public void setTotalprice(Double totalprice) {
        this.totalprice = totalprice;
    }
    public Double getTotalpricevat() {
        return totalpricevat;
    }
    public void setTotalpricevat(Double totalpricevat) {
        this.totalpricevat = totalpricevat;
    }
    public String getFlat_discount() {
        return flat_discount;
    }
    public void setFlat_discount(String flat_discount) {
        this.flat_discount = flat_discount;
    }

    public String getDocumentno() {
        return documentno;
    }

    public void setDocumentno(String documentno) {
        this.documentno = documentno;
    }
}
