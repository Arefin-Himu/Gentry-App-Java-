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
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 *
 * @author root
 */
@WebServlet(name = "Insert", urlPatterns = {"/Insert"})
public class Insert extends HttpServlet {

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
        String result = "";
        try {
            ArrayList aList = new ArrayList();
            String header = request.getParameter("header");

            if (header.equals("newchemist")) {
                String chemistName = request.getParameter("chemistName");
                String shopAddress = request.getParameter("shopAddress");
                String tradeLicenseNo = request.getParameter("tradeLicenseNo");
                String drugLicenseNo = request.getParameter("drugLicenseNo");
                String contactPerson = request.getParameter("contactPerson");
                String mobile = request.getParameter("mobile");
                String email = request.getParameter("email");
                String nearbyHospital = request.getParameter("nearbyHospital");
                String estimatedDailySales = request.getParameter("estimatedDailySales");
                String ownerName = request.getParameter("ownerName");
                String ownerAddress = request.getParameter("ownerAddress");
                String userID = request.getParameter("userID");

                result = insertChemistProposal(chemistName, shopAddress, tradeLicenseNo, drugLicenseNo, contactPerson, mobile, email, nearbyHospital, estimatedDailySales, ownerName, ownerAddress, userID);

            } else if (header.equals("newdoctor")) {

                ArrayList<String> stringList = new ArrayList();
                stringList.add(request.getParameter("Name"));
                stringList.add(request.getParameter("qualification"));
                stringList.add(request.getParameter("institution"));
                stringList.add(request.getParameter("specialisation"));
                stringList.add(request.getParameter("designation"));
                stringList.add(request.getParameter("Phone"));
                stringList.add(request.getParameter("EMail"));
                stringList.add(request.getParameter("mailingAddress"));
                stringList.add(request.getParameter("DOB"));
                stringList.add(request.getParameter("homeDistrict"));
                stringList.add(request.getParameter("spouseName"));
                stringList.add(request.getParameter("marriageDay"));
                stringList.add(request.getParameter("likings"));
                stringList.add(request.getParameter("dislikings"));
                stringList.add(request.getParameter("chamberAddress"));
                stringList.add(request.getParameter("practicingDay"));
                stringList.add(request.getParameter("MobileNumber"));
                stringList.add(request.getParameter("visitingHour"));
                stringList.add(request.getParameter("visitingTimeMPO"));
                stringList.add(request.getParameter("avgPatientNo_day"));
                stringList.add(request.getParameter("call_month"));
                stringList.add(request.getParameter("dr_status"));
                stringList.add(request.getParameter("productname"));
                stringList.add(request.getParameter("userID"));

                result = insertDrInfo(stringList);

            } else if (header.equals("dcr")) {

                String drORchemistCode = request.getParameter("drORchemistCode");
                String promotools = request.getParameter("promotools");
                String workStation = request.getParameter("workStation");
                String userID = request.getParameter("userID");

                result = insertintoServerDCR(drORchemistCode, promotools, workStation, userID);

            } else if (header.equals("salesregion")) {
                String userID = request.getParameter("userID");
                result = getSalesRegionName(userID);

            } else if (header.equals("prescription")) {

                String dr_code = request.getParameter("dr_code");
                String products = request.getParameter("products");
                String image_name = request.getParameter("image_name");
                String userID = request.getParameter("userID");

                result = insertintoServerPrescription(dr_code, products, image_name, userID);
            }

        } catch (Exception e) {
            result = e.getMessage();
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
        response.getWriter().write(result);    }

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

    public String insertChemistProposal(String chemistName, String shopAddress, String tradeLicenseNo, String drugLicenseNo,
            String contactPerson, String mobile, String email, String nearbyHospital, String estimatedDailySales, String ownerName, String ownerAddress, String userID) {

        Connection conn = null;

        int result = 0;
        String res = "";
        try {

            DBConnection dbcon = new DBConnection();
            conn = dbcon.naafcoDBConnection();
            if (conn == null) {

                res = "Server Connection Failed";
                return res;
            }

            Statement statement1 = conn.createStatement();

            String sql = "Insert into adempiere.T_ChemistInfo(ad_client_id,ad_org_id,created,createdby,updated,updatedby,"
                    + "shopName,shopAddress,tradeLicenseNo,drugLicenseNo,MobileNumber,contactPerson,EMail,"
                    + "nearbyHospital,estimatedSales,ownerName,ownerAddress,userid)"
                    + "Values(1000000,1000000,now(),1000000,now(),1000000,'" + chemistName + "','" + shopAddress + "','" + tradeLicenseNo + "','" + drugLicenseNo + "','" + mobile + "',"
                    + "'" + contactPerson + "','" + email + "','" + nearbyHospital + "','" + estimatedDailySales + "'"
                    + ",'" + ownerName + "','" + ownerAddress + "','" + userID + "')";

            result = statement1.executeUpdate(sql);

            if (result > 0) {
                res = "Success";
            }

            conn.close();

        } catch (SQLException e) {

            res = e.getMessage();
            return res;
        } catch (NullPointerException e) {

            res = e.getMessage();
            return res;
        }
        return res;

    }

