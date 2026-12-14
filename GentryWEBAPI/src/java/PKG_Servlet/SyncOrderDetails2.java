/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package PKG_Servlet;

import PKG_DBConnection.DBConnection;
import com.google.gson.Gson;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 *
 * @author root
 */
@WebServlet(name = "SyncOrderDetails2", urlPatterns = {"/SyncOrderDetails2"})
public class SyncOrderDetails2 extends HttpServlet {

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
        ArrayList aList = new ArrayList();
        String errorMsg = "";
        Connection conn = null;
        
        String erp_doc = request.getParameter("erpdoc");
       
        String connectionURL="";
        try {
            DBConnection dbcon = new DBConnection();
            conn = dbcon.naafcoDBConnection();
            if (conn == null) {
                aList.add("Server Connection Failed"+connectionURL+"  "+ errorMsg);

            } else {
                Statement statement1 = conn.createStatement();
                Statement statement2 = conn.createStatement();
                String sql2 = " SELECT  distinct c_bpartner.value as bpCode,c_bpartner.name bpName,  \n" +
"                                    c_bpartner_location.phone AS phone1,c_order.dateordered,m_warehouse.name AS warehouse,  \n" +
"                                    c_bpartner.totalopenbalance,  \n" +
"                                    tsl.unitprice rate,\n" +
"                                   c_uom.uomsymbol,\n" +
"                                    m_product.name AS product,c_order.documentno,hr_job.value as des,  \n" +
"                                    c_order.datepromised as p_date,  \n" +
"                                    coalesce( (  SELECT SUM(grandtotal)FROM adempiere.c_order ordr LEFT JOIN adempiere.m_inout io ON(io.c_order_id = ordr.c_order_id)  \n" +
"                                    WHERE  \n" +
"        ordr.ad_client_id = c_order.ad_client_id  \n" +
"        AND ordr.c_bpartner_id = c_order.c_bpartner_id  \n" +
"        AND ordr.docstatus = 'CO'  \n" +
"        AND io.c_order_id IS NULL  \n" +
"        AND ordr.c_order_id != c_order.c_order_id  \n" +
"                                    ),0) AS undeliveredamt,  \n" +
"    (SELECT DISTINCT c_bpartner.name  \n" +
"    from     adempiere.ad_user  \n" +
"    LEFT JOIN adempiere.c_bpartner on (ad_user.c_bpartner_id=c_bpartner.c_bpartner_id)  \n" +
"    where ad_user.ad_user_id=c_order.salesrep_id  \n" +
"    ) as s_name,  \n" +
"    (  \n" +
"    SELECT  \n" +
"    DISTINCT c_bpartner_location.phone  \n" +
"    from     adempiere.ad_user  \n" +
"    left join adempiere.c_bpartner_location on (ad_user.c_bpartner_location_id=c_bpartner_location.c_bpartner_location_id)  \n" +
"    where ad_user.ad_user_id=c_order.salesrep_id  \n" +
"    ) as s_phone,c_order.c_order_id   \n" +
"                              ,(select (case when add1 is not null then \n" +
"(case when add2_add3 is not null then add1||','||add2_add3 else add1 end) else add2_add3  end)  \n" +
"||' '||(case when city_postal is not null then city_postal else ' '  end)  add_a  \n" +
"from (select (case when address1 is not null then address1 end) add1,  \n" +
"            (case when address2 is not null then (case when address3 is null then address2||','else address2||','||address3||','  end)  \n" +
"else (case when address3 is not null then address3||','  end) end) add2_add3,  \n" +
"(case when city is not null then (case when postal is null then city else city||','|| postal end)  \n" +
"                     else (case when cast(postal as VARCHAR(60)) is not null then cast(postal as VARCHAR(60))  end) end) city_postal,  \n" +
"                    (case when postal is not null then postal  end) postal1,c_bpartner_id  \n" +
"      from adempiere.c_location cl  \n" +
"                join adempiere.C_BPARTNER_LOCATION bpl on (cl.c_location_id=bpl.c_location_id)  \n" +
"                where c_order.c_bpartner_id=bpl.c_bpartner_id\n" +
"                FETCH FIRST 1 ROWS ONLY\n" +
"                ) a  \n" +
"             ) as bp_location \n" +
"             ,ad_org.name orgname \n" +
"  FROM  \n" +
"        adempiere.c_order  \n" +
"        JOIN adempiere.ad_org on (ad_org.ad_org_id = c_order.ad_org_id) \n" +
"        LEFT JOIN adempiere.t_salesorder ts on (ts.erp_docno = c_order.documentno) \n" +
"		LEFT JOIN adempiere.t_salesorderline tsl on (tsl.t_salesorder_id = ts.t_salesorder_id) \n" +
"        LEFT JOIN adempiere.ad_user on (c_order.createdby=ad_user.ad_user_id)  \n" +
"        LEFT JOIN adempiere.hr_employee  on (ad_user.c_bpartner_id=hr_employee.c_bpartner_id)  \n" +
"        LEFT JOIN adempiere.hr_job on (hr_employee.hr_job_id=hr_job.hr_job_id)  \n" +
"        LEFT JOIN adempiere.c_bpartner ON ( c_order.c_bpartner_id = c_bpartner.c_bpartner_id )  \n" +
"        LEFT JOIN adempiere.c_bpartner_location ON ( c_bpartner.c_bpartner_id = c_bpartner_location.c_bpartner_id )  \n" +
"        LEFT JOIN adempiere.m_product ON ( tsl.m_product_id = m_product.m_product_id )  \n" +
"        LEFT JOIN adempiere.c_uom ON ( m_product.c_uom_id = c_uom.c_uom_id )  \n" +
"        LEFT JOIN adempiere.m_warehouse ON ( c_order.m_warehouse_id = m_warehouse.m_warehouse_id )  \n" +
"        WHERE  c_order.documentNo ='"+erp_doc+"'  and C_Order.Issotrx='Y'";
                                   
                ResultSet rs = statement1.executeQuery(sql2); 
                
                while(rs.next()){
                    Vector line = new Vector();
                    String bp_code = rs.getString("bpCode");
                    String bp_name = rs.getString("bpName");
                    String phone1 = rs.getString("phone1");
                    String date_ordered  = rs.getString("dateordered");
                    String warehouse   = rs.getString("warehouse");
                    String total_openbalance = rs.getString("totalopenbalance");
                    String rate = rs.getString("rate");
                    String uomsymbol = rs.getString("uomsymbol");
                    String productName = rs.getString("product");
                    String documentNo  = rs.getString("documentno");
                    String des   = rs.getString("des");
                    String promised_date = rs.getString("p_date");
                    String undelivered_amt = rs.getString("undeliveredamt");
                    String s_name = rs.getString("s_name");
                    String s_phone = rs.getString("s_phone");
                    String c_order_id = rs.getString("c_order_id");
                    String org_name = rs.getString("orgname");
                    String bp_location = rs.getString("bp_location");

                    line.add(bp_code);
                    line.add(bp_name);
                    line.add(phone1);
                    line.add(date_ordered);
                    line.add(warehouse);
                    line.add(total_openbalance);
                    line.add(rate);
                    line.add(uomsymbol);
                    line.add(productName);
                    line.add(documentNo);
                    line.add(des);
                    line.add(promised_date);
                    line.add(undelivered_amt);
                    line.add(s_name);  
                    line.add(s_phone);
                    line.add(c_order_id);

                    String description = "", promisedAmt = "";

                    String query1 = "select Description,PromisedAmount from adempiere.T_SalesOrder where Erp_DocNo = '"+erp_doc+"'";

                    ResultSet rs1 = statement2.executeQuery(query1);
                    if(rs1.next()){
                        description = rs1.getString("Description");
                        promisedAmt = rs1.getString("PromisedAmount");
                    }

                    line.add(description);
                    line.add(promisedAmt);
                    line.add(org_name);
                    line.add(bp_location);

                    aList.add(line);    
                }
            }
        } catch (SQLException ex) {
            aList.add(ex.getMessage()+connectionURL);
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

}
