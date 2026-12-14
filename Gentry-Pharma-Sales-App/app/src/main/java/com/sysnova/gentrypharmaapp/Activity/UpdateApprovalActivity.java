package com.sysnova.gentrypharmaapp.Activity;

import static com.sysnova.gentrypharmaapp.Activity.Login.ad_user_id;
import static com.sysnova.gentrypharmaapp.Database.PostgreSQL.apiUrl;

import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sysnova.gentrypharmaapp.Adapter.ApprovalProductsListRecyclerViewAdapter;
import com.sysnova.gentrypharmaapp.Database.DatabaseHelper;
import com.sysnova.gentrypharmaapp.Model.ApprovalProductDetailsModal;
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
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

public class UpdateApprovalActivity extends AppCompatActivity {

    String rate,bpCode,bpName,phone,dateOrdered,warehouse,total_openbalance,bp_location,description,promisedAmt,orgname;
    String documentNo,des,promised_date,undelivered_amt,s_name,s_phone,c_order_id;
    String wordsAmtBags;
    TextView partyCodeTextView,partyNameTextView,addressTextView,mobileNoTextView,soNumberTextView,soIssueDateTextView,srNameTextView,srMobileTextView;
    TextView total_bagsTextView,total_moneyTextView,promisedDateTextView,qty_wordsTextView,orgnameTexView, discounttxt, discountamt;
    TextView mtAmtTextView,deliveryFromTextView,partyBalanceTextView,desTextView, grandtotalamtvw;
    EditText msg_text;
    Button yes_button,no_button;
    RecyclerView recyclerViewList;
    double totalMetricTon = 0,totalBagQty = 0,totalTakaAmt = 0, totaldiscountamt=0;
    BigDecimal total_price1=new BigDecimal(0);
    ArrayList<ApprovalProductDetailsModal> productDetailsModals = new ArrayList<>();
    String msg = "",isApproved = "",documentNumber = "",erpDocumentNumber = "",supText="",selectedForwardToId="";
    DatabaseHelper dbHelper;
    private static final DecimalFormat decfor = new DecimalFormat("0.00");
    private static final DecimalFormat decfor1 = new DecimalFormat("0");


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_approval);

        orgnameTexView = findViewById(R.id.org_approval);
        partyCodeTextView = findViewById(R.id.party_code_approval);
        partyNameTextView = findViewById(R.id.party_name_approval);
        addressTextView = findViewById(R.id.address_approval);
        mobileNoTextView = findViewById(R.id.mobile_approval);
        soNumberTextView = findViewById(R.id.so_number);
        soIssueDateTextView = findViewById(R.id.so_issue_date);
        srNameTextView      = findViewById(R.id.sr_name);
        srMobileTextView    = findViewById(R.id.sr_mobile);
        grandtotalamtvw = findViewById(R.id.grand_total_amt);
        recyclerViewList = findViewById(R.id.order_product_list_recyclerview);
        discounttxt = findViewById(R.id.discount_text1);
        discountamt = findViewById(R.id.discount_amt1);
        total_bagsTextView    = findViewById(R.id.total_bags);
        total_moneyTextView   = findViewById(R.id.total_price_amt);
        promisedDateTextView  = findViewById(R.id.promised_date);
        qty_wordsTextView      = findViewById(R.id.quantity_words_bags);
        mtAmtTextView          = findViewById(R.id.mt_amount);
        deliveryFromTextView   = findViewById(R.id.delivery_from);
        partyBalanceTextView   = findViewById(R.id.party_balance_approval);
        desTextView            = findViewById(R.id.description_id);

        msg_text = findViewById(R.id.msg_id);
        yes_button = findViewById(R.id.yes_btn);
        no_button = findViewById(R.id.no_btn);
        Intent intent = getIntent();
        Bundle bundle = intent.getExtras();
        if(bundle!=null)
        {
              documentNumber   = getIntent().getStringExtra("order_doc");
              erpDocumentNumber= getIntent().getStringExtra("erp_doc");
        }

        getSupportActionBar().setTitle("Update Approval Activity");
        getSupportActionBar().setBackgroundDrawable(
                new ColorDrawable(Color.parseColor("#00897B")));

        dbHelper = new DatabaseHelper(this);
        buttonClick();
        AsyncLoadData asyncLoadData = new AsyncLoadData();
        asyncLoadData.execute();
    }

    private void buttonClick(){
        yes_button.setOnClickListener(new View.OnClickListener() {
            Context mContext=UpdateApprovalActivity.this;
            @Override
            public void onClick(View v) {
                msg = msg_text.getText().toString();
                String text1="";
                isApproved = "Y";
                ShowAlert("Warning", "N.B. This Document will be Completed. There will be no further way to Forward.");
            }
        });

        no_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                msg = msg_text.getText().toString();
                isApproved = "N";
                String text1="";
                if(msg.equals("") || msg.equals(null)){
                    msg_text.setError("Please Leave a message");
                    return;
                }
                ShowAlert("Warning", "This will be rejected.");
            }
        });

    }
    public void ShowAlert(String title,String msg){
        androidx.appcompat.app.AlertDialog.Builder dlgAlert  = new androidx.appcompat.app.AlertDialog.Builder(UpdateApprovalActivity.this);
        dlgAlert.setMessage(msg);
        dlgAlert.setTitle(title);
        dlgAlert.setIcon(R.drawable.pharma_logo);
        dlgAlert.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int whichButton) {
                AsyncSender2 task = new AsyncSender2();
                task.execute();
            }
            });
        dlgAlert.setNegativeButton("NO", null);
        dlgAlert.setCancelable(true);
        dlgAlert.create().show();
    }

    private final class AsyncLoadData extends AsyncTask<String, String, String>{

        ProgressDialog pd;
        @Override
        protected String doInBackground(String... strings) {

            String result = "", error = "";
            try {
                result = dbSYNC();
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

            pd = new ProgressDialog(UpdateApprovalActivity.this);
            pd.setTitle("Please Wait ");
            pd.setMessage("Loading....");
            pd.setCancelable(false);
            pd.setIndeterminate(true);
            pd.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            pd.show();
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            pd.dismiss();

            if (result.equals("Success")) {

                AsyncLoadOrderlineData asyncLoadData = new AsyncLoadOrderlineData();
                asyncLoadData.execute();
            }
            else {
                toastMessage("Something Went Wrong!!!!");
            }
        }

    }



    private String dbSYNC() {
        String res = "";

        res=FetchDataFromServer();
        try {
            return res;
        } catch (Exception e){
            res=e.getMessage();
        }
        return res;

    }

    private String dbSYNCtwo() {
        String res = "";

        res=FetchOrderlineDataFromServer();
        try {
            return res;
        } catch (Exception e){
            res=e.getMessage();
        }
        return res;

    }

    private void setTextField(){
        String bp_location1="",phone1="",s_phone1="",promised_date1="",promisedAmt1="",percentdis1="";
        if(!bp_location.equals("null") && bp_location!= null && !bp_location.isEmpty()) {
            bp_location1=bp_location;
        }
        if(!phone.equals("null") && phone!= null && !phone.isEmpty()) {
            phone1 = phone;
        }
        if(!s_phone.equals("null") && s_phone!= null && !s_phone.isEmpty()) {
            s_phone1 = s_phone;
        }
        if(!promised_date.equals("null") && promised_date!= null && !promised_date.isEmpty()) {
            promised_date1 = promised_date;
        }

        orgnameTexView.setText(orgname);
        partyCodeTextView.setText(bpCode);
        partyNameTextView.setText(bpName);
        addressTextView.setText(bp_location1);
        mobileNoTextView.setText(phone1);
        soNumberTextView.setText(documentNo);
        dateOrdered = dateOrdered.replaceAll("\\d\\d:\\d\\d:\\d\\d.\\d","");
        soIssueDateTextView.setText(dateOrdered);
        srNameTextView.setText(s_name);
        srMobileTextView.setText(s_phone1);
        total_bagsTextView.setText(String.valueOf(totalBagQty));
        if(totaldiscountamt>0){
            discountamt.setText("("+String.valueOf(totaldiscountamt)+")");
            discountamt.setVisibility(View.VISIBLE);
            discounttxt.setVisibility(View.VISIBLE);
        }

        double ItemName = getTotal(productDetailsModals);

        total_moneyTextView.setText(String.valueOf(decfor.format(ItemName)));
        Double grandtotalamt = ItemName-totaldiscountamt;
        grandtotalamtvw.setText(String.valueOf(decfor.format(grandtotalamt)));

        promised_date1 = promised_date1.replaceAll("\\d\\d:\\d\\d:\\d\\d.\\d","");
        promisedDateTextView.setText(promised_date1);
        mtAmtTextView.setText(String.valueOf(total_price1));
        deliveryFromTextView.setText(warehouse);
        partyBalanceTextView.setText(total_openbalance);
        wordsAmtBags =   NumberToWords2.convert((new Double(grandtotalamt)).longValue());
        qty_wordsTextView.setText(wordsAmtBags);
        desTextView.setText(description);
    }

    public double getTotal(List<ApprovalProductDetailsModal> list){
        double total=0.0;
        for(int i=0;i<list.size();i++){
            if(Double.parseDouble(list.get(i).getBagQty()) > Double.parseDouble("0")){
                String qty = list.get(i).getBagQty();
                total=total+list.get(i).getTtpvat();
            }
        }
        return total;
    }

    private void initRecyclerView(){
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false);
        recyclerViewList.setLayoutManager(linearLayoutManager);
        ApprovalProductsListRecyclerViewAdapter adapter = new ApprovalProductsListRecyclerViewAdapter(productDetailsModals,UpdateApprovalActivity.this);
        recyclerViewList.setAdapter(adapter);
    }

    private final class AsyncSender2 extends AsyncTask<String, String, String> {

        ProgressDialog pd;

        @Override
        protected String doInBackground(String... params) {

            String result="",error="",tt="N",fid="0",dis="0";
            boolean rt = false;

            try {
                ArrayList salesHeader=new ArrayList();

                HttpURLConnection con = (HttpURLConnection) ( new URL(""+apiUrl+"/ApprovalOrder")).openConnection();
                con.setRequestMethod("POST");
                con.setDoInput(true);
                con.setDoOutput(true);
                con.connect();

                if(!selectedForwardToId.equals("null") && selectedForwardToId!= null && !selectedForwardToId.isEmpty()) {
                    fid=selectedForwardToId;
                }
                Vector headerLines=new Vector();
                headerLines.add(1000001);

                headerLines.add(ad_user_id);
                headerLines.add(isApproved);
                headerLines.add(erpDocumentNumber);
                headerLines.add(fid);
                headerLines.add(dis);
                headerLines.add("Y");
                headerLines.add(msg);
                salesHeader.add(headerLines);

                String headerString = "";
                for (Object s : salesHeader) {
                    if (headerString.isEmpty()) {
                        headerString =headerString+s;
                    } else {
                        headerString =headerString+"_" + s;

                    }
                }

                HttpClient httpClient=new DefaultHttpClient();
                HttpPost httpPost=new HttpPost(""+apiUrl+"/ApprovalOrder");

                List<NameValuePair> list=new ArrayList<NameValuePair>();
                list.add(new BasicNameValuePair("type", "approvalOrder"));
                list.add(new BasicNameValuePair("header", headerString));
                httpPost.setEntity(new UrlEncodedFormEntity(list));
                HttpResponse httpResponse=	httpClient.execute(httpPost);

                HttpEntity httpEntity=httpResponse.getEntity();
                String s= readResponse(httpResponse);
                int y = s.length();
                if (s.isEmpty() || !s.equals("InsertedSuccessfully")){
                    result=s;
                    return result;
                }else{
                   return "Success";
                }
            }
            catch (Exception e){
                error=e.getMessage();
                return  error;
           }

        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pd = new ProgressDialog(UpdateApprovalActivity.this);
            pd.setTitle("Please Wait ");
            pd.setMessage("Updating....");
            pd.setCancelable(false);
            pd.setIndeterminate(true);
            pd.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            pd.show();
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            pd.dismiss();

            if (result.equals("Success")) {
                toastMessage("Success");
                Intent intent  = new Intent(UpdateApprovalActivity.this,Home.class);
                startActivity(intent);
                finish();
            }
            else {
                toastMessage("Something Went Wrong!!!!");
            }
        }
    }

    public String readResponse(HttpResponse res) {
        InputStream is=null;
        String return_text="",a="";
        try {
            is=res.getEntity().getContent();
            BufferedReader bufferedReader=new BufferedReader(new InputStreamReader(is));
            String line="";
            StringBuffer sb=new StringBuffer();
            while ((line=bufferedReader.readLine())!=null)
            {

                a=line;
            }
            return_text=sb.toString();
        } catch (Exception e)
        {
            a = "Error" + e.getMessage();
            return a;
        }
        return a;
    }

    private void toastMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onBackPressed(){
        super.onBackPressed();
        Intent intent=new Intent(UpdateApprovalActivity.this, ListOfApproveOrders.class);
        //intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }


    public String FetchDataFromServer() {

        boolean result = false;
        String  res = "";
        HttpURLConnection con = null;

        try {
            con = (HttpURLConnection) ( new URL(""+apiUrl+"/SyncOrderDetails2")).openConnection();
            con.setRequestMethod("POST");
            con.setDoInput(true);
            con.setDoOutput(true);
            con.connect();

            HttpClient httpClient=new DefaultHttpClient();
            HttpPost httpPost=new HttpPost(""+apiUrl+"/SyncOrderDetails2");

            List<NameValuePair> list=new ArrayList<NameValuePair>();
            list.add(new BasicNameValuePair("erpdoc", erpDocumentNumber));
            httpPost.setEntity(new UrlEncodedFormEntity(list));
            HttpResponse httpResponse=	httpClient.execute(httpPost);

            HttpEntity httpEntity=httpResponse.getEntity();
            String s= readResponse(httpResponse);
            if (s.isEmpty() || !s.startsWith("[")){
                res="No Data Found";
                return res;
            }

            ArrayList list4=new ArrayList();

            String[] parts = s.split("_");
            for(int i=0;i<parts.length;i++){
                Vector line=new Vector();
                String test = parts[i];
                String[] parts1 = parts[i].split(",",29);
                for(int j=0;j<parts1.length;j++){

                    String value=parts1[j].replaceFirst("[\\[\\]\\\" \"\\^:,]","");
                    value=value.replaceAll("[\\[\\]]","");
                    line.add(value);

                }
                list4.add(line);
            }



            for(int i1=0;i1<list4.size();i1++) {
                Vector line = (Vector) list4.get(i1);
                bpCode = ((String) line.get(0));
                bpName = (String) line.get(1);
                phone = ((String) line.get(2));
                dateOrdered = ((String) line.get(3));
                warehouse = ((String) line.get(4));
                total_openbalance = ((String) line.get(5));
                rate = ((String) line.get(6));
                documentNo = ((String) line.get(9));
                des = ((String) line.get(10));
                promised_date = ((String) line.get(11));
                undelivered_amt = ((String) line.get(12));
                s_name = ((String) line.get(13));
                s_phone = ((String) line.get(14));
                c_order_id = ((String) line.get(15));
                description = ((String) line.get(16));
                promisedAmt = ((String) line.get(17));
                orgname = ((String) line.get(18));
                bp_location = ((String) line.get(19));

                result = true;
            }
            if (result) {
                res = "Success";
            }


        } catch (Exception e) {
            res = e.getMessage();
        }finally {
            if(con!= null) {
                con.disconnect();
                con = null;
            }
        }
        return res;

    }
    public String FetchOrderlineDataFromServer() {
        boolean result = false;
        String  res = "";
        Double ttpvat=0.0;
        HttpURLConnection con = null;

        try {

            con = (HttpURLConnection) ( new URL(""+apiUrl+"/DBSync")).openConnection();
            con.setRequestMethod("POST");
            con.setDoInput(true);
            con.setDoOutput(true);
            con.connect();

            HttpClient httpClient=new DefaultHttpClient();
            HttpPost httpPost=new HttpPost(""+apiUrl+"/DBSync");

            List<NameValuePair> list=new ArrayList<NameValuePair>();
            list.add(new BasicNameValuePair("name", "salesorderlineList"));
            list.add(new BasicNameValuePair("erpdoc", erpDocumentNumber));
            //list.add(new BasicNameValuePair("m_warehouse_id",String.valueOf(branchId)));
            httpPost.setEntity(new UrlEncodedFormEntity(list));
            HttpResponse httpResponse=	httpClient.execute(httpPost);

            HttpEntity httpEntity=httpResponse.getEntity();
            String s= readResponse(httpResponse);
            if (s.isEmpty() || !s.startsWith("[")){
                res="No Data Found";
                toast("No Forwardto found for this Order");
            }

            ArrayList list4=new ArrayList();

            String[] parts = s.split("_");
            for(int i=0;i<parts.length;i++){
                Vector line=new Vector();
                String test = parts[i];
                String[] parts1 = parts[i].split(",",10);
                for(int j=0;j<parts1.length;j++){

                    String value=parts1[j].replaceFirst("[\\[\\]\\\" \"\\^:,]","");
                    value=value.replaceAll("[\\[\\]]","");
                    line.add(value);

                }
                list4.add(line);
            }

            for(int i1=0;i1<list4.size();i1++) {
                Vector line = (Vector) list4.get(i1);
                String productcode  = ((String)line.get(0));
                String productName  = ((String)line.get(1));
                String uom  = ((String)line.get(2));
                String qty = ((String) line.get(3));
                String rate = ((String) line.get(4));
                String totalTaka = ((String) line.get(5));
                String dis_price = ((String) line.get(6));
                String volume = ((String) line.get(7));
                String bonus_qty = ((String) line.get(8));
                String vat = ((String) line.get(9));

                if(!vat.equals("null")){
                    if(Double.parseDouble(vat) > Double.parseDouble("0.00")){
                        Double totalval = Double.parseDouble(totalTaka);
                        Double vattk = Double.parseDouble(vat);
                        Double tpwithvat = (totalval * vattk)/100;
                        ttpvat = tpwithvat+totalval;
                    }else {
                        ttpvat = Double.parseDouble(totalTaka);
                    }
                }

                double takaAmt = 0;
                if (!qty.equals("")) {
                    totalBagQty = totalBagQty + Double.parseDouble(qty);
                    if (!rate.equals("")) {
                        takaAmt = Double.parseDouble(qty) * Double.parseDouble(rate);
                        totalTakaAmt = totalTakaAmt + takaAmt;
                    }
                }
                if (!qty.equals("")) {
                    totalMetricTon = totalMetricTon + Double.parseDouble(qty);
                }

                if(productcode.equals("null")){
                    totaldiscountamt = Double.parseDouble(dis_price);
                }

                ApprovalProductDetailsModal modal = new ApprovalProductDetailsModal(productName,uom,qty,rate,String.valueOf(totalTaka), dis_price, volume, bonus_qty, vat,ttpvat);
                productDetailsModals.add(modal);
                result = true;
            }
            if (result) {

                res = "Success";
            }


        } catch (Exception e) {
            res = e.getMessage();
        }finally {
            if(con!=null){
                con.disconnect();
                con = null;
            }
        }

            return res;

    }

    public void toast(String msg) {
        Toast.makeText(UpdateApprovalActivity.this,msg,Toast.LENGTH_SHORT).show();
    }
    private final class AsyncLoadOrderlineData extends AsyncTask<String, String, String>{

        ProgressDialog pd;
        @Override
        protected String doInBackground(String... strings) {

            String result = "", error = "";
            try {
                result = dbSYNCtwo();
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

            pd = new ProgressDialog(UpdateApprovalActivity.this);
            pd.setTitle("Please Wait ");
            pd.setMessage("Loading....");
            pd.setCancelable(false);
            pd.setIndeterminate(true);
            pd.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            pd.show();
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            pd.dismiss();

            if (result.equals("Success")) {
                //wordsAmtBags = NumberToWords1.convert((int)totalBagQty);
         //       long intTotalPrice = (new Double(totalTakaAmt)).longValue();

                setTextField();

                initRecyclerView();
            }
            else {
                toastMessage("Something Went Wrong!!!!");
            }
        }

    }
}
