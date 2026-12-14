/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package PKG_Servlet;

import PKG_DBConnection.DBConnection;
import com.google.gson.Gson;
import java.io.IOException;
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
@WebServlet(name = "Login", urlPatterns = {"/Login"})
public class Login extends HttpServlet {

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
        int ad_user_id = 0;
        String errorMsg = "";
        Connection conn = null;
        
        String n = request.getParameter("name");
        String p = request.getParameter("pass");

        String connectionURL="";

        try {
           
            DBConnection dbcon = new DBConnection();
            conn = dbcon.naafcoDBConnection();
            if (conn == null) {

                aList.add("Server Connection Failed"+connectionURL+"  "+ errorMsg);

            } else {
                Statement statement1 = conn.createStatement();
                Statement statement2 = conn.createStatement();
                Statement statement3 = conn.createStatement();
               
                String sql_query = "select * from  ad_user  where isactive='Y' and value = '" + n + "' AND password='" + p + "'";
                                
                ResultSet rs = statement1.executeQuery(sql_query);
                                                
                if (rs.next()) {
                                   
                    ad_user_id = rs.getInt("ad_user_id");
                    int ad_org_id = rs.getInt("ad_org_id");
                    
                    int user_id_int=ad_user_id;
                    
                    String prev_sql_query2 = "SELECT au.ad_user_id, au.value userid, cb.name employeename, au.password pass, ao.name orgname, ao.ad_org_id org_id, cb.c_bpartner_id,replace(cl.address1,',','-') address1, au.ad_client_id,\n" +
                                        "(select hj.name from hr_employee he \n" +
                                        "join hr_job hj on (hj.hr_job_id  = he.hr_job_id )\n" +
                                        "where he.c_bpartner_id = cb.c_bpartner_id) designation\n" +
                                        ",(select name from c_period where (now()::date between startdate and enddate) and ad_client_id = 1000001) period,\n" +
                                        "(select cs.c_salesregion_id from t_supervisorassignment ts \n" +
                                        "	join c_salesregion cs on (cs.c_salesregion_id = ts.c_salesregion_id)\n" +
                                        "       where ts.c_bpartner_id =cb.c_bpartner_id\n" +
                                        "       and (ts.datefinish is null or ts.datefinish >= now()) \n" +
                                        "       and ts.ad_org_id = "+ad_org_id+" order by levelno limit 1) c_salesregion_id\n" +
                                        "FROM adempiere.ad_user au\n" +
                                        "join adempiere.ad_org ao on (ao.ad_org_id = au.ad_org_id)\n" +
                                        "join adempiere.c_bpartner cb on (cb.c_bpartner_id = au.c_bpartner_id)\n" +
                                        "join adempiere.c_bpartner_location cbl on (cbl.c_bpartner_id = cb.c_bpartner_id)\n" +
                                        "left join adempiere.c_location cl on (cl.c_location_id = cbl.c_location_id)\n" +
                                        "WHERE  au.ad_user_id = "+user_id_int+"";
                    
                    String sql_query2 = "SELECT au.ad_user_id, au.value userid, cb.name employeename, au.password pass, ao.name orgname, ao.ad_org_id org_id, cb.c_bpartner_id,replace(cl.address1,',','-') address1, au.ad_client_id,\n" +
                                        "(select hj.name from hr_employee he \n" +
                                        "join hr_job hj on (hj.hr_job_id  = he.hr_job_id )\n" +
                                        "where he.c_bpartner_id = cb.c_bpartner_id) designation\n" +
                                        ",(select name from c_period where (now()::date between startdate and enddate) and ad_client_id = 1000001) period,\n" +
                                        "(select cs.c_salesregion_id \n" +
                                        "	from c_salesregion cs where (cs.c_salesregion_id = ts.c_salesregion_id)\n" +
                                        "	order by levelno limit 1) c_salesregion_id\n" +
                                        "FROM adempiere.ad_user au\n" +
                                        "join adempiere.ad_org ao on (ao.ad_org_id = au.ad_org_id)\n" +
                                        "join adempiere.c_bpartner cb on (cb.c_bpartner_id = au.c_bpartner_id)\n" +
                                        "join adempiere.c_bpartner_location cbl on (cbl.c_bpartner_id = cb.c_bpartner_id)\n" +
                                        "left join adempiere.c_location cl on (cl.c_location_id = cbl.c_location_id)\n" +
                                        "join t_supervisorassignment ts on (ts.c_bpartner_id =cb.c_bpartner_id)\n" +
                                        "WHERE  au.ad_user_id = "+user_id_int+" and (ts.datefinish is null or ts.datefinish >= now()) \n" +
                                        "	and ts.ad_org_id = "+ad_org_id+" ";
                    
                    ResultSet rs1 = statement2.executeQuery(sql_query2);
                    if(rs1.next()){
                        String c_bpartner_id = rs.getString("c_bpartner_id");
                        
                        String sql_query3 = "Select distinct tr.C_SalesRegion_ID,tr.terrName terrName, ar.area area, rgr.region region, rgr.m_warehouse_id  \n" +
",(select name from m_warehouse mw where mw.m_warehouse_id = rgr.m_warehouse_id ) warehousename\n" +
"from \n" +
"(Select distinct cs.C_BPartner_ID as terrBP_ID,rg.name as terrName,\n" +
" rg.value as terrCode,bp.value||'-'||bp.name as terrOfficer,\n" +
" srgm.C_SalesRegion_Parent_ID,rg.C_SalesRegion_ID as C_SalesRegion_ID ,bp.value as terrEmpID    \n" +
" from    C_SalesRegion rg \n" +
"left join T_SupervisorAssignment cs on (rg.C_SalesRegion_ID=cs.C_SalesRegion_ID and cs.datestart = (Select max(datestart) from T_SupervisorAssignment where C_SalesRegion_ID=rg.C_SalesRegion_ID and datestart <=now()) \n" +
"and (cs.datefinish is null or cs.datefinish >= now())) \n" +
" left join C_BPartner bp on (bp.C_BPartner_ID=cs.C_BPartner_ID) \n" +
" left join T_SalesRegionMapping srgm on (srgm.C_SalesRegion_ID=rg.C_SalesRegion_ID and srgm.datestart=(Select max(datestart) from T_SalesRegionMapping where C_SalesRegion_ID=rg.C_SalesRegion_ID and datestart <= now())) \n" +
" left join C_SalesRegion prg on (prg.C_SalesRegion_ID=srgm.C_SalesRegion_Parent_ID) \n" +
" left join T_SalesRegionMapping srgm1 on (srgm1.C_SalesRegion_ID=prg.C_SalesRegion_ID and srgm1.datestart=(Select max(datestart) from T_SalesRegionMapping where C_SalesRegion_ID=prg.C_SalesRegion_ID and datestart <= now()))     \n" +
" where rg.levelno=5 and rg.AD_Org_ID=  1000001     and  bp.c_bpartner_id  = '"+c_bpartner_id+"'\n" +
" order by terrName ) tr     \n" +
"left join    \n" +
"(Select distinct cs.C_BPartner_ID as areaBP_ID, rg.name as area,rg.value as areaCode,bp.value||'-'||bp.name as areaOff,srgm.C_SalesRegion_Parent_ID,rg.C_SalesRegion_ID,bp.value as areaEmpID \n" +
"from    C_SalesRegion rg \n" +
" left join T_SupervisorAssignment cs on (rg.C_SalesRegion_ID=cs.C_SalesRegion_ID and cs.datestart = (Select max(datestart) from T_SupervisorAssignment where C_SalesRegion_ID=rg.C_SalesRegion_ID and datestart <= now()) \n" +
" and (cs.datefinish is null or cs.datefinish >= now())) \n" +
" left join C_BPartner bp on (bp.C_BPartner_ID=cs.C_BPartner_ID) \n" +
" left join T_SalesRegionMapping srgm on (srgm.C_SalesRegion_ID=rg.C_SalesRegion_ID and srgm.datestart=(Select max(datestart) from T_SalesRegionMapping where C_SalesRegion_ID=rg.C_SalesRegion_ID and datestart <= now())) \n" +
"left join C_SalesRegion prg on (prg.C_SalesRegion_ID=srgm.C_SalesRegion_Parent_ID) \n" +
"left join T_SalesRegionMapping srgm1 on (srgm1.C_SalesRegion_ID=prg.C_SalesRegion_ID and srgm1.datestart=(Select max(datestart) from T_SalesRegionMapping where C_SalesRegion_ID=prg.C_SalesRegion_ID and datestart <= now()))      \n" +
"where rg.levelno=4 and rg.AD_Org_ID=  1000001      \n" +
"order by area)ar on (tr.C_SalesRegion_Parent_ID=ar.C_SalesRegion_ID)    \n" +
" left join    \n" +
" (Select distinct cs.C_BPartner_ID as regionBP_ID,rg.name as region,rg.value as regionCode,bp.value||'-'||bp.name as regionOff,srgm.C_SalesRegion_Parent_ID \n" +
" ,rg.C_SalesRegion_ID,bp.value as regionEmpID  \n" +
"  ,(Select cst.m_warehouse_id\n" +
"		from T_WH_SRAssignment cst\n" +
"		where cst.C_salesRegion_ID=rg.c_salesregion_id\n" +
"		and cst.datestart=(Select max(datestart) from T_WH_SRAssignment cs where cs.C_SalesRegion_ID=cst.C_SalesRegion_ID and datestart <=now())\n" +
" 		and (datefinish is null or datefinish >= now())) as m_warehouse_id\n" +
" 		from    C_SalesRegion rg \n" +
" left join T_SupervisorAssignment cs on (rg.C_SalesRegion_ID=cs.C_SalesRegion_ID and cs.datestart = (Select max(datestart) from T_SupervisorAssignment where C_SalesRegion_ID=rg.C_SalesRegion_ID and datestart <= now()) \n" +
" and (cs.datefinish is null or cs.datefinish >= now())) \n" +
" left join C_BPartner bp on (bp.C_BPartner_ID=cs.C_BPartner_ID) \n" +
" left join T_SalesRegionMapping srgm on (srgm.C_SalesRegion_ID=rg.C_SalesRegion_ID and srgm.datestart=(Select max(datestart) from T_SalesRegionMapping where C_SalesRegion_ID=rg.C_SalesRegion_ID and datestart <= now())) \n" +
" left join C_SalesRegion prg on (prg.C_SalesRegion_ID=srgm.C_SalesRegion_Parent_ID) \n" +
" left join T_SalesRegionMapping srgm1 on (srgm1.C_SalesRegion_ID=prg.C_SalesRegion_ID and srgm1.datestart=(Select max(datestart) from T_SalesRegionMapping where C_SalesRegion_ID=prg.C_SalesRegion_ID and datestart <= now()))      \n" +
" where rg.levelno=3 and rg.AD_Org_ID=  1000001         \n" +
" order by region      )rgr on (ar.C_SalesRegion_Parent_ID=rgr.C_SalesRegion_ID) " ;
                        
                        ResultSet rs2 = statement3.executeQuery(sql_query3);
                        
                        if(rs2.next()){
                        
                            Vector line = new Vector();

                            line.add(rs.getInt("ad_user_id"));
                            line.add(rs1.getString("userid"));
                            line.add(rs1.getString("employeename")); 
                            line.add(rs1.getString("pass"));
                            line.add(rs1.getString("orgname"));
                            line.add(ad_org_id); 
                            line.add(rs1.getString("c_bpartner_id"));     
                            line.add(rs1.getString("address1"));
                            line.add(rs1.getString("ad_client_id"));
                            line.add(rs2.getString("m_warehouse_id"));
                            line.add(rs1.getString("designation"));
                            line.add(rs2.getString("terrName"));
                            line.add(rs2.getString("area"));
                            line.add(rs2.getString("region"));
                            line.add(rs1.getString("period"));
                            line.add(rs1.getString("C_SalesRegion_ID"));
                            
                            aList.add(line);  
                        }                                         
                    }else {
                        aList.add("This user has no partner code.");
                    }
                }else {
                    aList.add("Employee ID or Password Did not Match!??");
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
