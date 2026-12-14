package com.sysnova.gentrypharmaapp.Model;

public class ViewDiscountSchemaListModel {
    String discount_category, m_discountschema_id, discountschema_type,discountschema_name, validfrom, validto
          ,discounttype, isquantitybased, ismixed, maxvalue;

    public ViewDiscountSchemaListModel(String discount_category ,String m_discountschema_id ,String discountschema_type, String discountschema_name ,String validfrom ,String validto,
                                       String discounttype, String isquantitybased ,String ismixed, String maxvalue) {

        this.discount_category = discount_category;
        this.m_discountschema_id = m_discountschema_id;
        this.discountschema_type = discountschema_type;
        this.discountschema_name = discountschema_name;
        this.validfrom = validfrom;
        this.validto = validto;
        this.discounttype = discounttype;
        this.isquantitybased = isquantitybased;
        this.ismixed = ismixed;
        this.maxvalue = maxvalue;
    }

    public String getDiscount_category() {
        return discount_category;
    }

    public void setDiscount_category(String discount_category) {
        this.discount_category = discount_category;
    }

    public String getM_discountschema_id() {
        return m_discountschema_id;
    }

    public void setM_discountschema_id(String m_discountschema_id) {
        this.m_discountschema_id = m_discountschema_id;
    }

    public String getDiscountschema_type() {
        return discountschema_type;
    }

    public void setDiscountschema_type(String discountschema_type) {
        this.discountschema_type = discountschema_type;
    }

    public String getDiscountschema_name() {
        return discountschema_name;
    }

    public void setDiscountschema_name(String discountschema_name) {
        this.discountschema_name = discountschema_name;
    }

    public String getValidfrom() {
        return validfrom;
    }

    public void setValidfrom(String validfrom) {
        this.validfrom = validfrom;
    }

    public String getValidto() {
        return validto;
    }

    public void setValidto(String validto) {
        this.validto = validto;
    }

    public String getDiscounttype() {
        return discounttype;
    }

    public void setDiscounttype(String discounttype) {
        this.discounttype = discounttype;
    }

    public String getIsquantitybased() {
        return isquantitybased;
    }

    public void setIsquantitybased(String isquantitybased) {
        this.isquantitybased = isquantitybased;
    }

    public String getIsmixed() {
        return ismixed;
    }

    public void setIsmixed(String ismixed) {
        this.ismixed = ismixed;
    }

    public String getMaxvalue() {
        return maxvalue;
    }

    public void setMaxvalue(String maxvalue) {
        this.maxvalue = maxvalue;
    }
}
