package com.sysnova.gentrypharmaapp.Model;

public class ViewProductListModelView {
    String m_product_id,pro_value,pro_name,pricestd,M_Product_Category_ID,c_uom_id,sku,tax, qtyonhand;

    public ViewProductListModelView(String m_product_id, String pro_value, String pro_name, String pricestd,
                                    String M_Product_Category_ID, String c_uom_id, String sku, String tax, String qtyonhand) {
        this.m_product_id= m_product_id;
        this.pro_value = pro_value;
        this.pro_name = pro_name;
        this.pricestd = pricestd;
        this.M_Product_Category_ID = M_Product_Category_ID;
        this.c_uom_id = c_uom_id;
        this.sku = sku;
        this.tax = tax;
        this.qtyonhand = qtyonhand;
    }

    public String getQtyonhand() {
        return qtyonhand;
    }

    public void setQtyonhand(String qtyonhand) {
        this.qtyonhand = qtyonhand;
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
}
