package com.sysnova.gentrypharmaapp.Activity;

import static com.sysnova.gentrypharmaapp.Activity.Login.ad_user_id;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import com.sysnova.gentrypharmaapp.Adapter.ShowDoctor;
import com.sysnova.gentrypharmaapp.Database.DatabaseHelper;
import com.sysnova.gentrypharmaapp.Model.ViewDoctorListModel;
import com.sysnova.gentrypharmaapp.R;

import java.util.ArrayList;

public class Doctors extends AppCompatActivity {

    DatabaseHelper mDatabaseHelper;
    String t_doctor_amt = "";
    TextView t_doct;
    ArrayList<ViewDoctorListModel> doctorListModalArrayList = new ArrayList<>();
    RecyclerView DoctorRecyclerView;
    ImageView adddoctor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctors);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        ActionBar actionBar = getSupportActionBar();
        actionBar.hide();

        mDatabaseHelper = new DatabaseHelper(this);
        t_doct = findViewById(R.id.total_doctor);
        DoctorRecyclerView = findViewById(R.id.doctorrecyclerview);
        adddoctor = findViewById(R.id.adddoctor_imgbtn);

        getTotalDoctorAmount();
        loadDoctorList();

        adddoctor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Doctors.this, AddDoctor.class);
                startActivity(intent);
            }
        });
    }

    public void getTotalDoctorAmount(){
        Cursor data = mDatabaseHelper.gettotalDoctors(ad_user_id);

        if (data.moveToNext()) {
            t_doctor_amt = data.getString(0);
        }
        t_doct.setText("Total Doctors : "+t_doctor_amt);
    }

    private void loadDoctorList(){
        if(!doctorListModalArrayList.isEmpty()) {
            doctorListModalArrayList.clear();
        }
        Cursor data = mDatabaseHelper.getAllDoctors(ad_user_id);

        if(data.moveToFirst()){
            do{
                String user_id = data.getString(1);
                String t_doctorinfo_id = data.getString(2);
                String doctorname = data.getString(3);
                String degreename = data.getString(4);
                String designation = data.getString(5);
                String speciality = data.getString(9);

                System.out.println(t_doctorinfo_id+"======"+doctorname+"======"+degreename);

                ViewDoctorListModel doctorListModel = new ViewDoctorListModel(doctorname,degreename, designation, speciality);
                doctorListModalArrayList.add(doctorListModel);
            }while(data.moveToNext());
        }
        System.out.println(doctorListModalArrayList);
        initRecyclerView();
    }

    public void initRecyclerView() {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false);
        DoctorRecyclerView.setLayoutManager(linearLayoutManager);
        ShowDoctor adapter = new ShowDoctor(doctorListModalArrayList,Doctors.this);
        DoctorRecyclerView.setAdapter(adapter);
    }
}