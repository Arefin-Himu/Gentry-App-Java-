package PKG_Servlet;

import PKG_DBConnection.DBConnection;
import com.google.gson.Gson;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Vector;
import java.util.concurrent.TimeUnit;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 *
 * @author root
 */
@WebServlet(name = "DBSync", urlPatterns = {"/DBSync"})
public class DBSync extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected ArrayList processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        Connection conn = null;

        ArrayList aList = new ArrayList();
       
        try {
            String n = request.getParameter("name");

            DBConnection dbcon = new DBConnection();
            conn = dbcon.naafcoDBConnection();
                       
            if (conn == null) {
                aList.add("Server Not Connected");

            } else if (n.equals("product")) {
                String org_id = request.getParameter("org_id");
                String ad_client_id = request.getParameter("ad_client_id");
                aList = getProductFromServer(conn,org_id, ad_client_id);

            }else if (n.equals("doctor")) {
                String ad_user_id = request.getParameter("ad_user_id");
                String org_id = request.getParameter("org_id");
                aList = getDoctorFromServer(conn,ad_user_id, org_id);

            }else if (n.equals("customer")) {               
                String org_id = request.getParameter("org_id");
                String c_bpartner_id = request.getParameter("c_bpartner_id");
                String today = request.getParameter("today");
                aList = getCustomerFromServer(conn, org_id,c_bpartner_id, today);

            }else if (n.equals("discountschema")) {
                String c_bp_group_id = request.getParameter("c_bp_group_id");
                String curr_date = request.getParameter("curr_date");
                String c_bpartner_id = request.getParameter("c_bpartner_id");
                String sendpaymentType = request.getParameter("sendpaymentType");
                aList = getDiscountSchemaFromServerAnother(conn, c_bp_group_id, curr_date, c_bpartner_id, sendpaymentType);

            }else if (n.equals("discountschemabreak")) {
                String m_discountschema_id = request.getParameter("m_discountschema_id");
                aList = getDiscountSchemaBreakFromServer(conn, m_discountschema_id);
            
            }else if(n.equals("warehouse")){
                aList = getWarehouseUnderSpecificUserFromServer(conn);
                
            }else if (n.equals("product_catagory")) {
                aList = getProductCatagoryFromServer(conn);
                
            } else if (n.equals("greeting")) {
                aList = getPromoFromServer(conn);

            } else if (n.equals("todaysorder")) {
                String ad_user_id = request.getParameter("ad_user_id");
                String today = request.getParameter("today");
                aList = getToadysOrderFromServer(conn,ad_user_id, today);

            }else if(n.equals("orderApproval")){
                String ad_user_id = request.getParameter("userId");
                aList = getOrderListApprovalFromServer(conn,ad_user_id);
                
            }else if(n.equals("orderlineList")){
                String erp_doc = request.getParameter("erpdoc");
                aList = getOrderLineFromServer(conn,erp_doc);
                
            }else if(n.equals("salesorderlist")){
                String userID = request.getParameter("userid");
                aList = getSalesOrderFromServer(conn,userID);
                
            }else if(n.equals("forwardto")){
                String user_id = request.getParameter("userID");
                String documentNumber  =  request.getParameter("docNo");
                int docnum=Integer.parseInt(documentNumber);
                int userid=Integer.parseInt(user_id);               
                aList=getSupervisorID(conn,userid,docnum);
                
            }else if(n.equals("salesorderlineList")){
                String erp_doc = request.getParameter("erpdoc");
                aList = getSalesOrderLineFromServer(conn,erp_doc);
                
            }else if(n.equals("stcunpaid")){
                String today = request.getParameter("today");
                String customer_id  =  request.getParameter("customer_id");
                aList = getSTCUnpaidFromServer(conn,today,customer_id );
                
            }else if(n.equals("target")){
                // FIX: the app sent a hard-coded period id ("1000084" = Dec-25), but the target
                // query needs a period NAME ("Dec-26"), so the target was always 0.
                // Use the current period name from the database, whatever the app sends.
                String period = getCurrentPeriod(conn)[1];
                String C_SalesRegion_ID  =  request.getParameter("C_SalesRegion_ID");
                aList = gettargetFromServer(conn,period,C_SalesRegion_ID);                
            }else if(n.equals("totalcollection")){
                
                String c_bpartner_id = request.getParameter("c_bpartner_id");
                int  C_SalesRegion_ID  = Integer.parseInt(request.getParameter("C_SalesRegion_ID"));
                
                aList = getotalCollectionFromServer(conn,c_bpartner_id,C_SalesRegion_ID);
                
            }else if(n.equals("topten")){
                
                String c_bpartner_id = request.getParameter("c_bpartner_id");
                int C_SalesRegion_ID  =  Integer.parseInt(request.getParameter("C_SalesRegion_ID"));
                
                aList = gettoptenFromServer(conn,c_bpartner_id,C_SalesRegion_ID);
            }else if(n.equals("netsales")){
                
                String c_bpartner_id = request.getParameter("c_bpartner_id");
                int C_SalesRegion_ID  =  Integer.parseInt(request.getParameter("C_SalesRegion_ID"));
                
                aList = getnetsalesFromServer(conn,c_bpartner_id,C_SalesRegion_ID);
                
            }else if(n.equals("todayscollection")){
                
                String c_bpartner_id = request.getParameter("c_bpartner_id");
                int C_SalesRegion_ID  =  Integer.parseInt(request.getParameter("C_SalesRegion_ID"));
                
                aList = getodayscollectionFromServer(conn,c_bpartner_id,C_SalesRegion_ID);
            }else if(n.equals("weeklycollection")){
                
                String c_bpartner_id = request.getParameter("c_bpartner_id");
                int C_SalesRegion_ID  = Integer.parseInt(request.getParameter("C_SalesRegion_ID"));
                
                aList = getweeklycollectionFromServer(conn,c_bpartner_id,C_SalesRegion_ID);
            }else if(n.equals("orderhistory")){
                
                String date = request.getParameter("date");
                String ad_user_id = request.getParameter("ad_user_id");
                
                aList = getOrderHistoryFromServer(conn,ad_user_id,date);
            }else if(n.equals("FullorderhistoryView")){
                String DocumentNo = request.getParameter("DocumentNo");
                aList = getFullOrderHistoryViewFromServer(conn,DocumentNo);
            }else if(n.equals("FullorderhistorylineView")){
                String DocumentNo = request.getParameter("DocumentNo");
                aList = getFullOrderLineHistoryViewFromServer(conn,DocumentNo);
            }else if(n.equals("CheckCreditInvoiceValidity")){
                
                String today = request.getParameter("today");
                String ad_user_id  =  request.getParameter("ad_user_id");
                String bpid  =  request.getParameter("bpid");
                
                aList = CheckCreditInvoiceValidity(conn,ad_user_id, today, bpid);
            }else if(n.equals("CheckCashInvoiceValidity")){
                
                String today = request.getParameter("today");
                String ad_user_id  =  request.getParameter("ad_user_id");
                String bpid  =  request.getParameter("bpid");
                
                aList = CheckCashInvoiceValidity(conn,ad_user_id, today, bpid);
            }else if(n.equals("opening")){
                // FIX: the app sent a hard-coded period id (1000084 = Dec-25), so the opening dues
                // were calculated as of Dec 2025. Use the current period id, whatever the app sends.
                int c_period_id = Integer.parseInt(getCurrentPeriod(conn)[0]);
                int C_SalesRegion_ID  =  Integer.parseInt(request.getParameter("C_SalesRegion_ID"));
                
                aList = getOpeningFromServer(conn,C_SalesRegion_ID, c_period_id);
            }

        } catch (Exception e) {
            aList.add(e.getMessage());
            
        }finally{
            try{
                conn.close();
            }catch(SQLException ex){
               aList.add(ex.getMessage());
            }
       }
        return aList;
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ArrayList list1 = new ArrayList();
        list1 = processRequest(request, response);

        String listString = "";
        for (Object s : list1) {
            if (listString.isEmpty()) {
                listString = listString + s;
            } else {
                listString = listString + "_" + s;

            }
        }

        String json = new Gson().toJson(list1);
        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().write(listString);
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ArrayList list1 = new ArrayList();
        list1 = processRequest(request, response);

        String listString = "";
        for (Object s : list1) {
            if (listString.isEmpty()) {
                listString = listString + s;
            } else {
                listString = listString + "_" + s;

            }
        }

        String json = new Gson().toJson(list1);
        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().write(listString);
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>
        
    private ArrayList getSalesOrderFromServer(Connection conn,String userID) {
        ArrayList aList = new ArrayList();
        try {
            Statement statement1 = conn.createStatement();

               String sql_query =   "SELECT ordr.ad_org_id,ordr.documentno,chemistid,bp.name as chemistName,ordr.dateordered as dateordered\n" +
"	,ordr.grandtotal,ordrl.productID,mp.name as prodName,um.uomsymbol,ordrl.QTYORDERED,ordrl.price\n" +
"	,case 	when ordr.erp_docno is null or ordr.erp_docno = '' then 'Pending'\n" +
"		when eordr.docstatus = 'DR' then 'Drafted'\n" +
"		when eordr.docstatus = 'IP' then 'In Progress'\n" +
"		when eordr.docstatus = 'IN' then 'Invalid'\n" +
"		when eordr.docstatus = 'CO' then 'Completed'\n" +
"		when eordr.docstatus = 'CL' then 'Closed'\n" +
"		when eordr.docstatus = 'NA' then 'Not Approved'\n" +
"		when eordr.docstatus = 'RE' then 'Reversed'\n" +
"		when eordr.docstatus = 'VO' then 'Voided'\n" +
"	 else docstatus end as status,ao.value orgname\n" +
"	\n" +
"from 	adempiere.T_SALESORDER ordr\n" +
"	Join adempiere.T_SALESORDERLINE ordrl on (ordr.documentno=ordrl.documentno)\n" +
"	Join adempiere.M_product mp on (mp.value=ordrl.productid)\n" +
"	Join adempiere.C_UOM um on (um.C_UOM_ID=mp.C_UOM_ID)\n" +
"	Join adempiere.C_BPartner bp on (bp.value=ordr.chemistid)\n" +
"       join adempiere.ad_org ao on (ao.ad_org_id = ordr.ad_org_id)\n"+                       
"	Left Join adempiere.C_Order eordr on (eordr.documentno = ordr.erp_docno)\n" +
"\n" +
"where userid='"+userID+"'";
           
                
                ResultSet rs = statement1.executeQuery(sql_query);
                  
                        while(rs.next()){
                            Vector line = new Vector();
                             
                            String docNo = rs.getString("documentno");
                            String customerName = rs.getString("chemistName");
                            String orderDate = rs.getString("dateordered");
                            String grandTotal  = rs.getString("grandtotal");
                            String productName   = rs.getString("prodName");
                            String  uom   = rs.getString("uomsymbol");
                            String qty_ordered   = rs.getString("QTYORDERED");
                            String  pricePerProduct   = rs.getString("price");
                            String status=rs.getString("status");
                            String ordg_id=rs.getString("ad_org_id");
                            String orgname= rs.getString("orgname");
                            
                            line.add(docNo);
                            line.add(orderDate);
                            line.add(grandTotal);
                            line.add(productName);
                            line.add(uom);
                            line.add(qty_ordered);
                            line.add(pricePerProduct);
                            line.add(customerName);
                            line.add(status);
                            line.add(ordg_id);
                            line.add(orgname);
                            
                            aList.add(line);
                        }
                    
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return aList;
    }
    
    private ArrayList getOrderLineFromServer(Connection conn,String erp_doc) {
        ArrayList aList = new ArrayList();
        try {
            Statement statement1 = conn.createStatement();

               String sql_query =   "Select  T_SALESORDERLINE_ID,mp.value as prodCode,mp.name as prodName,um.uomsymbol as uom,tordrl.qtyordered\n" +
                                    "from    adempiere.T_SalesOrder tordr\n" +
                                    "        Join adempiere.T_SALESORDERLINE tordrl on (tordr.documentno=tordrl.documentno)\n" +
                                    "        Join adempiere.M_product mp on (mp.value=tordrl.productid)\n" +
                                    "        Join adempiere.C_UOM um on (um.C_UOM_ID=mp.C_UOM_ID)\n" +
                                    "\n" +
                                    "where   tordr.erp_docNo='"+erp_doc+"' ";
           
                
                ResultSet rs = statement1.executeQuery(sql_query);
                  
                        while(rs.next()){
                            Vector line = new Vector();
                             
                            int t_salesOrderLine_id = rs.getInt("T_SALESORDERLINE_ID");
                            String product_id = rs.getString("prodCode");
                            String product_name = rs.getString("prodName");
                            String uom  = rs.getString("uom");
                            double qty_ordered   = rs.getDouble("qtyordered");
                            
                            
                            line.add(t_salesOrderLine_id);
                            line.add(product_id);
                            line.add(product_name);
                            line.add(uom);
                            line.add(qty_ordered);
                            
                            
                            aList.add(line);
                        }
                    
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return aList;
    }
    
    
    private ArrayList getOrderListApprovalFromServer(Connection conn,String ad_user_id) {
        ArrayList aList = new ArrayList();
        try {
            Statement statement1 = conn.createStatement();

            String query = "Select  Ordr.ad_org_id,ao.value,Ordr.C_doctype_id,tordr.documentno,ordr.documentno as ERP_OrderNo,ordr.grandtotal,ordr.created\n" +
                            "        ,(Select name from adempiere.ad_user where ad_user_ID=ordr.CreatedBy) as preparedBy\n" +
                            "        ,(Select name from adempiere.C_DocType where C_DocType_ID=ordr.C_DocType_ID) as salesType\n" +
                            "        ,a.ad_user_ID\n" +
                            "\n" +
                            "from    adempiere.T_SALESORDER tordr\n" +
                            "        join adempiere.ad_org ao on (ao.ad_org_id = tordr.ad_org_id)\n" +
                            "        Join adempiere.C_Order ordr on (ordr.documentno=tordr.erp_docno)\n" +
                            "        Join adempiere.AD_WF_Activity a on ( a.AD_Table_ID= 259 and ordr.C_Order_ID = a.record_ID)\n" +
                            "        Join adempiere.T_DOCWISESUPERVISOR sp on (sp.ad_user_ID= ordr.createdBy and sp.supervisor_ID=a.ad_user_ID and sp.C_DocType_ID=ordr.C_DocType_ID)\n" +
                            "\n" +
                            "where   a.Processed='N' AND a.WFState='OS' AND a.AD_Client_ID=1000001\n" +
                            "        and a.ad_user_ID='"+ad_user_id+"'\n" +
                            "\n" +
                            "order by a.AD_WF_Activity_ID ";
                
                
            ResultSet rs = statement1.executeQuery(query);
                  
            while(rs.next()){
                Vector line = new Vector();

                String order_documentNo = rs.getString("documentno");
                String erp_orderNo = rs.getString("ERP_OrderNo");
                String grand_total = rs.getString("grandtotal");
                String preparedBy  = rs.getString("preparedBy");
                String salesType   = rs.getString("salesType");
                String created     = rs.getString("created");
                String doctype_id=rs.getString("C_doctype_id");
                String orgid=rs.getString("ad_org_id");
                String orgval = rs.getString("value");
                            
                line.add(order_documentNo);
                line.add(erp_orderNo);
                line.add(grand_total);
                line.add(preparedBy);
                line.add(salesType);
                line.add(created);
                line.add(doctype_id);
                line.add(orgid);
                line.add(orgval);

                aList.add(line);
            }
                    
        } catch (Exception e) {
            
        }
        return aList;
    }
    
    
     private ArrayList getDiscountSchemaFromServer(Connection conn, String c_bp_group_id, String curr_date) {
        //To change body of generated methods, choose Tools | Templates.

        ArrayList aList = new ArrayList();
        try {
            Statement statement1 = conn.createStatement();
            

              String sql_query = "SELECT ds.discount_category, da.m_discountschema_id ,REPLACE(ds.name, ',', '') discountschema_name, da.validfrom , da.validto , ds.discounttype , ds.isquantitybased , ds.ismixed, ds.maxvalue , ds.minvalue  \n" +
"FROM  M_BP_GR_discounts da \n" +
"join m_discountschema ds on(da.m_discountschema_id = ds.m_discountschema_id) \n" +
"WHERE da.C_BP_GROUP_ID ='"+c_bp_group_id+"' AND\n" +
"'"+curr_date+"' BETWEEN da.ValidFrom AND da.ValidTo AND\n" +
" da.ValidFrom is not null AND da.ValidTo is not null \n" +
"AND ds.isactive = 'Y' and Isrange='N' \n" +
"and cash_discount='Y'\n" +
"union \n" +
"(\n" +
"SELECT ds.discount_category, da.m_discountschema_id ,REPLACE(ds.name, ',', '') discountschema_name, da.validfrom , da.validto , ds.discounttype , ds.isquantitybased , ds.ismixed, ds.maxvalue , ds.minvalue  \n" +
" FROM\n" +
" M_BP_GR_discounts da\n" +
" join m_discountschema ds on(da.m_discountschema_id = ds.m_discountschema_id)\n" +
" WHERE\n" +
"	da.C_BP_GROUP_ID ='"+c_bp_group_id+"'\n" +
"	AND '"+curr_date+"' BETWEEN da.ValidFrom AND da.ValidTo\n" +
"	AND da.ValidFrom is not null AND da.ValidTo is not null\n" +
"	AND ds.isactive = 'Y' \n" +
"	AND isRange='Y' AND isorderbased='Y' \n" +
"   and cash_discount='Y'"+
")";

            ResultSet rs = statement1.executeQuery(sql_query);
            while (rs.next()) {
                
                String discount_category = rs.getString("discount_category");
                String m_discountschema_id = rs.getString("m_discountschema_id");
                String discountschema_name = rs.getString("discountschema_name");
                String validfrom = rs.getString("validfrom");
                String validto = rs.getString("validto");
                String discounttype = rs.getString("discounttype");
                String isquantitybased = rs.getString("isquantitybased");
                String ismixed = rs.getString("ismixed");
                String maxvalue = rs.getString("maxvalue");
                String minvalue = rs.getString("minvalue");

                Vector line = new Vector();
               
                line.add(discount_category);
                line.add(m_discountschema_id);
                line.add(discountschema_name);
                line.add(validfrom);
                line.add(validto);
                line.add(discounttype);
                line.add(isquantitybased);
                line.add(ismixed);
                line.add(maxvalue);
                line.add(minvalue);
                
                aList.add(line);

            }
        } catch (Exception e) {
        }
        return aList;
    }
     
    
    private ArrayList getDiscountSchemaFromServerAnother(Connection conn, String c_bp_group_id, String curr_date, String c_bpartner_id, String sendpaymentType) {
        //To change body of generated methods, choose Tools | Templates.

        ArrayList aList = new ArrayList();
        try {
            Statement statement1 = conn.createStatement();
            Statement statement2 = conn.createStatement();
            
            String querybp = "SELECT ds.discount_category, da.m_discountschema_id \n" +
"      ,case when ds.discount_category = 'PB' \n" +
"            then 'Campaign on Product Order Quantity'  \n" +
"            else 'Campaign on Product Order Amount' end discountschema_type\n" +
"      ,case when ds.discount_category = 'CD' \n" +
"         then REPLACE(ds.name, ',', '') when ds.discount_category = 'FD'\n" +
"                                         then 'Flat Discount'\n" +
"         else ((select mp.name from m_product mp where mp.m_product_id = md.m_product_id) || ' ' ||md.breakvalue||':'||\n" +
"               (tp.freeqty) ||\n" +
"               ' Bonus Offer') end discountschema_name\n" +
"      ,da.validfrom \n" +
"      ,da.validto , ds.discounttype , ds.isquantitybased , ds.ismixed, ds.maxvalue , ds.minvalue  \n" +
"      ,md.m_discountschemabreak_id \n" +
"      ,coalesce (md.m_product_id, 0) m_product_id, md.breakvalue , md.breakdiscount \n" +
"      ,tp.freeqty freeqty,md.seqno\n" +
                             "FROM c_bp_discounts da\n" +
                             "join m_discountschema ds on(da.m_discountschema_id = ds.m_discountschema_id) \n" +
                             "join m_discountschemabreak md on (md.m_discountschema_id = ds.m_discountschema_id)\n" +
                             "left join t_promoreward tp on (tp.m_discountschemabreak_id = md.m_discountschemabreak_id)\n" +
                             "WHERE da.c_bpartner_id = '"+c_bpartner_id+"'\n" +
                             "AND '"+curr_date+"' BETWEEN da.ValidFrom AND da.ValidTo \n" +
                             "and da.ValidFrom is not null AND da.ValidTo is not null \n" +
                             "AND ds.isactive = 'Y'  \n" +
                             "AND "+sendpaymentType+"\n" +   //AND cash_discount='Y'
                             "--AND (da.c_Bpartner_Location_ID is null or da.c_Bpartner_Location_ID= Bill_Location_ID ) \n" +
                             " order by seqno desc, ds.serno ";
            
            String querywithoutbp = "SELECT ds.discount_category, da.m_discountschema_id \n" +
"                                    ,case when ds.discount_category = 'PB' then 'Campaign on Product Order Quantity'\n" +
"                                    else 'Campaign on Product Order Amount' end discountschema_type\n" +
"                                   ,case when ds.discount_category = 'CD' then REPLACE(ds.name, ',', '') when ds.discount_category = 'FD'\n" +
"                                         then 'Flat Discount'\n" +
"                                   else ((select mp.name from m_product mp where mp.m_product_id = md.m_product_id) || ' ' ||md.breakvalue||':'||\n" +
"               (select tp.freeqty  from t_promoreward tp where tp.m_discountschemabreak_id = md.m_discountschemabreak_id) ||\n" +
"               ' Bonus Offer') end discountschema_name\n" +
"      ,da.validfrom \n" +
"      ,da.validto , ds.discounttype , ds.isquantitybased , ds.ismixed, ds.maxvalue , ds.minvalue  \n" +
"      ,md.m_discountschemabreak_id \n" +
"      ,coalesce (md.m_product_id, 0) m_product_id, md.breakvalue , md.breakdiscount \n" +
"      ,(tp.freeqty) freeqty,md.seqno\n" +
"FROM  M_BP_GR_discounts da \n" +
"join m_discountschema ds on(da.m_discountschema_id = ds.m_discountschema_id) \n" +
"join m_discountschemabreak md on (md.m_discountschema_id = ds.m_discountschema_id)\n" +
                    "left join t_promoreward tp on (tp.m_discountschemabreak_id = md.m_discountschemabreak_id)\n" +
"WHERE da.C_BP_GROUP_ID ='"+c_bp_group_id+"' AND\n" +
"      '"+curr_date+"' BETWEEN da.ValidFrom AND da.ValidTo AND\n" +
"      da.ValidFrom is not null AND da.ValidTo is not null \n" +
"      AND ds.isactive = 'Y' and Isrange='N' \n" +
"      and "+sendpaymentType+"\n" +   //cash_discount='Y'
"      union( \n" +
"   SELECT ds.discount_category, da.m_discountschema_id \n" +
"   ,case when ds.discount_category = 'PB' \n" +
"         then 'Campaign on Product Order Quantity'  \n" +
"         else 'Campaign on Product Order Amount' end discountschema_type\n" +
"   ,case when ds.discount_category = 'CD' \n" +
"         then REPLACE(ds.name, ',', '') when ds.discount_category = 'FD'\n" +
"                                         then 'Flat Discount'\n" +
"         else ((select mp.name from m_product mp where mp.m_product_id = md.m_product_id) || ' ' ||md.breakvalue||':'||\n" +
"               (tp.freeqty) ||\n" +
"               ' Bonus Offer') end discountschema_name\n" +
"   ,da.validfrom , da.validto , ds.discounttype , ds.isquantitybased , ds.ismixed, ds.maxvalue , ds.minvalue  \n" +
"   ,md.m_discountschemabreak_id , coalesce (md.m_product_id, 0) m_product_id, md.breakvalue, md.breakdiscount\n" +
"   ,tp.freeqty freeqty,md.seqno\n" +
"   FROM M_BP_GR_discounts da\n" +
"   join m_discountschema ds on(da.m_discountschema_id = ds.m_discountschema_id)\n" +
"   join m_discountschemabreak md on (md.m_discountschema_id = ds.m_discountschema_id)\n" +
                    "left join t_promoreward tp on (tp.m_discountschemabreak_id = md.m_discountschemabreak_id)\n" +
"   WHERE da.C_BP_GROUP_ID ='"+c_bp_group_id+"'\n" +
"   AND '"+curr_date+"' BETWEEN da.ValidFrom AND da.ValidTo\n" +
"   AND da.ValidFrom is not null AND da.ValidTo is not null\n" +
"   AND ds.isactive = 'Y' \n" +
"   AND isRange='Y' AND isorderbased='Y' \n" +
"   and "+sendpaymentType+")\n" +   //cash_discount='Y'
"order by seqno desc, discountschema_name";
            
            ResultSet rs = statement1.executeQuery(querybp);
            Boolean flag = false;
            
            while (rs.next()) {
                
                flag = true;
                
                String discount_category = rs.getString("discount_category");
                String m_discountschema_id = rs.getString("m_discountschema_id");
                String discountschema_type = rs.getString("discountschema_type");
                String discountschema_name = rs.getString("discountschema_name");
                String validfrom = rs.getString("validfrom");
                String validto = rs.getString("validto");
                String discounttype = rs.getString("discounttype");
                String isquantitybased = rs.getString("isquantitybased");
                String ismixed = rs.getString("ismixed");
                String maxvalue = rs.getString("maxvalue");
                String minvalue = rs.getString("minvalue");
                String m_discountschemabreak_id = rs.getString("m_discountschemabreak_id");
                String m_product_id = rs.getString("m_product_id");
                String breakvalue = rs.getString("breakvalue");
                String breakdiscount = rs.getString("breakdiscount");
                String freeqty = rs.getString("freeqty");
                String seqno = rs.getString("seqno");

                Vector line = new Vector();
               
                line.add(discount_category);
                line.add(m_discountschema_id);
                line.add(discountschema_type);
                line.add(discountschema_name);
                line.add(validfrom);
                line.add(validto);
                line.add(discounttype);
                line.add(isquantitybased);
                line.add(ismixed);
                line.add(maxvalue);
                line.add(minvalue);
                line.add(m_discountschemabreak_id);
                line.add(m_product_id);
                line.add(breakvalue);
                line.add(breakdiscount);
                line.add(freeqty);
                line.add(seqno);
                
                aList.add(line);

            }
            
            if(flag == false){
                ResultSet rs1 = statement2.executeQuery(querywithoutbp);
                
                while (rs1.next()) {
                
                    String discount_category = rs1.getString("discount_category");
                    String m_discountschema_id = rs1.getString("m_discountschema_id");
                    String discountschema_type = rs1.getString("discountschema_type");
                    String discountschema_name = rs1.getString("discountschema_name");
                    String validfrom = rs1.getString("validfrom");
                    String validto = rs1.getString("validto");
                    String discounttype = rs1.getString("discounttype");
                    String isquantitybased = rs1.getString("isquantitybased");
                    String ismixed = rs1.getString("ismixed");
                    String maxvalue = rs1.getString("maxvalue");
                    String minvalue = rs1.getString("minvalue");
                    String m_discountschemabreak_id = rs1.getString("m_discountschemabreak_id");
                    String m_product_id = rs1.getString("m_product_id");
                    String breakvalue = rs1.getString("breakvalue");
                    String breakdiscount = rs1.getString("breakdiscount");
                    String freeqty = rs1.getString("freeqty");
                    String seqno = rs1.getString("seqno");

                    Vector line = new Vector();

                    line.add(discount_category);
                    line.add(m_discountschema_id);
                    line.add(discountschema_type);
                    line.add(discountschema_name);
                    line.add(validfrom);
                    line.add(validto);
                    line.add(discounttype);
                    line.add(isquantitybased);
                    line.add(ismixed);
                    line.add(maxvalue);
                    line.add(minvalue);
                    line.add(m_discountschemabreak_id);
                    line.add(m_product_id);
                    line.add(breakvalue);
                    line.add(breakdiscount);
                    line.add(freeqty);
                    line.add(seqno);

                    aList.add(line);
                }
            }
        } catch (Exception e) {
        }
        return aList;
    } 
     
     private ArrayList getDiscountSchemaBreakFromServer(Connection conn, String m_discountschema_id) {
        //To change body of generated methods, choose Tools | Templates.

        ArrayList aList = new ArrayList();
        try {
            Statement statement1 = conn.createStatement();

            String sql_query = "SELECT * FROM M_DiscountSchemaBreak WHERE M_DiscountSchema_ID='"+m_discountschema_id+"' and isactive = 'Y' \n" +
"				 ORDER BY seq, breakvalue asc";

            ResultSet rs = statement1.executeQuery(sql_query);
            while (rs.next()) {
              
                String m_discountschemabreak_id = rs.getString("m_discountschemabreak_id");
                String breakvalue = rs.getString("breakvalue");
                String m_product_id = rs.getString("m_product_id");
                String m_product_category_id = rs.getString("m_product_category_id");
                String seqno = rs.getString("seqno");

                Vector line = new Vector();
               
                line.add(m_discountschemabreak_id);
                line.add(breakvalue);
                line.add(m_product_id);
                line.add(m_product_category_id);
                line.add(seqno);
                
                aList.add(line);

            }
        } catch (Exception e) {
        }
        return aList;
    }

    private ArrayList getProductCatagoryFromServer(Connection conn) {
        //To change body of generated methods, choose Tools | Templates.

        ArrayList aList = new ArrayList();
        try {
            Statement statement1 = conn.createStatement();

              String sql_query = "Select M_Product_Category_ID,name from adempiere.M_Product_Category where ad_client_id=1000000\n" +
"                    and ( lower(name)='finished goods' or M_Product_Category_Parent_ID=\n" +
"                    (Select M_product_Category_ID from adempiere.M_Product_Category where lower(name)='finished goods'\n" +
"                    and ad_client_id=1000000))";

            ResultSet rs = statement1.executeQuery(sql_query);
            while (rs.next()) {

                int id = rs.getInt("M_Product_Category_ID");
                String catagoryname = rs.getString("name");

                Vector line = new Vector();
                line.add(id);
                line.add(catagoryname);
                aList.add(line);

            }
        } catch (Exception e) {
        }
        return aList;
    }

    private ArrayList getProductFromServer(Connection conn,String org_id, String ad_client_id) {

        ArrayList aList = new ArrayList();
        
        
        try {                    
            
            Vector line1 = new Vector();
            
            line1.add("--Select Product--");
            line1.add(1);
            line1.add(1);
            line1.add("--Select Product--");
            line1.add(1);
            line1.add(1);
            line1.add(1);
            line1.add(1);
            line1.add(1);
            line1.add(1);
            line1.add(1);
            line1.add(1);
            
            aList.add(line1);
            
            Statement statement1 = conn.createStatement();

            String sql_query =" Select mp.value||'-'||mp.name product, mp.M_Product_ID,mp.value pro_value,mp.name pro_name,pricestd,mp.M_Product_Category_ID,mp.c_uom_id,mp.sku , ct.name tax, tax.name taxname,tax.rate vat, m_pricelist_id\n" +
                              " ,(select coalesce(sum(qtyonhand),0) as qtyonhand\n" +
                              "	from M_Storage s \n" +
                              "	join M_Locator loc on (loc.M_Locator_ID = s.M_Locator_ID)\n" +
                              "	where loc.M_Warehouse_ID=1000001 and M_Product_ID = mp.M_Product_ID)\n" +
                              " from adempiere.M_Product mp\n" +
                              " join adempiere.M_ProductPrice pp on (pp.M_Product_ID=mp.M_Product_ID)\n" +
                              " join adempiere.M_PriceList_Version plv ON (plv.M_PriceList_Version_ID=pp.M_PriceList_Version_ID)\n" +
                              " join adempiere.c_taxcategory ct on (ct.c_taxcategory_id = mp.c_taxcategory_id)\n" +
                              " join adempiere.c_tax tax on (tax.C_TaxCategory_ID = mp.c_taxcategory_id)\n" +
                              " where M_PriceList_ID=( Select M_PriceList_ID from adempiere.M_Pricelist where isSoPricelist='Y' and isActive='Y' and AD_Org_ID = '"+org_id+"' and ad_client_id ='"+ad_client_id+"')\n" +
                              " and plv.validfrom = (Select max(validfrom) from adempiere.M_PriceList_Version\n" +
                              " where M_PriceLIst_ID=(Select M_PriceList_ID from adempiere.M_Pricelist where isSoPricelist='Y'\n" +
                              " and isActive='Y' and AD_Org_ID = '"+org_id+"' and ad_client_id ='"+ad_client_id+"' ) and  validfrom <= now() )\n" +
                              " and tax.issalestax='Y'\n" +
                              " AND tax.AD_Client_ID='"+ad_client_id+"'\n" +
                              " AND tax.isActive='Y'\n" +
                              " order by mp.name";       
               
            ResultSet rs = statement1.executeQuery(sql_query);
            while (rs.next()) {
                Vector line = new Vector();
                              
                line.add(rs.getString("product"));
                line.add(rs.getString("M_Product_ID"));
                line.add(rs.getString("pro_value"));
                line.add(rs.getString("pro_name")); 
                line.add(rs.getString("pricestd"));
                line.add(rs.getString("M_Product_Category_ID"));
                line.add(rs.getString("c_uom_id")); 
                line.add(rs.getString("sku"));     
                line.add(rs.getString("tax"));
                line.add(rs.getString("vat"));
                line.add(rs.getString("m_pricelist_id"));
                line.add(rs.getInt("qtyonhand"));
                        
                aList.add(line);  
            
            } 
        } catch (SQLException ex) {
            aList.add(ex.getMessage());
        }finally{
            try{
                conn.close();
            }catch(SQLException ex){
               aList.add(ex.getMessage());
            }
       }
        return aList;
    }

    private ArrayList getCustomerFromServer(Connection conn, String org_id,String c_bpartner_id, String today) {

        ArrayList aList = new ArrayList();
        try {
            Statement statement1 = conn.createStatement();
            
            String sql_gentry = "select distinct bp.c_bpartner_ID customer_id,REPLACE(bp.name, '_', ' ') customer,bp.value code\n" +
        ",(select name from ad_user au where au.c_bpartner_id = bp.c_bpartner_id limit 1) contact_person \n" +
        ", cast(bp.totalopenbalance as decimal(10,2)) due, bp.c_bp_group_id,\n" +
        "(select replace( ((case when cl.address1 is not null then cl.address1 else '' end)),',','-') aa \n" +
        "  from c_bpartner sbp \n" +
        " left join c_bpartner_location cbpl on (cbpl.c_bpartner_id = sbp.c_bpartner_id and cbpl.c_bpartner_location_id = (select max(c_bpartner_location_id) from c_bpartner_location where c_bpartner_id = sbp.c_bpartner_id))\n" +
        " left join c_location cl on (cl.c_location_id = cbpl.c_location_id) \n" +
        " where sbp.c_bpartner_id = bp.c_bpartner_id FETCH FIRST 1 ROWS ONLY) customer_address \n" +
        " ,( select cbpl.phone from c_bpartner sbp \n" +
        " left join c_bpartner_location cbpl on (cbpl.c_bpartner_id = sbp.c_bpartner_id and cbpl.c_bpartner_location_id = (select max(c_bpartner_location_id) from c_bpartner_location where c_bpartner_id = sbp.c_bpartner_id))\n" +
        " where sbp.c_bpartner_id = bp.c_bpartner_id FETCH FIRST 1 ROWS ONLY) customer_phone \n" +
        "from adempiere.T_CustomerAssignment cs  \n" +
        "join adempiere.c_bpartner bp on (cs.c_bpartner_ID=bp.c_bpartner_ID) \n" +
        "where  datestart <= '"+today+"'\n" +
        "and (case when datefinish is not null then datefinish>='"+today+"' else datefinish is null end) \n" +
        "and territory_ID in (\n" +
        "Select 	rg.C_SalesRegion_ID\n" +
        "from    adempiere.T_SupervisorAssignment cs \n" +
        "join adempiere.C_SalesRegion rg on (rg.C_SalesRegion_ID=cs.C_SalesRegion_ID )\n" +
        "where   --rg.levelno=7 and\n" +
        " cs.C_BPartner_ID=( select C_Bpartner_ID from adempiere.AD_User where AD_User_ID ='"+c_bpartner_id+"')\n" +
        "and cs.datestart = (Select max(datestart) from adempiere.T_SupervisorAssignment \n" +
        "where C_BPartner_ID=( select C_Bpartner_ID from adempiere.AD_User where AD_User_ID ='"+c_bpartner_id+"')\n" +
        "and C_SalesRegion_ID=rg.C_SalesRegion_ID and datestart <= '"+today+"')\n" +
        " and (cs.datefinish is null or cs.datefinish >= '"+today+"'\n" +
        " )) and cs.AD_Org_ID='"+org_id+"'\n" +
        " order by customer";

            ResultSet rs = statement1.executeQuery(sql_gentry);
            while (rs.next()) {

                String customer_id = rs.getString("customer_id");
                String customer = rs.getString("customer");
                String code = rs.getString("code");
                String customer_phone = rs.getString("customer_phone");
                String customer_address = rs.getString("customer_address");
                String contact_person = rs.getString("contact_person");
                String due = rs.getString("due");
                String c_bp_group_id = rs.getString("c_bp_group_id");
                
                Vector line = new Vector();
                
                line.add(customer_id);
                line.add(customer);
                line.add(code);
                line.add(customer_phone);
                line.add(customer_address);
                line.add(contact_person);
                line.add(due);
                line.add(c_bp_group_id);
                
                aList.add(line);

            }
        } catch (Exception e) {
            aList.add(e.getMessage());
            System.out.println(e);
        }
        return aList;
    }

    private ArrayList getDoctorFromServer(Connection conn, String ad_user_id, String org_id) {
        ArrayList aList = new ArrayList();
        try {
            Statement statement1 = conn.createStatement();

            String sql_query = "select *, replace(degrees, ',', ' ') as deg,replace(specialities, ',', ' ')  as spec\n" +
                               "from t_doctorinfo td \n" +
                               "where isactive = 'Y' and ad_user_id = '"+ad_user_id+"' and ad_org_id  ='"+org_id+"' ";

            ResultSet rs = statement1.executeQuery(sql_query);
            while (rs.next()) {

                String user_id = rs.getString("ad_user_id");
                String t_doctorinfo_id = rs.getString("t_doctorinfo_id");
                String dr_name = rs.getString("doctor_name");
                String degreename = rs.getString("deg");
                String designation = rs.getString("designation");
                String noofpatient = rs.getString("noofpatient");
                //String phone = rs.getString("phone");
                String sex = rs.getString("gender");
                String speciality = rs.getString("spec");
                String division = rs.getString("division");
                String district = rs.getString("district");
                String thana = rs.getString("thana");
                String noofrx = rs.getString("noofrx");
                String noofplancall = rs.getString("noofplancall");
      
                Vector line = new Vector();
                
                line.add(user_id);
                line.add(t_doctorinfo_id);
                line.add(dr_name);
                line.add(degreename);
                line.add(designation);
                line.add(noofpatient);
              //  line.add(phone);
                line.add(sex);
                line.add(speciality);
                line.add(division);
                line.add(district);
                line.add(thana);
                line.add(noofrx);
                line.add(noofplancall);

                aList.add(line);
            }
        } catch (Exception e) {
        }
        return aList;
    }

    private ArrayList getPromoFromServer(Connection conn) {

        ArrayList aList = new ArrayList();
        try {
            Statement statement1 = conn.createStatement();

            String sql_query = "select name from c_greeting\n" +
                               "where ad_client_id = 1000001";

            ResultSet rs = statement1.executeQuery(sql_query);
            while (rs.next()) {

                String name = rs.getString("name");
                
                Vector line = new Vector();
                line.add(name);

                aList.add(line);

            }
        } catch (Exception e) {
        }
        return aList;
    }

    private ArrayList getToadysOrderFromServer(Connection conn, String ad_user_id, String today) {

        ArrayList aList = new ArrayList();
        DecimalFormat decfor = new DecimalFormat("0.00");
        
        try {
            Statement statement1 = conn.createStatement();

            String sql_query = "select coalesce(count(distinct co.c_order_id),0) tdaysorder, round(coalesce(sum(case when cl.line<9000000 then \n" +
"  			case when cd.docbasetype = 'ARC' then cl.qtyinvoiced*priceactual*(-1) \n" +
"  			else cl.qtyinvoiced*priceactual end end),0)) todaysamt \n" +
                               "from c_invoice co \n" +
                               "join c_invoiceline cl on (cl.c_invoice_id  = co.c_invoice_id)\n" +
                               "join c_doctype cd on (cd.c_doctype_id = co.c_doctype_id )\n" +
                               "where co.docstatus in ('CO', 'CL')\n" +
                               "and salesrep_id = '"+ad_user_id+"'\n" +
                               "and cast(co.dateordered as date)  = '"+today+"'";

            ResultSet rs = statement1.executeQuery(sql_query);
            while (rs.next()) {

                String tdaysorder = rs.getString("tdaysorder");
                String todaysamt = rs.getString("todaysamt");

                Vector line = new Vector();

                line.add(tdaysorder);
                line.add(decfor.format(Double.parseDouble(todaysamt)));

                aList.add(line);

            }
        } catch (Exception e) {
        }
        return aList;

    }
    
    private ArrayList getWarehouseUnderSpecificUserFromServer(Connection conn) {
        
        

        ArrayList aList = new ArrayList();
        try {
            Vector line1 = new Vector();
            
            line1.add("--Select Warehouse--");
            line1.add(1);
            
            aList.add(line1);
            
            Statement statement1 = conn.createStatement();
            String sql_query ="select mw.name, mw.m_warehouse_id  from m_warehouse mw where mw.isactive = 'Y' and c_salesregion_id is not null and m_warehouse_id <> 1000013 order by mw.name asc";
            
            ResultSet rs = statement1.executeQuery(sql_query);
            
            while (rs.next()) {
                String warehouse_name = rs.getString("name");
                String warehouse_id = rs.getString("m_warehouse_id");

                Vector line = new Vector();

                line.add(warehouse_name);
                line.add(warehouse_id);

                aList.add(line);

            }
        } catch (Exception e) {
    }
    return aList;
}
    
       private ArrayList getSupervisorID(Connection conn, int userid,int docid) {

        ArrayList aList = new ArrayList();
        try {
            Statement statement1 = conn.createStatement();
            
            String query="Select distinct usr.AD_User_ID,case when  usr.C_BPartner_ID is null then usr.name else bp.name  end as supervisor \n" +
"from adempiere.T_DocWiseSupervisor ds join adempiere.AD_User usr on (usr.AD_User_ID = ds.supervisor_ID) "
             + "left join adempiere.C_BPartner bp on (usr.C_BPartner_ID = bp.C_BPartner_id) where \n" +
"C_DocType_ID='"+docid+"' and ds.AD_User_ID = '"+userid+"' and  ds.isActive='Y' ";  

            ResultSet rs = statement1.executeQuery(query);
            while (rs.next()) {

               String supervisor = rs.getString("supervisor");
              String id=rs.getString("AD_User_ID");
              

                Vector line = new Vector();

                line.add(supervisor);
                line.add(id);
               // line.add(branch_id);

                aList.add(line);

            }
        } catch (Exception e)
        {
            aList.add(e);
            
        }
        return aList;

    }
       
    private ArrayList getSalesOrderLineFromServer(Connection conn,String erp_doc) {
        ArrayList aList = new ArrayList();
        try {
            Statement statement1 = conn.createStatement();

            String sql =  "Select  mp.value as prodCode,REPLACE(mp.name, '_', ' ') as prodName,um.uomsymbol as uom,\n" +
                                "sum(coalesce(round(tordrl.qtyordered,2),0)) qtyordered,coalesce(round(tordrl.priceactual,2),0) price,\n" +
                                "round(sum(coalesce((tordrl.qtyordered),0)*coalesce((tordrl.priceactual),0)),2) totaltk\n" +
                                "from    adempiere.C_Order tordr\n" +
                                "        Join adempiere.C_ORDERLINE tordrl on (tordr.C_Order_id=tordrl.C_Order_id)\n" +
                                "        Join adempiere.M_product mp on (mp.M_product_ID=tordrl.M_product_ID)\n" +
                                "        Join adempiere.C_UOM um on (um.C_UOM_ID=mp.C_UOM_ID)\n" +
                                "where   tordrl.line <9000000 and tordr.documentno='"+erp_doc+"'\n" +
                                "\n" +
                                "group by tordrl.priceactual,prodCode,prodName,um.uomsymbol\n" +
                                "order by prodName";
            
            String sql_query =   "select prodCode,prodName,uom,sum(coalesce(round(prod_qty,2),0)) qtyordered,coalesce(prod_priceactual,0) price,\n" +
"sum(coalesce((prod_qty),0)*coalesce((prod_priceactual),0))-sum(coalesce((dqty),0)*coalesce((ppriceactual),0)) totaltk,\n" +
"(coalesce(ppriceactual,0)) ppriceactual,volume,bonus_qty\n" +
",(Select tax.rate vat\n" +
"   from adempiere.M_Product mp\n" +
"   join adempiere.M_ProductPrice pp on (pp.M_Product_ID=mp.M_Product_ID)\n" +
"   join adempiere.M_PriceList_Version plv ON (plv.M_PriceList_Version_ID=pp.M_PriceList_Version_ID)\n" +
"   join adempiere.c_taxcategory ct on (ct.c_taxcategory_id = mp.c_taxcategory_id)\n" +
"   join adempiere.c_tax tax on (tax.C_TaxCategory_ID = mp.c_taxcategory_id)\n" +
"   where \n" +
"   M_PriceList_ID=( Select M_PriceList_ID from adempiere.M_Pricelist where isSoPricelist='Y' and isActive='Y' and AD_Org_ID = '1000001' and ad_client_id ='1000001')\n" +
"   and plv.validfrom = (Select max(validfrom) from adempiere.M_PriceList_Version\n" +
"   where M_PriceLIst_ID=(Select M_PriceList_ID from adempiere.M_Pricelist where isSoPricelist='Y'\n" +
"   and isActive='Y' and AD_Org_ID = '1000001' and ad_client_id ='1000001' ) and  validfrom <= now() ) and\n" +
"    tax.issalestax='Y'\n" +
"   AND tax.AD_Client_ID='1000001'\n" +
"   AND tax.isActive='Y'\n" +
"   and mp.value = prodCode) vat\n" +
"from\n" +
"	(select (select value from adempiere.m_product where m_product_id=prod_ID FETCH FIRST 1 ROWS ONLY) prodCode,\n" +
"		(select REPLACE(REPLACE(mp.name, '_', ' '),',','. ') \n" +
"		from adempiere.m_product mp \n" +
"		where mp.m_product_id=prod_ID FETCH FIRST 1 ROWS ONLY) prodName,\n" +
"		(select um.uomsymbol from adempiere.C_UOM um,adempiere.m_product mp \n" +
"		where um.C_UOM_ID=mp.C_UOM_ID and mp.m_product_id=prod_ID FETCH FIRST 1 ROWS ONLY) uom,\n" +
"	\n" +
"		sum(coalesce(prod_qty,0)) prod_qty,\n" +
"		sum(coalesce(prod_priceactual,0)) prod_priceactual,\n" +
"		sum(coalesce(qty,0)) dqty,\n" +
"		abs(sum(coalesce(ppriceactual,0))) ppriceactual,(select volume from m_product where m_product_id = prod_ID) volume,sum(coalesce(bonus_qty, 0)) bonus_qty\n" +
"	\n" +
"	from\n" +
"		(Select (Select p.m_product_ID from adempiere.m_product p\n" +
"			where p.m_product_ID=coalesce(tordrl.m_product_Id, (case when tordrl.description like '%Amount Discount For M_Product_ID%'\n" +
"			then (to_number('0'||split_part(split_part((regexp_split_to_array(tordrl.description, '\\\\n'))::text,'\\,',1),'=',2), '99999999999999')) \n" +
"			else 0 end)) ) prod_ID,\n" +
"			sum(case when tordrl.line < 9000000 then qtyordered else 0 end) prod_qty,\n" +
"			(case when tordrl.line < 9000000 then priceactual else 0 end) prod_priceactual,\n" +
"			sum(case when tordrl.line >= 9000000 and tordrl.c_charge_id  is not null then qtyordered else 0 end) qty,\n" +
"			(case when tordrl.line >= 9000000 and tordrl.c_charge_id  is not null then priceactual else 0 end) ppriceactual,sum(case when tordrl.line >= 9000000 and tordrl.c_charge_id  is null then qtyordered else 0 end) bonus_qty\n" +
"		\n" +
"		from    adempiere.C_Order tordr\n" +
"		        Join adempiere.C_ORDERLINE tordrl on (tordr.C_Order_id=tordrl.C_Order_id)\n" +
"		\n" +
"		where tordr.documentno='"+erp_doc+"'\n" +
"		group by prod_ID,prod_priceactual,ppriceactual\n" +
"	) a\n" +
"	group by prod_ID\n" +
") main\n" +
"group by prodCode,prodName,uom,prod_priceactual,ppriceactual, volume ,bonus_qty\n" +
"order by prodName";
                
                ResultSet rs = statement1.executeQuery(sql_query);
                  
                        while(rs.next()){
                            Vector line = new Vector();
                             
                            String product_id = rs.getString("prodCode");
                            String product_name = rs.getString("prodName");
                            String uom  = rs.getString("uom");
                            String qtyordered = rs.getString("qtyordered");
                            String price  = rs.getString("price");
                            String totaltk  = rs.getString("totaltk");
                            String dis_price  = rs.getString("ppriceactual");
                            String volume = rs.getString("volume");
                            String bonus_qty = rs.getString("bonus_qty");
                            String vat = rs.getString("vat");
                            
                            line.add(product_id);
                            line.add(product_name);
                            line.add(uom);
                            line.add(qtyordered);
                            line.add(price);
                            line.add(totaltk);
                            line.add(dis_price);
                            line.add(volume);
                            line.add(bonus_qty);
                            line.add(vat);
                            
                            aList.add(line);
                        }
                    
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return aList;
    }
    private ArrayList getSTCUnpaidFromServer(Connection conn,String today,String customer_id) {
        ArrayList aList = new ArrayList();
        
        int c_invoice_id = 0;
                
        try {
            Statement statement1 = conn.createStatement();

            String sql_query =  "select c_invoice_id  \n" +
"from  (\n" +
"select ci.c_invoice_id ,trunc(abs(ci.grandtotal),0) grandtotal , trunc(coalesce((select coalesce(sum(abs(ca.amount)),0)\n" +
"from c_allocationline ca\n" +
"join c_allocationhdr ca2 on (ca2.c_allocationhdr_id = ca.c_allocationhdr_id)\n" +
"where ca.c_invoice_id = ci.c_invoice_id and ca2.docstatus in ('CO','CL')),0),0) allocAmt  \n" +
"from c_invoice ci \n" +
"join c_order co on (co.c_order_id = ci.c_order_id)\n" +
"where  (co.description) like '%stc_discount%' \n" +
"and ci.dateinvoiced::date <  (date_trunc('month', '"+today+"'::date  ))\n" +
" and ci.ispaid ='N'\n" +
"and ci.salesrep_id = '"+customer_id+"')stcUnpaidData where  grandtotal-allocAmt > 2  fetch first row only ";
           
                
                ResultSet rs = statement1.executeQuery(sql_query);
                  
                while(rs.next()){

                    c_invoice_id = rs.getInt("c_invoice_id");
                }
                
                Vector line = new Vector();

                line.add(c_invoice_id);

                aList.add(line);
                    
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return aList;
    }
    
    // Current accounting period of Gentry (ad_client_id 1000001): {c_period_id, name}, e.g. {"1000096", "Dec-26"}.
    // Same period lookup the Login servlet already uses for the period shown on the dashboard.
    private String[] getCurrentPeriod(Connection conn) throws SQLException {
        Statement st = conn.createStatement();
        try {
            ResultSet rs = st.executeQuery("select c_period_id, name from c_period "
                    + "where (now()::date between startdate and enddate) and ad_client_id = 1000001");
            if (!rs.next()) {
                throw new SQLException("No open period found for today");
            }
            return new String[]{rs.getString("c_period_id"), rs.getString("name")};
        } finally {
            st.close();
        }
    }

    private ArrayList gettargetFromServer(Connection conn,String period,String C_SalesRegion_ID) {
        ArrayList aList = new ArrayList();
        try {
            Statement statement1 = conn.createStatement();

            String sql_query =  "select coalesce(sum(target),0) target from \n" +
"(select case when SUBSTRING ('"+period+"', 1, 3) = 'Jan'\n" +
"			then target1\n" +
"			when SUBSTRING ('"+period+"', 1, 3) = 'Feb'\n" +
"			then target2\n" +
"			when SUBSTRING ('"+period+"', 1, 3) = 'Mar'\n" +
"			then target3\n" +
"			when SUBSTRING ('"+period+"', 1, 3) = 'Apr'\n" +
"			then target4\n" +
"			when SUBSTRING ('"+period+"', 1, 3) = 'May'\n" +
"			then target5\n" +
"			when SUBSTRING ('"+period+"', 1, 3) = 'Jun'\n" +
"			then target6\n" +
"			when SUBSTRING ('"+period+"', 1, 3) = 'Jul'\n" +
"			then target7\n" +
"			when SUBSTRING ('"+period+"', 1, 3) = 'Aug'\n" +
"			then target8\n" +
"			when SUBSTRING ('"+period+"', 1, 3) = 'Sep'\n" +
"			then target9\n" +
"			when SUBSTRING ('"+period+"', 1, 3) = 'Oct'\n" +
"			then target10\n" +
"			when SUBSTRING ('"+period+"', 1, 3) = 'Nov'\n" +
"			then target11\n" +
"			else target12 end target\n" +
"from t_territorytarget tt\n" +
"where c_salesregion_id = any (select C_SalesRegion_ID\n" +
"            from 	sales_region_mapping ('"+C_SalesRegion_ID+"'))\n" +
"                      and\n" +
" (select extract(year from startdate) from c_period where name = '"+period+"' and ad_client_id = 1000001) = extract(year from tt.startdate)) as foo";
           
                
                ResultSet rs = statement1.executeQuery(sql_query);
                  
                        while(rs.next()){
                            Vector line = new Vector();
                             
                            String target = rs.getString("target");
                            
                            line.add(target);
                            
                            aList.add(line);
                        }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return aList;
    }
    
    private ArrayList getotalCollectionFromServer(Connection conn,String c_bpartner_id,int C_SalesRegion_ID) {
        ArrayList aList = new ArrayList();
       
        DecimalFormat decfor = new DecimalFormat("0.00");
        
        try {
            Statement statement1 = conn.createStatement();

            String sql_query =  "select COALESCE(sum(amount), 0) as c_amount\n" +
                                "from t_primarycollectionbpline tp\n" +
                                "where tp.isapproved='Y' and tp.isactive ='Y' \n" +
                             //   "and (tp.c_bpartner_id = '"+c_bpartner_id+"')\n" +
                                "and tp.territory_id= any (select C_SalesRegion_ID\n" +
                                "            from sales_region_mapping ("+C_SalesRegion_ID+"))\n" +
                                "and tp.c_period_id=(select c_period_id from c_period where now()::DATE between startdate and enddate)\n";
           
            ResultSet rs = statement1.executeQuery(sql_query);
            
            while(rs.next()){
                Vector line = new Vector();
                             
                String c_amount = rs.getString("c_amount");
                            
                line.add(decfor.format(Double.parseDouble(c_amount)));
                            
                aList.add(line);
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return aList;
    }
    
    private ArrayList getodayscollectionFromServer(Connection conn,String c_bpartner_id,int C_SalesRegion_ID) {
        ArrayList aList = new ArrayList();
        
        DecimalFormat decfor = new DecimalFormat("0.00");
        
        try {
            Statement statement1 = conn.createStatement();

            String sql_query =  "select COALESCE(sum(amount), 0) as c_amount\n" +
                                "from t_primarycollectionbpline tp\n" +
                                "where tp.isapproved='Y' and tp.isactive ='Y' \n" +
                               // "and (tp.c_bpartner_id = '"+c_bpartner_id+"')\n" +
                                "and tp.territory_id= any (select C_SalesRegion_ID\n" +
                                "            from sales_region_mapping ("+C_SalesRegion_ID+"))\n" +
                                // FIX: was "tp.dateacct = now()". dateacct is stored at midnight and now() has
                                // the current time, so it never matched and Today's Collection was always 0.
                                "and tp.dateacct::date = current_date";
           
            ResultSet rs = statement1.executeQuery(sql_query);
            
            while(rs.next()){
                Vector line = new Vector();
                             
                String c_amount = rs.getString("c_amount");
                            
                line.add(decfor.format(Double.parseDouble(c_amount)));
                            
                aList.add(line);
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return aList;
    }
    
    private ArrayList getweeklycollectionFromServer(Connection conn,String c_bpartner_id,int C_SalesRegion_ID) {
        ArrayList aList = new ArrayList();
        
        DecimalFormat decfor = new DecimalFormat("0.00");
        
        try {
            Statement statement1 = conn.createStatement();

            String sql_query =  "select sum(amount) as c_amount\n" +
                                "from t_primarycollectionbpline tp\n" +
                                "where tp.isapproved='Y' and tp.isactive ='Y' \n" +
                             //   "and (tp.c_bpartner_id = '"+c_bpartner_id+"')\n" +
                                "and tp.territory_id= any (select C_SalesRegion_ID\n" +
                                "            from sales_region_mapping ("+C_SalesRegion_ID+"))\n" +
                                "and (tp.dateacct BETWEEN (cast(now() as date) - ((EXTRACT(DOW FROM CURRENT_DATE)::int + 2) % 7)) and now())";
            //"and (tp.dateacct BETWEEN (cast('2025-12-14' as date) - ((EXTRACT(DOW FROM CURRENT_DATE)::int + 2) % 7)) and '2025-12-14')";
           
            ResultSet rs = statement1.executeQuery(sql_query);
            
            while(rs.next()){
                Vector line = new Vector();
                             
                String c_amount = rs.getString("c_amount");
                            
                line.add(decfor.format(Double.parseDouble(c_amount)));
                            
                aList.add(line);
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return aList;
    }
    
    private ArrayList gettoptenFromServer(Connection conn,String c_bpartner_id,int C_SalesRegion_ID) {
        ArrayList aList = new ArrayList();
        
        DecimalFormat decfor = new DecimalFormat("0.00");
        
        try {
            Statement statement1 = conn.createStatement();

            String sql_query =  "Select \n" +
"   round((topAmounttp + topAmountvat)-(topAmountreturn + topAmountpreturn)-(topAmountnormal_dis+normal_dis)+topAmountret_discount) topAmount\n" +
"from(\n" +
"	Select sum(coalesce(topAmounttp,0)) topAmounttp,\n" +
"	       sum(coalesce(topAmountvat,0)) topAmountvat,\n" +
"	       (topAmountreturn)topAmountreturn,\n" +
"	       (topAmountpreturn+topAmountgrossreturn+topAmountpreturn2)topAmountpreturn,\n" +
"	       abs(sum(coalesce(topAmountcash_dis,0)))+abs(sum(coalesce(topAmountnormal_dis,0)))+abs(sum(coalesce(topAmountflat_dis,0)))topAmountnormal_dis,\n" +
"	       abs(sum(coalesce(cash_dis,0)))+abs(sum(coalesce(normal_dis,0)))+abs(sum(coalesce(flat_dis,0))) normal_dis,\n" +
"	       abs(sum(coalesce(topAmountcash_dis_ret,0)))+abs(sum(coalesce(topAmountnormal_dis_ret,0)))+abs(sum(coalesce(topAmountflat_dis_ret,0))) topAmountret_discount\n" +
"    From(\n" +
"      select sum(topAmounttp) topAmounttp,\n" +
"             (coalesce(topAmountvat,0)) topAmountvat,\n" +
"             coalesce(topAmountreturn,0)+coalesce(topAmountreturn1,0) topAmountreturn,\n" +
"             (coalesce(topAmountreturn2,0))topAmountpreturn,\n" +
"             coalesce(topAmountgrossreturn,0)topAmountgrossreturn,\n" +
"             coalesce(topAmountpreturn2,0)topAmountpreturn2,\n" +
"             sum(coalesce(topAmountcash_dis,0)) topAmountcash_dis,\n" +
"             sum(coalesce(topAmountnormal_dis,0)) topAmountnormal_dis,\n" +
"             sum(coalesce(topAmountflat_dis,0)) topAmountflat_dis,\n" +
"             sum(coalesce(cash_dis,0)) as cash_dis,\n" +
"             sum(coalesce(normal_dis,0)) as normal_dis,\n" +
"             sum(coalesce(flat_dis,0)) as flat_dis,\n" +
"             topAmountcash_dis_ret,\n" +
"             topAmountnormal_dis_ret,\n" +
"             topAmountflat_dis_ret\n" +
"      From(\n" +
"		  select sum(topAmounttp) topAmounttp,\n" +
"		         sum(coalesce(topAmountvat,0)) topAmountvat,\n" +
"		         (coalesce(topAmountreturn,0))topAmountreturn,\n" +
"		         (coalesce(topAmountgrossreturn,0))topAmountgrossreturn,\n" +
"		         (coalesce(topAmountpreturn2,0))topAmountpreturn2,\n" +
"		         sum(coalesce(topAmountcash_dis,0)) topAmountcash_dis,\n" +
"		         sum(coalesce(topAmountnormal_dis,0)) topAmountnormal_dis,\n" +
"		         sum(coalesce(topAmountflat_dis,0)) topAmountflat_dis,\n" +
"		         sum(coalesce(cash_dis,0)) as cash_dis,\n" +
"		         sum(coalesce(normal_dis,0)) as normal_dis,\n" +
"		         sum(coalesce(flat_dis,0)) as flat_dis,\n" +
"		         topAmountcash_dis_ret,\n" +
"		         topAmountnormal_dis_ret,\n" +
"		         topAmountflat_dis_ret,bp\n" +
"		  from(\n" +
"		     Select sum(topAmounttp) topAmounttp,\n" +
"		            sum(topAmountvat) topAmountvat,\n" +
"		            sum(topAmountcash_dis) topAmountcash_dis,\n" +
"		            sum(topAmountflat_dis) topAmountflat_dis,\n" +
"		            sum(topAmountnormal_dis) topAmountnormal_dis,\n" +
"		            sum(cash_dis) as cash_dis,\n" +
"		            sum(normal_dis) as normal_dis,\n" +
"		            sum(flat_dis) as flat_dis,bp\n" +
"		     From (\n" +
"		        Select sum(case when invl.M_Product_id is not null and (select pb.M_ProductBrand_id from M_ProductBrand pb,M_Product p where pb.M_ProductBrand_id=p.M_ProductBrand_id\n" +
"						and p.M_Product_id=invl.M_Product_id and pb.name like 'Top Ten' limit 1) is not null then ((case when (invl.line < 9000000 ) then  invl.linenetamt else 0 end ))\n" +
"						else 0 end) topAmounttp\n" +
"					   ,sum(case when invl.M_Product_id is not null and (select pb.M_ProductBrand_id from M_ProductBrand pb,M_Product p where pb.M_ProductBrand_id=p.M_ProductBrand_id\n" +
"                    	and p.M_Product_id=invl.M_Product_id and pb.name like 'Top Ten' limit 1) is not null then ((case when invl.line < 9000000  and invl.M_Product_ID is not null then (invl.qtyinvoiced*((tx.rate*invl.pricelist)/100)) else 0 end ))\n" +
"                    	else 0 end) topAmountvat\n" +
"                       ,sum(case when invl.M_Product_id is not null and (select pb.M_ProductBrand_id from M_ProductBrand pb,M_Product p where pb.M_ProductBrand_id=p.M_ProductBrand_id\n" +
"                        and p.M_Product_id=invl.M_Product_id and pb.name like 'Top Ten' limit 1) is not null then (case when invl.line>=9000000 and (ds.discount_category = 'CD' or ds.discount_category = 'SCD') then invl.linenetamt else 0 end)\n" +
"                        else 0 end) topAmountcash_dis\n" +
"                       ,sum(case when invl.M_Product_id is not null and (select pb.M_ProductBrand_id from M_ProductBrand pb,M_Product p where pb.M_ProductBrand_id=p.M_ProductBrand_id\n" +
"                        and p.M_Product_id=invl.M_Product_id and pb.name like 'Top Ten' limit 1) is not null then (case when invl.line>=9000000 and ds.discount_category = 'FD' then invl.linenetamt else 0 end)\n" +
"                        else 0 end) topAmountflat_dis,\n" +
"                       sum(case when invl.M_Product_id is not null and (select pb.M_ProductBrand_id from M_ProductBrand pb,M_Product p where pb.M_ProductBrand_id=p.M_ProductBrand_id\n" +
"                        and p.M_Product_id=invl.M_Product_id and pb.name like 'Top Ten' limit 1) is not null then (case when invl.line>=9000000 and ds.discount_category = 'ND' then invl.linenetamt else 0 end)\n" +
"                        else 0 end) topAmountnormal_dis\n" +
"                       ,sum(case when invl.line>=9000000 and (ds.discount_category = 'CD' or ds.discount_category = 'SCD') then invl.linenetamt else 0 end) as cash_dis\n" +
"                       ,sum(case when invl.line>=9000000 and ds.discount_category = 'ND' then invl.linenetamt else 0 end) as normal_dis\n" +
"                       ,sum(case when invl.line>=9000000 and ds.discount_category = 'FD' then invl.linenetamt else 0 end) as flat_dis\n" +
"                       ,cs.c_bpartner_id as bp\n" +
"                from 	C_Invoice inv\n" +
"	                join C_InvoiceLine invl on (invl.C_Invoice_ID=inv.C_Invoice_ID)\n" +
"	                join C_BPartner bp on (inv.C_BPartner_ID=bp.C_BPartner_ID)\n" +
"	                join ad_org o on (o.ad_org_id = inv.ad_org_id)\n" +
"	                join ad_user u on (u.ad_user_id = inv.salesrep_id)\n" +
"	                join C_BPartner cs on (cs.c_bpartner_id = u.c_bpartner_id)\n" +
"	                left join C_Order ordr on (ordr.C_Order_ID = inv.C_Order_ID)\n" +
"	                left join C_OrderLine ol on (ol.C_OrderLine_ID=invl.C_OrderLine_ID)\n" +
"	                left join C_Tax tx on (tx.C_Tax_ID=invl.C_Tax_ID)\n" +
"	                left join M_Warehouse wh on (wh.M_Warehouse_ID=ordr.M_Warehouse_ID)\n" +
"	                left join M_DiscountSchema ds on (ds.M_DiscountSchema_ID=ol.M_DiscountSchema_ID)\n" +
"	                left join M_DiscountSchemaBreak dsb on (dsb.M_DiscountSchemaBreak_ID=ol.M_DiscountSchemaBreak_ID)\n" +
"	                join c_doctype dt on (inv.c_doctype_id = dt.c_doctype_id)\n" +
"	                join c_doctype odt on (ordr.c_doctype_id = odt.c_doctype_id)\n" +
"           		where  inv.docstatus in ('CO','CL') and inv.isSotrx='Y'\n" +
"                	and inv.AD_Org_ID=1000001\n" +
"                	and (inv.dateinvoiced::date between date_trunc('month', current_date)::date AND current_date::date)\n" +   //'2025-12-01' and '2025-12-31'
"                --	and (cast(inv.dateinvoiced as date) between CAST(date_trunc('month', current_date) AS date) AND current_date::date)\n" +
"                	and invl.qtyinvoiced>0\n" +
"                    AND charat(dt.docbasetype::character varying, 3)::text != 'C'::text\n" +
"                    AND odt.name != 'Standard Order Replace'\n" +
"                    and (Select ss.C_SalesRegion_ID from T_SupervisorAssignment ss,C_SalesRegion r\n" +
"                         where   r. C_SalesRegion_ID=ss.C_SalesRegion_ID and ss.C_BPartner_ID = cs.c_bpartner_id\n" +
"                            and ss.datestart = (Select max(datestart) from T_SupervisorAssignment where C_Bpartner_ID=cs.c_bpartner_id and datestart <= inv.dateinvoiced::date)\n" +
"                            and (ss.datefinish is null or ss.datefinish >= inv.dateinvoiced::date) and levelno=5\n" +
"                            limit 1)=any (select C_SalesRegion_ID\n" +
"            from 	sales_region_mapping ("+C_SalesRegion_ID+"))\n" +
"                group by inv.C_Invoice_ID,inv.C_BPartner_ID,cs.c_bpartner_id,inv.documentno,bp.value,cs.value,cs.name,inv.grandtotal\n" +
"                order by inv.C_BPartner_ID,inv.documentno\n" +
"             )a\n" +
"		  group by bp\n" +
"		  ) as d\n" +
"		  full outer join(\n" +
"		  	select sum(topAmountreturn)topAmountreturn,\n" +
"		  		   sum(topAmountgrossreturn)topAmountgrossreturn,\n" +
"				   sum(topAmountpreturn2)topAmountpreturn2,\n" +
"				   topAmountcash_dis_ret,\n" +
"				   topAmountnormal_dis_ret,\n" +
"				   topAmountflat_dis_ret,\n" +
"				   usr_bp\n" +
"		  	from (\n" +
"		  		select sum(case when invl.M_Product_id is not null and (select pb.M_ProductBrand_id from M_ProductBrand pb,M_Product p where pb.M_ProductBrand_id=p.M_ProductBrand_id\n" +
"		  		        and p.M_Product_id=invl.M_Product_id and pb.name like 'Top Ten' limit 1) is not null then (case when (Select dateinvoiced from C_Invoice where C_Invoice_ID =\n" +
"		  		        (Select max(C_Invoice_ID) from C_InvoiceLine where C_orderLine_ID=(Select max(C_orderLine_ID) from M_InOutLine where M_InOut_ID =rm.inOut_ID))) between date_trunc('month', current_date)::date AND current_date::date then invl.linenetamt end)+\n" +
"		  		        (case when invl.line < 9000000 and invl.M_Product_ID is not null then ((t.rate*invl.linenetamt)/100) else 0 end)\n" +
"		  		        else 0 end) topAmountreturn\n" +
"		  		      ,sum(case when invl.M_Product_id is not null and (select pb.M_ProductBrand_id from M_ProductBrand pb,M_Product p where pb.M_ProductBrand_id=p.M_ProductBrand_id\n" +
"		  		        and p.M_Product_id=invl.M_Product_id and pb.name like 'Top Ten' limit 1) is not null then case when rmt.name  ilike '%GROSS RETURN%' then (inv.grandtotal) else 0 end\n" +
"		  		        else 0 end) topAmountgrossreturn\n" +
"		  		      ,sum(case when invl.M_Product_id is not null and (select pb.M_ProductBrand_id from M_ProductBrand pb,M_Product p where pb.M_ProductBrand_id=p.M_ProductBrand_id\n" +
"		  		        and p.M_Product_id=invl.M_Product_id and pb.name like 'Top Ten' limit 1) is not null then (case when (Select dateinvoiced from C_Invoice where C_Invoice_ID =\n" +
"		  		        (Select max(C_Invoice_ID) from C_InvoiceLine where C_orderLine_ID=(Select max(C_orderLine_ID) from M_InOutLine where M_InOut_ID =rm.inOut_ID))) not between date_trunc('month', current_date)::date AND current_date::date then inv.grandtotal end)\n" +
"		  		        else 0 end) topAmountpreturn2\n" +
"		  		      ,ur.c_bpartner_id as usr_bp\n" +
"		  		from C_Invoice inv\n" +
"		  			join C_InvoiceLine invl on (invl.C_Invoice_ID=inv.C_Invoice_ID)\n" +
"		  			join m_inoutline inl on (inl.m_inoutline_id = invl.m_inoutline_id)\n" +
"		  			join m_inout i on (i.m_inout_id = inl.m_inout_id)\n" +
"		  			join ad_user ur on (ur.ad_user_id = inv.salesrep_id)\n" +
"		  			join C_BPartner cs on (cs.c_bpartner_id = ur.c_bpartner_id)\n" +
"		  			join c_tax t on (t.c_tax_id = invl.c_tax_id)\n" +
"		  			join c_doctype d on (inv.c_doctype_id = d.c_doctype_id)\n" +
"		  			join c_doctype di on (i.c_doctype_id = di.c_doctype_id)\n" +
"		  			join M_RMA rm on (rm.M_RMA_ID=inv.M_RMA_ID)\n" +
"		  			join M_RMAType rmt on (rm.M_RMAType_ID=rmt.M_RMAType_ID)\n" +
"		  			left join M_Warehouse wh on (wh.M_Warehouse_ID=i.M_Warehouse_ID)\n" +
"					left join C_Order ordr on (ordr.C_Order_ID = inv.C_Order_ID)\n" +
"					left join C_OrderLine ol on (ol.C_OrderLine_ID=invl.C_OrderLine_ID)\n" +
"					left join M_DiscountSchema ds on (ds.M_DiscountSchema_ID=ol.M_DiscountSchema_ID)\n" +
"                    left join M_DiscountSchemaBreak dsb on (dsb.M_DiscountSchemaBreak_ID=ol.M_DiscountSchemaBreak_ID)\n" +
"                where  	inv.docstatus in ('CO','CL') and (d.name like '%AR Credit Memo%')\n" +
"					and inv.issotrx = 'Y'\n" +
"					and (di.name like '%MM Customer Return%')\n" +
"					and inv.AD_Org_ID=1000001\n" +
"					and (inv.dateinvoiced::date between date_trunc('month', current_date)::date AND current_date::date)\n" +
"					and lower(rmt.name) not like '%replace%'\n" +
"					and (Select ss.C_SalesRegion_ID from T_SupervisorAssignment ss,C_SalesRegion r\n" +
"					       where   r. C_SalesRegion_ID=ss.C_SalesRegion_ID and ss.C_BPartner_ID = ur.c_bpartner_id\n" +
"                           and ss.datestart = (Select max(datestart) from T_SupervisorAssignment where C_Bpartner_ID=ur.c_bpartner_id and datestart <= inv.dateinvoiced::date)\n" +
"                           and (ss.datefinish is null or ss.datefinish >= inv.dateinvoiced::date) and levelno=5\n" +
"						   limit 1)='"+C_SalesRegion_ID+"'\n" +
"                group by ur.c_bpartner_id,inv.grandtotal,inv.c_invoice_id,cs.name,cs.value,wh.name,rmt.name,rm.inOut_ID\n" +
"                order by ur.c_bpartner_id\n" +
"            ) as dd\n" +
"            left join(\n" +
"            	Select sum(case when invl.M_Product_id is not null and (select pb.M_ProductBrand_id from M_ProductBrand pb,M_Product p where pb.M_ProductBrand_id=p.M_ProductBrand_id\n" +
"            	         and p.M_Product_id=invl.M_Product_id and pb.name like 'Top Ten' limit 1) is not null then (case when invl.line>=9000000 and (invl.description like '%CD%' or invl.description like '%SCD%' or invl.description like '%Order Based Range Discount%') then invl.linenetamt else 0 end)\n" +
"            	         else 0 end) topAmountcash_dis_ret\n" +
"            	      ,sum(case when invl.M_Product_id is not null and (select pb.M_ProductBrand_id from M_ProductBrand pb,M_Product p where pb.M_ProductBrand_id=p.M_ProductBrand_id\n" +
"            	         and p.M_Product_id=invl.M_Product_id and pb.name like 'Top Ten' limit 1) is not null then (case when invl.line>=9000000 and invl.description like '%ND%' then invl.linenetamt else 0 end)\n" +
"            	         else 0 end) topAmountnormal_dis_ret\n" +
"            	      ,sum(case when invl.M_Product_id is not null and (select pb.M_ProductBrand_id from M_ProductBrand pb,M_Product p where pb.M_ProductBrand_id=p.M_ProductBrand_id\n" +
"            	         and p.M_Product_id=invl.M_Product_id and pb.name like 'Top Ten' limit 1) is not null then (case when invl.line>=9000000 and invl.description like '%FD%' then invl.linenetamt else 0 end)\n" +
"            	         else 0 end) topAmountflat_dis_ret,usr.c_bpartner_id\n" +
"            	from 	C_Invoice inv\n" +
"					join C_InvoiceLine invl on (invl.C_Invoice_ID=inv.C_Invoice_ID)\n" +
"					join ad_org o on (o.ad_org_id = inv.ad_org_id)\n" +
"					join M_RMA r on (r.M_RMA_ID=inv.M_RMA_ID)\n" +
"					join m_inout io on (io.M_RMA_ID = inv.M_RMA_ID)\n" +
"					join c_doctype dt on (inv.c_doctype_id = dt.c_doctype_id)\n" +
"					left join AD_User usr on (usr.AD_User_ID=inv.salesrep_id)\n" +
"				where 	(inv.dateinvoiced::date between date_trunc('month', current_date)::date AND current_date::date)\n" +
"					and inv.issotrx = 'Y' and inv.docstatus in ('CO','CL')\n" +
"					and inv.ad_org_id = 1000001\n" +
"					\n" +
"					and invl.M_product_ID is null\n" +
"			    group by io.m_warehouse_id,usr.c_bpartner_id\n" +
"			    ) as nsdis on (nsdis.c_bpartner_id=dd.usr_bp)\n" +
"			group by usr_bp,topAmountflat_dis_ret,topAmountcash_dis_ret,topAmountnormal_dis_ret\n" +
"			)as bb on (bb.usr_bp=d.bp)\n" +
"		group by topamountreturn,topamountpreturn2,topAmountflat_dis_ret,topAmountcash_dis_ret,topAmountnormal_dis_ret,bp,usr_bp,topamountgrossreturn\n" +
"		)as mmm\n" +
"		left join (\n" +
"			select sum(coalesce(topAmountreturn1,0))topAmountreturn1,\n" +
"				   sum(coalesce(topAmountreturn2,0)) topAmountreturn2,\n" +
"				   usr_bp1\n" +
"			from(\n" +
"				select sum(case when invl.M_Product_id is not null and (select pb.M_ProductBrand_id from M_ProductBrand pb,M_Product p where pb.M_ProductBrand_id=p.M_ProductBrand_id\n" +
"						and p.M_Product_id=invl.M_Product_id and pb.name like 'Top Ten' limit 1) is not null then case when i.dateinvoiced between date_trunc('month', current_date)::date AND current_date::date then\n" +
"						(case when invl.line >= 9000000 and invl.m_product_id>0 then round(((t.rate*(invl.pricelist*invl.qtyinvoiced))/100 ),2)\n" +
"						else round(coalesce((invl.linenetamt+(t.rate*invl.linenetamt)/100),0),2) end) end\n" +
"						else 0 end) topAmountreturn1\n" +
"					  ,sum(case when invl.M_Product_id is not null and (select pb.M_ProductBrand_id from M_ProductBrand pb,M_Product p where pb.M_ProductBrand_id=p.M_ProductBrand_id\n" +
"					    and p.M_Product_id=invl.M_Product_id and pb.name like 'Top Ten' limit 1) is not null then (case when invl.line >= 9000000 and invl.m_product_id>0 then((t.rate*(invl.pricelist*invl.qtyinvoiced))/100 )\n" +
"					    else coalesce((invl.linenetamt+(t.rate*invl.linenetamt)/100),0) end)\n" +
"					    else 0 end) topAmountreturn2,\n" +
"					   ur.c_bpartner_id as usr_bp1\n" +
"				from  	c_order o\n" +
"					join C_Invoice inv  on (inv.c_order_id = o.c_order_id)\n" +
"					join c_invoice i on  (i.c_invoice_id = to_number((split_part('0'||inv.poreference,'|',1)), '999999999999'))\n" +
"					left join C_InvoiceLine invl on (inv.C_Invoice_id = invl.C_Invoice_id)\n" +
"					left join m_product pro on (invl.m_product_id=pro.m_product_id)\n" +
"					join ad_org org on (inv.ad_org_id=org.ad_org_id)\n" +
"					join c_doctype idoc on (inv.c_doctype_id=idoc.c_doctype_id )\n" +
"					left join c_tax t on (t.c_tax_id = invl.c_tax_id)\n" +
"					join ad_user ur on (ur.ad_user_id = i.salesrep_id)\n" +
"				where 	org.ad_org_id=1000001 and inv.issotrx = 'Y' and inv.docstatus in ('CO','CL')\n" +
"					and idoc.name like '%AR Credit Memo%' \n" +
"					and (inv.poreference is not null)\n" +
"					and (inv.dateinvoiced::date between date_trunc('month', current_date)::date AND current_date::date)\n" +
"				group by ur.c_bpartner_id,i.dateinvoiced\n" +
"				order by ur.c_bpartner_id\n" +
"			)mh\n" +
"			group by usr_bp1\n" +
"		) as bbb on (bbb.usr_bp1=mmm.bp)\n" +
"		group by topAmountvat, topamountreturn,topamountreturn1, topAmountflat_dis_ret,topAmountcash_dis_ret,topAmountnormal_dis_ret,bp,topAmountreturn2,topamountgrossreturn,topAmountpreturn2\n" +
"	) as inv\n" +
"	group by topamountreturn,topAmountpreturn,topAmountpreturn2,topAmountgrossreturn\n" +
")a";
           
            ResultSet rs = statement1.executeQuery(sql_query);
            
            while(rs.next()){
                Vector line = new Vector();
                             
                String topAmount = rs.getString("topAmount");
                if (topAmount == null) {
                    topAmount = "0";
                }

                line.add(decfor.format(Double.parseDouble(topAmount)));

                aList.add(line);
            }

            // FIX: the query uses GROUP BY, so when the territory has no Top Ten sales this month it
            // returns NO row. The response was then empty and the app showed "Topten Amount Sync failed".
            // No sales means a Top Ten amount of 0.
            if (aList.isEmpty()) {
                Vector line = new Vector();
                line.add(decfor.format(0));
                aList.add(line);
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return aList;
    }
    
    private ArrayList getnetsalesFromServer(Connection conn,String c_bpartner_id,int C_SalesRegion_ID) {
        ArrayList aList = new ArrayList();
        
        DecimalFormat decfor = new DecimalFormat("0.00");
        
        try {
            Statement statement1 = conn.createStatement();

            String sql_query =  "select coalesce(sum(case when cd.docbasetype = 'ARC' \n" +
"						 then co.grandtotal*(-1) \n" +
"  						 else co.grandtotal end ),0) grandamt"
                    + ",coalesce(count(distinct co.c_order_id),0) totalorder\n" +
"          , coalesce(count(distinct co.c_bpartner_id),0) totalbpartner,\n" +
"          coalesce(sum(case when co.description like '%stc%' \n" +
"						 then case when cd.docbasetype = 'ARC' \n" +
"						 		   then co.grandtotal*(-1) \n" +
"  						           else co.grandtotal end end ),0) stc, \n" +
"  	   coalesce(sum(case when co.description like '%credit%' \n" +
"  	   					 then case when cd.docbasetype = 'ARC' \n" +
"						 		   then co.grandtotal*(-1) \n" +
"  						           else co.grandtotal end end ),0) credit,\n" +
"  	   coalesce(sum(case when co.description like '%cash%' \n" +
"  	   					 then case when cd.docbasetype = 'ARC' \n" +
"						 		   then co.grandtotal*(-1) \n" +
"  								   else co.grandtotal end end ),0) cash\n" +                    
"   from c_invoice co \n" +
"   join c_doctype cd on (cd.c_doctype_id = co.c_doctype_id )\n" +
"   join ad_user au on (au.ad_user_id = co.salesrep_id)\n" +
"   where co.docstatus in ('CO', 'CL')\n" +
"   and (select cs.territory_id\n" +
"    	from t_customerassignment cs\n" +
"    	where cs.c_bpartner_ID = co.c_bpartner_id\n" +
"      		and datestart <= co.dateinvoiced\n" +
"      		and (case when datefinish is not null then datefinish >= co.dateinvoiced else datefinish is null end)\n" +
"    	--	order by datestart desc \n" +
"    		limit 1) = any (select C_SalesRegion_ID from sales_region_mapping ("+C_SalesRegion_ID+"))\n" +
"   and (co.dateinvoiced::date between date_trunc('month', current_date)::date AND current_date)\n" +  //
"   and co.ad_org_id=1000001 and co.issotrx = 'Y' and co.docstatus in ('CO','CL')";
           
            ResultSet rs = statement1.executeQuery(sql_query);
            
            while(rs.next()){
                Vector line = new Vector();
                             
                String grandamt = rs.getString("grandamt");
                int totalorder = rs.getInt("totalorder");
                int totalbpartner = rs.getInt("totalbpartner");
                String stc = rs.getString("stc");
                String credit = rs.getString("credit");
                String cash = rs.getString("cash");

                line.add(decfor.format(Double.parseDouble(grandamt)));
                line.add(String.valueOf(totalorder));
                line.add(String.valueOf(totalbpartner));
                line.add(decfor.format(Double.parseDouble(stc)));
                line.add(decfor.format(Double.parseDouble(credit)));
                line.add(decfor.format(Double.parseDouble(cash)));
                            
                aList.add(line);
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return aList;
    }
    
    private ArrayList getOrderHistoryFromServer(Connection conn,String ad_user_id, String date) {
        ArrayList aList = new ArrayList();
        
        try {
            Statement statement1 = conn.createStatement();

            String sql_query ="select ts.documentno orderno, \n" +
                              "	TO_CHAR(cast(ts.dateordered as date), 'YYYY-Mon-DD') dateordered,\n" +
                              "	coalesce(round(ts.grandtotal, 2),0) grandtotal, \n" +
                              "	ts.createdby userid,\n" +
                              "	Case when docstatus='CO' then 'Completed'\n" +
                              "		 when docstatus='CL' then 'Closed'\n" +
                              "		 when docstatus='IN' then 'Canceled'\n" +
                              "		 when docstatus='IP' then 'In Progress'\n" +
                              "		 when docstatus='DR' then 'Drafted' \n" +
                              "		 when docstatus='VO' then 'Voided'\n" +
                              "		 when docstatus='NA' then 'Not Approved'\n" +
                              "		 when docstatus='RE' then 'Reversed' end docstatus,\n" +
                              "	ts.C_order_id,\n" +
                              "	(select REPLACE(REPLACE(cb.name, '_', ' '),',','. ') from c_bpartner cb where cb.c_bpartner_id=ts.c_bpartner_id FETCH FIRST 1 ROWS ONLY) bpname,\n" +
                              "	(select replace( ((case when cl.address1 is not null then cl.address1 else '' end)),',','-') aa \n" +
                              "          from c_bpartner sbp \n" +
                              "         left join c_bpartner_location cbpl on (cbpl.c_bpartner_id = sbp.c_bpartner_id and cbpl.c_bpartner_location_id = (select max(c_bpartner_location_id) from c_bpartner_location where c_bpartner_id = sbp.c_bpartner_id))\n" +
                              "         left join c_location cl on (cl.c_location_id = cbpl.c_location_id) \n" +
                              "         where sbp.c_bpartner_id = ts.c_bpartner_id FETCH FIRST 1 ROWS ONLY) customer_address\n" +
                              "from C_order ts \n" +
                              "JOIN C_Orderline ol ON ( ts.C_Order_id = ol.C_Order_id)\n" +
                              "where ts.createdby  = '"+ad_user_id+"'  \n" +
                              "	  and cast(ts.dateordered as date) = '"+date+"' \n" +
                              "	  and ts.docstatus!= 'IN' \n" +
                              "group by orderno,ts.dateordered ,ts.createdby, docstatus ,ts.C_order_id,bpname\n" +
                              "order by bpname,orderno limit 10";

           
            ResultSet rs = statement1.executeQuery(sql_query);
            
            while(rs.next()){
                Vector line = new Vector();
                            
                line.add(rs.getString("orderno"));
                line.add(rs.getString("dateordered"));
                line.add(rs.getString("grandtotal"));
                line.add(rs.getString("userid"));
                line.add(rs.getString("C_order_id"));
                line.add(rs.getString("bpname"));
                line.add(rs.getString("customer_address"));
                line.add(rs.getString("docstatus"));
                            
                aList.add(line);
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return aList;
    }
    
    private ArrayList getFullOrderHistoryViewFromServer(Connection conn,String DocumentNo) {
        
        ArrayList aList = new ArrayList();
        
        try {
            Statement statement1 = conn.createStatement();

            String sql_query ="SELECT DISTINCT cb.value AS bpCode,\n" +
"    cb.name AS bpName,\n" +
"    (\n" +
"        SELECT cbpl.phone \n" +
"        FROM c_bpartner sbp \n" +
"        LEFT JOIN c_bpartner_location cbpl \n" +
"            ON cbpl.c_bpartner_id = sbp.c_bpartner_id \n" +
"            AND cbpl.c_bpartner_location_id = (\n" +
"                SELECT MAX(c_bpartner_location_id) \n" +
"                FROM c_bpartner_location \n" +
"                WHERE c_bpartner_id = sbp.c_bpartner_id\n" +
"            )\n" +
"        WHERE sbp.c_bpartner_id = co.c_bpartner_id \n" +
"        FETCH FIRST 1 ROWS ONLY\n" +
"    ) AS phone1,\n" +
"    CAST(co.dateordered AS DATE) AS dateordered,\n" +
"    co.documentno,\n" +
"    REPLACE(REPLACE(co.description, '_', ' '), ',', '-') AS des,\n" +
"    CAST(co.datepromised AS DATE) AS p_date,\n" +
"    (\n" +
"        SELECT DISTINCT cb2.name\n" +
"        FROM ad_user au\n" +
"        LEFT JOIN c_bpartner cb2 ON au.c_bpartner_id = cb2.c_bpartner_id\n" +
"        WHERE au.ad_user_id = co.salesrep_id\n" +
"    ) AS s_name,\n" +
"    (\n" +
"        SELECT DISTINCT cbpl.phone\n" +
"        FROM ad_user au\n" +
"        LEFT JOIN c_bpartner sbp ON au.c_bpartner_id = sbp.c_bpartner_id\n" +
"        LEFT JOIN c_bpartner_location cbpl \n" +
"            ON cbpl.c_bpartner_id = sbp.c_bpartner_id \n" +
"            AND cbpl.c_bpartner_location_id = (\n" +
"                SELECT MAX(c_bpartner_location_id) \n" +
"                FROM c_bpartner_location \n" +
"                WHERE c_bpartner_id = sbp.c_bpartner_id\n" +
"            )\n" +
"        WHERE au.ad_user_id = co.salesrep_id\n" +
"    ) AS s_phone,\n" +
"    co.c_order_id,\n" +
"    (\n" +
"        SELECT REPLACE(\n" +
"            COALESCE(cl.address1, '') ||\n" +
"            CASE WHEN cl.address2 IS NOT NULL THEN '-' || cl.address2 ELSE '' END ||\n" +
"            CASE WHEN cl.address3 IS NOT NULL THEN '-' || cl.address3 ELSE '' END ||\n" +
"            CASE WHEN cl.address4 IS NOT NULL THEN '-' || cl.address4 ELSE '' END ||\n" +
"            CASE WHEN cl.city IS NOT NULL THEN '-' || cl.city ELSE '' END,\n" +
"            ',', '-'\n" +
"        )\n" +
"        FROM c_bpartner sbp\n" +
"        LEFT JOIN c_bpartner_location cbpl \n" +
"            ON cbpl.c_bpartner_id = sbp.c_bpartner_id \n" +
"            AND cbpl.c_bpartner_location_id = (\n" +
"                SELECT MAX(c_bpartner_location_id) \n" +
"                FROM c_bpartner_location \n" +
"                WHERE c_bpartner_id = sbp.c_bpartner_id\n" +
"            )\n" +
"        LEFT JOIN c_location cl ON cl.c_location_id = cbpl.c_location_id\n" +
"        WHERE sbp.c_bpartner_id = co.c_bpartner_id\n" +
"        FETCH FIRST 1 ROWS ONLY\n" +
"    ) AS bp_location\n" +
"FROM \n" +
"    c_order co\n" +
"LEFT JOIN ad_user au ON co.createdby = au.ad_user_id\n" +
"LEFT JOIN hr_employee he ON au.c_bpartner_id = he.c_bpartner_id\n" +
"LEFT JOIN hr_job hj ON he.hr_job_id = hj.hr_job_id\n" +
"LEFT JOIN c_bpartner cb ON co.c_bpartner_id = cb.c_bpartner_id\n" +
"\n" +
"WHERE \n" +
"    co.documentno = '"+DocumentNo+"'\n" +
"    AND co.issotrx = 'Y'\n" +
"\n" +
"GROUP BY \n" +
"    cb.value, cb.name, phone1, co.dateordered,\n" +
"    co.documentno, des, p_date,  s_name, s_phone, \n" +
"    co.c_order_id, bp_location,  co.c_doctype_id\n" +
"\n" +
"ORDER BY \n" +
"    co.c_order_id";
            
            ResultSet rs = statement1.executeQuery(sql_query);
            
            while(rs.next()){
                
                Vector line = new Vector();
                            
                line.add(rs.getString("bpCode"));
                line.add(rs.getString("bpName"));
                line.add(rs.getString("dateordered"));
                line.add(rs.getString("bp_location"));
                            
                aList.add(line);
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return aList;
    }
    
    private ArrayList getFullOrderLineHistoryViewFromServer(Connection conn,String DocumentNo) {
        
        ArrayList aList = new ArrayList();
        
        try {
            Statement statement1 = conn.createStatement();

            String sql_query ="SELECT prodCode,\n" +
"    prodName,\n" +
"    uom,\n" +
"    SUM(COALESCE(ROUND(prod_qty, 2), 0)) AS qtyordered,\n" +
"    COALESCE(prod_priceactual, 0) AS price,\n" +
"    SUM(COALESCE(prod_qty, 0) * COALESCE(prod_priceactual, 0)) \n" +
"        - SUM(COALESCE(dqty, 0) * COALESCE(ppriceactual, 0)) AS totaltk,\n" +
"    COALESCE(ppriceactual, 0) AS ppriceactual,\n" +
"    volume,\n" +
"    bonus_qty,\n" +
"    (\n" +
"        SELECT tax.rate \n" +
"        FROM adempiere.m_product mp\n" +
"        JOIN adempiere.m_productprice pp ON pp.m_product_id = mp.m_product_id\n" +
"        JOIN adempiere.m_pricelist_version plv ON plv.m_pricelist_version_id = pp.m_pricelist_version_id\n" +
"        JOIN adempiere.c_taxcategory ct ON ct.c_taxcategory_id = mp.c_taxcategory_id\n" +
"        JOIN adempiere.c_tax tax ON tax.c_taxcategory_id = mp.c_taxcategory_id\n" +
"        WHERE \n" +
"            m_pricelist_id = (\n" +
"                SELECT m_pricelist_id \n" +
"                FROM adempiere.m_pricelist \n" +
"                WHERE issoPricelist = 'Y' \n" +
"                  AND isactive = 'Y' \n" +
"                  AND ad_org_id = '1000001' \n" +
"                  AND ad_client_id = '1000001'\n" +
"            )\n" +
"            AND plv.validfrom = (\n" +
"                SELECT MAX(validfrom) \n" +
"                FROM adempiere.m_pricelist_version\n" +
"                WHERE m_pricelist_id = (\n" +
"                    SELECT m_pricelist_id \n" +
"                    FROM adempiere.m_pricelist \n" +
"                    WHERE issoPricelist = 'Y' \n" +
"                      AND isactive = 'Y' \n" +
"                      AND ad_org_id = '1000001' \n" +
"                      AND ad_client_id = '1000001'\n" +
"                )\n" +
"                AND validfrom <= NOW()\n" +
"            )\n" +
"            AND tax.issalestax = 'Y'\n" +
"            AND tax.ad_client_id = '1000001'\n" +
"            AND tax.isactive = 'Y'\n" +
"            AND mp.value = prodCode\n" +
"    ) AS vat\n" +
"FROM (\n" +
"    SELECT \n" +
"        (\n" +
"            SELECT value \n" +
"            FROM adempiere.m_product \n" +
"            WHERE m_product_id = prod_id \n" +
"            FETCH FIRST 1 ROWS ONLY\n" +
"        ) AS prodCode,\n" +
"        (\n" +
"            SELECT REPLACE(REPLACE(mp.name, '_', ' '), ',', '. ') \n" +
"            FROM adempiere.m_product mp \n" +
"            WHERE mp.m_product_id = prod_id \n" +
"            FETCH FIRST 1 ROWS ONLY\n" +
"        ) AS prodName,\n" +
"        (\n" +
"            SELECT um.uomsymbol \n" +
"            FROM adempiere.c_uom um, adempiere.m_product mp \n" +
"            WHERE um.c_uom_id = mp.c_uom_id \n" +
"              AND mp.m_product_id = prod_id \n" +
"            FETCH FIRST 1 ROWS ONLY\n" +
"        ) AS uom,\n" +
"        SUM(COALESCE(prod_qty, 0)) AS prod_qty,\n" +
"        SUM(COALESCE(prod_priceactual, 0)) AS prod_priceactual,\n" +
"        SUM(COALESCE(qty, 0)) AS dqty,\n" +
"        ABS(SUM(COALESCE(ppriceactual, 0))) AS ppriceactual,\n" +
"        (\n" +
"            SELECT volume \n" +
"            FROM adempiere.m_product \n" +
"            WHERE m_product_id = prod_id\n" +
"        ) AS volume,\n" +
"        SUM(COALESCE(bonus_qty, 0)) AS bonus_qty\n" +
"\n" +
"    FROM (\n" +
"        SELECT \n" +
"            (\n" +
"                SELECT p.m_product_id \n" +
"                FROM m_product p\n" +
"                WHERE p.m_product_id = COALESCE(\n" +
"                    tordrl.m_product_id,\n" +
"                    CASE \n" +
"                        WHEN tordrl.description LIKE '%Amount Discount For M_Product_ID%' THEN\n" +
"                            TO_NUMBER(\n" +
"                                '0' || SPLIT_PART(\n" +
"                                    SPLIT_PART(\n" +
"                                        (REGEXP_SPLIT_TO_ARRAY(tordrl.description, '\\\\n'))::TEXT,\n" +
"                                        '\\\\,',\n" +
"                                        1\n" +
"                                    ),\n" +
"                                    '=',\n" +
"                                    2\n" +
"                                ), \n" +
"                                '99999999999999'\n" +
"                            )\n" +
"                        ELSE 0 \n" +
"                    END\n" +
"                )\n" +
"            ) AS prod_id,\n" +
"            SUM(CASE \n" +
"                    WHEN tordrl.line < 9000000 THEN qtyordered \n" +
"                    ELSE 0 \n" +
"                END) AS prod_qty,\n" +
"            (CASE \n" +
"                WHEN tordrl.line < 9000000 THEN priceactual \n" +
"                ELSE 0 \n" +
"            END) AS prod_priceactual,\n" +
"            SUM(CASE \n" +
"                    WHEN tordrl.line >= 9000000 AND tordrl.c_charge_id IS NOT NULL THEN qtyordered \n" +
"                    ELSE 0 \n" +
"                END) AS qty,\n" +
"            (CASE \n" +
"                WHEN tordrl.line >= 9000000 AND tordrl.c_charge_id IS NOT NULL THEN priceactual \n" +
"                ELSE 0 \n" +
"            END) AS ppriceactual,\n" +
"            SUM(CASE \n" +
"                    WHEN tordrl.line >= 9000000 AND tordrl.c_charge_id IS NULL THEN qtyordered \n" +
"                    ELSE 0 \n" +
"                END) AS bonus_qty\n" +
"        FROM \n" +
"            adempiere.c_order tordr\n" +
"        JOIN \n" +
"            adempiere.c_orderline tordrl \n" +
"            ON tordr.c_order_id = tordrl.c_order_id\n" +
"        WHERE \n" +
"            tordr.documentno = '"+DocumentNo+"'\n" +
"        GROUP BY \n" +
"            prod_id, prod_priceactual, ppriceactual\n" +
"    ) a\n" +
"    GROUP BY \n" +
"        prod_id\n" +
") main\n" +
"GROUP BY \n" +
"    prodCode, prodName, uom, prod_priceactual, ppriceactual, volume, bonus_qty\n" +
"ORDER BY \n" +
"    prodName";
            
            ResultSet rs = statement1.executeQuery(sql_query);
            
            while(rs.next()){
                
                Vector line = new Vector();
                            
                line.add(rs.getString("prodCode"));
                line.add(rs.getString("prodName"));
                line.add(rs.getString("qtyordered"));
                line.add(rs.getString("uom"));
                line.add(rs.getString("price"));
                line.add(rs.getString("totaltk"));
                line.add(rs.getString("bonus_qty"));
                            
                aList.add(line);
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return aList;
    }
    
    private ArrayList CheckCreditInvoiceValidity(Connection conn,String user_id, String DateTrx, String m_C_BPartner_ID) {
        
        ArrayList aList = new ArrayList();
        ResultSet rs = null, rs1 = null, rs2 = null, rs3 = null;
        int c_invoice_id = 0, noofcust = 0;
        String message = "";
        
        try {
            Statement statement1 = conn.createStatement();
            Statement statement = conn.createStatement();
            Statement statement2 = conn.createStatement();
            Statement statement3 = conn.createStatement();
            
            int day = 0;
				
            String sql = "select coalesce(exp.day,0) g_day from  T_CashInvoicePeriodExp exp"
                       + " join T_CashInvoicePeriod cip on (cip.T_CashInvoicePeriod_ID = exp.T_CashInvoicePeriod_ID) "
                       + "  where exp.isactive ='Y' and cip.IsCredit ='Y' and exp.salesrep_ID = "+user_id;
            
            rs = statement.executeQuery(sql);
            
            if(rs.next()){
                day = rs.getInt("g_day");
            }
            
            if(day <= 0) {
                sql = "select coalesce(day,0) t_day from  T_CashInvoicePeriod where isactive ='Y' and IsCredit ='Y' ";
                
                rs1 = statement1.executeQuery(sql);
                
                if(rs1.next()){
                    day = rs1.getInt("t_day");
                }				
            }

            if(day > 0){
                
                sql =   "  select  c_invoice_id "
                      + " from "
                      + " ( "
	              + " select coalesce(ci.c_invoice_id, 0) c_invoice_id"
	              + " 	,trunc(abs(ci.grandtotal),0) grandtotal "
	              + " 	, trunc(coalesce((select coalesce(sum(abs(ca.amount)),0) "
	              + " 		from c_allocationline ca  "
	              + " 		join c_allocationhdr ca2 on (ca2.c_allocationhdr_id = ca.c_allocationhdr_id) "
	              + " 		where ca.c_invoice_id = ci.c_invoice_id and ca2.docstatus in ('CO','CL')),0),0) allocAmt "
	              + " from c_invoice ci   "
	              + " 	join c_order co on (co.c_order_id = ci.c_order_id)  "
	              + " where (co.description) like '%credit_discount%' "
	              + "     and ci.dateinvoiced::date >= '2024-01-01' "
	              + " and ('"+DateTrx+"'::date - ci.dateinvoiced::date) + 1 > "+day  //60 
	              + " 	and ci.ispaid ='N'  "
                      + "	and ci.C_BPartner_ID = "+m_C_BPartner_ID
                      + ")creditUnpaidData "
                      + "where  "
                      + "	grandtotal-allocAmt > 0  "
                      + "fetch first row only "
                      + " ";
                
                rs2 = statement2.executeQuery(sql);
                
                if(rs2.next()){
                    c_invoice_id = rs2.getInt("c_invoice_id");
                }
                
                if(c_invoice_id > 0){
                    message = "Prev unpaid credit Invoice ("+day+" days) exists.";
                    
                    Vector line = new Vector();
                            
                //    line.add(String.valueOf(day));
                    line.add(message);
                    
                    aList.add(line);
                    
                } else{
                    sql =   " select count(c_invoice_id) noofcust "
			  + "from "
			  + "( select count(c_invoice_id) c_invoice_id, (salesrep_id), coalesce(max(grandtotal),0), coalesce(max(allocAmt),0) "
			  + " from ( "
			  + " select ci.c_invoice_id,ci.salesrep_id "
			  + " 	,trunc(abs(ci.grandtotal),0) grandtotal "
			  + " 	, trunc(coalesce((select coalesce(sum(abs(ca.amount)),0) "
			  + " 		from c_allocationline ca  "
			  + " 		join c_allocationhdr ca2 on (ca2.c_allocationhdr_id = ca.c_allocationhdr_id) "
			  + " 		where ca.c_invoice_id = ci.c_invoice_id and ca2.docstatus in ('CO','CL')),0),0) allocAmt"
			  + " , ci.C_Bpartner_ID "
			  + " from  c_invoice ci   "
			  + " 	join c_order co on (co.c_order_id = ci.c_order_id)  "
			  + " where (co.description) like '%credit_discount%' "
			  + "     and ci.dateinvoiced::date >= '2024-01-01' "
			  + " and ('"+DateTrx+"'::date - ci.dateinvoiced::date) + 1 > "+day  //60 
			  + " 	and ci.ispaid ='N'  "
			  + "	and ci.salesrep_id = "+user_id
			  + ")creditUnpaidData "
			  + " group by salesrep_id,C_Bpartner_ID "
			  + " having coalesce(max(grandtotal),0)-coalesce(max(allocAmt),0) > 0  "
			  + " )data1"
			  + " ";
                    
                    rs3 = statement3.executeQuery(sql);
                    
                    if(rs3.next()){
                        noofcust = rs3.getInt("noofcust");
                    }
                    
                    if(noofcust > 2){
                        message = "Prev unpaid credit Invoice of "+noofcust+" BP exists.";
                        
                        Vector line = new Vector();
                            
                    //    line.add(String.valueOf(noofcust));
                        line.add(message);

                        aList.add(line);
                    }else{
                        message = "All checked - Nothing Found.";
                        
                        Vector line = new Vector();
                            
                    //    line.add(String.valueOf(0));
                        line.add(message);

                        aList.add(line);
                    }
                }
            }
            
        } catch (SQLException e) {
            
            e.printStackTrace();
            aList.add(e.toString());
        }catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return aList;
    }
    
    private ArrayList CheckCashInvoiceValidity(Connection conn,String salesrep_ID, String DateTrx, String m_C_BPartner_ID) {
        
        ArrayList aList = new ArrayList();
        ResultSet rs = null, rs1 = null, rs2 = null, rs3 = null;
        int c_invoice_id = 0, noofcust = 0;
        String message = "";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        
        try {
            Statement statement1 = conn.createStatement();
            Statement statement = conn.createStatement();
            Statement statement2 = conn.createStatement();
            Statement statement3 = conn.createStatement();
            
            int day = 0;
				
            String sql = "select coalesce(exp.day,0) g_day from  T_CashInvoicePeriodExp exp"
		       + " join T_CashInvoicePeriod cip on (cip.T_CashInvoicePeriod_ID = exp.T_CashInvoicePeriod_ID) "
		       + "  where exp.isactive ='Y' and cip.iscash ='Y' and exp.salesrep_ID = "+salesrep_ID;
            
            rs = statement.executeQuery(sql);
            
            if(rs.next()){
                day = rs.getInt("g_day");
            }
            
            if(day <= 0) {
                sql = "select coalesce(day,0) t_day from  T_CashInvoicePeriod where isactive ='Y' and iscash ='Y' ";
                
                rs1 = statement1.executeQuery(sql);
                
                if(rs1.next()){
                    day = rs1.getInt("t_day");
                }				
            }
			
            String sql2 = "  select coalesce(T_CashInvoiceValidation_ID,0) from  T_CashInvoiceValidation "
                            + " where isactive ='Y' and salesrep_ID = "+salesrep_ID;
            
            sql = " select coalesce(T_CashInvoiceValidation_ID,0) T_CashInvoiceValidation_ID , ci.c_invoice_id , ci.dateinvoiced, ci.documentno  \n" +
                  "      , (select name from c_bpartner cb where cb.c_bpartner_id = ci.c_bpartner_id) bpname\n" +  
                  " from  T_CashInvoiceValidation  tc\n" +
                  " left join c_invoice ci on (ci.c_invoice_id = tc.c_invoice_id)\n" +
                  " where ci.isactive ='Y' and tc.salesrep_ID = ?\n" +
                  " and ci.description not ilike ?\n" +
                  " and tc.ispaid = 'N'"; // ci.ispaid = 'N'
            
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, Integer.valueOf(salesrep_ID));
            ps.setString(2, "%credit_discount%");
            rs2 = ps.executeQuery();
               
            while(rs2.next()){
                
                Date dateinvoiced = rs2.getDate("dateinvoiced");
                String dateinvoicedtext = rs2.getString("dateinvoiced");
                String documentno = rs2.getString("documentno");
                String bpname = rs2.getString("bpname");
                
                long dateBeforeInMs = dateinvoiced.getTime();
                long dateAfterInMs = java.sql.Date.valueOf(DateTrx).getTime();
                long timeDiff = Math.abs(dateAfterInMs - dateBeforeInMs);
                long daysDiff = TimeUnit.DAYS.convert(timeDiff, TimeUnit.MILLISECONDS);

                int daypaid = (int)daysDiff;  

                if(daypaid > day ) {
                    message ="Invoice "+ documentno +" not paid yet. ="
                            + "Sales Officer: "+bpname+"="
                            + "Day Validation : "+day+"="
                            + "Pending Date Invoiced : "+dateinvoicedtext
                            + "=Current Date Invoiced : "+DateTrx;
                    
                    break;
                } else{
                    message = "No invoice found";
                }
                
            }
            Vector line = new Vector();
                            
            line.add(message);
            
            aList.add(line);
        } catch (SQLException e) {
            
            e.printStackTrace();
            aList.add(e.toString());
        }catch (Exception e) {
            aList.add(e.toString());
        }
        return aList;
    }
    
    private ArrayList getOpeningFromServer(Connection conn,int C_SalesRegion_ID, int c_period_id) {
        ArrayList aList = new ArrayList();
        
        DecimalFormat decfor = new DecimalFormat("0.00");
        
        try {
            Statement statement1 = conn.createStatement();

            String sql_query =  "select sum(dueopen) dueopen\n" +
"from(\n" +
"Select (coalesce(opening_NR1,0)-coalesce(p_amount,0))+openingTransIn dueopen\n" +
"from\n" +
"(Select (sum(coalesce(opening_invadj,0)) - sum(coalesce(trans_opening_in,0))) as openingTransIn\n" +
"		,(sum(coalesce(opening_grandtotal,0))+abs(sum(coalesce(open_cash_dis_ret,0)))+abs(sum(coalesce(open_flat_dis_ret,0)))\n" +
"     +abs(sum(coalesce(open_normal_dis_ret,0))))\n" +
"     -(coalesce(opening_return,0)+\n" +
"     (coalesce(opening_preturn,0)+coalesce(opening_grossreturn,0)+coalesce(opening_preturn2,0)\n" +
"     + sum(coalesce(opening_grsReturn,0))\n" +
"     )) as opening_NR1\n" +
"     ,sum(coalesce (p_amount,0)) as p_amount\n" +
"\n" +
"From\n" +
"(select  coalesce(opening_grandtotal,0) opening_grandtotal,open_flat_dis_ret,open_cash_dis_ret,open_normal_dis_ret,\n" +
"		coalesce(opening_return,0)+coalesce(opening_return1,0) opening_return,\n" +
"		coalesce(opening_return2,0) opening_preturn,\n" +
"		coalesce(opening_grossreturn,0) opening_grossreturn,\n" +
"		coalesce(opening_preturn2,0) opening_preturn2, bp, terr_id\n" +
"From\n" +
"(select coalesce(opening_grandtotal,0) opening_grandtotal, coalesce(open_flat_dis_ret,0) open_flat_dis_ret,\n" +
"    	coalesce(open_cash_dis_ret,0) open_cash_dis_ret, coalesce(open_normal_dis_ret,0) open_normal_dis_ret,\n" +
"    	coalesce(opening_return,0) opening_return, coalesce(opening_grossreturn,0) opening_grossreturn,\n" +
"    	coalesce(opening_preturn2,0) opening_preturn2,\n" +
"    	case when d.terr_id1 is not null then d.terr_id1\n" +
"		    when bb.terr_id2 is not null then bb.terr_id2\n" +
"		    else (Select ss.C_SalesRegion_ID from T_SupervisorAssignment ss,C_SalesRegion r\n" +
"		    where   r. C_SalesRegion_ID=ss.C_SalesRegion_ID and ss.C_BPartner_ID = bp\n" +
"		    and ss.datestart = (Select max(datestart) from T_SupervisorAssignment\n" +
"		    where C_Bpartner_ID=bp and datestart <= now()::date)\n" +
"		    and levelno=5\n" +
"		    limit 1) end as terr_id, bp\n" +
"\n" +
"from(Select     sum(opening_grandtotal) opening_grandtotal, terr_id1, bp\n" +
"\n" +
"From (\n" +
"Select   sum(case when (inv.dateinvoiced::date < (select startdate::date from c_period where c_period_id="+c_period_id+") )\n" +
"    then (inv.grandtotal) else 0 end) over (partition by inv.C_Invoice_ID) opening_grandtotal,\n" +
"    \n" +
"    case when (Select ss.C_SalesRegion_ID from T_SupervisorAssignment ss,C_SalesRegion r\n" +
"    where   r. C_SalesRegion_ID=ss.C_SalesRegion_ID and ss.C_BPartner_ID = cs.c_bpartner_id\n" +
"    and ss.datestart = (Select max(datestart) from T_SupervisorAssignment where C_Bpartner_ID=cs.c_bpartner_id and datestart <= inv.dateinvoiced::date)\n" +
"    and (ss.datefinish is null or ss.datefinish >= inv.dateinvoiced::date) and levelno=5\n" +
"    limit 1) is null then\n" +
"    (Select ss.C_SalesRegion_ID from T_SupervisorAssignment ss,C_SalesRegion r\n" +
"    where   r. C_SalesRegion_ID=ss.C_SalesRegion_ID and ss.C_BPartner_ID = cs.c_bpartner_id\n" +
"    and ss.datestart = (Select max(datestart) from T_SupervisorAssignment where C_Bpartner_ID=cs.c_bpartner_id\n" +
"    and datestart <= now()::date)  and levelno=5\n" +
"    limit 1)\n" +
"    else (Select ss.C_SalesRegion_ID from T_SupervisorAssignment ss,C_SalesRegion r\n" +
"    where   r. C_SalesRegion_ID=ss.C_SalesRegion_ID and ss.C_BPartner_ID = cs.c_bpartner_id\n" +
"    and ss.datestart = (Select max(datestart) from T_SupervisorAssignment where C_Bpartner_ID=cs.c_bpartner_id and datestart <= inv.dateinvoiced::date)\n" +
"    and (ss.datefinish is null or ss.datefinish >= inv.dateinvoiced::date) and levelno=5\n" +
"    limit 1)\n" +
"    end as terr_id1,cs.c_bpartner_id as bp\n" +
"\n" +
"from    C_Invoice inv\n" +
"    join C_InvoiceLine invl on (invl.C_Invoice_ID=inv.C_Invoice_ID)\n" +
"    join C_BPartner bp on (inv.C_BPartner_ID=bp.C_BPartner_ID)\n" +
"    join ad_user u on (u.ad_user_id = inv.salesrep_id)\n" +
"    join C_BPartner cs on (cs.c_bpartner_id = u.c_bpartner_id)\n" +
"    join c_doctype dt on (inv.c_doctype_id = dt.c_doctype_id)\n" +
"\n" +
"where  inv.docstatus in ('CO','CL') and inv.isSotrx='Y'\n" +
"       and inv.AD_Org_ID=1000001\n" +
"       and inv.dateinvoiced::date <= (select enddate::date from c_period where c_period_id="+c_period_id+")\n" +
"  --     and (u.c_bpartner_id = 1000013)\n" +
"       and invl.qtyinvoiced>0\n" +
"       AND charat(dt.docbasetype::character varying, 3)::text != 'C'::text\n" +
"       AND (case when invl.c_charge_id =1000287  and dt.name like 'AR Invoice' then false\n" +
"        when invl.c_charge_id =1000288  and dt.name like 'AR Invoice' then false\n" +
"        else true end)\n" +
"\n" +
" group by inv.C_Invoice_ID,inv.C_BPartner_ID,cs.c_bpartner_id,inv.documentno,bp.value,cs.value,cs.name,terr_id1\n" +
"order by inv.C_BPartner_ID,inv.documentno\n" +
")a\n" +
"group by bp,terr_id1) as d\n" +
"full outer join\n" +
"(\n" +
"select usr_bp,sum(opening_return) as opening_return, sum(opening_grossreturn) as opening_grossreturn,\n" +
"	   sum(opening_preturn2) opening_preturn2, (open_normal_dis_ret) open_normal_dis_ret,(open_flat_dis_ret) open_flat_dis_ret,\n" +
"	   (open_cash_dis_ret) open_cash_dis_ret,\n" +
"    case when dd.terr_id2 is not null then dd.terr_id2\n" +
"    when nsdis.terr_id1 is not null then nsdis.terr_id1\n" +
"    end as terr_id2\n" +
"    \n" +
"from\n" +
"(\n" +
"select  usr_bp, sum(opening_return) as opening_return, sum(opening_grossreturn) as opening_grossreturn, \n" +
"		sum(opening_preturn2) as opening_preturn2, terr_id2\n" +
"from(\n" +
"\n" +
"select  ur.c_bpartner_id as usr_bp,\n" +
"		sum(case when inv.dateinvoiced::date\n" +
"    < (select startdate::date from c_period where c_period_id="+c_period_id+") and\n" +
"    invl.line < 9000000 and invl.M_Product_ID is not null  then invl.linenetamt\n" +
"    else 0 end)\n" +
"    +\n" +
"    sum(case when inv.dateinvoiced::date\n" +
"    < (select startdate::date from c_period where c_period_id="+c_period_id+") and\n" +
"    invl.line < 9000000 and invl.M_Product_ID is not null  then ((t.rate*invl.linenetamt)/100)\n" +
"    else 0 end)\n" +
"    as opening_return\n" +
"    ,0 opening_preturn2\n" +
"    ,sum(case when rmt.name = 'GROSS RETURN' and (inv.dateinvoiced::date < (select startdate::date from c_period where c_period_id="+c_period_id+"))\n" +
"     then  (inv.grandtotal) else 0 end ) over (partition by inv.C_Invoice_ID)  opening_grossreturn\n" +
"     ,(Select ss.C_SalesRegion_ID from T_SupervisorAssignment ss,C_SalesRegion r\n" +
"    where   r. C_SalesRegion_ID=ss.C_SalesRegion_ID and ss.C_BPartner_ID = cs.c_bpartner_id\n" +
"    and ss.datestart = (Select max(datestart) from T_SupervisorAssignment where C_Bpartner_ID=cs.c_bpartner_id and datestart <= inv.dateinvoiced::date)\n" +
"    and (ss.datefinish is null or ss.datefinish >= inv.dateinvoiced::date)\n" +
"    and levelno=5\n" +
"    limit 1) as terr_id2\n" +
"\n" +
"from    C_Invoice inv\n" +
"    join C_InvoiceLine invl on (invl.C_Invoice_ID=inv.C_Invoice_ID)\n" +
"    join m_inoutline inl on (inl.m_inoutline_id = invl.m_inoutline_id)\n" +
"    join m_inout i on (i.m_inout_id = inl.m_inout_id)\n" +
"    join ad_user ur on (ur.ad_user_id = inv.salesrep_id)\n" +
"    join C_BPartner cs on (cs.c_bpartner_id = ur.c_bpartner_id)\n" +
"    join c_tax t on (t.c_tax_id = invl.c_tax_id)\n" +
"    join c_doctype d on (inv.c_doctype_id = d.c_doctype_id)\n" +
"    join c_doctype di on (i.c_doctype_id = di.c_doctype_id)\n" +
"    join M_RMA rm on (rm.M_RMA_ID=inv.M_RMA_ID)\n" +
"    join M_RMAType rmt on (rm.M_RMAType_ID=rmt.M_RMAType_ID)\n" +
"    left join c_allocationline ca on (inv.c_invoice_id=ca.c_invoice_id and ca.c_payment_id is null)\n" +
"    left join c_allocationhdr cahdr on (cahdr.c_allocationhdr_id=ca.c_allocationhdr_id)\n" +
"where   inv.docstatus in ('CO','CL') and (d.name like '%AR Credit Memo%')\n" +
"    and inv.issotrx = 'Y'\n" +
"    and (di.name like '%MM Customer Return%')\n" +
"    and (case when cahdr.c_allocationhdr_id>0 then cahdr.docstatus in ('CO','CL') else true end)\n" +
"     and inv.AD_Org_ID=1000001\n" +
"     and inv.dateinvoiced::date <= (select enddate::date from c_period where c_period_id="+c_period_id+")\n" +
" --   and (ur.c_bpartner_id = 1000013)\n" +
"    and lower(rmt.name) not like '%replace%'\n" +
"    and not exists\n" +
"    (select 1\n" +
"    from     c_allocationhdr\n" +
"        join c_allocationline on (c_allocationhdr.c_allocationhdr_id =c_allocationline.c_allocationhdr_id)\n" +
"        join c_invoice on (c_allocationline.c_invoice_id= c_invoice.c_invoice_id)\n" +
"        join c_invoiceLine on (c_invoiceLine.c_invoice_id= c_invoice.c_invoice_id)\n" +
"        join c_doctype  on (c_invoice.c_doctype_id=c_doctype.c_doctype_id )\n" +
"        join ad_user u on (u.ad_user_id = c_invoice.salesrep_id)\n" +
"        join C_BPartner cs2 on (cs2.c_bpartner_id = u.c_bpartner_id)\n" +
"        where   c_doctype.name like '%AR Invoice%' and\n" +
"        c_allocationline.c_allocationhdr_id = cahdr.c_allocationhdr_id\n" +
"        and\n" +
"        c_invoice.ad_org_id=1000001\n" +
"        and (cs2.C_BPartner_ID = ur.c_bpartner_id)\n" +
"        and c_invoiceLine.c_charge_id =1000288\n" +
"        )\n" +
"group by ur.c_bpartner_id,inv.grandtotal,inv.c_invoice_id,cs.name,cs.value,rmt.name,rm.inOut_ID,terr_id2\n" +
"order by ur.c_bpartner_id\n" +
") as dd group  by usr_bp,terr_id2\n" +
") as dd\n" +
"left join\n" +
"(\n" +
"Select c_bpartner_id,terr_id1\n" +
"    ,sum(open_cash_dis_ret) as open_cash_dis_ret,\n" +
"    sum(open_normal_dis_ret) as open_normal_dis_ret,\n" +
"    sum(open_flat_dis_ret) as open_flat_dis_ret\n" +
"from\n" +
"(\n" +
"Select io.m_warehouse_id,usr.c_bpartner_id\n" +
"    ,sum(case when invl.line>=9000000 and (invl.description like '%CD%' or invl.description like '%SCD%' or invl.description\n" +
"    like '%Order Based Range Discount%')\n" +
"    and (inv.dateinvoiced::date < (select startdate::date from c_period where c_period_id="+c_period_id+"))\n" +
"    then invl.linenetamt else 0 end) as open_cash_dis_ret,\n" +
"    sum(case when invl.line>=9000000 and invl.description like '%ND%'\n" +
"    and  (inv.dateinvoiced::date < (select startdate::date from c_period where c_period_id="+c_period_id+"))\n" +
"    then invl.linenetamt else 0 end) as open_normal_dis_ret,\n" +
"    sum(case when invl.line>=9000000 and invl.description like '%FD%'\n" +
"    and (inv.dateinvoiced::date < (select startdate::date from c_period where c_period_id="+c_period_id+"))\n" +
"    then invl.linenetamt else 0 end) as open_flat_dis_ret,\n" +
"    (Select ss.C_SalesRegion_ID from T_SupervisorAssignment ss,C_SalesRegion r\n" +
"    where   r. C_SalesRegion_ID=ss.C_SalesRegion_ID and ss.C_BPartner_ID = usr.c_bpartner_id\n" +
"    and ss.datestart = (Select max(datestart) from T_SupervisorAssignment where C_Bpartner_ID=\n" +
"    usr.c_bpartner_id and datestart <= inv.dateinvoiced::date)\n" +
"    and (ss.datefinish is null or ss.datefinish >= inv.dateinvoiced::date)\n" +
"    and levelno=5\n" +
"    limit 1) as terr_id1\n" +
"from    C_Invoice inv\n" +
"    join C_InvoiceLine invl on (invl.C_Invoice_ID=inv.C_Invoice_ID)\n" +
"    join ad_org o on (o.ad_org_id = inv.ad_org_id)\n" +
"    join M_RMA r on (r.M_RMA_ID=inv.M_RMA_ID)\n" +
"    join m_inout io on (io.M_RMA_ID = inv.M_RMA_ID)\n" +
"    left join AD_User usr on (usr.AD_User_ID=inv.salesrep_id)\n" +
"where\n" +
"    inv.dateinvoiced::date <= (select enddate::date from c_period where c_period_id="+c_period_id+")\n" +
"    and inv.issotrx = 'Y' and inv.docstatus in ('CO','CL')\n" +
"    and inv.ad_org_id = 1000001\n" +
" --   and (usr.c_bpartner_id =1000013)\n" +
"    and invl.c_charge_id >0\n" +
"group by io.m_warehouse_id,usr.c_bpartner_id,terr_id1\n" +
") as nsdis group by c_bpartner_id,terr_id1\n" +
") as nsdis on (nsdis.c_bpartner_id=dd.usr_bp and nsdis.terr_id1 = dd.terr_id2)\n" +
"group by usr_bp,terr_id2\n" +
",open_normal_dis_ret,open_flat_dis_ret,open_cash_dis_ret,nsdis.terr_id1\n" +
")\n" +
"as bb on (bb.usr_bp=d.bp and bb.terr_id2 = d.terr_id1)\n" +
"group by opening_grandtotal, opening_return,opening_grossreturn,opening_preturn2, bp,usr_bp ,terr_id,\n" +
"    open_cash_dis_ret,open_normal_dis_ret,open_flat_dis_ret\n" +
")as mmm\n" +
"full join\n" +
"(select usr_bp1, c_terr_id,\n" +
"        sum(coalesce(opening_return1,0)) opening_return1, \n" +
"        sum(coalesce(opening_return2,0)) opening_return2\n" +
"from\n" +
"(select ur.c_bpartner_id as usr_bp1\n" +
"    ,sum(case when (inv.dateinvoiced::date < (select startdate::date from c_period where c_period_id="+c_period_id+")) then\n" +
"    (case when invl.line >= 9000000 and invl.m_product_id>0 then round(((t.rate*(invl.pricelist*invl.qtyinvoiced))/100 ),2)\n" +
"    else round(coalesce((invl.linenetamt+(t.rate*invl.linenetamt)/100),0),2) end) end) as opening_return1\n" +
"    ,0 as opening_return2\n" +
"    ,(Select ss.C_SalesRegion_ID from T_SupervisorAssignment ss,C_SalesRegion r\n" +
"    where   r. C_SalesRegion_ID=ss.C_SalesRegion_ID and ss.C_BPartner_ID = ur.c_bpartner_id\n" +
"    and ss.datestart = (Select max(datestart) from T_SupervisorAssignment where C_Bpartner_ID=ur.c_bpartner_id\n" +
"    and datestart <= now()::date)\n" +
"     and levelno=5\n" +
"    limit 1) as c_terr_id\n" +
"from    c_order o\n" +
"    join C_Invoice inv  on (inv.c_order_id = o.c_order_id)\n" +
"    left join C_InvoiceLine invl on (inv.C_Invoice_id = invl.C_Invoice_id)\n" +
"    join c_doctype idoc on (inv.c_doctype_id=idoc.c_doctype_id )\n" +
"    left join c_tax t on (t.c_tax_id = invl.c_tax_id)\n" +
"    join ad_user ur on (ur.ad_user_id = inv.salesrep_id)\n" +
"where    inv.issotrx = 'Y' and inv.docstatus in ('CO','CL')\n" +
"    and idoc.name like '%AR Credit Memo%' \n" +
"    and (inv.poreference is not null) \n" +
"     and inv.dateinvoiced::date <= (select enddate::date from c_period where c_period_id="+c_period_id+")\n" +
" --   and (ur.c_bpartner_id = 1000013)\n" +
"group by ur.c_bpartner_id,c_terr_id\n" +
")mh\n" +
"group by usr_bp1,c_terr_id\n" +
"\n" +
") as bbb on (bbb.usr_bp1=mmm.bp and mmm.terr_id = bbb.c_terr_id)\n" +
"\n" +
"group by bp,opening_grandtotal,opening_grossreturn,opening_preturn2\n" +
"    ,opening_return1,opening_return,opening_preturn,terr_id, open_cash_dis_ret,open_normal_dis_ret,open_flat_dis_ret\n" +
"\n" +
") as inv\n" +
"\n" +
"full outer join\n" +
"(Select bp.C_BPartner_ID,\n" +
"    sum(case when invl.c_charge_id is not null and  invl.c_charge_id=1000287\n" +
"    and (inv.dateinvoiced::date < (select startdate::date from c_period where c_period_id="+c_period_id+"))\n" +
"    then (linenetamt) else 0 end) as opening_invadj,\n" +
"           (Select ss.C_SalesRegion_ID from T_SupervisorAssignment ss,C_SalesRegion r\n" +
"    where   r. C_SalesRegion_ID=ss.C_SalesRegion_ID and ss.C_BPartner_ID = bp.c_bpartner_id\n" +
"    and ss.datestart = (Select max(datestart) from T_SupervisorAssignment where C_Bpartner_ID=bp.c_bpartner_id\n" +
"    and datestart <= inv.dateinvoiced::date)\n" +
"     and levelno=5\n" +
"    limit 1) as c_terr_id\n" +
"\n" +
"from    C_Invoice inv\n" +
"    join c_invoiceline invl on (invl.c_invoice_id=inv.c_invoice_id)\n" +
"    join c_doctype dt on (inv.c_doctype_id = dt.c_doctype_id)\n" +
"    join C_BPartner bp on (inv.C_BPartner_ID=bp.C_BPartner_ID)\n" +
"\n" +
"where   inv.docstatus in ('CO','CL') and inv.isSotrx='Y'\n" +
"    and charat(dt.docbasetype::character varying, 3)::text != 'C'::text\n" +
"    and (inv.dateinvoiced::date <= (select enddate::date from c_period where c_period_id="+c_period_id+"))\n" +
"    and (inv.ad_org_id = 1000001)\n" +
" --   and (bp.C_BPartner_ID=1000013)\n" +
"    and (case when invl.c_charge_id =1000288 and dt.name like 'AR Invoice' then false\n" +
"         else true end)\n" +
"\n" +
"group by bp.c_bpartner_id,c_terr_id\n" +
") as inv_adjustment on (inv_adjustment.c_bpartner_id=inv.bp and inv_adjustment.c_terr_id=inv.terr_id)\n" +
"full join\n" +
"(\n" +
"select     cs.c_bpartner_id ,\n" +
"            (case when sum(coalesce (ca.amount,0)) >0 then sum(coalesce (ca.amount,0)) else 0 end) as trans_opening_in,\n" +
"           (Select ss.C_SalesRegion_ID from T_SupervisorAssignment ss,C_SalesRegion r\n" +
"    where   r. C_SalesRegion_ID=ss.C_SalesRegion_ID and ss.C_BPartner_ID = cs.c_bpartner_id\n" +
"    and ss.datestart = (Select max(datestart) from T_SupervisorAssignment where C_Bpartner_ID=cs.c_bpartner_id\n" +
"    and datestart <= ci.dateinvoiced::date)\n" +
"     and levelno=5\n" +
"    limit 1) as c_terr_id\n" +
"from     c_invoice ci\n" +
"    join ad_user u on (u.ad_user_id = ci.salesrep_id)\n" +
"    join C_BPartner cs on (cs.c_bpartner_id = u.c_bpartner_id)\n" +
"    join c_allocationline ca on (ci.c_invoice_id=ca.c_invoice_id and ca.c_payment_id is null)\n" +
"    join c_allocationhdr cahdr on (cahdr.c_allocationhdr_id=ca.c_allocationhdr_id)\n" +
"    join c_doctype idoc on (ci.c_doctype_id=idoc.c_doctype_id )\n" +
"\n" +
"where   ci.docstatus in ('CO','CL') and idoc.docbasetype like 'ARI'\n" +
"    and cahdr.docstatus in ('CO','CL') \n" +
"    and ci.ad_org_id=1000001\n" +
" --  and (cs.C_BPartner_ID=1000013)\n" +
"    and exists\n" +
"    (select c_allocationhdr.c_allocationhdr_id,c_invoice.c_invoice_ID,c_doctype.name,c_invoice.grandtotal,c_allocationline.amount amount\n" +
"    from     c_allocationhdr\n" +
"        join c_allocationline on (c_allocationhdr.c_allocationhdr_id =c_allocationline.c_allocationhdr_id)\n" +
"        join c_invoice on (c_allocationline.c_invoice_id= c_invoice.c_invoice_id)\n" +
"        join c_invoiceLine on (c_invoiceLine.c_invoice_id= c_invoice.c_invoice_id)\n" +
"        join c_doctype  on (c_invoice.c_doctype_id=c_doctype.c_doctype_id )\n" +
"        join ad_user u on (u.ad_user_id = c_invoice.salesrep_id)\n" +
"        join C_BPartner cs on (cs.c_bpartner_id = u.c_bpartner_id)\n" +
"        where     c_doctype.name like '%AR Credit Memo%'\n" +
"        and c_allocationline.c_allocationhdr_id = cahdr.c_allocationhdr_id\n" +
"        and c_invoice.ad_org_id=1000001\n" +
"        and (c_invoice.dateinvoiced::date < (select startdate::date from c_period where c_period_id="+c_period_id+"))\n" +
"   --     and (cs.C_BPartner_ID=1000013)\n" +
"        and c_invoiceLine.c_charge_id =1000287\n" +
"    )\n" +
"group by cs.c_bpartner_id,cs.value,cs.name,c_terr_id\n" +
") as opening_adjustment  on (opening_adjustment.c_bpartner_id=inv.bp and opening_adjustment.c_terr_id=inv.terr_id)\n" +
"full join\n" +
"(\n" +
"select sum(coalesce(amount,0)) as p_amount,tp.c_bpartner_id\n" +
" ,(Select ss.C_SalesRegion_ID from T_SupervisorAssignment ss,C_SalesRegion r\n" +
"    where   r. C_SalesRegion_ID=ss.C_SalesRegion_ID and ss.C_BPartner_ID = tp.c_bpartner_id\n" +
"    and ss.datestart = (Select max(datestart) from T_SupervisorAssignment where C_Bpartner_ID=tp.c_bpartner_id\n" +
"    and datestart <= tp.dateacct ::date)\n" +
"    and levelno=5\n" +
"    limit 1) as c_terr_id\n" +
"    from    t_primarycollectionbpline tp\n" +
"        where tp.isapproved='Y' and tp.isactive ='Y'\n" +
"        and enddate::date < (select startdate::date from c_period where c_period_id="+c_period_id+")\n" +
"    --    and (tp.c_bpartner_id = 1000013)\n" +
"        and tp.AD_Org_ID=1000001 \n" +
"        group by tp.c_bpartner_id,c_terr_id\n" +
"        order by tp.c_bpartner_id,c_terr_id\n" +
") as collection_1 on (collection_1.c_bpartner_id =inv.bp and collection_1.c_terr_id=inv.terr_id)\n" +
"full join\n" +
"(Select cs.c_bpartner_id,\n" +
"    sum(case when invl.c_charge_id is not null and  invl.c_charge_id=1000288 and\n" +
"    (inv.dateinvoiced::date < (select startdate::date from c_period where c_period_id="+c_period_id+"))\n" +
"    then (linenetamt) else 0 end) as opening_grsReturn,\n" +
"    (Select ss.C_SalesRegion_ID from T_SupervisorAssignment ss,C_SalesRegion r\n" +
"    where   r. C_SalesRegion_ID=ss.C_SalesRegion_ID and ss.C_BPartner_ID = cs.c_bpartner_id\n" +
"    and ss.datestart = (Select max(datestart) from T_SupervisorAssignment where C_Bpartner_ID=cs.c_bpartner_id\n" +
"    and datestart <= inv.dateinvoiced::date)\n" +
"     and levelno=5\n" +
"    limit 1) as c_terr_id\n" +
"from    C_Invoice inv\n" +
"    join c_invoiceline invl on (invl.c_invoice_id=inv.c_invoice_id)\n" +
"    join c_doctype dt on (inv.c_doctype_id = dt.c_doctype_id)\n" +
"    join ad_user u on (u.ad_user_id = inv.salesrep_id)\n" +
"    join C_BPartner cs on (cs.c_bpartner_id = u.c_bpartner_id)\n" +
"where   inv.docstatus in ('CO','CL') and inv.isSotrx='Y'\n" +
"    and (inv.dateinvoiced::date <=  (select enddate::date from c_period where c_period_id="+c_period_id+"))\n" +
"    and (inv.ad_org_id = 1000001 or 1000001 is null)\n" +
"  --  and (cs.C_BPartner_ID=1000013)\n" +
"    and (case when invl.c_charge_id =1000288 and dt.name like 'AR Invoice' then true\n" +
"         else false end)\n" +
"group by cs.c_bpartner_id,c_terr_id\n" +
"order by cs.c_bpartner_id\n" +
")as rtnGrs on (rtnGrs.c_bpartner_id =inv.bp and rtnGrs.c_terr_id=inv.terr_id)\n" +
"full join\n" +
"(Select rg.value as terrCode,rg.C_SalesRegion_ID\n" +
"\n" +
"from     C_SalesRegion rg\n" +
"    left join T_SupervisorAssignment cs on (rg.C_SalesRegion_ID=cs.C_SalesRegion_ID and cs.datestart = (Select max(datestart) from T_SupervisorAssignment where C_SalesRegion_ID=rg.C_SalesRegion_ID and datestart <= (select enddate::date from c_period where c_period_id="+c_period_id+")\n" +
"    ) and (cs.datefinish is null or cs.datefinish >= (select enddate::date from c_period where c_period_id="+c_period_id+")))\n" +
"\n" +
"where     rg.levelno=5 and rg.AD_Org_ID=1000001\n" +
"\n" +
") tr on (tr.C_SalesRegion_ID = inv.terr_id or \n" +
" tr.C_SalesRegion_ID = inv_adjustment.c_terr_id or\n" +
"tr.C_SalesRegion_ID = rtnGrs.c_terr_id or opening_adjustment.c_terr_id=tr.C_SalesRegion_ID\n" +
"or collection_1.c_terr_id=tr.C_SalesRegion_ID\n" +
")\n" +
"where   \n" +
"     tr.C_SalesRegion_ID = any (select C_SalesRegion_ID\n" +
"            from 	sales_region_mapping ("+C_SalesRegion_ID+"))\n" +
"    and terrcode is not null\n" +
"\n" +
"group by terrCode,\n" +
"    inv.bp\n" +
"    ,opening_return,opening_preturn,opening_preturn2,opening_grossreturn\n" +
"order by terrcode\n" +
")\n" +
"a\n" +
") b";
           
            ResultSet rs = statement1.executeQuery(sql_query);
            
            while(rs.next()){
                Vector line = new Vector();
                             
                String dueopen = rs.getString("dueopen");
                            
                line.add(decfor.format(Double.parseDouble(dueopen)));
                            
                aList.add(line);
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return aList;
    }
}
