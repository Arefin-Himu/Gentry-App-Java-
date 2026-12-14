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
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.sql.Connection;
import java.sql.*;
import java.util.Vector;

/**
 *
 * @author root
 */
@WebServlet(name = "SalesStatusSync", urlPatterns = {"/SalesStatusSync"})
public class SalesStatusSync extends HttpServlet {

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
        //PrintWriter out = response.getWriter();
        ArrayList salesList = new ArrayList();
        // get the parameter from android app
        
        String partnerId = request.getParameter("partner_id");
        String levelNo = request.getParameter("levelno");
        String periodId = "";
        
        ResultSet rs = null,rs1 = null;
        try {
            DBConnection dbconn = new DBConnection();
            Connection conn = dbconn.naafcoDBConnection();
            if(conn == null){
                salesList.add("Server connection Failed");
                
            }else{
                Statement statement = conn.createStatement();
                Statement statement1 = conn.createStatement();
                
//                String sql_query = "Select distinct rg.name as terrName,rg.value as terrCode,bp.value as terroffval,bp.name as terrOfficer,srgm.C_SalesRegion_Parent_ID,rg.C_SalesRegion_ID\n" +
//                                    
//                                    "\n" +
//                                    "from     C_SalesRegion rg\n" +
//                                    "    left join T_SupervisorAssignment cs on (rg.C_SalesRegion_ID=cs.C_SalesRegion_ID and cs.datestart = (Select max(datestart) from T_SupervisorAssignment where C_SalesRegion_ID=rg.C_SalesRegion_ID and datestart <= now()\n" +
//                                    "    ) and (cs.datefinish is null or cs.datefinish >= now()))\n" +
//                                    "    left join C_BPartner bp on (bp.C_BPartner_ID=cs.C_BPartner_ID)\n" +
//                                //    "    left join HR_Employee emp on (bp.C_BPartner_ID=emp.C_BPartner_ID)\n" +
//                                //    "    left join HR_Job desig on (emp.HR_Job_ID=desig.HR_Job_ID)\n" +
//                                    "\n" +
//                                    "    left join T_SalesRegionMapping srgm on (srgm.C_SalesRegion_ID=rg.C_SalesRegion_ID and srgm.datestart=(Select max(datestart) from T_SalesRegionMapping where C_SalesRegion_ID=rg.C_SalesRegion_ID and datestart <= now()\n" +
//                                    "))\n" +
//                                    "    left join C_SalesRegion prg on (prg.C_SalesRegion_ID=srgm.C_SalesRegion_Parent_ID)\n" +
//                                    "    left join T_SalesRegionMapping srgm1 on (srgm1.C_SalesRegion_ID=prg.C_SalesRegion_ID and srgm1.datestart=(Select max(datestart) from T_SalesRegionMapping where C_SalesRegion_ID=prg.C_SalesRegion_ID and datestart <= now()\n" +
//                                    "))\n" +
//                                    "\n" +
//                                    "where     rg.levelno='"+levelNo+"' and rg.AD_Org_ID=1000000 and cs.C_BPartner_ID='"+partnerId+"'\n" +
//                                    "order by terrName";

                String sql_query = " select c_period_id from c_period where (now()::date between startdate::date and enddate::date) and ad_client_id = 1000000"; 
                        
                rs = statement.executeQuery(sql_query);
                while(rs.next()){
                    periodId = rs.getString("c_period_id");
                   // System.out.println(periodId);
                   
                }
                
                String sql_query1 = "select  terrOfficer as bpartner,terrName as terr,terrCode as ter_code,terroffval as empCode,region,area,areaOff,regionoff,tp,targetProdTP\n" +
                                    "    ,case when (coalesce(targetProdTP,0)) > 0 then ((coalesce(tp,0))/(coalesce(targetProdTP,0)))*100 else 0 end as achv_percent\n" +
                                    "    ,case when coalesce(ptp,0)<>0 then ((coalesce(tp,0)-coalesce(ptp,0))/coalesce(ptp,0))*100 else 0 end as growth\n" +
                                    "    ,(Select name from ad_org where ad_org_id=1000000) as org\n" +
                                    "    ,(Select name from c_period where c_period_id='"+periodId+"') as period\n" +
                                    "    ,(SELECT address1\n" +
                                    "        FROM AD_OrgInfo oi\n" +
                                    "        JOIN c_location cl ON oi.c_location_id = cl.c_location_id\n" +
                                    "        Where oi.ad_org_id=1000000\n" +
                                    "        limit 1\n" +
                                    "     ) :: text AS address\n" +
                                    "\n" +
                                    "\n" +
                                    "From\n" +
                                    "(\n" +
                                    "select     case when target.terr_id is null then sales.terr_id else target.terr_id end as terr_id\n" +
                                    "    ,coalesce(targerqty,0) targerqty,coalesce(targetProdTP,0) targetProdTP\n" +
                                    "    ,coalesce(tp,0) as tp,coalesce(ptp,0) as ptp,coalesce(qtyinvoiced,0) as qtyinvoiced\n" +
                                    "from\n" +
                                    "(Select terr_id,sum(targerqty) targerqty,sum(targerqty*prodPrice) as targetProdTP\n" +
                                    "\n" +
                                    "From(\n" +
                                    "\n" +
                                    "Select rg.c_salesregion_id as terr_id\n" +
                                    "    ,mp.M_Product_ID,mp.value||'-'||mp.name as product\n" +
                                    "    ,(case     when periodno = 1 then stl.target1 when periodno = 2 then stl.target2\n" +
                                    "        when periodno = 3 then stl.target3 when periodno = 4 then stl.target4\n" +
                                    "        when periodno = 5 then stl.target5 when periodno = 6 then stl.target6\n" +
                                    "        when periodno = 7 then stl.target7 when periodno = 8 then stl.target8\n" +
                                    "        when periodno = 9 then stl.target9 when periodno = 10 then stl.target10\n" +
                                    "        when periodno = 11 then stl.target11 when periodno = 12 then stl.target12\n" +
                                    "      end) as targerqty\n" +
                                    "    ,st.c_year_id,yr.fiscalyear,rg.levelno\n" +
                                    "    ,p.C_Period_ID,st.C_SalesRegion_ID\n" +
                                    "    ,(    SELECT   pr.pricelist as pricelist\n" +
                                    "        FROM     M_ProductPrice pr\n" +
                                    "            Join M_PriceList_Version plv on (plv.M_PriceList_Version_ID=pr.M_PriceList_Version_ID)\n" +
                                    "\n" +
                                    "        WHERE     pr.M_Product_ID=mp.M_Product_ID\n" +
                                    "            and plv.isActive='Y' and M_PriceList_ID=(Select M_Pricelist_ID from M_Pricelist where isSoPricelist='Y' and isActive='Y'\n" +
                                    "            and AD_Org_ID = 1000000 limit 1)\n" +
                                    "\n" +
                                    "     limit 1 ) as prodPrice\n" +
                                    "\n" +
                                    "\n" +
                                    "from     T_salestarget st\n" +
                                    "    join t_salestargetline stl on (stl.t_salestarget_id = st.t_salestarget_id)\n" +
                                    "    join m_product mp on (mp.m_product_id = stl.m_product_id)\n" +
                                    "    join C_SalesRegion rg on (rg.C_SalesRegion_ID=st.C_SalesRegion_ID)\n" +
                                    "    left join c_year yr on (st.c_year_id = yr.c_year_id)\n" +
                                    "    join c_period p on(yr.c_year_id=p.c_year_id)\n" +
                                    "    join ad_org o on (o.ad_org_id = st.ad_org_id)\n" +
                                    "\n" +
                                    "\n" +
                                    "where     rg.levelno=5\n" +
                                    "    and (case when periodno = 1 then stl.target1 when periodno = 2 then stl.target2\n" +
                                    "            when periodno = 3 then stl.target3 when periodno = 4 then stl.target4\n" +
                                    "            when periodno = 5 then stl.target5 when periodno = 6 then stl.target6\n" +
                                    "            when periodno = 7 then stl.target7 when periodno = 8 then stl.target8\n" +
                                    "            when periodno = 9 then stl.target9 when periodno = 10 then stl.target10\n" +
                                    "            when periodno = 11 then stl.target11 when periodno = 12 then stl.target12\n" +
                                    "      end)>=0\n" +
                                    "    and (o.ad_org_id = 1000000 or 1000000 is null)\n" +
                                    "    and p.C_Period_ID='"+periodId+"'\n" +
                                    "\n" +
                                    "order by terr_id\n" +
                                    ") aa\n" +
                                    "group by terr_id\n" +
                                    ") as target\n" +
                                    "full join\n" +
                                    "(\n" +
                                    "select  sum(coalesce(tp,0)) as tp,sum(ptp) as ptp,sum(coalesce(ff.qtyinvoiced,0)) as qtyinvoiced\n" +
                                    "    ,(\n" +
                                    "    Select sa.C_SalesRegion_ID from T_SupervisorAssignment sa\n" +
                                    "    where    sa.C_BPartner_ID = ff.bp_id\n" +
                                    "    and sa.datestart = (Select max(datestart) from T_SupervisorAssignment where C_Bpartner_ID=ff.bp_id\n" +
                                    "    and datestart <= (Select endDate from C_Period where C_Period_ID='"+periodId+"')\n" +
                                    "    ) and (sa.datefinish is null or sa.datefinish >= (Select endDate from C_Period where C_Period_ID='"+periodId+"'))\n" +
                                    "    limit 1) as terr_id\n" +
                                    "from(\n" +
                                    "\n" +
                                    "select  cs.c_bpartner_id as bp_id\n" +
                                    "    ,sum(case when i.dateinvoiced between (Select startDate from C_Period where C_Period_ID='"+periodId+"') and (Select endDate from C_Period where C_Period_ID='"+periodId+"')\n" +
                                    "     then (case when charat(dt.docbasetype::character varying, 3)::text != 'C'::text then linenetamt else linenetamt*(-1) end) else 0 end) as tp\n" +
                                    "\n" +
                                    "    ,sum(case when i.dateinvoiced between (Select date_trunc('MONTH', startDate)- INTERVAL '1 MONTH' from C_Period where C_Period_ID='"+periodId+"')\n" +
                                    "    and (Select date_trunc('MONTH', startDate)- INTERVAL '1 Day' from C_Period where C_Period_ID='"+periodId+"')\n" +
                                    "    then (case when charat(dt.docbasetype::character varying, 3)::text != 'C'::text then linenetamt else linenetamt*(-1) end) else 0 end) as ptp\n" +
                                    "\n" +
                                    "    ,sum(case when i.dateinvoiced between (Select startDate from C_Period where C_Period_ID='"+periodId+"') and (Select endDate from C_Period where C_Period_ID='"+periodId+"')\n" +
                                    "     then (case when charat(dt.docbasetype::character varying, 3)::text != 'C'::text then qtyinvoiced else qtyinvoiced*(-1) end) else 0 end) as qtyinvoiced\n" +
                                    "\n" +
                                    "\n" +
                                    "from     c_invoice i\n" +
                                    "    join c_invoiceline il on (i.c_invoice_id = il.c_invoice_id)\n" +
                                    "    join m_product pro on (il.m_product_id = pro.m_product_id)\n" +
                                    "    join ad_user u on (u.ad_user_id = i.salesrep_id)\n" +
                                    "    join C_BPartner cs on (cs.c_bpartner_id = u.c_bpartner_id)\n" +
                                    "    join ad_org o on (o.ad_org_id = i.ad_org_id)\n" +
                                    "    join c_bpartner bp on (bp.c_bpartner_id = i.c_bpartner_id)\n" +
                                    "    join c_doctype dt on (i.c_doctype_id = dt.c_doctype_id)\n" +
                                    "\n" +
                                    "where     i.issotrx = 'Y' and i.docstatus in ('CO','CL')\n" +
                                    "    and (o.ad_org_id = 1000000 or 1000000 is null)\n" +
                                    "    and il.line < 9000000\n" +
                                    "    --AND charat(dt.docbasetype::character varying, 3)::text != 'C'::text\n" +
                                    "    and i.dateinvoiced between (Select date_trunc('MONTH', startDate)- INTERVAL '1 MONTH' from C_Period where C_Period_ID='"+periodId+"')\n" +
                                    "     and (Select endDate from C_Period where C_Period_ID='"+periodId+"')\n" +
                                    "\n" +
                                    "group by cs.c_bpartner_id\n" +
                                    "order by cs.c_bpartner_id\n" +
                                    "\n" +
                                    ") as ff\n" +
                                    "\n" +
                                    "group by terr_id\n" +
                                    "order by terr_id\n" +
                                    ")sales on (target.terr_id=sales.terr_id)\n" +
                                    ") main\n" +
                                    "left join\n" +
                                    "(Select distinct rg.name as terrName,rg.value as terrCode,bp.c_bpartner_id as terroff_id,bp.value as terroffval,bp.name as terrOfficer,srgm.C_SalesRegion_Parent_ID,rg.C_SalesRegion_ID\n" +
                                    "\n" +
                                    "from     C_SalesRegion rg\n" +
                                    "    left join T_SupervisorAssignment cs on (rg.C_SalesRegion_ID=cs.C_SalesRegion_ID and cs.datestart = (Select max(datestart) from T_SupervisorAssignment where C_SalesRegion_ID=rg.C_SalesRegion_ID and datestart <= (Select endDate from C_Period where C_Period_ID='"+periodId+"')\n" +
                                    "    ) and (cs.datefinish is null or cs.datefinish >= (Select endDate from C_Period where C_Period_ID='"+periodId+"')))\n" +
                                    "    left join C_BPartner bp on (bp.C_BPartner_ID=cs.C_BPartner_ID)\n" +
                                    "\n" +
                                    "    left join T_SalesRegionMapping srgm on (srgm.C_SalesRegion_ID=rg.C_SalesRegion_ID and srgm.datestart=(Select max(datestart) from T_SalesRegionMapping where C_SalesRegion_ID=rg.C_SalesRegion_ID and datestart <= (Select endDate from C_Period where C_Period_ID='"+periodId+"')\n" +
                                    "))\n" +
                                    "\n" +
                                    "\n" +
                                    "where     rg.levelno=5 and rg.AD_Org_ID=1000000\n" +
                                    "order by terrName\n" +
                                    "\n" +
                                    ") tr on (tr.C_SalesRegion_ID = main.terr_id)\n" +
                                    "left join\n" +
                                    "(Select distinct rg.C_SalesRegion_ID as area_id,rg.name as area,bp.c_bpartner_id as arroff_id,rg.value as areaCode,bp.value||'-'||bp.name as areaOff,srgm.C_SalesRegion_Parent_ID,rg.C_SalesRegion_ID\n" +
                                    "\n" +
                                    "from     C_SalesRegion rg\n" +
                                    "    left join T_SupervisorAssignment cs on (rg.C_SalesRegion_ID=cs.C_SalesRegion_ID and cs.datestart = (Select max(datestart) from T_SupervisorAssignment where C_SalesRegion_ID=rg.C_SalesRegion_ID\n" +
                                    "    and datestart <= (Select endDate from C_Period where C_Period_ID='"+periodId+"')\n" +
                                    "    ) and (cs.datefinish is null or cs.datefinish >= (Select endDate from C_Period where C_Period_ID='"+periodId+"')))\n" +
                                    "    left join C_BPartner bp on (bp.C_BPartner_ID=cs.C_BPartner_ID)\n" +
                                    "\n" +
                                    "    left join T_SalesRegionMapping srgm on (srgm.C_SalesRegion_ID=rg.C_SalesRegion_ID and srgm.datestart=(Select max(datestart) from T_SalesRegionMapping where C_SalesRegion_ID=rg.C_SalesRegion_ID and\n" +
                                    "    datestart <= (Select endDate from C_Period where C_Period_ID='"+periodId+"')\n" +
                                    "))\n" +
                                    "\n" +
                                    "\n" +
                                    "where     rg.levelno=4 and rg.AD_Org_ID=1000000\n" +
                                    "\n" +
                                    "order by area\n" +
                                    ")ar on (tr.C_SalesRegion_Parent_ID=ar.C_SalesRegion_ID)\n" +
                                    "\n" +
                                    "left join\n" +
                                    "\n" +
                                    "(Select distinct rg.C_SalesRegion_ID as region_id,rg.name as region,rg.value as regionCode,bp.c_bpartner_id as rgnoff_id,bp.value||'-'||bp.name as regionOff,srgm.C_SalesRegion_Parent_ID,rg.C_SalesRegion_ID\n" +
                                    "\n" +
                                    "\n" +
                                    "from     C_SalesRegion rg\n" +
                                    "    left join T_SupervisorAssignment cs on (rg.C_SalesRegion_ID=cs.C_SalesRegion_ID and cs.datestart = (Select max(datestart) from T_SupervisorAssignment where C_SalesRegion_ID=rg.C_SalesRegion_ID\n" +
                                    "    and datestart <= (Select endDate from C_Period where C_Period_ID='"+periodId+"')\n" +
                                    "    ) and (cs.datefinish is null or cs.datefinish >= (Select endDate from C_Period where C_Period_ID='"+periodId+"')))\n" +
                                    "    left join C_BPartner bp on (bp.C_BPartner_ID=cs.C_BPartner_ID)\n" +
                                    "\n" +
                                    "    left join T_SalesRegionMapping srgm on (srgm.C_SalesRegion_ID=rg.C_SalesRegion_ID and srgm.datestart=(Select max(datestart) from T_SalesRegionMapping where C_SalesRegion_ID=rg.C_SalesRegion_ID and datestart <= (Select max(datestart) from T_SupervisorAssignment where C_SalesRegion_ID=rg.C_SalesRegion_ID\n" +
                                    "    and datestart <= (Select endDate from C_Period where C_Period_ID='"+periodId+"')\n" +
                                    "    )\n" +
                                    "))\n" +
                                    "\n" +
                                    "where  rg.levelno=3 and rg.AD_Org_ID=1000000\n" +
                                    "order by region\n" +
                                    "\n" +
                                    ")rgr on (ar.C_SalesRegion_Parent_ID=rgr.C_SalesRegion_ID)\n" +
                                    "\n" +
                                    "\n" +
                                    "where     ((rgnoff_id = '"+partnerId+"' )\n" +
                                    "    or  (arroff_id = '"+partnerId+"')\n" +
                                    "    or (terroff_id = '"+partnerId+"'))\n" +
                                    "order by region,area,ter_code";
                
                rs1 = statement1.executeQuery(sql_query1);
                while(rs1.next()){
                    String territoryName = rs1.getString("terr");
                    String territoryCode = rs1.getString("ter_code");
                    String tp = rs1.getString("tp");
                    String target = rs1.getString("targetProdTP");
                    
                    Vector line = new Vector();
                    line.add(territoryName);
                    line.add(territoryCode);
                    line.add(tp);
                    line.add(target);
                    
                    salesList.add(line);
                }
                rs.close();
                rs1.close();
            }
        }catch(SQLException ex){
            salesList.add(ex);
            
        }
        
        return salesList;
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
       // processRequest(request, response);
        ArrayList list = new ArrayList();
        list = processRequest(request, response);
        
        String listString = "";
        for(Object s : list){
            if(listString.isEmpty()){
                listString = listString + s;
            }else{
                listString = listString +"_"+s;
            }
        }
        
         String json = new Gson().toJson(list);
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
       // processRequest(request, response);
        
        ArrayList list = new ArrayList();
        list = processRequest(request, response);
        
        String listString = "";
        for(Object s : list){
            if(listString.isEmpty()){
                listString = listString + s;
            }else{
                listString = listString +"_"+s;
            }
        }
        
         String json = new Gson().toJson(list);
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
