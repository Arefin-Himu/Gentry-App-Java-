package com.sysnova.gentrypharmaapp.Model;

public class ViewOrderLineModelView {
    String prodCode, prodName,qtyordered,uom,price,totaltk,bonus_qty;

    public ViewOrderLineModelView(String prodCode , String prodName , String qtyordered ,
                                  String uom, String price , String totaltk ,
                                  String bonus_qty) {

        this.prodCode = prodCode;
        this.prodName = prodName;
        this.qtyordered = qtyordered;
        this.uom = uom;
        this.price = price;
        this.totaltk = totaltk;
        this.bonus_qty = bonus_qty;
    }

    public String getProdCode() {
        return prodCode;
    }

    public void setProdCode(String prodCode) {
        this.prodCode = prodCode;
    }

    public String getProdName() {
        return prodName;
    }

    public void setProdName(String prodName) {
        this.prodName = prodName;
    }

    public String getQtyordered() {
        return qtyordered;
    }

    public void setQtyordered(String qtyordered) {
        this.qtyordered = qtyordered;
    }

    public String getUom() {
        return uom;
    }

    public void setUom(String uom) {
        this.uom = uom;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getTotaltk() {
        return totaltk;
    }

    public void setTotaltk(String totaltk) {
        this.totaltk = totaltk;
    }

    public String getBonus_qty() {
        return bonus_qty;
    }

    public void setBonus_qty(String bonus_qty) {
        this.bonus_qty = bonus_qty;
    }
}
