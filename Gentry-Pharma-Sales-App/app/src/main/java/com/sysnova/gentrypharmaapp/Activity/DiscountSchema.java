package com.sysnova.gentrypharmaapp.Activity;

import static com.sysnova.gentrypharmaapp.Database.PostgreSQL.apiUrl;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.ProgressDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import com.sysnova.gentrypharmaapp.Adapter.ShowDiscountSchema;
import com.sysnova.gentrypharmaapp.Database.DatabaseHelper;
import com.sysnova.gentrypharmaapp.Model.ViewDiscountSchemaListModel;
import com.sysnova.gentrypharmaapp.R;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.message.BasicNameValuePair;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

public class DiscountSchema extends AppCompatActivity {

    DatabaseHelper mDatabaseHelper;
    ArrayList<ViewDiscountSchemaListModel> discountschemaListModalArrayList = new ArrayList<>();
    RecyclerView discountschemarecyclerview;
    String  discountschema_id= "",c_bp_group_id = "", customer_id= "";
    TextView campaign_not_found;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_discount_schema);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        ActionBar actionBar = getSupportActionBar();
        actionBar.hide();

        mDatabaseHelper = new DatabaseHelper(this);
        discountschemarecyclerview = findViewById(R.id.dicountschemarecyclerview);
        campaign_not_found = findViewById(R.id.notfound);

        Intent intent = getIntent();
        Bundle bundle = intent.getExtras();
        if(bundle!=null) {
            c_bp_group_id  = getIntent().getStringExtra("c_bp_group_id");
            customer_id = getIntent().getStringExtra("customer_id");
        }

        System.out.println(c_bp_group_id);

        //getMBpGrDiscounts();
        loadDiscountList();
    }
    private void getMBpGrDiscounts(){
        Asyncdiscountschema task = new Asyncdiscountschema();
        task.execute();
    }

    private void loadDiscountList(){
        if(!discountschemaListModalArrayList.isEmpty()) {
            discountschemaListModalArrayList.clear();
        }
        Cursor data = mDatabaseHelper.getAllDiscountSchema();

        if(data.moveToFirst()){
            do{
                String discount_category = data.getString(1);
                String m_discountschema_id = data.getString(2);
                String discountschema_type = data.getString(3);
                String discountschema_name = data.getString(4);
                String validfrom = data.getString(5);
                String validto = data.getString(6);
                String discounttype = data.getString(7);
                String isquantitybased = data.getString(8);
                String ismixed = data.getString(9);
                String maxvalue = data.getString(10);
                String minvalue = data.getString(11);
                String m_discountschemabreak_id = data.getString(12);
                String m_product_id = data.getString(13);
                String breakvalue = data.getString(14);
                String breakdiscount = data.getString(15);
                String freeqty = data.getString(16);

                ViewDiscountSchemaListModel customerListModel = new ViewDiscountSchemaListModel(discount_category, m_discountschema_id, discountschema_type,discountschema_name, validfrom, validto,discounttype, isquantitybased, ismixed, maxvalue);
                discountschemaListModalArrayList.add(customerListModel);
            }while(data.moveToNext());
        }else{
            campaign_not_found.setVisibility(View.VISIBLE);
        }
        System.out.println(discountschemaListModalArrayList);
        initRecyclerView();
    }

    public void initRecyclerView() {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false);
        discountschemarecyclerview.setLayoutManager(linearLayoutManager);
        ShowDiscountSchema adapter = new ShowDiscountSchema(discountschemaListModalArrayList,DiscountSchema.this);
        discountschemarecyclerview.setAdapter(adapter);
    }

    private final class Asyncdiscountschema extends AsyncTask<String, String, String> {
        ProgressDialog pd;

        @Override
        protected String doInBackground(String... params) {
            String result = "", error = "";
            try {
                result = discountschema();
            } catch (Exception e) {
                error = e.getMessage();
                e.printStackTrace();
                return error;
            }
            return result;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            pd = new ProgressDialog(DiscountSchema.this);
            pd.setTitle("Please Wait ");
            pd.setMessage("Discount Schema are loading ........");
            pd.setCancelable(false);
            pd.setIndeterminate(true);
            pd.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            pd.show();
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            pd.dismiss();

            if (result.equals("Discount Schema Sync Successful")) {
                loadDiscountList();
                //     discountCombination = getDiscountCombination();

              /*  switch (discountCombination) {

                    case 110:
                        getBreaksForQQ();

                        System.out.println(selecteproductID+"!!!!!!!!!!!!!!!!!!!!!"+pro+"!!!!!!!!!!!!!!!!!!"+selectedmproductcategoryID);

                        Cursor data = mDatabaseHelper.getAllDiscountSchemaBreak();

                        if(data.moveToFirst()){
                            do{
                                String m_discountschemabreak_id = data.getString(1);
                                String breakvalue = data.getString(2);
                                String m_product_id = data.getString(3);
                                String m_product_category_id = data.getString(4);

                                System.out.println(selecteproductID+"!!!!!!!!!!!!!!!!!!!!!"+selectedmproductcategoryID);
                                System.out.println(m_product_id+"!!!!!!!!!!!!!!!!!!!!!"+m_product_category_id);

                                if(m_product_id.equals(selecteproductID)){
                                    System.out.println("Ureka! Found It " + m_discountschemabreak_id);
                                    getProductName(selecteproductID);
                                    break;
                                } else{
                                    System.out.println("I dont know");
                                    continue;
                                }
                            }while(data.moveToNext());
                        }else{
                            System.out.println("brrrrrrrrrrrrrrrrrrrrrrrrrr");
                        }
                        break;

//                        for (int i = 0; i < discount_break_size; i++) {
//
//                            if (!br.applies(Qty, M_Product_ID, M_Product_Category_ID))
//                            {
//                                System.out.println("Line NOT applies");
//                                //System.out.println("No: " + br);
//                                log.finer("No: " + br);
//                                continue;
//                            }
//                            else
//                            {
//                                //	Line applies
//                                System.out.println("Line applies");;
//                                System.out.println("br.getBreakValue()"+br.getBreakValue());
//                                discountSchemaBreak_id=br.getM_DiscountSchemaBreak_ID(); //14 Jun 10
//                                breakValue=br.getBreakValue();
//
//                                if (br.isBPartnerFlatDiscount())
//                                {
//                                    discount = BPartnerFlatDiscount;
//                                    isPercentBased=BPartner_IsPercentBased;
//                                }
//                                else
//                                {
//                                    discount = br.getBreakDiscount();
//                                    isPercentBased=br.isPercentBased();
//                                    IsProductBased=br.IsProductBased();//rifat added
//                                }
//                                log.finer("Yes: " + br);
//
//                                System.out.println("breakVal: "+breakValue);
//                            }
//                        }	//	for all breaks
//
//
//                        /*
//                         * Rifat aded 24-14-2014
//                         * for set discount with product base.
//                         */
//                        if(IsProductBased){
//                            if(breakValue.compareTo(Env.ZERO)==1){
//                                //BigDecimal total=Qty.multiply(Price);
//                                //discountQty=  Qty.divide(breakValue, 5, BigDecimal.ROUND_HALF_UP) ;; //blocked by ayesha
//
//                                //=========by ayesha for gentry
//                                discountQty=  Qty.divide(breakValue, 0, BigDecimal.ROUND_FLOOR) ;
//                                //System.out.println("Qty: "+Qty.divide(breakValue, 0, BigDecimal.ROUND_FLOOR) );
//                                remainQty= Qty.remainder(breakValue);
//                                //end
//                            }
//                            else{
//                                discountQty=Env.ZERO;
//                            }
//                            discountCatagory="QQ";
//                            break;
//                        }
//
//                        //end Rifat
//
//                        if(isPercentBased) {
//                            /*Example:
//                             *   5% discount
//                             *   then calculation is
//                             *   100------5
//                             *     1------(5/100)
//                             *     x------(5/100)*x
//                             *   so discount_qty=(5/100)*x
//                             */
//                            //multiplier = multiplier.divide(onehundred, 0, BigDecimal.ROUND_HALF_UP);
//                            multiplier =Qty.multiply(discount);// discount*qty
//                            //System.out.println("multiplier:::"+multiplier);
//                            discount_qty = multiplier.divide(onehundred, 0, BigDecimal.ROUND_HALF_UP); // (discount*qty)/100
//                            //System.out.println("discount_qty:::"+discount_qty);
//                        }
//                        else {
//                            /*Example:
//                             *   5 discount
//                             *   then calculation is
//                             *   discount_qty=x
//                             */
//                            //discountedQty
//
//                            //System.out.println("breakValue::"+breakValue);
////					if(breakValue.compareTo(Env.ZERO)!=0)
////					{
////						BigDecimal discountMultiplier = new BigDecimal(0);
////						/*
////						 *  (discountedQty)*discount/breakQty
////						 */
////						//System.out.println("discount_qty:b4:"+discount_qty);
////						discountMultiplier =discount.multiply(discountedQty);
//////						//System.out.println("discountMultiplier::"+discountMultiplier);
////						//discount_qty= discountMultiplier .divide(breakValue,0,BigDecimal.ROUND_HALF_DOWN); // (discountedQty)/breakQty
////						discount_qty= discountMultiplier .divide(breakValue,0,BigDecimal.ROUND_FLOOR); // (discountedQty)/breakQty
////						//System.out.println("discount_qty:aftr:"+discount_qty);
////					}
////					else
////					{
////						discount_qty= discount;
////					}
//
//                            discount_qty= discount;
//                            //System.out.println("discount_qty::"+discount_qty);
//                        }
//                        //System.out.println("discountQty:::::::::1::::::::"+discountQty);
//                        discountQty=discountQty.add(discount_qty);
//                        //System.out.println("discountQty:::::::::2::::::::"+discountQty);
//                        discountCatagory="QQ";
//
//                        System.out.println("-----after---BD_QQ 1---Price::"+Price+"--------discountedPrice::"+discountedPrice+"-----discount::"+discount+"-----discountVal:-"+discountVal+"-----discount_qty::"+discount_qty+"");
                //                   default:
                //              }*/
            } else {
                System.out.println("Discount Schema Not Found");
                campaign_not_found.setVisibility(View.VISIBLE);
            }
        }
    }

    private String discountschema() {

        String res = "";

        try {
            mDatabaseHelper.deleteDiscountSchema();
        } catch (Exception e) {
            res = e.getMessage();
            return res;
        }

        res = FetchDiscountSchemaFromServer();

        try {
            return res;
        } catch (Exception e){
            res=e.getMessage();
        }

        return res;
    }

    public String FetchDiscountSchemaFromServer() {

        boolean result = false;
        String  discount_category ="" , m_discountschema_id ="" , discountschema_name ="" ,
                validfrom ="" ,validto = "",  discounttype= "",  isquantitybased= "" , ismixed= "",maxvalue= "",
                minvalue= "",discountschema_type = "", m_discountschemabreak_id= "",
                m_product_id= "", breakvalue = "", breakdiscount= "", freeqty= "",seqno="", res = "";
        try {
            HttpURLConnection con = (HttpURLConnection) (new URL("" + apiUrl + "/DBSync")).openConnection();
            con.setRequestMethod("POST");
            con.setDoInput(true);
            con.setDoOutput(true);
            con.connect();

            HttpClient httpClient = new DefaultHttpClient();
            HttpPost httpPost = new HttpPost("" + apiUrl + "/DBSync");

            List<NameValuePair> list = new ArrayList<NameValuePair>();
            list.add(new BasicNameValuePair("name", "discountschema"));
            list.add(new BasicNameValuePair("curr_date", "2023-05-18"));
            list.add(new BasicNameValuePair("c_bp_group_id", String.valueOf(c_bp_group_id)));
            list.add(new BasicNameValuePair("c_bpartner_id", String.valueOf(customer_id)));
            httpPost.setEntity(new UrlEncodedFormEntity(list));
            HttpResponse httpResponse = httpClient.execute(httpPost);

            HttpEntity httpEntity = httpResponse.getEntity();
            String s = readResponse(httpResponse);
            System.out.println("Discount Schema Response****************" + s);

            if (s.isEmpty() || !s.startsWith("[")) {
                res = "Discount Schema Not Foundd";
                return res;
            }

            ArrayList list4 = new ArrayList();

            String[] parts = s.split("_");
            for (int i = 0; i < parts.length; i++) {
                Vector line = new Vector();
                String[] parts1 = parts[i].split(",");
                for (int j = 0; j < parts1.length; j++) {
                    String value = parts1[j].replaceFirst("[\\[\\]\\\" \"\\^:,]", "");
                    value = value.replaceAll("[\\[\\]]", "");
                    line.add(value);
                }
                list4.add(line);
            }

            for (int i1 = 0; i1 < list4.size(); i1++) {
                Vector line = (Vector) list4.get(i1);
                discount_category = ((String) line.get(0));
                m_discountschema_id = (String) line.get(1);
                discountschema_type = ((String) line.get(2));
                discountschema_name = ((String) line.get(3));
                validfrom = ((String) line.get(4));
                validto = ((String) line.get(5));
                discounttype = ((String) line.get(6));
                isquantitybased = ((String) line.get(7));
                ismixed = ((String) line.get(8));
                maxvalue = ((String) line.get(9));
                minvalue = ((String) line.get(10));
                m_discountschemabreak_id = ((String) line.get(11));
                m_product_id = ((String) line.get(12));
                breakvalue = ((String) line.get(13));
                breakdiscount = ((String) line.get(14));
                freeqty= ((String) line.get(15));
                seqno = ((String) line.get(16));

                discountschema_id = m_discountschema_id;
                result = mDatabaseHelper.insertIntoDiscountSchema(discount_category, m_discountschema_id, discountschema_type,discountschema_name, validfrom, validto,discounttype, isquantitybased, ismixed, maxvalue, minvalue, m_discountschemabreak_id, m_product_id, breakvalue,breakdiscount, freeqty, seqno);
            }

            if (result) {
                res = "Discount Schema Sync Successful";
            }
        } catch (Exception e) {
            res = e.getMessage();
        }
        return res;
    }

    public String readResponse(HttpResponse res) {
        InputStream is=null;
        String return_text="",a="";
        try {
            is=res.getEntity().getContent();
            BufferedReader bufferedReader=new BufferedReader(new InputStreamReader(is));
            String line="";
            StringBuffer sb=new StringBuffer();
            while ((line=bufferedReader.readLine())!=null) {
                a=line;
            }
            return_text=sb.toString();
        } catch (Exception e) {}
        return a;
    }

//    @Override
//    public void onBackPressed() {
//        super.onBackPressed();
//        Intent intent = new Intent(DiscountSchema.this, NewCreateOrder.class);
//        startActivity(intent);
//    }
}