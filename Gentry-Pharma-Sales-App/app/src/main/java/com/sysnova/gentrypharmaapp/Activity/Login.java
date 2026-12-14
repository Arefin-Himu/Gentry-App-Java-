package com.sysnova.gentrypharmaapp.Activity;

import static com.sysnova.gentrypharmaapp.Database.PostgreSQL.apiUrl;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.sysnova.gentrypharmaapp.Database.DatabaseHelper;
import com.sysnova.gentrypharmaapp.R;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.message.BasicNameValuePair;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

public class Login extends AppCompatActivity {
    DatabaseHelper mDatabaseHelper;
    EditText employeeIdEditText, passwordEditText;
    Button loginButton;
    CheckBox saveLoginCheckBox;
    private SharedPreferences loginPreferences;
    private SharedPreferences.Editor loginPrefsEditor;
    boolean saveLogin=false;
    String logged_user_id="", password="";

    String[] permissionsRequired = new String[]{Manifest.permission.CAMERA,
            Manifest.permission.SEND_SMS,
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE};

    public static String employeeid="",ad_user_id = "",org_id="", c_bpartner_id="", ad_client_id = "", m_warehouse_id="", C_SalesRegion_ID="";
    String designation="";
    boolean isloggedout = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_login);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        ActionBar actionBar = getSupportActionBar();
        actionBar.hide();

        mDatabaseHelper = new DatabaseHelper(this);
        employeeIdEditText = (EditText) findViewById(R.id.employeeID_editText);
        passwordEditText = (EditText) findViewById(R.id.password_editText);
        loginButton = (Button) findViewById(R.id.login_button);
        saveLoginCheckBox = (CheckBox)findViewById(R.id.remember_checkbox);

        Intent intent = getIntent();
        Bundle bundle = intent.getExtras();
        if(bundle!=null)
        {
            isloggedout   = getIntent().getBooleanExtra("isloggedout", false);
        }

        loginPreferences = getSharedPreferences("loginPrefs", MODE_PRIVATE);
        loginPrefsEditor = loginPreferences.edit();

        if (isloggedout) {
            loginPrefsEditor.clear();   // deletes all saved data
            loginPrefsEditor.apply();   // or commit()
        }

        saveLogin = loginPreferences.getBoolean("saveLogin", false);

        if (saveLogin == true) {
            employeeIdEditText.setText(loginPreferences.getString("username", ""));
            passwordEditText.setText(loginPreferences.getString("password", ""));
            saveLoginCheckBox.setChecked(true);
        }

        checkPermissionMethod();
        OnLoginButtonClick();
    }

    private void checkPermissionMethod(){
        if (Build.VERSION.SDK_INT >= 23) {
            if (ActivityCompat.checkSelfPermission(Login.this, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(Login.this, Manifest.permission.INTERNET) != PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(Login.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(Login.this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                // TODO: Consider calling

                ActivityCompat.requestPermissions(Login.this, permissionsRequired, 1);
                return;
            }
        }
    }

    private void OnLoginButtonClick() {
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                employeeid = employeeIdEditText.getText().toString();
                password = passwordEditText.getText().toString();

                if(employeeid.isEmpty()){
                    employeeIdEditText.setError("Please Enter user Name");
                    return;
                }

                if(password.isEmpty()){
                    passwordEditText.setError("Please Enter Password");
                    return;
                }

                if (saveLoginCheckBox.isChecked()) {
                    loginPrefsEditor.putBoolean("saveLogin", true);
                    loginPrefsEditor.putString("username", employeeid);
                    loginPrefsEditor.putString("password", password);
                    loginPrefsEditor.commit();
                } else {
                    loginPrefsEditor.clear();
                    loginPrefsEditor.commit();
                }

                AsyncSender task = new AsyncSender();
                task.execute();
            }
        });
    }

    private final class AsyncSender extends AsyncTask<String, String, String> {

        ProgressDialog pd;

        @Override
        protected String doInBackground(String... params) {
            String result="",error="";
            boolean res=false;

            mDatabaseHelper.deleteEmployee();

            try {
                HttpURLConnection con = (HttpURLConnection) ( new URL(""+apiUrl+"/Login")).openConnection();
                con.setRequestMethod("POST");
                con.setDoInput(true);
                con.setDoOutput(true);
                con.connect();

                HttpClient httpClient=new DefaultHttpClient();
                HttpPost httpPost=new HttpPost(""+apiUrl+"/Login");

                List<NameValuePair> list=new ArrayList<NameValuePair>();
                list.add(new BasicNameValuePair("name", employeeid));
                list.add(new BasicNameValuePair("pass",password));
                httpPost.setEntity(new UrlEncodedFormEntity(list));
                HttpResponse httpResponse=	httpClient.execute(httpPost);

                HttpEntity httpEntity=httpResponse.getEntity();
                String s= readResponse(httpResponse);
                int y = s.length();

                if (s.isEmpty() || !s.startsWith("[")){
                    result=s;
                    return result;
                }

                ArrayList list4=new ArrayList();

                String[] parts = s.split("_");
                for(int i=0;i<parts.length;i++){
                    Vector line1=new Vector();

                    String[] parts1 = parts[i].split(",");
                    for(int j=0;j<parts1.length;j++){
                        String value = parts1[j].replaceFirst("[\\[\\]\\\" \"\\^:,]","");
                        value=value.replaceAll("[\\[\\]]","");
                        line1.add(value);

                    }
                    list4.add(line1);
                }

                String userid ="", employeename="", pass="" , orgname=""  ,   address1="", terrName="", area="", region="";

                for(int i1=0;i1<list4.size();i1++){
                    Vector line= (Vector) list4.get(i1);
                    ad_user_id=(String) line.get(0);
                    userid = (String) line.get(1);
                    employeename = (String) line.get(2);
                    pass = (String) line.get(3);
                    orgname = (String) line.get(4);
                    org_id = (String) line.get(5);
                    c_bpartner_id = (String) line.get(6);
                    address1 = (String) line.get(7);
                    ad_client_id = (String) line.get(8);
                    m_warehouse_id = (String) line.get(9);
                    designation = (String) line.get(10);
                    terrName = (String) line.get(11);
                    area = (String) line.get(12);
                    region = (String) line.get(13);
                    String period = (String) line.get(14);
                    C_SalesRegion_ID = (String) line.get(15);

                    logged_user_id=ad_user_id;

                    res= mDatabaseHelper.insertIntoEmployee(ad_user_id, userid, employeename, pass , orgname , org_id , c_bpartner_id,  address1,ad_client_id, m_warehouse_id, designation,terrName, area, region, period, C_SalesRegion_ID);
                }
                if (res) {
                    result="Success";

                } else {
                    error="Failed to save Employee";
                    return error;
                }
            } catch (ClientProtocolException e) {
                error=e.getMessage();
                return  error;
            } catch (UnsupportedEncodingException e) {
                error=e.getMessage();
                return  error;
            } catch (IOException e) {
                error="Failed To Connect";
                return  error;
            }
            return result;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pd = new ProgressDialog(Login.this);
            pd.setTitle("Please Wait ");
            pd.setMessage("Logging In ........");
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
                finish();
                Intent activityintent = new Intent(Login.this, DBSyncActivity.class);
                startActivity(activityintent);
            } else {
                ShowAlert("ERROR",result);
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

    private void toastMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }


    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finishAffinity();
    }

    public void ShowAlert(String title,String msg){

        androidx.appcompat.app.AlertDialog.Builder dlgAlert  = new androidx.appcompat.app.AlertDialog.Builder(Login.this);

        dlgAlert.setMessage(msg);
        dlgAlert.setTitle(title);
        dlgAlert.setIcon(R.drawable.pharma_logo);
        dlgAlert.setPositiveButton("OK", null);
        dlgAlert.setCancelable(true);
        dlgAlert.create().show();
    }

}