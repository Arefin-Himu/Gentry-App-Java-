package com.sysnova.gentrypharmaapp.Database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "DatabaseHelper";
    private static final String TABLE_NAME = "product";
    private static final String COL1 = "productID";
    private static final String COL2 = "productName";
    private static final String COL3 = "catagoryID";
    private static final String COL4 = "price";
    private static final String DATABASE_NAME = "Naafco";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, 2);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        //anika for gentry
        String createEmployeeTable="CREATE TABLE employee(emp_id INTEGER PRIMARY KEY AUTOINCREMENT,ad_user_id TEXT,"+
                "userid TEXT, employeename TEXT, pass TEXT,orgname TEXT, org_id TEXT, c_bpartner_id TEXT, address1 TEXT,m_warehouse_id TEXT, designation TEXT, ad_client_id TEXT," +
                "terrName TEXT, area TEXT, region TEXT, Period TEXT,C_SalesRegion_ID TEXT)";
        String createProductTable ="CREATE TABLE " + TABLE_NAME + " (pro_id INTEGER PRIMARY KEY AUTOINCREMENT,product TEXT,"+
                "M_Product_ID TEXT Unique, pro_value TEXT,pro_name TEXT,  pricestd TEXT, M_Product_Category_ID TEXT,"+
                "c_uom_id TEXT, sku TEXT, tax TEXT, vat TEXT, m_pricelist_id TEXT, qtyonhand TEXT)";
        String createDoctortable  ="CREATE TABLE Doctor(doctor_id INTEGER PRIMARY KEY AUTOINCREMENT,ad_user_id TEXT, "+
                "t_doctorinfo_id TEXT, name TEXT, degreename TEXT, designation TEXT, noofpatient TEXT, phone TEXT, sex TEXT, "+
                "speciality TEXT,division TEXT, district TEXT, thana TEXT, noofrx TEXT, noofplancall TEXT)";
        String createCustomerTable ="CREATE TABLE Customer(doctor_id INTEGER PRIMARY KEY AUTOINCREMENT, customer_id TEXT,customer TEXT, code TEXT,customer_phone TEXT,customer_address TEXT, contact_person TEXT, due TEXT, C_BPartner_ID TEXT, c_bp_group_id TEXT)";
        String createNewProductTable ="CREATE TABLE NewProduct(newpro_id INTEGER PRIMARY KEY AUTOINCREMENT,product TEXT,"+
                "M_Product_ID TEXT , pro_value TEXT,pro_name TEXT,  pricestd TEXT, M_Product_Category_ID TEXT,"+
                "c_uom_id TEXT, sku TEXT, tax TEXT, customer_id TEXT, qty REAL, amount REAL, vat REAL, totalprice REAL, " +
                "totalpricevat REAL, Bonus Text, documentno TEXT, flatdisval TEXT, m_discountschema_id TEXT, m_discountschemabreak_id TEXT," +
                "m_pricelist_id TEXT)";
        String createOrderHeaderTable="CREATE TABLE sales_order_header(sales_order_id INTEGER PRIMARY KEY AUTOINCREMENT, documentno TEXT," +
                "customer_id TEXT,customer_name TEXT,customer_code TEXT,customer_address TEXT,remarks Text,delivery_date Text, ad_user_id TEXT, " +
                "date_order TEXT, iscash TEXT, m_warehouse_id TEXT, m_pricelist_id TEXT)";
        String createDiscountSchemaTable="CREATE TABLE discount_schema(discount_schema_id INTEGER PRIMARY KEY AUTOINCREMENT, discount_category TEXT," +
                "m_discountschema_id TEXT,discountschema_type TEXT, discountschema_name TEXT,validfrom TEXT,validto TEXT, discounttype TEXT, " +
                "isquantitybased TEXT, ismixed TEXT, maxvalue TEXT, minvalue TEXT, m_discountschemabreak_id TEXT, m_product_id TEXT,breakvalue TEXT,breakdiscount TEXT,freeqty TEXT, seqno TEXT)";
        String createDiscountSchemaBreakTable="CREATE TABLE discount_schema_break(discount_schema_break_id INTEGER PRIMARY KEY AUTOINCREMENT, m_discountschemabreak_id TEXT," +
                "breakvalue TEXT,m_product_id TEXT,m_product_category_id TEXT)";
        String createTargetTable="CREATE TABLE Target(ID INTEGER PRIMARY KEY AUTOINCREMENT, target TEXT)";
        String createTodaysOrderTable="CREATE TABLE TodaysOrder(ID INTEGER PRIMARY KEY AUTOINCREMENT,tdaysorder TEXT ," +
                "todaysamt TEXT)";
        String createTotalCollectionTable="CREATE TABLE T_Collection(ID INTEGER PRIMARY KEY AUTOINCREMENT ," +
                "t_collection TEXT)";
        String createTopTenTable="CREATE TABLE T_Topten(ID INTEGER PRIMARY KEY AUTOINCREMENT ," +
                "topAmount TEXT)";

        String createNetSalesTable = "CREATE TABLE T_NetSales(ID INTEGER PRIMARY KEY AUTOINCREMENT,totalorder TEXT, grandamt TEXT, totalbpartner TEXT, stc TEXT,credit TEXT,cash TEXT)";

        String createTodaysCollectionTable="CREATE TABLE T_Todays_Collection(ID INTEGER PRIMARY KEY AUTOINCREMENT ," +
                "today_collection TEXT)";

        String createWeeklyCollectionTable="CREATE TABLE T_Weekly_Collection(ID INTEGER PRIMARY KEY AUTOINCREMENT ," +
                "weekly_collection TEXT)";

        String createOrderHistoryTable="CREATE TABLE OrderHistory(ID INTEGER PRIMARY KEY AUTOINCREMENT,orderno TEXT, dateordered TEXT, grandtotal TEXT, userid TEXT ,C_order_id TEXT, bpname TEXT,customer_address Text, docstatus TEXT)";

        //anika for gentry



        String createPrescriptionTable="CREATE TABLE prescription(dr_code TEXT,product_name TEXT,image_name TEXT)";

        String createDCRTable="CREATE TABLE dcr(code TEXT,promo_tools TEXT,work_station TEXT)";

        String createPromoToolsTable="CREATE TABLE promo_tools(name TEXT,description TEXT)";

        String CreatePromoDetailsTable="CREATE TABLE promo(promo_id INTEGER PRIMARY KEY AUTOINCREMENT,bpcode TEXT,bpname TEXT,product_code TEXT," +
                "product_name TEXT,m_locatorto_id TEXT,m_warehouse_id TEXT,ad_user_id TEXT,movementqty INTEGER)";

        String createPromoOrderTable="CREATE TABLE promo_order(docNo TEXT not null unique," +
                "date TEXT,dr_code TEXT,status TEXT default 'draft',userid TEXT)";

        String createPromoOrderLineTable="CREATE TABLE promo_orderline(promo_orderline INTEGER PRIMARY KEY AUTOINCREMENT,docNo TEXT ," +
                "productID TEXT,quantity INTEGER)";

        String createOrganizationTable = "Create Table organization (org_name Text,org_id Integer,branch_name Text,branch_id Integer)";

        String createSalesTypeTable = "Create Table salesType(salesType_id INTEGER PRIMARY KEY AUTOINCREMENT,salesType_name Text)";

        String createOrderApprovalTable = "Create Table orderApproval(orderApproval_id INTEGER PRIMARY KEY AUTOINCREMENT,order_doc Text,erp_orderNo Text,grand_total Text,prepared_by text,sales_type Text,sent_date Text,doctype_id Text,orgid Text)";

        String createSalesOrderRecord="CREATE TABLE sales_order_record(docNo TEXT," +
                "date TEXT,customer_name TEXT,grand_total Text,product_name Text,uom Text,ordered_qty Text default '0',pricePerProduct Text default '0',status Text,orgid text,orgname text)";


        //table created by anika
        String createUpdateQtyTable = "CREATE TABLE Update_ordered_Qty(sl_id INTEGER PRIMARY KEY AUTOINCREMENT,"+
                "order_id Integer, product_id TEXT ,product_name TEXT,uom TEXT,ordered_qty REAL)";
        String createWarehouseTable = "CREATE TABLE Warehouse(sl_id INTEGER PRIMARY KEY AUTOINCREMENT,"+
                "name TEXT, m_warehouse_id TEXT)";

        //anika for gentry
        db.execSQL(createEmployeeTable);
        db.execSQL(createProductTable);
        db.execSQL(createDoctortable);
        db.execSQL(createCustomerTable);
        db.execSQL(createNewProductTable);
        db.execSQL(createOrderHeaderTable);
        db.execSQL(createDiscountSchemaTable);
        db.execSQL(createDiscountSchemaBreakTable);
        db.execSQL(createTargetTable);
        db.execSQL(createTodaysOrderTable);
        db.execSQL(createTotalCollectionTable);
        db.execSQL(createTopTenTable);
        db.execSQL(createNetSalesTable);
        db.execSQL(createTodaysCollectionTable);
        db.execSQL(createWeeklyCollectionTable);
        db.execSQL(createOrderHistoryTable);
        //anika for gentry

        db.execSQL(createPrescriptionTable);
        db.execSQL(createDCRTable);
        db.execSQL(createPromoToolsTable);
        db.execSQL(CreatePromoDetailsTable);
        db.execSQL(createPromoOrderTable);
        db.execSQL(createPromoOrderLineTable);
        db.execSQL(createOrganizationTable);
        db.execSQL(createSalesTypeTable);
        db.execSQL(createOrderApprovalTable);
        db.execSQL(createSalesOrderRecord);
        db.execSQL(createUpdateQtyTable);
        db.execSQL(createWarehouseTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int i, int i1) {
        //anika for gentry
        db.execSQL("DROP  TABLE IF EXISTS employee");
        db.execSQL("DROP  TABLE IF EXISTS product");
        db.execSQL("DROP  TABLE IF EXISTS Doctor");
        db.execSQL("DROP  TABLE IF EXISTS Customer");
        db.execSQL("DROP  TABLE IF EXISTS NewProduct");
        db.execSQL("DROP  TABLE IF EXISTS sales_order_header");
        db.execSQL("DROP  TABLE IF EXISTS discount_schema");
        db.execSQL("DROP  TABLE IF EXISTS discount_schema_break");
        db.execSQL("DROP  TABLE IF EXISTS Warehouse");
        db.execSQL("DROP  TABLE IF EXISTS Target");
        db.execSQL("DROP  TABLE IF EXISTS TodaysOrder");
        db.execSQL("DROP  TABLE IF EXISTS T_Collection");
        db.execSQL("DROP  TABLE IF EXISTS T_Topten");
        db.execSQL("DROP  TABLE IF EXISTS T_NetSales");
        db.execSQL("DROP  TABLE IF EXISTS T_Todays_Collection");
        db.execSQL("DROP  TABLE IF EXISTS T_Weekly_Collection");
        db.execSQL("DROP  TABLE IF EXISTS OrderHistory");
        //anika for gentry

        db.execSQL("DROP  TABLE IF EXISTS chemist");
        db.execSQL("DROP  TABLE IF EXISTS prescription");
        db.execSQL("DROP  TABLE IF EXISTS dcr");
        db.execSQL("DROP  TABLE IF EXISTS promo_tools");
        db.execSQL("DROP  TABLE IF EXISTS promo_order");
        db.execSQL("DROP  TABLE IF EXISTS promo_orderline");
        db.execSQL("DROP  TABLE IF EXISTS organization");
        db.execSQL("DROP  TABLE IF EXISTS salesType");
        db.execSQL("DROP  TABLE IF EXISTS orderApproval");
        db.execSQL("DROP  TABLE IF EXISTS sales_order_record");
        db.execSQL("DROP  TABLE IF EXISTS Update_ordered_Qty");
        db.execSQL("DROP  TABLE IF EXISTS sales_orderline");
        db.execSQL("DROP  TABLE IF EXISTS chemist_proposal");
        onCreate(db);
    }

    //anika for gentry
    public boolean insertIntoTopTen(String topAmount) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("topAmount", topAmount);

        long result = db.insert("T_Topten", null, contentValues);

        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    public Cursor getTopTen(){
        SQLiteDatabase db = this.getWritableDatabase();
        String selectQuery = "select topAmount from T_Topten";
        Cursor data = db.rawQuery(selectQuery, null);
        return data;
    }

    public void deleteTopTen(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  T_Topten";
        db.execSQL(query);
    }

    public boolean insertIntoNetSales(String grandamt,String totalorder,String totalbpartner, String stc,String credit,String cash) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("grandamt", grandamt);
        contentValues.put("totalorder", totalorder);
        contentValues.put("totalbpartner", totalbpartner);
        contentValues.put("stc", stc);
        contentValues.put("credit", credit);
        contentValues.put("cash", cash);

        long result = db.insert("T_NetSales", null, contentValues);

        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    public Cursor getNetSales(){
        SQLiteDatabase db = this.getWritableDatabase();
        String selectQuery = "select grandamt, totalorder, totalbpartner, stc, credit,cash  from T_NetSales";
        Cursor data = db.rawQuery(selectQuery, null);
        return data;
    }

    public void deleteNetSales(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  T_NetSales";
        db.execSQL(query);
    }

    public boolean insertIntoTodaysOrder(String tdaysorder, String todaysamt) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("tdaysorder", tdaysorder);
        contentValues.put("todaysamt", todaysamt);

        long result = db.insert("TodaysOrder", null, contentValues);

        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    public boolean insertIntoTotalCollection(String t_collection) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("t_collection", t_collection);

        long result = db.insert("T_Collection", null, contentValues);

        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    public Cursor getTotalCollection(){
        SQLiteDatabase db = this.getWritableDatabase();
        String selectQuery = "select t_collection from T_Collection";
        Cursor data = db.rawQuery(selectQuery, null);
        return data;
    }

    public void deleteTotalCollection(){  //total
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  t_collection";
        db.execSQL(query);
    }

    public boolean insertIntoTodaysCollection(String today_collection) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("today_collection", today_collection);

        long result = db.insert("T_Todays_Collection", null, contentValues);

        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    public Cursor getTodaysCollection(){
        SQLiteDatabase db = this.getWritableDatabase();
        String selectQuery = "select today_collection from T_Todays_Collection";
        Cursor data = db.rawQuery(selectQuery, null);
        return data;
    }

    public void deleteTodaysCollection(){  //todays
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  T_Todays_Collection";
        db.execSQL(query);
    }

    public boolean insertIntoWeeklyCollection(String weekly_collection) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("weekly_collection", weekly_collection);

        long result = db.insert("T_Weekly_Collection", null, contentValues);

        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    public Cursor getTotalWeeklyCollection(){
        SQLiteDatabase db = this.getWritableDatabase();
        String selectQuery = "select weekly_collection from T_Weekly_Collection";
        Cursor data = db.rawQuery(selectQuery, null);
        return data;
    }

    public void deleteWeeklyCollection(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  T_Weekly_Collection";
        db.execSQL(query);
    }

    public Cursor getTodaysOrder(){
        SQLiteDatabase db = this.getWritableDatabase();
        String selectQuery = "select tdaysorder, todaysamt from TodaysOrder";
        Cursor data = db.rawQuery(selectQuery, null);
        return data;
    }

    public boolean insertIntoTarget(String target) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("target", target);

        long result = db.insert("Target", null, contentValues);

        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    public Cursor getTarget(){
        SQLiteDatabase db = this.getWritableDatabase();
        String selectQuery = "select target from Target";
        Cursor data = db.rawQuery(selectQuery, null);
        return data;
    }

    public void deleteTarget(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM Target";
        db.execSQL(query);
    }

    public boolean insertIntoOrderHistory(String orderno,String dateordered,String grandtotal ,String userid,String C_order_id,String bpname,String customer_address, String docstatus) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put("orderno", orderno);
        contentValues.put("dateordered", dateordered);
        contentValues.put("grandtotal", grandtotal);
        contentValues.put("userid", userid);
        contentValues.put("C_order_id", C_order_id);
        contentValues.put("bpname", bpname);
        contentValues.put("customer_address", customer_address);
        contentValues.put("docstatus", docstatus);

        long result = db.insert("OrderHistory", null, contentValues);

        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    public Cursor getAllOrderHistory(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM OrderHistory";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public void deleteOrderHistory(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  OrderHistory";
        db.execSQL(query);
    }

    public boolean insertIntoEmployee(String ad_user_id, String userid, String employeename, String pass ,String orgname ,
                                      String org_id ,String c_bpartner_id, String address1, String ad_client_id, String m_warehouse_id,String designation,
                                      String terrName, String area,String region, String period, String C_SalesRegion_ID) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("ad_user_id", ad_user_id);
        contentValues.put("userid", userid);
        contentValues.put("employeename", employeename);
        contentValues.put("pass", pass);
        contentValues.put("orgname", orgname);
        contentValues.put("org_id", org_id);
        contentValues.put("c_bpartner_id", c_bpartner_id);
        contentValues.put("address1", address1);
        contentValues.put("ad_client_id", ad_client_id);
        contentValues.put("m_warehouse_id", m_warehouse_id);
        contentValues.put("designation", designation);
        contentValues.put("terrName", terrName);
        contentValues.put("area", area);
        contentValues.put("region", region);
        contentValues.put("period", period);
        contentValues.put("C_SalesRegion_ID", C_SalesRegion_ID);

        long result = db.insert("employee", null, contentValues);

        //if date as inserted incorrectly it will return -1
        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    public boolean insertIntoProduct(String product, String M_Product_ID, String pro_value, String pro_name,
                                     String pricestd, String M_Product_Category_ID, String c_uom_id, String sku,
                                     String tax, String vat, String m_pricelist_id, String qtyonhand) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("product", product);
        contentValues.put("M_Product_ID", M_Product_ID);
        contentValues.put("pro_name", pro_name);
        contentValues.put("pro_value", pro_value);
        contentValues.put("pricestd", pricestd);
        contentValues.put("M_Product_Category_ID", M_Product_Category_ID);
        contentValues.put("c_uom_id", c_uom_id);
        contentValues.put("sku", sku);
        contentValues.put("tax", tax);
        contentValues.put("vat", vat);
        contentValues.put("m_pricelist_id", m_pricelist_id);
        contentValues.put("qtyonhand", qtyonhand);

        long result = db.insert("product", null, contentValues);

        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    public boolean insertIntoDoctor(String ad_user_id ,String t_doctorinfo_id,String name,String degreename,String designation,
                                    String noofpatient, String phone,String sex, String speciality,String division,
                                    String district, String thana, String noofrx, String noofplancall){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("ad_user_id", ad_user_id);
        contentValues.put("t_doctorinfo_id", t_doctorinfo_id);
        contentValues.put("name", name);
        contentValues.put("degreename", degreename);
        contentValues.put("designation", designation);
        contentValues.put("noofpatient", noofpatient);
        contentValues.put("phone", phone);
        contentValues.put("sex", sex);
        contentValues.put("speciality", speciality);
        contentValues.put("division", division);
        contentValues.put("district", district);
        contentValues.put("thana", thana);
        contentValues.put("noofrx", noofrx);
        contentValues.put("noofplancall", noofplancall);

        long result = db.insert("Doctor", null, contentValues);

        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    public boolean insertIntoCustomer(String customer_id,String customer,String code ,String customer_phone,String customer_address, String contact_person ,String due, String C_BPartner_ID, String c_bp_group_id){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("customer_id", customer_id);
        contentValues.put("customer", customer);
        contentValues.put("code", code);
        contentValues.put("customer_phone", customer_phone);
        contentValues.put("customer_address", customer_address);
        contentValues.put("contact_person", contact_person);
        contentValues.put("due", due);
        contentValues.put("C_BPartner_ID", C_BPartner_ID);
        contentValues.put("c_bp_group_id", c_bp_group_id);

        long result = db.insert("Customer", null, contentValues);

        //if date as inserted incorrectly it will return -1
        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    public boolean insertIntoNewProduct(String product, String M_Product_ID, String pro_value, String pro_name,
                                        String pricestd, String M_Product_Category_ID, String c_uom_id, String sku,
                                        String tax, String customer_id, Double qty, Double amount, Double vat,
                                        Double totalprice,Double totalpricevat, String Bonus, String documentno,
                                        String flatdisval, String m_discountschema_id, String m_discountschemabreak_id,
                                        String m_pricelist_id) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("product", product);
        contentValues.put("M_Product_ID", M_Product_ID);
        contentValues.put("pro_name", pro_name);
        contentValues.put("pro_value", pro_value);
        contentValues.put("pricestd", pricestd);
        contentValues.put("M_Product_Category_ID", M_Product_Category_ID);
        contentValues.put("c_uom_id", c_uom_id);
        contentValues.put("sku", sku);
        contentValues.put("tax", tax);
        contentValues.put("customer_id", customer_id);
        contentValues.put("qty", qty);
        contentValues.put("amount", amount);
        contentValues.put("vat", vat);
        contentValues.put("totalprice", totalprice);
        contentValues.put("totalpricevat", totalpricevat);
        contentValues.put("Bonus", Bonus);
        contentValues.put("documentno", documentno);
        contentValues.put("flatdisval", flatdisval);
        contentValues.put("m_discountschema_id", m_discountschema_id);
        contentValues.put("m_discountschemabreak_id", m_discountschemabreak_id);
        contentValues.put("m_pricelist_id", m_pricelist_id);

        long result = db.insert("NewProduct", null, contentValues);

        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    public boolean insertIntoSalesOrderHeader(String documentno ,String customer_id ,String customer_name ,
                                              String customer_code,String customer_address ,String remarks ,
                                              String delivery_date, String ad_user_id, String date_order,
                                              String iscash, String m_warehouse_id, String m_pricelist_id) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put("documentno", documentno);
        contentValues.put("customer_id", customer_id);
        contentValues.put("customer_name", customer_name);
        contentValues.put("customer_code", customer_code);
        contentValues.put("customer_address", customer_address);
        contentValues.put("remarks", remarks);
        contentValues.put("delivery_date", delivery_date);
        contentValues.put("ad_user_id", ad_user_id);
        contentValues.put("date_order", date_order);
        contentValues.put("iscash", iscash);
        contentValues.put("m_warehouse_id", m_warehouse_id);
        contentValues.put("m_pricelist_id", m_pricelist_id);

        long result = db.insert("sales_order_header", null, contentValues);

        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    public boolean insertIntoDiscountSchema(String discount_category ,String m_discountschema_id ,String discountschema_type, String discountschema_name ,String validfrom ,String validto,
                                            String discounttype, String isquantitybased ,String ismixed, String maxvalue,
                                            String minvalue,String m_discountschemabreak_id ,String m_product_id,
                                            String breakvalue ,String breakdiscount ,String freeqty, String seqno) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put("discount_category", discount_category);
        contentValues.put("m_discountschema_id", m_discountschema_id);
        contentValues.put("discountschema_type", discountschema_type);
        contentValues.put("discountschema_name", discountschema_name);
        contentValues.put("validfrom", validfrom);
        contentValues.put("validto", validto);
        contentValues.put("discounttype", discounttype);
        contentValues.put("isquantitybased", isquantitybased);
        contentValues.put("ismixed", ismixed);
        contentValues.put("maxvalue", maxvalue);
        contentValues.put("minvalue", minvalue);
        contentValues.put("m_discountschemabreak_id", m_discountschemabreak_id);
        contentValues.put("m_product_id", m_product_id);
        contentValues.put("breakvalue", breakvalue);
        contentValues.put("breakdiscount", breakdiscount);
        contentValues.put("freeqty", freeqty);
        contentValues.put("seqno", seqno);

        long result = db.insert("discount_schema", null, contentValues);

        //if date as inserted incorrectly it will return -1
        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    public boolean insertIntoWarehouseTable(String name , String m_warehouse_id) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put("name", name);
        contentValues.put("m_warehouse_id", m_warehouse_id);

        long result = db.insert("Warehouse", null, contentValues);

        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }


    public Cursor gettotalCustomers(String C_BPartner_ID){
        SQLiteDatabase db = this.getWritableDatabase();

        String selectQuery = "select count(customer_id) from Customer where C_BPartner_ID = '"+C_BPartner_ID+"'";

        Cursor data = db.rawQuery(selectQuery, null);
        return data;
    }

    public Cursor getAllCustomers(String c_bpartner_id){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM Customer where c_bpartner_id='"+c_bpartner_id+"'";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public Cursor getAllDiscountSchemaforcd(String discount_category){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM discount_schema where discount_category='"+discount_category+"'";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public Cursor getAllDiscountSchemaforproduct(String m_product_id){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM discount_schema where m_product_id='"+m_product_id+"'";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public Cursor getAllDiscountSchema(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM discount_schema";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public Cursor getAllDiscountSchemaBreak(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM discount_schema_break";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public Cursor getAllDoctors(String ad_user_id){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM Doctor where ad_user_id = '"+ad_user_id+"'";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public Cursor gettotalDoctors(String ad_user_id){
        SQLiteDatabase db = this.getWritableDatabase();

        String selectQuery = "select count(t_doctorinfo_id) from Doctor where ad_user_id = '"+ad_user_id+"'";

        Cursor data = db.rawQuery(selectQuery, null);
        return data;
    }

    public Cursor gettotalproduct(){
        SQLiteDatabase db = this.getWritableDatabase();

        String selectQuery = "select count(M_Product_ID) from product";

        Cursor data = db.rawQuery(selectQuery, null);
        return data;
    }

    public Cursor getAllproducts(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM product";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public Cursor getOneproduct(String m_product_id){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT pro_name FROM product where m_product_id = '"+m_product_id+"'";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public Cursor getAllNewProducts(String customer_id, String documentNo){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM NewProduct where customer_id = '"+customer_id+"' and documentNo = '"+documentNo+"'";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public Cursor getSingleNewProducts(String documentno, String m_product_id){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM NewProduct where documentno = '"+documentno+"' and M_Product_ID =  '"+m_product_id+"'";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public Cursor getAllSalesOrderHeader(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM sales_order_header";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public Cursor getAllNewProductsForBP(String customer_id, String documentno){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM NewProduct where customer_id = '"+customer_id+"' and documentno = '"+documentno+"'";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public Cursor getTotalttp(String C_bpartner_id){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT sum(pricestd) FROM NewProduct where C_bpartner_id = '"+C_bpartner_id+"'";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public Cursor getOneNewproduct(String M_Product_ID){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM Product where M_Product_ID = '"+M_Product_ID+"'";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public Cursor getAllproductsfororder(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT *  FROM product";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public Cursor getOneCustomers(String customer_id){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM Customer where customer_id='"+customer_id+"'";
        Cursor data = db.rawQuery(query, null);
        return data;
    }
    public Cursor getSalesOrderheader(String customer_id,String documentno ){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM sales_order_header where customer_id='"+customer_id+"' and documentno = '"+documentno+"'";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public Cursor getSalesOrderheaderserver(String documentno ){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM sales_order_header where documentno='"+documentno+"'";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public List<String> searchCustomerByCode(String code){
        List<String> labels = new ArrayList<String>();

        String selectQuery = "SELECT chemist_name,chemist_code FROM chemist where chemist_code LIKE '%"+code+"%' Order by chemist_name";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                labels.add(cursor.getString(0)+"#"+cursor.getString(1));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return labels;
    }

    public boolean updateqtyamount(String m_product_id,Double qty, Double amount, Double totalprice, Double totalpricevat){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues args = new ContentValues();
        args.put("qty", qty);
        args.put("amount", amount);
        args.put("totalprice", totalprice);
        args.put("totalpricevat", totalpricevat);

        int i = db.update("NewProduct", args, "m_product_id = "+m_product_id, null);
        if( i > 0){
            return true;
        }
        return false;

    }

    public boolean updateBounsqty(String m_product_id,Double Bonus){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues args = new ContentValues();

        args.put("Bonus", Bonus);

        int i = db.update("NewProduct", args, "m_product_id = "+m_product_id, null);
        if( i > 0){
            return true;
        }
        return false;

    }

    public void deleteSalesOrderDocno(String docNo)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  sales_order_header where documentno ='"+docNo+"'";
        //Log.d(TAG, "deleteName: query: " + query);
        db.execSQL(query);
    }

    public void deleteSalesOrderLineDocno( String docNo){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  NewProduct where documentno='"+docNo+"'";
        db.execSQL(query);
    }

    public void deleteDoctors(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  Doctor";
        Log.d(TAG, "deleteName: query: " + query);
        db.execSQL(query);
    }

    public void deleteDiscountSchema(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  discount_schema";
        Log.d(TAG, "deleteName: query: " + query);
        db.execSQL(query);
    }

    public void deleteDiscountSchemaBreak(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  discount_schema_break";
        Log.d(TAG, "deleteName: query: " + query);
        db.execSQL(query);
    }

    public void deleteCustomers(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  Customer";
        Log.d(TAG, "deleteName: query: " + query);
        db.execSQL(query);
    }

    public void deleteFromNewProduct(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  NewProduct";
        Log.d(TAG, "deleteName: query: " + query);
        db.execSQL(query);
    }

    public void deleteOneProductFromNewProduct(String m_product_id, String documentno){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  NewProduct where m_product_id='"+m_product_id+"' and documentno = '"+documentno+"'";
        Log.d(TAG, "deleteName: query: " + query);
        db.execSQL(query);
    }
    public void deleteProducts(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  product";
        Log.d(TAG, "deleteName: query: " + query);
        db.execSQL(query);
    }

    //anika for gentry
//neela 01
    /**

     * create table and insert into the table(updated_qty_table) function like below (insertIntoOrderRecord)
    create a update function
     **/


    //anika
    public boolean insertIntoUpdateOrder(int orderid, String productid, String productname, String uom, Double qty){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("order_id", orderid);
        contentValues.put("product_id", productid);
        contentValues.put("product_name", productname);
        contentValues.put("uom", uom);
        contentValues.put("ordered_qty", qty);
        long result = db.insert("Update_ordered_Qty",null,contentValues);

        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    public boolean updateqtyorder(int proid, Double qty){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("ordered_qty", qty);
        long result = db.update("Update_ordered_Qty", contentValues, "product_id = ?", new String[]{String.valueOf(proid)});
       // long result = "UPDATE Update_ordered_Qty SET product_id = qty WHERE columnId = "+ proid;

        if (result == -1){
            return false;
        }else{
            return true;
        }
    }
    public boolean updateqqtyorder(int id,Double qty){ //from nursey app
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues args = new ContentValues();
        args.put("ordered_qty", qty);

        int i = db.update("Update_ordered_Qty", args, "order_id = "+id, null);
        if( i > 0){
            return true;
        }
        return false;

    }

    public Cursor DisplayAllData(){
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("Select * from " +"Update_ordered_Qty", null);
        return cursor;
    }

    public void deleteupdateqtyordertable(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  Update_ordered_Qty";
        Log.d(TAG, "deleteName: query: " + query);
        db.execSQL(query);
    }
    //anika

    public boolean insertIntoOrderRecord(String docNo,String date,String customer_name,String grand_total,String product_name,String uom,String ordered_qty,String pricePerProduct,String status,String orgid, String orgname) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("docNo", docNo);
        contentValues.put("date", date);
        contentValues.put("customer_name", customer_name);
        contentValues.put("grand_total", grand_total);
        contentValues.put("product_name", product_name);
        contentValues.put("uom", uom);
        contentValues.put("ordered_qty", ordered_qty);
        contentValues.put("pricePerProduct", pricePerProduct);
        contentValues.put("status", status);
        contentValues.put("orgid", orgid);
        contentValues.put("orgname", orgname);

        long result = db.insert("sales_order_record",null,contentValues);

        //if date as inserted incorrectly it will return -1
        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    public boolean insertIntoOrderApproval(String order_doc,String erp_orderNo,String grand_total,String prepared_by,String sales_type,String sent_date,String doctype_id,String orgid) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("order_doc", order_doc);
        contentValues.put("erp_orderNo", erp_orderNo);
        contentValues.put("grand_total", grand_total);
        contentValues.put("prepared_by", prepared_by);
        contentValues.put("sales_type", sales_type);
        contentValues.put("sent_date", sent_date);
        contentValues.put("doctype_id",doctype_id);
        contentValues.put("orgid",orgid);

        long result = db.insert("orderApproval",null,contentValues);


        //if date as inserted incorrectly it will return -1
        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }


    public boolean insertIntoSalesType(String typename) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("salesType_name", typename);

        long result = db.insert("salesType", null, contentValues);

        //if date as inserted incorrectly it will return -1
        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }



    public boolean insertIntoOrganization(String orgName,int orgId,String branchName,int branchId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("org_name", orgName);
        contentValues.put("org_id", orgId);
        contentValues.put("branch_name", branchName);
        contentValues.put("branch_id", branchId);

        long result = db.insert("organization", null, contentValues);

        //if date as inserted incorrectly it will return -1
        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }





    public boolean insertIntodrInfo(String dr_code,String name,String address) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("dr_code", dr_code);
        contentValues.put("drName", name);
        contentValues.put("dr_address", address);



        long result = db.insert("dr_information",null,contentValues);


        //if date as inserted incorrectly it will return -1
        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    public boolean insertIntoPromoTools(String name,String desc) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("name", name);
        contentValues.put("description", desc);



        long result = db.insert("promo_tools",null,contentValues);


        //if date as inserted incorrectly it will return -1
        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }


    public boolean insertIntoSalesOrderLine(String docNo,String productID,String quantity,double price,String productName,String unitPrice,String uom) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("docNo", docNo);
        contentValues.put("productID", productID);
        contentValues.put("quantity", quantity);
        contentValues.put("price", price);
        contentValues.put("product_name",productName);
        contentValues.put("unit_price",unitPrice);
        contentValues.put("uom",uom);
        long result = db.insert("sales_orderline", null, contentValues);

        //if date as inserted incorrectly it will return -1
        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }





    public boolean insertIntoSalesOrder(String docNo,String date,String chemID,String userID,String delivaryDate,String des,String amount,String salesType,String billingLocation) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("docNo", docNo);
        contentValues.put("date", date);
        contentValues.put("chemist_code", chemID);
        contentValues.put("userid", userID);
        contentValues.put("delivary_date", delivaryDate);
        contentValues.put("description", des);
        contentValues.put("promised_amount", amount);
        contentValues.put("sales_type", salesType);
        contentValues.put("billing_location", billingLocation);

        long result = db.insert("sales_order", null, contentValues);

        //if date as inserted incorrectly it will return -1
        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    public boolean insertIntoPromoOrder(String docNo,String date,String drID,String userID) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("docNo", docNo);
        contentValues.put("date", date);
        contentValues.put("dr_code", drID);
        contentValues.put("userid", userID);



        long result = db.insert("promo_order", null, contentValues);

        //if date as inserted incorrectly it will return -1
        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    public boolean insertIntoPromoOrderLine(String docNo,String productID,String quantity) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("docNo", docNo);
        contentValues.put("productID", productID);
        contentValues.put("quantity", quantity);


        long result = db.insert("promo_orderline", null, contentValues);

        //if date as inserted incorrectly it will return -1
        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }


    public boolean insertIntodrProposal(List<String> stringList){

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();


        contentValues.put("Name", stringList.get(0));
        contentValues.put("qualification", stringList.get(1));
        contentValues.put("institution", stringList.get(2));
        contentValues.put("specialisation", stringList.get(3));
        contentValues.put("designation", stringList.get(4));
        contentValues.put("Phone", stringList.get(5));
        contentValues.put("EMail", stringList.get(6));
        contentValues.put("mailingAddress", stringList.get(7));
        contentValues.put("DOB", stringList.get(8));
        contentValues.put("homeDistrict", stringList.get(9));
        contentValues.put("spouseName", stringList.get(10));
        contentValues.put("marriageDay", stringList.get(11));
        contentValues.put("likings", stringList.get(12));
        contentValues.put("dislikings", stringList.get(13));
        contentValues.put("chamberAddress", stringList.get(14));
        contentValues.put("practicingDay", stringList.get(15));
        contentValues.put("MobileNumber", stringList.get(16));
        contentValues.put("visitingHour", stringList.get(17));
        contentValues.put("visitingTimeMPO", stringList.get(18));
        contentValues.put("avgPatientNo_day", stringList.get(19));
        contentValues.put("call_month", stringList.get(20));
        contentValues.put("dr_status", stringList.get(21));
        contentValues.put("productname", stringList.get(22));


        long result = db.insert("dr_proposal", null, contentValues);

        //if date as inserted incorrectly it will return -1
        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }







    public boolean insertIntoProductCatagory(int catagoryID,String catagoryName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("catagoryID", catagoryID);
        contentValues.put("catagoryName", catagoryName);



        long result = db.insert("product_catagory", null, contentValues);

        //if date as inserted incorrectly it will return -1
        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    public boolean insertIntoDCR(String code,String promotools,String workstation) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("code", code);
        contentValues.put("promo_tools", promotools);
        contentValues.put("work_station", workstation);



        long result = db.insert("dcr", null, contentValues);

        //if date as inserted incorrectly it will return -1
        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }


    public boolean insertIntoPrescription(String dr_code,String product,String image_name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("dr_code", dr_code);
        contentValues.put("product_name", product);
        contentValues.put("image_name", image_name);



        long result = db.insert("prescription", null, contentValues);

        //if date as inserted incorrectly it will return -1
        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }


    public boolean insertIntoChemist(String chemist_code,String chemist_name,String address,String balance,String phoneNo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("chemist_code", chemist_code);
        contentValues.put("chemist_name", chemist_name);
        contentValues.put("chemist_address", address);
        contentValues.put("customer_balance", balance);
        contentValues.put("phone", phoneNo);

        long result = db.insert("chemist", null, contentValues);

        //if date as inserted incorrectly it will return -1
        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    public boolean insertIntoPromo(String bp_code,String bp_name,String pr_code,String pr_name,String m_locator_id,String m_warehouse_id,String ad_userid,String movementqty) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("bpcode", bp_code);
        contentValues.put("bpname", bp_name);
        contentValues.put("product_code", pr_code);
        contentValues.put("product_name", pr_name);
        contentValues.put("m_locatorto_id", m_locator_id);
        contentValues.put("m_warehouse_id", m_warehouse_id);
        contentValues.put("ad_user_id", ad_userid);
        contentValues.put("movementqty", movementqty);



        long result = db.insert("promo", null, contentValues);

        //if date as inserted incorrectly it will return -1
        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }



    public boolean insertIntoChemistProposal(String chemistName,String shopAddress,String tradeLicenseNo,String drugLicenseNo,
                                             String contactPerson,String mobile,String email,String nearbyHospital,String estimatedDailySales,String ownerName,String ownerAddress)
    {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("shopName", chemistName);
        contentValues.put("shopAddress", shopAddress);
        contentValues.put("tradeLicenseNo", tradeLicenseNo);
        contentValues.put("drugLicenseNo", drugLicenseNo);
        contentValues.put("contactPerson", contactPerson);
        contentValues.put("mobile", mobile);
        contentValues.put("email", email);
        contentValues.put("nearbyHospital", nearbyHospital);
        contentValues.put("estimatedDailySales", estimatedDailySales);
        contentValues.put("ownerName", ownerName);
        contentValues.put("ownerAddress", ownerAddress);



        long result = db.insert("chemist_proposal", null, contentValues);

        //if date as inserted incorrectly it will return -1
        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    public List<String> searchProduct(String name){
        List<String> labels = new ArrayList<String>();

        // Select All Query
        String selectQuery = "SELECT productName FROM product inner join product_catagory ON product.catagoryID=product_catagory.catagoryID where upper(product_catagory.catagoryName) = 'FINISHED GOODS' and  product.productName LIKE '%"+name+"%' Order by productName";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                labels.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return labels;
    }

    public List<String> searchProductByCode(String code){
        List<String> labels = new ArrayList<String>();

        // Select All Query
        String selectQuery = "SELECT productName FROM product  inner join product_catagory ON product.catagoryID=product_catagory.catagoryID where upper(product_catagory.catagoryName) = 'FINISHED GOODS' and product.productID LIKE '%"+code+"%'";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                labels.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return labels;
    }



    public List<String> searchCustomerByName(String name){
        List<String> labels = new ArrayList<String>();

        // Select All Query
        String selectQuery = "SELECT chemist_name,chemist_code FROM chemist where chemist_name LIKE '"+name+"%' Order by chemist_name";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                labels.add(cursor.getString(0)+"#"+cursor.getString(1));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return labels;
    }

    public Cursor searchCustomerByNameNew(String name) {

        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM chemist  where chemist_name LIKE '%"+name+"%' Order by chemist_name";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public Cursor searchCustomerByCodeNew(String code) {

        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM chemist  where chemist_code LIKE '%"+code+"%' Order by chemist_name";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public String getCustomerAddressByCode(String code) {

        SQLiteDatabase db = this.getWritableDatabase();
        String address="";
        String selectQuery = "SELECT chemist_address FROM chemist where chemist_code='"+code+"'";
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                address=(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        return address;
    }

    public String getCustomerBalanceByCode(String code) {

        SQLiteDatabase db = this.getWritableDatabase();
        String balance="";
        String selectQuery = "SELECT customer_balance FROM chemist where chemist_code='"+code+"'";
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                balance=(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        return balance;
    }



    public List<String> getAllProduct(){
        List<String> labels = new ArrayList<String>();

        // Select All Query
       // String selectQuery = "SELECT productName FROM product inner join product_catagory ON product.catagoryID=product_catagory.catagoryID where upper(product_catagory.catagoryName) = 'FINISHED GOODS'  Order by productName";
        String selectQuery = "SELECT productName FROM product Order by productName";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                labels.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return labels;
    }

    public List<String> getAllProductCode(){
        List<String> labels = new ArrayList<String>();

        // Select All Query
        String selectQuery = "SELECT productID FROM product Order by productName";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                labels.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return labels;
    }


    public List<String> getAllPromoTools(){
        List<String> labels = new ArrayList<String>();

        // Select All Query
        String selectQuery = "SELECT name FROM promo_tools Order by name";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                labels.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return labels;
    }

    public Cursor getSalesOrderLineData(String docNo){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT product_name,uom,ordered_qty,pricePerProduct,customer_name,orgid,orgname FROM sales_order_record where docNo='"+docNo+"'";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public Cursor getSalesOrderLineDataTemp(String docNo){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM sales_orderline where docNo='"+docNo+"'";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public Cursor getSalesOrderListForApproval(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM orderApproval";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public Cursor getPromoOrderLineData(String docNo){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT productID,quantity FROM promo_orderline where docNo='"+docNo+"'";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public Cursor getSalesType(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT salesType_name from salesType where salesType_name != 'Customer Return Material'";
        Cursor data = db.rawQuery(query, null);
        return data;
    }


    public Cursor getEmployee( String ad_user_id){
        SQLiteDatabase db = this.getWritableDatabase();

        String selectQuery = "select * from employee where ad_user_id = '"+ad_user_id+"'";

        Cursor data = db.rawQuery(selectQuery, null);
        return data;
    }

    public String getDrCodeByName(String name){


        String code = null;

        // Select All Query
        String selectQuery = "SELECT dr_code FROM dr_information where drName='"+name+"'";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                code=(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return code;
    }

    public String getProductName(String productID){


        String name = null;

        // Select All Query
        String selectQuery = "SELECT productName FROM product where productID='"+productID+"'";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                name=(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return name;
    }
    public String getProductNameFromPromo(String productID){


        String name = null;

        // Select All Query
        String selectQuery = "SELECT product_name FROM promo where product_code='"+productID+"'";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                name=(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return name;
    }


    public String getChemistName(String chemId){


        String name = null;

        // Select All Query
        String selectQuery = "SELECT chemist_name FROM chemist where chemist_code='"+chemId+"'";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                name=(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return name;
    }

    public String getDrNameByCode(String drID){


        String name = null;

        // Select All Query
        String selectQuery = "SELECT drName FROM dr_information where dr_code='"+drID+"'";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                name=(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return name;
    }

    public String getdrCodeByDocNo(String docNo){


        String name = null;

        // Select All Query
        String selectQuery = "SELECT dr_code FROM promo_order where docNo='"+docNo+"'";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                name=(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return name;
    }



    public List<String> getAllDrNames(){
        List<String> labels = new ArrayList<String>();

        // Select All Query
        String selectQuery = "SELECT drName FROM dr_information";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                labels.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return labels;
    }



    public String getChemistID(String docNo){


        String id =null;

        // Select All Query
        String selectQuery = "SELECT chemist_code FROM sales_order where docNo='"+docNo+"'";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                id=(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return id;
    }

    public String getTotalPrice(String docNo){


        String total = null;
        Double total_price = 0.00 ;
        // Select All Query
        String selectQuery = "select ordered_qty,pricePerProduct from sales_order_record where docno='"+docNo+"'";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                String qty = cursor.getString(0);
                String price = cursor.getString(1);
                total_price = total_price +  Double.parseDouble(qty) * Double.parseDouble(price);
            } while (cursor.moveToNext());
            total= String.valueOf(total_price);
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return total;
    }

    public String getOrderedProduct(String docNo){


        String name1 = "";

        // Select All Query
        String selectQuery = "select product_name from sales_orderline where docno='"+docNo+"' order by product_name";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                String name=(cursor.getString(0));
                name1 += name + "\n";
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return name1;
    }

    public String getOrderedProductQty(String docNo){


        String qty = "";

        // Select All Query
        String selectQuery = "select quantity from sales_orderline where docno='"+docNo+"' order by product_name";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                String qty1=(cursor.getString(0));
                qty += qty1 + "\n";
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return qty;
    }


    public int getCatagoryID(String catagoryName){


        int id = 0;

        // Select All Query
        String selectQuery = "SELECT catagoryID FROM product_catagory where catagoryName='"+catagoryName+"'";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                id=(cursor.getInt(0));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return id;
    }

    public String getProductIDByProductName(String productName){


        String id = null;

        // Select All Query
        String selectQuery = "SELECT productID FROM product where productName='"+productName+"'";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                id=(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return id;
    }


    public String getProductIDByProductNameFromPromo(String productName){


        String id = null;

        // Select All Query
        String selectQuery = "SELECT product_code FROM promo where product_name='"+productName+"'";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                id=(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return id;
    }

    public String getDrCodeByNameAddress(String name,String Address){


        String id = null;

        // Select All Query
        String selectQuery = "SELECT dr_code FROM dr_information where drName='"+name+"' and dr_address='"+Address+"'";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                id=(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return id;
    }
    public String getChemistCodeByName(String name,String Address){


        String id = null;

        // Select All Query
        String selectQuery = "SELECT chemist_code FROM chemist where chemist_name='"+name+"' and chemist_address='"+Address+"'";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                id=(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return id;
    }

    public String getChemistIDByName(String name){


        String id = null;

        // Select All Query
        String selectQuery = "SELECT chemist_code FROM chemist where chemist_name='"+name+"'";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                id=(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return id;
    }


    public String getProductQty(String productName){


        String avlQty=null;

        // Select All Query
        String selectQuery = "SELECT availableQty FROM product where productName='"+productName+"'";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                avlQty=(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return avlQty;
    }
    public String getonHandProductQty(String productName){


        String avlQty=null;

        // Select All Query
        String selectQuery = "SELECT onhandQty FROM product where productName='"+productName+"'";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                avlQty=(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return avlQty;
    }



    public String getProductPrice(String productName){


        String Price=null;

        // Select All Query
        String selectQuery = "SELECT price FROM product where productName='"+productName+"'";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                Price=(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return Price;
    }


    public String getProductUnit(String productName){
        String unit=null;
        String selectQuery = "SELECT unit FROM product where productName='"+productName+"'";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                unit=(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        return unit;
    }

    public int getAvailableQty(String productCode){


        int qty=0;

        // Select All Query
        String selectQuery = "SELECT movementqty FROM promo where product_code='"+productCode+"'";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                qty=(cursor.getInt(0));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return qty;
    }




    public List<String> getAllProductByCatagory(int catagoryID){
        List<String> labels = new ArrayList<String>();

        // Select All Query
        String selectQuery = "SELECT productName FROM product where catagoryID="+catagoryID+" Order by productName";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                labels.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return labels;
    }






    public List<String> getAllProductCatagory(){
        List<String> labels = new ArrayList<String>();

        // Select All Query
        String selectQuery = "SELECT catagoryName FROM product_catagory order by catagoryName";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                labels.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return labels;
    }


    public boolean getSalesOrderLineByDocAndProduct(String docNo,String productID){

        boolean res=false;
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM sales_orderline where docNo='"+docNo+"' and productID='"+productID+"'";
        Cursor data = db.rawQuery(query, null);
        if (data.moveToNext()){

            res=true;
        }
        else{
            res=false;
        }
        return res;

    }

    public boolean getPromoOrderLineByDocAndProduct(String docNo,String productID){

        boolean res=false;
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM promo_orderline where docNo='"+docNo+"' and productID='"+productID+"'";
        Cursor data = db.rawQuery(query, null);
        if (data.moveToNext()){

            res=true;
        }
        else{
            res=false;
        }
        return res;

    }

    public Cursor getSalesOrderByDate(String date1,String date2){
        SQLiteDatabase db = this.getWritableDatabase();

        // String query = "SELECT * FROM sales_order where date='"+date+"' and status!='draft' and userid='"+userID+"'";

        // String query = "SELECT DISTINCT docNo,date,customer_name FROM sales_order_record where date between '"+date1+"' and '"+date+"'";
        String query = "SELECT DISTINCT docNo,date,customer_name,status,orgid FROM sales_order_record where date between '"+date1+"' and '"+date2+"' ";
        Cursor data = db.rawQuery(query, null);
        return data;
    }
    public Cursor getSalesOrderByDateAndStatus(String date1,String date2,String status){
        SQLiteDatabase db = this.getWritableDatabase();

        // String query = "SELECT * FROM sales_order where date='"+date+"' and status!='draft' and userid='"+userID+"'";

        // String query = "SELECT DISTINCT docNo,date,customer_name FROM sales_order_record where date between '"+date1+"' and '"+date+"'";
        String query = "SELECT DISTINCT docNo,date,customer_name,status,orgid FROM sales_order_record where date between '"+date1+"' and '"+date2+"' and status='"+status+"'";
        Cursor data = db.rawQuery(query, null);
        return data;

    }


    public List<String> getAllChemists(){
        List<String> labels = new ArrayList<String>();

        // Select All Query
        String selectQuery = "SELECT chemist_name FROM chemist ";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                labels.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return labels;
    }

    /**
     * Returns only the ID that matches the name passed in
     * @param name
     * @return
     */



    public Cursor getItemID(String name){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT " + COL1 + " FROM " + TABLE_NAME +
                " WHERE " + COL3 + " = '" + name + "'";
        Cursor data = db.rawQuery(query, null);
        return data;
    }





    public void updateName(String newProduct,String newItem,String newQuantity, int id){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "UPDATE " + TABLE_NAME + " SET " + COL2 + " = '" + newProduct + "',"+COL3+ "= '"+newItem+"', "+COL4+" = '"+newQuantity+ "' WHERE " + COL1 + " = " + id+"" ;

        Log.d(TAG, "updateName: query: " + query);
        Log.d(TAG, "updateName: Setting name to " + newItem);
        db.execSQL(query);


    }

    public boolean updateOrderStatus(String docno){
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues args = new ContentValues();
        args.put("status", "complete");

        int i = db.update("sales_order", args, "docNo = ?", new String[]{docno});
        if( i > 0){
            return true;
        }
        return false;

    }

    public boolean updatePromoQty(String product_code,int qty){
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues args = new ContentValues();
        args.put("movementqty", qty);

        int i = db.update("promo", args, "product_code = ?", new String[]{product_code});
        if( i > 0){
            return true;
        }
        return false;

    }

    public void deleteName(int id, String item){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM " + TABLE_NAME + " WHERE "
                + COL1 + " = " + id + "";


        Log.d(TAG, "deleteName: query: " + query);
        Log.d(TAG, "deleteName: Deleting " + item + " from database.");
        db.execSQL(query);
    }

    public void deleteSalesOrderLine(String id, String docNo){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  sales_orderline WHERE docNo='"+docNo+"' AND productID='"+id+"'";
        Log.d(TAG, "deleteName: query: " + query);
        db.execSQL(query);
    }

    public void deletePromoOrderLine(String id, String docNo){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  promo_orderline WHERE docNo='"+docNo+"' AND productID='"+id+"'";
        Log.d(TAG, "deleteName: query: " + query);
        db.execSQL(query);
    }



    public void deleteSalesType(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  salesType";
        Log.d(TAG, "deleteName: query: " + query);
        db.execSQL(query);
    }
    public void deleteProductCatagory(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  product_catagory";
        Log.d(TAG, "deleteName: query: " + query);
        db.execSQL(query);
    }
    public Cursor getSalesOrder(String docNo) {

        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT chemist_code,date,delivary_date,description,promised_amount,sales_type,billing_location FROM sales_order where docNo='"+docNo+"'";
        Cursor data = db.rawQuery(query, null);
        return data;
    }
    public Cursor getPromoOrder(String docNo) {

        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT dr_code,date FROM promo_order where docNo='"+docNo+"'";
        Cursor data = db.rawQuery(query, null);
        return data;
    }



    public Cursor getDrDetails() {

        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM dr_information order by drName ";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public Cursor getPromoProduct(String ad_user_id,String ad_warehouse_id) {

        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT product_code,product_name,movementqty FROM promo order by product_name ";
        Cursor data = db.rawQuery(query, null);
        return data;
    }


    public Cursor getChemistDetails() {

        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM chemist order by chemist_name";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public Cursor getOrganization() {

        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT DISTINCT org_name,org_id FROM organization";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public Cursor getBranch() {

        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT branch_name,branch_id FROM organization where branch_name != 'TRANSIT WH' and branch_name != 'RAW MATERIALS WH'";
        Cursor data = db.rawQuery(query, null);
        return data;
    }


    public Cursor getSkuWiseStock(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "select productName,availableQty,unit from product \n" +
                "inner join product_catagory ON product.catagoryID=product_catagory.catagoryID where upper(product_catagory.catagoryName) = 'FINISHED GOODS'";
        Cursor data = db.rawQuery(query, null);
        return data;
    }

    public Cursor getTotalOrderPrice(String docNo) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor res = db.rawQuery("select sum(price) from sales_orderline where docNo = '" + docNo + "' ", null);
        return res;
    }

    public void deletechemist() {
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  chemist";
        Log.d(TAG, "deleteName: query: " + query);
        db.execSQL(query);
    }

    public void deletedr() {
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  dr_information";
        Log.d(TAG, "deleteName: query: " + query);
        db.execSQL(query);
    }

    public void deletePromoTools() {
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  promo_tools";
        Log.d(TAG, "deleteName: query: " + query);
        db.execSQL(query);
    }

    public void deletePromoTable() {
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  promo";
        Log.d(TAG, "deleteName: query: " + query);
        db.execSQL(query);
    }

    public void deleteOrganization() {
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  organization";
        //Log.d(TAG, "deleteName: query: " + query);
        db.execSQL(query);
    }

    public void deleteEmployee() {
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  employee";
        db.execSQL(query);
    }

    public void deleteOrderApprovalTable() {
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  orderApproval";
        Log.d(TAG, "deleteName: query: " + query);
        db.execSQL(query);
    }

    public void deleteOrderApprovalLine(String erp_doc) {
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  orderApproval where erp_orderNo = '"+erp_doc+"'  ";
        Log.d(TAG, "deleteName: query: " + query);
        db.execSQL(query);
    }

    public void deleteSalesOrder() {
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  sales_order ";
        db.execSQL(query);
    }

    public void deleteSalesOrderLine() {
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  sales_orderline";
        db.execSQL(query);
    }

    public void deleteSalesOrderRecord() {
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DELETE FROM  sales_order_record";
        db.execSQL(query);
    }

    public void exec(String s) {

    }
}























