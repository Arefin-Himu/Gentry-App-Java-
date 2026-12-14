/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package PKG_Servlet;

import PKG_DBConnection.DBConnection;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Vector;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 *
 * @author root
 */
@WebServlet(name = "SalesOrder", urlPatterns = {"/SalesOrder"})
public class SalesOrder extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    int t_sales_orderID = 0;
    protected String processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
       response.setContentType("text/html;charset=UTF-8");

        String result = null;
        
        try {
            ArrayList aList = new ArrayList();

            String type = request.getParameter("type");

            if (type.equals("GetERPValue")) {

                String docNo = request.getParameter("docNo");

                result = getERPValue(docNo);

            } else if(type.equals("salesorderupdate")){
                
                 String lines = request.getParameter("lines");
                 ArrayList lineList = new ArrayList();
                 
                 String[] lineparts = lines.split("_");
                 for (int i = 0; i < lineparts.length; i++) {
                    Vector line = new Vector();
                    String[] parts1 = lineparts[i].split(",");
                    for (int j = 0; j < parts1.length; j++) {

                        String value = parts1[j].replaceFirst("[\\[\\]\\\" \"\\^:,]", "");
                        value = value.replaceAll("[\\[\\]]", "");
                        line.add(value);
                    }
                    lineList.add(line);
                }
                
                result = updateSalesOrder(lineList);
            } else {
                
                String header = request.getParameter("header");
                String lines = request.getParameter("lines");
                
                ArrayList headerList = new ArrayList();

                String[] parts = header.split("_");
                for (int i = 0; i < parts.length; i++) {
                    Vector line = new Vector();
                    String[] parts1 = parts[i].split(",");
                    for (int j = 0; j < parts1.length; j++) {

                        String value = parts1[j].replaceFirst("[\\[\\]\\\" \"\\^:,]", "");
                        value = value.replaceAll("[\\[\\]]", "");
                        line.add(value);
                    }
                    headerList.add(line);
                }

                ArrayList lineList = new ArrayList();

                String[] lineparts = lines.split("_");
                for (int i = 0; i < lineparts.length; i++) {
                    Vector line = new Vector();
                    String[] parts1 = lineparts[i].split(",");
                    for (int j = 0; j < parts1.length; j++) {

                        String value = parts1[j].replaceFirst("[\\[\\]\\\" \"\\^:,]", "");
                        value = value.replaceAll("[\\[\\]]", "");
                        line.add(value);
                    }
                    lineList.add(line);
                }

                result = saveSalesOrder(headerList, lineList, type);
            }

        } catch (SQLException ex) {
            result=ex.getMessage();
        }

        return result;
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
       String result = processRequest(request, response);
        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().write(result);     }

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
        String result = processRequest(request, response);
        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().write(result); 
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
    
    private String updateSalesOrder(ArrayList lineList){
        String result = "";
        boolean isActive = true;
        Connection conn = null;
        
        try{
            DBConnection dbcon = new DBConnection();
            conn = dbcon.naafcoDBConnection();

            if (conn == null) {

                result = "Server Connection Failed";
                return result;
            }
            
            conn.setAutoCommit(false);
            for (int i1 = 0; i1 < lineList.size(); i1++) {
                Vector line = (Vector) lineList.get(i1);
                int  id = Integer.parseInt((String) line.get(0));
               
                double orderedQty = Double.parseDouble((String) line.get(1));
                
                Statement statement = conn.createStatement();
                
                String update_salesOrder = "update adempiere.T_SalesOrderLine set updattedQty = '"+orderedQty+"' where T_SALESORDERLINE_ID = '"+id+"'";
                int res = statement.executeUpdate(update_salesOrder);
                if(res > 0){
                    result = "Success";
                }else{
                    isActive = false;
                }
            }
            
        }catch(Exception e){
            isActive = false;
            result = e.getMessage();
        }finally {
            try {
                if (isActive == false) {

                    try {
                        conn.rollback();
                        conn.close();

                    } catch (SQLException ex) {
                        result = ex.getMessage();
                    }
                } else {
                    conn.commit();
                    conn.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
                result = e.getMessage();
            }
        }
        return result;
    }

    private String saveSalesOrder(ArrayList headerList, ArrayList lineList, String type) throws SQLException {
        
        String docNo = "", cus_id = "", cus_name = "", customer_code = "", customer_address = "", remarks = "",
                delivery_date = "", ad_user_id = "", date_order = "", iscash="", result = "", m_product_id= "", pro_value = "", pro_name ="", pricestd = "", 
                M_Product_Category_ID = "", c_uom_id = "", documentno ="", m_discount_id = "", 
                m_discountbreak_id="", m_warehouse_id="", m_pricelist_id="", documentNo="";
        
        double totalpricevat=0.0, qty = 0.0;
       
        boolean isActive = true;
        Connection conn = null;
        int res = 0, res1 = 0;

        try {
            DBConnection dbcon = new DBConnection();
            conn = dbcon.naafcoDBConnection();

            if (conn == null) {

                result = "Server Connection Failed";
                return result;
            }

            conn.setAutoCommit(false);                                                              
                     
            for (int i1 = 0; i1 < headerList.size(); i1++) {
                Vector line = (Vector) headerList.get(i1);
               
                docNo = (String) line.get(1);
                cus_id = (String) line.get(2);
                cus_name = (String) line.get(3);
                customer_code = (String) line.get(4);
                customer_address  = (String) line.get(5);
                remarks = (String) line.get(6);
                delivery_date = (String) line.get(7); 
                ad_user_id = (String) line.get(8);
                date_order = (String) line.get(9);
                iscash = (String) line.get(10);
                m_warehouse_id = (String) line.get(11);
                m_pricelist_id = (String) line.get(12);
            }

            if (type.equals("salesorder")) {
                res = insertIntoServerSalesOrder(docNo, cus_id, cus_name,customer_code, conn,customer_address,remarks,delivery_date, ad_user_id, date_order, iscash, m_pricelist_id, m_warehouse_id);

            } else {
                res = insertIntoServerPromoOrder(delivery_date, docNo, cus_id, ad_user_id, conn);
            }
            if (res == 1) {

                result = "Inserted  Successfully";
                         
                for (int i1 = 0; i1 < lineList.size(); i1++) {
                    Vector line1 = (Vector) lineList.get(i1);

                    m_product_id = (String) line1.get(0);
                    pro_value = (String) line1.get(1);
                    pro_name = (String) line1.get(2);
                    pricestd = (String)line1.get(3);
                    M_Product_Category_ID = (String)line1.get(4);
                    c_uom_id = (String) line1.get(5);
                    documentno = (String) line1.get(6);
                    totalpricevat = Double.parseDouble((String) line1.get(7));
                    qty = Double.parseDouble((String) line1.get(8));
                    m_discount_id = (String) line1.get(9);
                    m_discountbreak_id = (String) line1.get(10);
                    
                    if (type.equals("salesorder")) {
                        res1 = insertIntoServerSalesOrderLine(m_product_id, pro_value, pro_name, pricestd,M_Product_Category_ID, c_uom_id,documentno,totalpricevat, qty, conn, ad_user_id,m_discount_id, m_discountbreak_id);
                    } else {
                        res1 = insertIntoServerPromoOrderLine(docNo, m_product_id, qty, conn);
                    }
                
                if (res1 == 1) {

                    result = "Success";

                } else {
                    isActive = false;
                    result = "Insertion Failed into Order Line";
                    try {
                        conn.rollback();
                        conn.close();
                        return result;
                    } catch (SQLException e2) {
                        e2.printStackTrace();
                        result = e2.getMessage();
                    }
                }
            }

            } else {
                isActive = false;
                result = "Insertion Failed"+ t_sales_orderID;
                try {
                    conn.rollback();
                    conn.close();
                    return result;
                } catch (SQLException e2) {
                    e2.printStackTrace();
                    result = e2.getMessage();
                }
            }

         
        } catch (Exception e) {
                isActive = false;
                result = e.getMessage();
        } finally {
            try {
                if (isActive == false) {

                    try {
                        conn.rollback();
                        conn.close();

                        //return;
                    } catch (SQLException ex) {
                        result = ex.getMessage();
                    }
                } else {
                    conn.commit();
                    conn.close();
                    //boolean res = mDatabaseHelper.updateOrderStatus(docNo);

                }
            } catch (Exception e) {
                e.printStackTrace();
                result = e.getMessage();
            }
        }

        return result;
    }

    public int insertIntoServerSalesOrder(String docNo, String cus_id,String cus_name,String customer_code,Connection conn,String customer_address,String remarks,String delivery_date, String ad_user_id, String date_order, String iscash,  String m_pricelist_id, String m_warehouse_id) {

        int result = 0;
        String error="";
        try {

            Statement statement1 = conn.createStatement();

            String sql = "Insert into adempiere.T_SalesOrder(ad_client_id, ad_org_id, created, createdby, updated, updatedby, chemistid, documentno,document_no,\n"+
"      dateordered, userid,DeliveryDate,Description, paymenttype,salesType,  m_pricelist_id, m_warehouse_id) \n"+  //
"Values(1000001,1000001,now(),' "+ ad_user_id +" ',now(),' "+ ad_user_id + "','" + cus_id +" ','"+ docNo + "','"+ docNo + "', '"+date_order+"',\n"+
"'"+ ad_user_id + "','"+delivery_date+"','"+remarks+"', '"+iscash+"', 'Standard Order', '1000002', '"+m_warehouse_id+"')";  //

            result = statement1.executeUpdate(sql);
            
            Statement statement = conn.createStatement();
            
            String getOrderPrimaryKey = "select T_SalesOrder_ID from adempiere.T_SalesOrder where documentno = '"+docNo.trim()+"' ";
            
            ResultSet rs = statement.executeQuery(getOrderPrimaryKey);
            
            while(rs.next()){
                t_sales_orderID = rs.getInt("T_SalesOrder_ID");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            error=e.getMessage();
            System.err.print(error);
        } catch (NullPointerException e) {
            error=e.getMessage();
            System.err.print(error);
        }

        return result;

    }

    public int insertIntoServerSalesOrderLine(String m_product_id,String pro_value,String pro_name,String pricestd,String M_Product_Category_ID,String c_uom_id,String documentno,double totalpricevat,double qty,Connection conn, String ad_user_id, String m_discount_id, String m_discountbreak_id) {

        // Connection conn=null;
        int result = 0;
        
        try {
            
            Statement statement1 = conn.createStatement();

            String sql = "Insert into adempiere.T_SalesOrderLine(ad_client_id , ad_org_id , created , createdby  \n" +
" , updated , updatedby , document_no , unitprice , m_product_id , orderedqty, T_SalesOrder_ID, discount_id, discountbreak_id) \n" +
" Values(1000001,1000001,now(),'"+ad_user_id+"',now(),'"+ad_user_id+"','"+documentno+"','"+pricestd+"','"+m_product_id+"','"+qty+"','"+t_sales_orderID+"','"+m_discount_id+"','"+m_discountbreak_id+"')";

            result = statement1.executeUpdate(sql);

        } catch (SQLException e) {
            //Toast.makeText(getApplicationContext(),""+ e.getMessage(),Toast.LENGTH_LONG).show();
            e.printStackTrace();

            return result;
        } catch (NullPointerException e) {

        }
        return result;

    }

    private String getERPValue(String DocumentNo) {

        String productID = "", result = "", erp_docNo = "";
        Double grand_total;
        int quantity;
        boolean isActive = true;
        Connection conn = null;

        try {
            DBConnection dbcon = new DBConnection();
            conn = dbcon.naafcoDBConnection();

            if (conn == null) {
                result = "Server Connection Failed";
                return result;
            }
            Statement statement1 = conn.createStatement();

            String sql = "Select erp_docno,grandtotal from adempiere.t_salesorder where documentno='" + DocumentNo + "'";

            ResultSet rs = statement1.executeQuery(sql);
            while (rs.next()) {

                erp_docNo = rs.getString("erp_docno");
                grand_total = (rs.getDouble("grandtotal"));

                result = erp_docNo + "_" + grand_total;

            }

        } catch (Exception e) {
        }
        return result;
    }

    private int insertIntoServerPromoOrder(String date, String docNo, String chemistId, String userID, Connection conn) {

        //  Connection conn = null;
        int result = 0;
        try {

            //toastMessage("connected");
            Statement statement1 = conn.createStatement();

            String sql = "Insert into adempiere.t_promo(ad_client_id,ad_org_id,created,createdby,updated,updatedby,"
                    + "doctorid,documentno,dateordered,userid)"
                    + "Values(1000000,1000000,now(),1000000,now(),1000000,'" + chemistId + "','" + docNo + "','" + date + "','" + userID + "')";

            result = statement1.executeUpdate(sql);

        } catch (SQLException e) {
            //Toast.makeText(getApplicationContext(),""+ e.getMessage(),Toast.LENGTH_LONG).show();
            e.printStackTrace();

        } catch (NullPointerException e) {

        }

        return result;
    }

    private int insertIntoServerPromoOrderLine(String docNo, String productID, double quantity, Connection conn) {

        int result = 0;
        try {

            Statement statement1 = conn.createStatement();
            String sql = "Insert into adempiere.t_salesorderline(ad_client_id,ad_org_id,created,createdby,updated,updatedby,"
                    + "DocumentNo,QtyOrdered,productID)"
                    + "Values(1000000,1000000,now(),1000000,now(),1000000,'" + docNo + "','" + quantity + "','" + productID + "')";

            result = statement1.executeUpdate(sql);

        } catch (SQLException e) {
            e.printStackTrace();
            return result;
        } catch (NullPointerException e) {
        }
        return result;
    }

}
