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
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.Base64;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 *
 * @author root
 */
@WebServlet(name = "AddCustomer", urlPatterns = {"/AddCustomer"})
public class AddCustomer extends HttpServlet {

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
            throws ServletException, IOException, JSONException {
        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();
        
        String status = "error", message = "Unknown error";
        Connection conn = null;
        
        ArrayList aList = new ArrayList();

        String result = "";
        
        try{
            
            StringBuilder sb = new StringBuilder();
            BufferedReader reader = request.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            
            JSONObject jsonData = new JSONObject(sb.toString());
            
            String type = jsonData.optString("type");
            
            if ("AddCustomer".equals(type)) {
                String mobileno = jsonData.optString("mobileno");
                String customername = jsonData.optString("customername");
                String customeraddress = jsonData.optString("customeraddress");
                String ownername = jsonData.optString("ownername");
                String selectedgreeting = jsonData.optString("selectedgreeting");
                int ad_user_id = jsonData.optInt("ad_user_id");
                int C_SalesRegion_ID = jsonData.optInt("C_SalesRegion_ID");
                String imagefile = jsonData.optString("imagefile");

                byte[] inputData = Base64.getDecoder().decode(imagefile);
                
                DBConnection dbcon = new DBConnection();
                conn = dbcon.naafcoDBConnection();

                if (conn == null) {
                    message = "Server Connection Failed";
                } else {
                    String addcustsql="insert into T_AppCustomer\n" +
                                  "(created, createdby, mobileno, customer_name, customer_address, owner_name,greeting,c_bp_group,sr_id, c_territory_id, shopimage)\n" +
                                  "VALUES(now(),'"+ad_user_id+"', '"+mobileno+"','"+customername+"','"+customeraddress+"','"+ownername+"','"+selectedgreeting+"','Dealers','"+ad_user_id+"','"+C_SalesRegion_ID+"' ,?)";
                    
                    PreparedStatement statement1 = conn.prepareStatement(addcustsql);
                    
                    statement1.setBytes(1,inputData);
                    int res= statement1.executeUpdate();
                    statement1.close();
                    
                    if(res > 0){
                        result = "Inserted Successfully";
                    }else{
                        result = "Insertion Failed";
                    }
                }
            }
        } catch(SQLException ex){
           aList.add(ex.getMessage());
           
           result = ex.toString();
        }finally{
            try{
                conn.close();
            }catch(SQLException ex){
               aList.add(ex.getMessage());
               result = ex.toString();
               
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
       
        String result="";
        try {
            result = processRequest(request, response);
        } catch (JSONException ex) {
            Logger.getLogger(AddCustomer.class.getName()).log(Level.SEVERE, null, ex);
        }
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
        
        String result="";
        try {
            result = processRequest(request, response);
        } catch (JSONException ex) {
            Logger.getLogger(AddCustomer.class.getName()).log(Level.SEVERE, null, ex);
        }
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
