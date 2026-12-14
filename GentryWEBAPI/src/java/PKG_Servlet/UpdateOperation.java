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
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Base64;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 *
 * @author root
 */
@WebServlet(name = "UpdateOperation", urlPatterns = {"/UpdateOperation"})
public class UpdateOperation extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected String processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");

        ArrayList aList = new ArrayList();
        String errorMsg = " ";
        String type = request.getParameter("type");
        String result = "";
        Connection conn = null;
        
        try{
            DBConnection dbcon = new DBConnection();
            conn = dbcon.naafcoDBConnection();
            
            if (conn == null) {
                result = "Server Connection Failed";
            }else{
                if(type.equals("AddCustomer")){
                    int res=0;
                    
                    String mobileno = request.getParameter("mobileno");
                    String customername  =  request.getParameter("customername");
                    String customeraddress = request.getParameter("customeraddress");
                    String ownername  =  request.getParameter("ownername");
                    String selectedgreeting = request.getParameter("selectedgreeting");
                    String ad_user_id  =  request.getParameter("ad_user_id");
                    String C_SalesRegion_ID = request.getParameter("C_SalesRegion_ID");
                    String imagefile = request.getParameter("imagefile");
                    
                    byte[] inputData = Base64.getDecoder().decode(imagefile);
                    
                    PreparedStatement statement1;
                   
                    String addcustsql="insert into T_AppCustomer\n" +
                                  "(created, createdby, mobileno, customer_name, customer_address, owner_name,greeting,c_bp_group,sr_id, c_territory_id, shopimage)\n" +
                                  "VALUES(now(),'"+ad_user_id+"', '"+mobileno+"','"+customername+"','"+customeraddress+"','"+ownername+"','"+selectedgreeting+"','Dealers','"+ad_user_id+"','"+C_SalesRegion_ID+"' ,?)";
                    
                    statement1 = conn.prepareStatement(addcustsql);
                    
                    statement1.setBytes(1,inputData);
                    
                    res= statement1.executeUpdate();
                    statement1.close();
                    
                    if(res > 0){
                        result = "Inserted Successfully";
                    }else{
                        result = "Insertion Failed";
                    }
                }
               
               else if(type.equals("checkPassword")){
                    Statement statement1 = conn.createStatement();
                    //String sql_query = "select * from  adempiere.ad_user  where value = '" + n + "' AND app_password='" + p + "'";
                    String sql_query = "select * from  adempiere.ad_user  where name = '' AND password=''";
                    
                    ResultSet rs = statement1.executeQuery(sql_query);
                    if(rs.next()){
                        aList.add("Success");
                    }else{
                        aList.add("Password Did not Matched!??");
                    }
               }else if(type.equals("newPassword")){
                    Statement statement2 = conn.createStatement();
                    
                    //String update_password = "update adempiere.ad_user set app_password = '"+newPassword+"' where  value = '" + n + "' AND app_password='" + p + "'";
                    String update_password = "update adempiere.ad_user set password = '' where  name = '' AND password=''";
                    int resul = statement2.executeUpdate(update_password);
                    if(resul == 1){
                        aList.add("PasswordUpdated");
                    }else{
                        aList.add("PasswordUpdate Fail");
                    }
               }else if(type.equals("updateApproval")){
                   String user_id = request.getParameter("userID");
                   String isApproved = request.getParameter("isApproved");
                   String approval_msg  =  request.getParameter("msg");
                   String documentNumber  =  request.getParameter("docNo");
                   String supID=request.getParameter("supID");
                   
                   Statement statement = conn.createStatement();
                   
                   String update_approval = "update adempiere.T_SalesOrder set forwardprocessed = 'N',approverID = '"+ user_id+"',isApproved = '"+isApproved+"',msg = '"+approval_msg+"', ForwardTo_ID = '"+supID+"' where DocumentNo = '"+documentNumber+"' "; //editted by anika (14-08-2022)
                   
                   int resut = statement.executeUpdate(update_approval);
                   if(resut == 1){
                        aList.add("ApprovalUpdated");
                    }else{
                        aList.add("ApprovalUpdate Fail");
                    }
                   
               }
              
    
            }
       }catch(SQLException ex){
           aList.add(ex.getMessage());
       }finally{
            try{
                conn.close();
            }catch(SQLException ex){
               aList.add(ex.getMessage());
            }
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
        response.getWriter().write(result);       
    }

    /**
     * 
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

}
