package com.doroob.usyc;

import android.graphics.Bitmap;
import android.net.Uri;

public class VarContact {
    public String contactName, contactNumber, ID;
    public Bitmap photo;
    public Uri photoUri;
    public boolean registered;
    public int viewType;

    public VarContact() {
    }

    public VarContact(String contactName, String contactNumber, int viewType) {
        this.contactName = contactName;
        this.contactNumber = contactNumber;
        this.viewType = viewType;
    }

    public VarContact(String contactName, String contactNumber, String ID, Bitmap photo, Uri photoUri, int viewType) {
        this.contactName = contactName;
        this.contactNumber = contactNumber;
        this.ID = ID;
        this.photo = photo;
        this.photoUri = photoUri;
        this.viewType = viewType;
    }

    public VarContact(String contactName, String contactNumber, String ID, Uri photoUri) {
        this.contactName = contactName;
        this.contactNumber = contactNumber;
        this.ID = ID;
        this.photoUri = photoUri;
    }

    public VarContact(String contactName, String contactNumber, String ID, Bitmap photo, Uri photoUri, boolean registered, int viewType) {
        this.contactName = contactName;
        this.contactNumber = contactNumber;
        this.ID = ID;
        this.photo = photo;
        this.photoUri = photoUri;
        this.registered = registered;
        this.viewType = viewType;
    }

    public boolean isRegistered() {
        return registered;
    }

    public void setRegistered(boolean registered) {
        this.registered = registered;
    }

    public String getID() {
        return ID;
    }

    public void setID(String ID) {
        this.ID = ID;
    }

    public Bitmap getPhoto() {
        return photo;
    }

    public void setPhoto(Bitmap photo) {
        this.photo = photo;
    }

    public Uri getPhotoUri() {
        return photoUri;
    }

    public void setPhotoUri(Uri photoUri) {
        this.photoUri = photoUri;
    }

    public VarContact(int viewType) {
        this.viewType = viewType;
    }

    public int getViewType() {
        return viewType;
    }

    public void setViewType(int viewType) {
        this.viewType = viewType;
    }

    public String getContactName() {
        return contactName;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }
}
