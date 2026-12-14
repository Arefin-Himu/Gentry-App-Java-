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
@WebServlet(name = "ApprovalOrder", urlPatterns = {"/ApprovalOrder"})
public class ApprovalOrder extends HttpServlet {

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
    int T_SalesOrder_id = 0, C_Order_id =0, AD_Org_ID=0;
    String new_sql="";
    protected String processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
       response.setContentType("text/html;charset=UTF-8");

        String result = null;
        
        try {
            String date = "", docNo = "", chemistId = "", userID = "";
            String productID = "";
            int quantity;
            ArrayList aList = new ArrayList();

            //ObjectOutputStream out1 = new ObjectOutputStream(response.getOutputStream());
            String type = request.getParameter("type");

                if (type.equals("approvalOrder")) {
                String header = request.getParameter("header");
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

                result = saveApprovalOrder(headerList,type); //lineList, 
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
   

    private String saveApprovalOrder(ArrayList headerList, String type) throws SQLException { //ArrayList lineList,
        String date = "", docNo = "", chemistId = "", userID = "";
        String delivaryDate = "",description = "",salesType = "",billinglocation = "";
        String productID = "", result = "",forwardto_id="0",forwardprocessed="",ispercentdiscount="",isApproved="";
        String ad_org_id1 = "0",m_warehouse_id = "0",order_ref_no="",customer="",grandtotal="",org_id="0"; 
        //String T_SalesOrder_id = "", T_SalesOrderline_id ="", C_Order_id ="", C_Orderline_id ="", p_id ="", odiscount="";
       
        double promisedAmount = 0.00,total_price = 0.00,quantity = 0.00;
        boolean isActive = true;
        String ispercentagediscount="",discount="0";
        String product_name="",value="",uom="",price="",qtyordered="";
        Connection conn = null;
        int res = 0, res1 = 0;
        ArrayList aList = new ArrayList();

        try {
            DBConnection dbcon = new DBConnection();
            conn = dbcon.naafcoDBConnection();

            if (conn == null) {

                result = "Server Connection Failed";
                return result;
            }

            conn.setAutoCommit(false);
            //getOrderDetails(docNo,conn);
           // [0, 1000042, Y, 112976, 1000157, 0, null, approved]
            for (int i1 = 0; i1 < headerList.size(); i1++) {
                Vector line = (Vector) headerList.get(i1);
                //type = (String) line.get(0);
                org_id = (String) line.get(0);
                userID = (String) line.get(1);
                isApproved = (String) line.get(2);
                docNo = (String) line.get(3);
                forwardto_id = (String) line.get(4);
                discount      = (String) line.get(5);
                ispercentagediscount      = (String) line.get(6);
                description =(String) line.get(7);
               
            }
            Statement statement2 = conn.createStatement();
            //String getOrderPrimaryKey = "select T_SALESORDER_id,C_ORDER_id from adempiere.T_SALESORDER ordr,adempiere.C_ORDER eordr where (eordr.documentno = ordr.erp_docno) and erp_docno = '"+docNo+"' ";
            String getOrderPrimaryKey = "select coalesce(eordr.C_ORDER_id,0) C_ORDER_id,AD_Org_ID from adempiere.C_ORDER eordr where eordr.documentno = '"+docNo+"' ";

            ResultSet rs = statement2.executeQuery(getOrderPrimaryKey);
            while(rs.next()){
                //T_SalesOrder_id = rs.getInt("T_SALESORDER_id");
                C_Order_id = rs.getInt("C_ORDER_id");
                AD_Org_ID=rs.getInt("AD_Org_ID");
            }
            rs.close();
            statement2.close();
            
            res = insertIntoServerApprovalOrder(org_id,discount,forwardto_id,docNo,ispercentagediscount,description,userID,isApproved,conn);
            //Statement statement = conn.createStatement();
            
            /*String getOrderPrimaryKey = "select T_Approval_id from adempiere.t_Approval where documentno = '"+documentno+"' ";
            ResultSet rs = statement.executeQuery(getOrderPrimaryKey);
            while(rs.next()){
                t_sales_orderID = rs.getInt("t_Approval_id");
            }*/
            
            if (res == 1) {
                result = "InsertedSuccessfully";
            } else {
                isActive = false;
                result = "Insertion Failed";
                try {
                    conn.rollback();
                    conn.close();
                    return result;
                } catch (SQLException e2) {
                    e2.printStackTrace();
                    result = e2.getMessage();
                }
                //return result;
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

    public int insertIntoServerApprovalOrder(String org_id,String discount,String forwardto_id,String documentno,String ispercentagediscount,String description,String UserID,String isApproved,Connection conn)
    { //String description,

        //  Connection conn = null;
        int result = 0;
        String error="";
        //String Order_ID=getOrderID(documentno,conn);
        try {
            
            Statement statement1 = conn.createStatement();
            //description add by shanzida 2021-11-20

            //  String sql = "Insert into adempiere.T_SalesOrder(ad_client_id,ad_org_id,created,createdby,updated,updatedby,chemistID,DocumentNo,DateOrdered,UserID,DelivaryDate,Description,PromisedAmount,SalesType,BillingLocation,M_Warehouse_ID) Values(1000000,'"+ad_org_id+"',now(),1000000,now(),1000000,'" + chemistId + "','" + docNo + "','" + date + "','" + userID + "','"+delivaryDate+"','"+description+"','"+promisedAmount+"','"+salesType+"','"+billinglocation+"','"+m_warehouse_id+"')";
            //new_sql="insert into adempiere.t_approval (ad_client_id ,ad_org_id ,c_order_id,t_salesorder_id,isapproved,forwardto_id,approverid ,documentno,discount,ispercentdiscount,msg,created,updated,createdby,updatedby) VALUES('1000000','"+ad_org_id+"','"+C_Order_id+"','"+T_SalesOrder_id+"','"+isApproved+"','"+forwardto_id+"','"+UserID+"','"+documentno+"','"+discount+"','"+ispercentagediscount+"','"+description+"',now(),now(),0,0)"; 
            //new_sql="insert into adempiere.t_approval (ad_client_id ,ad_org_id ,c_order_id,isapproved,forwardto_id,approverid ,documentno,discount,ispercentdiscount,msg,created,updated,createdby,updatedby) VALUES('1000000','"+AD_Org_ID+"','"+C_Order_id+"','"+isApproved+"','"+forwardto_id+"','"+UserID+"','"+documentno+"','"+discount+"','"+ispercentagediscount+"','"+description+"',now(),now(),0,0)"; 
            new_sql="insert into adempiere.t_approval (ad_client_id ,ad_org_id ,c_order_id,isapproved,forwardto_id,approverid ,documentno,discount,msg,created,updated,createdby,updatedby) VALUES('1000001','"+AD_Org_ID+"','"+C_Order_id+"','"+isApproved+"','"+forwardto_id+"','"+UserID+"','"+documentno+"','"+discount+"','"+description+"',now(),now(),0,0)"; 


            result = statement1.executeUpdate(new_sql);
            
            //Statement statement = conn.createStatement();
            
            /*String getOrderPrimaryKey = "select T_Approval_id from adempiere.t_Approval where documentno = '"+documentno+"' ";
            ResultSet rs = statement.executeQuery(getOrderPrimaryKey);
            while(rs.next()){
                t_sales_orderID = rs.getInt("t_Approval_id");
            }*/

        } catch (SQLException e) {
            //Toast.makeText(getApplicationContext(),""+ e.getMessage(),Toast.LENGTH_LONG).show();
            e.printStackTrace();
            error=e.getMessage();
            System.err.print(error);
            

        } catch (NullPointerException e) {
            error=e.getMessage();
            System.err.print(error);
        }

        return result;

    }
    private void getOrderDetails(String DocumentNo,Connection conn) {

        String result = "";
        try {
            Statement statement1 = conn.createStatement();

              String sql_query = "SELECT  distinct ordr.T_SalesOrder_id,eordr.C_Order_id\n" +
                        "	\n" +
                        "from 	adempiere.T_SALESORDER ordr\n" +
                        "	Join adempiere.C_Order eordr on (eordr.documentno = ordr.erp_docno)\n" +
                        "\n" +
                        "where  ordr.erp_docno ='" + DocumentNo + "'";

            ResultSet rs = statement1.executeQuery(sql_query);
            while (rs.next()) {

               String T_SalesOrder_Id = rs.getString("T_SalesOrder_id");
               String C_Order_Id = rs.getString("C_Order_id");

            }
        } catch (Exception e) {
            
        }

    }
    private ArrayList getOrderDetails1(String DocumentNo,Connection conn) {
        //To change body of generated methods, choose Tools | Templates.

        ArrayList aList = new ArrayList();
        String result = "";
        try {
            Statement statement1 = conn.createStatement();

              String sql_query = "SELECT  distinct ordr.T_SalesOrder_id,ordrl.T_SalesOrderline_id,eordr.C_Order_id,eordrl.C_Orderline_id\n" +
                        "	,mp.M_product_ID,eordr.discount \n" +
                        "\n" +
                        "	\n" +
                        "from 	adempiere.T_SALESORDER ordr\n" +
                        "	Join adempiere.T_SALESORDERLINE ordrl on (ordr.T_SalesOrder_id=ordrl.T_SalesOrder_id)\n" +
                        "	Join adempiere.M_product mp on (mp.value=ordrl.productid)\n" +
                        "	Join adempiere.C_Order eordr on (eordr.documentno = ordr.erp_docno)\n" +
                        "	Join adempiere.C_Orderline eordrl on (eordr.C_Order_id = eordrl.C_Order_id and mp.M_product_ID=eordrl.M_product_ID)\n" +
                        "\n" +
                        "where  ordr.erp_docno ='" + DocumentNo + "'";

            ResultSet rs = statement1.executeQuery(sql_query);
            while (rs.next()) {

                String T_SalesOrder_id = rs.getString("T_SalesOrder_id");
                String T_SalesOrderline_id = rs.getString("T_SalesOrderline_id");
                String C_Order_id = rs.getString("C_Order_id");
                String C_Orderline_id = rs.getString("C_Orderline_id");
                String p_id = rs.getString("M_Product_ID");
                String discount=rs.getString("discount");


                Statement statement2 = conn.createStatement();

                Vector line = new Vector();
                line.add(T_SalesOrder_id);
                line.add(T_SalesOrderline_id);
                line.add(C_Order_id);
                line.add(C_Orderline_id);
                line.add(p_id);
                line.add(discount);
                aList.add(line);

            }
        } catch (Exception e) {
            
        }
        return aList;
    }
 

}
