package com.sysnova.gentrypharmaapp.Activity;

import static com.sysnova.gentrypharmaapp.Activity.Login.C_SalesRegion_ID;
import static com.sysnova.gentrypharmaapp.Activity.Login.ad_user_id;
import static com.sysnova.gentrypharmaapp.Database.PostgreSQL.apiUrl;

import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import com.github.dhaval2404.imagepicker.ImagePicker;
import com.sysnova.gentrypharmaapp.R;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.message.BasicNameValuePair;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Vector;

public class AddCustomer extends AppCompatActivity {
    EditText mobilenoedit, customernameedit, customeraddressedit, ownernameedit;
    ImageView shopimagevw, shopimagecamra;
    Uri uri;
    InputStream iStream = null;
    byte[] shopinputData;
    Bitmap bitmap;
    int checkphoto = 0;
    Button savebutton, cancelbutton;
    String mobileno="", customername="", customeraddress="", ownername="",  greet_name="",
    selectedgreeting = "";
    Spinner greetingspinner;
    ArrayList<String> greetingArraylist = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_customer);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        ActionBar actionBar = getSupportActionBar();
        actionBar.hide();

        mobilenoedit = findViewById(R.id.mobileno_edittext);
        customernameedit = findViewById(R.id.customername_edittext);
        customeraddressedit = findViewById(R.id.customeraddress_edittext);
        ownernameedit = findViewById(R.id.ownername_edittext);
    //    nidnumberedit = findViewById(R.id.nidnumber_edittext);
    //    tradelicenseedit = findViewById(R.id.Tradelicense_edittext);
        shopimagevw = findViewById(R.id.shop_imageview);
    //    tradelicenseimagevw = findViewById((R.id.tradelicense_imageview));
        shopimagecamra = findViewById(R.id.shop_camera_image);
        savebutton = findViewById(R.id.save_button);
        cancelbutton = findViewById(R.id.cancel_button);
        greetingspinner = findViewById(R.id.greeting_spinner);

        loadGreeting();

        shopimagecamra.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ImagePicker.with(AddCustomer.this)
                        .crop()
                        .compress(300)
                        // .cameraOnly()
                        .maxResultSize(1080, 1080)
                        .start();
            }
        });
    }

    private void loadGreeting() {
        AsyncGreeting task = new AsyncGreeting();
        task.execute();
    }

    private void toastMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == AddDoctor.RESULT_OK) {
            uri = data.getData();
            try {
                iStream = getContentResolver().openInputStream(uri);
                bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), uri);

                shopimagevw.setImageBitmap(bitmap);


            } catch (FileNotFoundException e) {
                e.printStackTrace();
            } catch (IOException e) {
                e.printStackTrace();
            }

            try {
                shopinputData = getBytes(iStream);
            } catch (IOException e) {
                e.printStackTrace();
            }
            checkphoto = 1;   //shop
        }
    }

    public byte[] getBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
        int bufferSize = 1024;
        byte[] buffer = new byte[bufferSize];

        int len = 0;
        while ((len = inputStream.read(buffer)) != -1) {
            byteBuffer.write(buffer, 0, len);
        }
        return byteBuffer.toByteArray();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(AddCustomer.this, Home.class);
        startActivity(intent);
    }

    public void callsave(View view){
        mobileno = mobilenoedit.getText().toString();
        customername = customernameedit.getText().toString();
        customeraddress = customeraddressedit.getText().toString();
        ownername = ownernameedit.getText().toString();

        if (mobileno.equals("")){
            toastMessage("Please Enter Mobile No");
            return;
        }

        if(customername.equals("")){
            toastMessage("Please Enter Customer Name");
            return;
        }

        if(customeraddress.equals("")){
            toastMessage("Please Enter Customer Address");
            return;
        }

        if(ownername.equals("")){
            toastMessage("Please Enter Owner Name");
            return;
        }

        if(checkphoto != 1){
            toastMessage("Please capture Shop's Image");
            return ;
        }

        SaveAlert();
    }

    public void SaveAlert(){
        AlertDialog.Builder builder1 = new AlertDialog.Builder(AddCustomer.this);
        builder1.setMessage("Are you sure you want to Save this customer?");
        builder1.setCancelable(true);

        builder1.setPositiveButton(
                "Yes",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        savebutton.setEnabled(false);
                        cancelbutton.setEnabled(false);
                        dialog.cancel();
                        AsyncSendToServer asyncSendToServer=new AsyncSendToServer();
                        asyncSendToServer.execute();
                    }
                });

        builder1.setNegativeButton(
                "No",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.cancel();
                    }
                });

        AlertDialog alert11 = builder1.create();
        alert11.show();
    }

    private final class AsyncSendToServer extends AsyncTask<String,String,String> {
        ProgressDialog pd;
        @Override
        protected String doInBackground(String... strings) {
            String res = "";
            try{
                res = insertData2();

            } catch (Exception e) {
                e.printStackTrace();
            }
            return res;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pd = new ProgressDialog(AddCustomer.this);
            pd.setTitle("Please Wait ");
            pd.setMessage("New Customer is creating ........");
            pd.setCancelable(false);
            pd.setIndeterminate(true);
            pd.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            pd.show();
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            try{
                if(s.equals("Inserted Successfully")){
                    toastMessage("Customer Added Successfully!!!");
                    Intent intent = new Intent(AddCustomer.this, Home.class);
                    startActivity(intent);
                }else{
                    pd.dismiss();
                    toastMessage("Customer Added failed");
                    savebutton.setEnabled(true);
                }
            }catch (NullPointerException ex){

            }
        }
    }

    public String insertData() {
        HttpURLConnection con = null;
        boolean isCommit = false;
        String result = "";
        String res ="";
        try {
            con = (HttpURLConnection) (new URL("" + apiUrl + "/UpdateOperation")).openConnection();
            con.setRequestMethod("POST");
            con.setDoInput(true);
            con.setDoOutput(true);
            con.connect();

            HttpClient httpClient = new DefaultHttpClient();
            HttpPost httpPost = new HttpPost("" + apiUrl + "/AddCustomer");

            List<NameValuePair> list = new ArrayList<NameValuePair>();
            list.add(new BasicNameValuePair("type", "AddCustomer"));
            list.add(new BasicNameValuePair("mobileno", mobileno));
            list.add(new BasicNameValuePair("customername", customername));
            list.add(new BasicNameValuePair("customeraddress", customeraddress));
            list.add(new BasicNameValuePair("ownername", ownername));
            list.add(new BasicNameValuePair("selectedgreeting", selectedgreeting));
            list.add(new BasicNameValuePair("ad_user_id", ad_user_id));
            list.add(new BasicNameValuePair("C_SalesRegion_ID", C_SalesRegion_ID));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                list.add(new BasicNameValuePair("imagefile", Base64.getEncoder().encodeToString(shopinputData)));
            }

            httpPost.setEntity(new UrlEncodedFormEntity(list));
            HttpResponse httpResponse = httpClient.execute(httpPost);

            HttpEntity httpEntity = httpResponse.getEntity();
            String s = readResponse(httpResponse);

            if (s.isEmpty() || !s.equals("Inserted Successfully")) {
                res = s;
                return res;
            } else if (s.equals("Inserted Successfully")) {
                res = "Inserted Successfully";
            }

            return res;

        } catch (Exception e) {
        result = e.getMessage();
    }
        return result;
    }

    public String insertData2() {
        HttpURLConnection con = null;
        OutputStream os = null;
        BufferedReader reader = null;
        String result = "";

        try {
            URL url = new URL(apiUrl + "/AddCustomer");
            con = (HttpURLConnection) url.openConnection();

            con.setRequestMethod("POST");
            con.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            con.setRequestProperty("Accept", "application/json");
            con.setDoOutput(true);
            con.setDoInput(true);

            // Create JSON Object
            JSONObject json = new JSONObject();
            json.put("type", "AddCustomer");
            json.put("mobileno", mobileno);
            json.put("customername", customername);
            json.put("customeraddress", customeraddress);
            json.put("ownername", ownername);
            json.put("selectedgreeting", selectedgreeting);
            json.put("ad_user_id", ad_user_id);
            json.put("C_SalesRegion_ID", C_SalesRegion_ID);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                String imageBase64 = Base64.getEncoder().encodeToString(shopinputData);
                json.put("imagefile", imageBase64);
            }

            // Send JSON to server
            os = con.getOutputStream();
            byte[] input = json.toString().getBytes("utf-8");
            os.write(input, 0, input.length);
            os.flush();

            // Read the response
            int responseCode = con.getResponseCode();
            InputStream is = (responseCode >= 200 && responseCode < 300) ? con.getInputStream() : con.getErrorStream();
            reader = new BufferedReader(new InputStreamReader(is, "utf-8"));
            StringBuilder response = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line.trim());
            }

            result = response.toString();

            // Optional: check for "Inserted Successfully"
            if (result.contains("Inserted Successfully")) {
                return "Inserted Successfully";
            } else {
                return result;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "Error: " + e.getMessage();
        } finally {
            try {
                if (os != null) os.close();
                if (reader != null) reader.close();
                if (con != null) con.disconnect();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    public void cancel(View view){
        cancelalert();
    }
    public void cancelalert(){
        AlertDialog.Builder builder1 = new AlertDialog.Builder(AddCustomer.this);
        builder1.setMessage("Are you sure you want to cancel this entry?");
        builder1.setCancelable(true);

        builder1.setPositiveButton(
                "Yes",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.cancel();
                        Intent intent = new Intent(AddCustomer.this, Home.class);
                        startActivity(intent);
                    }
                });

        builder1.setNegativeButton(
                "No",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.cancel();
                    }
                });

        AlertDialog alert11 = builder1.create();
        alert11.show();
    }

    private final class AsyncGreeting extends AsyncTask<String, String, String> {
        ProgressDialog pd;
        @Override
        protected String doInBackground(String... params) {
            String result = "", error = "";

            greetingArraylist.clear();
            greetingArraylist.add("");

            try {
                HttpURLConnection con = (HttpURLConnection) (new URL("" + apiUrl + "/DBSync")).openConnection();
                con.setRequestMethod("POST");
                con.setDoInput(true);
                con.setDoOutput(true);
                con.connect();

                HttpClient httpClient = new DefaultHttpClient();
                HttpPost httpPost = new HttpPost("" + apiUrl + "/DBSync");

                List<NameValuePair> list = new ArrayList<NameValuePair>();
                list.add(new BasicNameValuePair("name", "greeting"));

                httpPost.setEntity(new UrlEncodedFormEntity(list));
                HttpResponse httpResponse = httpClient.execute(httpPost);

                HttpEntity httpEntity = httpResponse.getEntity();
                String s = readResponse(httpResponse);

                if (s.isEmpty() || !s.startsWith("[")) {
                    result = "Greeting Not Foundd";
                    return result;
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
                    greet_name = ((String) line.get(0));

                    greetingArraylist.add(greet_name);
                }

                if (greetingArraylist.size()!=0) {
                    result = "Greeting Synced Successfully";
                }
            } catch (Exception e) {
                result = e.getMessage();
            }
            return result;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            pd = new ProgressDialog(AddCustomer.this);
            pd.setTitle("Please Wait ");
            pd.setMessage("Greetings are loading ........");
            pd.setCancelable(false);
            pd.setIndeterminate(true);
            pd.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            pd.show();
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            pd.dismiss();

            if (result.equals("Greeting Synced Successfully")) {
                loadGreetingSpinner();
            }
        }
    }

    private void loadGreetingSpinner() {
        ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, greetingArraylist);

        dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        greetingspinner.setAdapter(dataAdapter);
        dataAdapter.notifyDataSetChanged();
        selectGreetingSpinner();
    }
    private void selectGreetingSpinner() {
        greetingspinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                try {
                    selectedgreeting = parent.getSelectedItem().toString();

                } catch (NullPointerException ex) {
                } catch (ArrayIndexOutOfBoundsException ex) {
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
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
        } catch (Exception e) {
            a = "Error" + e.getMessage();
            return a;
        }
        return a;
    }
}