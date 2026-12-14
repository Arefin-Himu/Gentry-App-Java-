package com.sysnova.gentrypharmaapp.Model;

public class ViewDoctorListModel {
    String doctorname,degreename, designation, speciality;

    public ViewDoctorListModel(String doctorname, String degreename, String designation, String speciality) {
        this.doctorname = doctorname;
        this.degreename = degreename;
        this.designation = designation;
        this.speciality = speciality;
    }

    public String getName() {
        return doctorname;
    }

    public void setName(String doctorname) {
        this.doctorname = doctorname;
    }

    public String getDegreename() {
        return degreename;
    }

    public void setDegreename(String degreename) {
        this.degreename = degreename;
    }

    public String getDoctorname() {
        return doctorname;
    }

    public void setDoctorname(String doctorname) {
        this.doctorname = doctorname;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public String getSpeciality() {
        return speciality;
    }

    public void setSpeciality(String speciality) {
        this.speciality = speciality;
    }
}