    public String insertDrInfo(ArrayList<String> stringList) {

        Connection conn = null;

        int result = 0;
        String res = "";
        try {

            // Toast.makeText(getApplicationContext(), "Processing ......", Toast.LENGTH_SHORT).show();
            DBConnection dbcon = new DBConnection();
            conn = dbcon.naafcoDBConnection();
            if (conn == null) {

                res = "Server Connection Failed";
                return res;
            }
            Statement statement1 = conn.createStatement();

            //String userID=mDatabaseHelper.getUserIDFromEmployee();
            String sql = "Insert into adempiere.T_DoctorInfo(ad_client_id,ad_org_id,created,createdby,updated,updatedby,"
                    + "Name,qualification,institution,specialisation,designation,Phone,EMail,"
                    + "mailingAddress,DOB,homeDistrict,spouseName,marriageDay,likings,dislikings,chamberAddress,practicingDay,"
                    + "MobileNumber,visitingHour,visitingTimeMPO,avgPatientNo_day,call_month,dr_status,productname,userid)"
                    + " Values(1000000,1000000,now(),1000000,now(),1000000,'" + stringList.get(0) + "','" + stringList.get(1) + "','" + stringList.get(2) + "','" + stringList.get(3) + "','" + stringList.get(4) + "',"
                    + "'" + stringList.get(5) + "','" + stringList.get(6) + "','" + stringList.get(7) + "','" + stringList.get(8) + "'"
                    + ",'" + stringList.get(9) + "','" + stringList.get(10) + "','" + stringList.get(11) + "','" + stringList.get(12) + "'"
                    + ",'" + stringList.get(13) + "','" + stringList.get(14) + "','" + stringList.get(15) + "','" + stringList.get(16) + "'"
                    + ",'" + stringList.get(17) + "','" + stringList.get(18) + "','" + stringList.get(19) + "','" + stringList.get(20) + "','" + stringList.get(21) + "','" + stringList.get(22) + "','" + stringList.get(23) + "')";

            result = statement1.executeUpdate(sql);

            if (result > 0) {
                res = "Success";
            }

            conn.close();

        } catch (SQLException e) {
            //Toast.makeText(getApplicationContext(),""+ e.getMessage(),Toast.LENGTH_LONG).show();
            res = e.getMessage();
            return res;
        } catch (NullPointerException e) {
            res = e.getMessage();
            return res;
        }
        return res;

    }

    public String insertintoServerDCR(String drORchemistCode, String promotools, String workStation, String userID) {

        Connection conn = null;

        int result = 0;
        String res = "";
        try {

            DBConnection dbcon = new DBConnection();
            conn = dbcon.naafcoDBConnection();
            if (conn == null) {

                res = "Server Connection Failed";
                return res;
            }
            Statement statement1 = conn.createStatement();

            //String userID=mDatabaseHelper.getUserIDFromEmployee();
            String sql = "Insert into adempiere.t_dcr(ad_client_id,ad_org_id,created,createdby,updated,updatedby,"
                    + "dr_name,promo_tools,workstation,userid)"
                    + "Values(1000000,1000000,now(),1000000,now(),1000000,'" + drORchemistCode + "','" + promotools + "','" + workStation + "','" + userID + "')";

            result = statement1.executeUpdate(sql);

            if (result > 0) {
                res = "Success";
            }

            conn.close();

        } catch (SQLException e) {
            res = e.getMessage();
            return res;
        } catch (NullPointerException e) {
            res = e.getMessage();
            return res;
        }
        return res;

    }

    public String getSalesRegionName(String userid) {

        String result = "";
        ResultSet rs = null;
        Connection conn = null;
        try {

            DBConnection dbcon = new DBConnection();
            conn = dbcon.naafcoDBConnection();
            if (conn == null) {

                result = "Server Connection Failed";
                return result;
            }
            Statement statement1 = conn.createStatement();

            String sql = "Select (Select value||'_'||name as name from adempiere.C_SalesRegion where C_SalesRegion_ID=max(ss.C_SalesRegion_ID)) from adempiere.T_SupervisorAssignment ss "
                    + "where ss.C_BPartner_ID = (Select max(c_bpartner_id) from adempiere.AD_User where name='" + userid + "') "
                    + "and ss.datestart = (Select max(datestart) from adempiere.T_SupervisorAssignment "
                    + "where C_Bpartner_ID=(Select  max(c_bpartner_id) from adempiere.AD_User where name='" + userid + "') and datestart <=now()) "
                    + "and (ss.datefinish is null or ss.datefinish >= now())";

            rs = statement1.executeQuery(sql);

            if (rs.next()) {
                result = rs.getString("name");
            }

            //Toast.makeText(getApplicationContext(),"Data Send Successfully" ,Toast.LENGTH_LONG).show();
        } catch (SQLException e) {
            result = e.getMessage();
        } catch (NullPointerException e) {
            result = e.getMessage();
        }
        return result;

    }

    public String insertintoServerPrescription(String dr_code, String products, String image_name, String userID) {

        Connection conn = null;
        int result = 0;
        String res = "";
        try {

            DBConnection dbcon = new DBConnection();
            conn = dbcon.naafcoDBConnection();
            if (conn == null) {

                res = "Server Connection Failed";
                return res;
            }
            Statement statement1 = conn.createStatement();

            String sql = "Insert into adempiere.t_prescription (ad_client_id,ad_org_id,created,createdby,updated,updatedby,"
                    + "dr_name,productname,image_name,userid)"
                    + "Values(1000000,1000000,now(),1000000,now(),1000000,'" + dr_code + "','" + products + "','" + image_name + "','" + userID + "')";

            result = statement1.executeUpdate(sql);
            if (result > 0) {
                res = "Success";
            }

            conn.close();

        } catch (SQLException e) {
            res = e.getMessage();
        } catch (NullPointerException e) {
            res = e.getMessage();
        }
        return res;

    }

}
