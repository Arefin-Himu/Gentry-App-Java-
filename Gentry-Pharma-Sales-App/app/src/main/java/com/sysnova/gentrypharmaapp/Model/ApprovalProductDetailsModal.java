package com.sysnova.gentrypharmaapp.Model;

public class ApprovalProductDetailsModal {
    String productName;
    String kgQty;
    String Uom;
    String bagQty;
    String rate;
    String totalTaka;
    String dis_price, volume, bonus_qty, vat;
    Double ttpvat;

    public ApprovalProductDetailsModal(String productName, String Uom, String bagQty, String rate, String totalTaka, String dis_price,String volume,String bonus_qty, String vat,Double ttpvat) {
        this.productName = productName;
        this.Uom=Uom;
        this.bagQty = bagQty;
        this.rate = rate;
        this.totalTaka = totalTaka;
        this.dis_price = dis_price;
        this.volume = volume;
        this.bonus_qty = bonus_qty;
        this.vat = vat;
        this.ttpvat = ttpvat;
    }

    public String getProductName() {
        return productName;
    }

    public String getUom() {
        return Uom;
    }

    public String getBagQty() {
        return bagQty;
    }

    public String getRate() {
        return rate;
    }

    public String getTotalTaka() {
        return totalTaka;
    }

    public String getDis_price() {
        return dis_price;
    }

    public void setDis_price(String dis_price) {
        this.dis_price = dis_price;
    }

    public String getVolume() {
        return volume;
    }

    public void setVolume(String volume) {
        this.volume = volume;
    }

    public String getBonus_qty() {
        return bonus_qty;
    }

    public void setBonus_qty(String bonus_qty) {
        this.bonus_qty = bonus_qty;
    }

    public String getVat() {
        return vat;
    }

    public void setVat(String vat) {
        this.vat = vat;
    }

    public Double getTtpvat() {
        return ttpvat;
    }

    public void setTtpvat(Double ttpvat) {
        this.ttpvat = ttpvat;
    }
}
