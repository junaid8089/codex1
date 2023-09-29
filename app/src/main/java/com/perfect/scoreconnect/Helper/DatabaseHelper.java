package com.perfect.scoreconnect.Helper;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;
import android.graphics.Bitmap;

import com.perfect.scoreconnect.Model.DateModel;
import com.perfect.scoreconnect.Model.StarperformerModel;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "images.db";
    private static final int DB_VERSION = 1;
    public static final String TABLE_NAME = "Images";
    public static final String TABLE_NAME1 = "Date";
    private byte[] imageData = null;
    public static final String ID = "id";
    public static final String ID1 = "id";
    public static final String ID_ODMON = "ID_OdMonPerformance";
    public static final String ID_DATE = "ID";

    public static final String FKUSER = "FK_OdMonUsers";
    public static final String POINT = "Point";
    public static final String NAME = "PerformanceName";
    public static final String IMAGE = "Image";
    public static final String ADDRESS = "Address";
    public static final String BRANCH = "Branch";
    public static final String DESIGNATION = "Designation";
    public static final String PREVIOUSMONTH = "PreviousMonthPoint";
    public static final String LASTUPDATEDDATE = "LastPerformanceupdatedate";

    public DatabaseHelper(Context context) {

        super(context, DATABASE_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String query = "CREATE TABLE " + TABLE_NAME + " ("
                + ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + ID_ODMON + " TEXT,"
                + FKUSER + " TEXT,"
                + POINT + " TEXT, "
                + NAME + " TEXT, "
                + IMAGE + " BLOB, "
                + ADDRESS + " TEXT, "
                + BRANCH + " TEXT, "
                + DESIGNATION + " TEXT, "
                + PREVIOUSMONTH + " TEXT, "
                + LASTUPDATEDDATE + " TEXT)";

        String query1 = "CREATE TABLE " + TABLE_NAME1 + " ("
                + ID1 + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + LASTUPDATEDDATE + " TEXT)";

        db.execSQL(query);
        db.execSQL(query1);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int i, int i1) {
        db.execSQL("DROP TABLE IF EXISTS "+TABLE_NAME);
        onCreate(db);
    }

   // public void insert(String id_odmon,String fkuser,String point,String name,String image,String address,String branch,String designation,String previousmonth) {
        public void insert(String id_odmon,String fkuser,String point,String name,byte[] image,String address,String branch,String designation,String previousmonth) throws SQLiteException {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(ID_ODMON, id_odmon);
        contentValues.put(FKUSER, fkuser);
        contentValues.put(POINT, point);
        contentValues.put(NAME, name);
        contentValues.put(IMAGE, image);
        contentValues.put(ADDRESS, address);
        contentValues.put(BRANCH, branch);
        contentValues.put(IMAGE, image);
        contentValues.put(DESIGNATION, designation);
        contentValues.put(PREVIOUSMONTH, previousmonth);
        //contentValues.put(LASTUPDATEDDATE, lastdate);
        db.insert(TABLE_NAME, null, contentValues);
        db.close();
    }
    public void insert1(String lastupdate) throws SQLiteException {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        //contentValues.put(ID_DATE, id_date);
        contentValues.put(LASTUPDATEDDATE, lastupdate);
        db.insert(TABLE_NAME1, null, contentValues);
        db.close();
    }
    public long getProfilesCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        long count = DatabaseUtils.queryNumEntries(db, TABLE_NAME);
        db.close();
        return count;
    }
    @SuppressLint("Range")




    public void delete() {


        SQLiteDatabase db = this.getWritableDatabase();

        db.execSQL("delete from "+ TABLE_NAME);
        db.close();
    }

    public void delete1() {


        SQLiteDatabase db = this.getWritableDatabase();

        db.execSQL("delete from "+ TABLE_NAME1);
        db.close();
    }

    public List<StarperformerModel> getAllLabels(){

        ArrayList<StarperformerModel> labels = new ArrayList<StarperformerModel>();
        // Select All Query
        String selectQuery = "SELECT  * FROM " + TABLE_NAME;

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                String id =cursor.getString(0);
                String id_odmon =cursor.getString(1);
                String fk_odmon = cursor.getString(2);
                String point = cursor.getString(3);
                String name = cursor.getString(4);
                byte[] image = cursor.getBlob(5);
                String address = cursor.getString(6);
                String branch = cursor.getString(7);
                String designation = cursor.getString(8);
                String previous = cursor.getString(9);
                String lastdate = cursor.getString(10);

                labels.add(new StarperformerModel(id_odmon,fk_odmon,point,name,image,address,branch,designation,previous,lastdate));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return labels;



    }
    public List<DateModel> getAllLabels1(){

        ArrayList<DateModel> labels1 = new ArrayList<DateModel>();
        // Select All Query
        String selectQuery = "SELECT  * FROM " + TABLE_NAME1;

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                String id_date =cursor.getString(0);


                labels1.add(new DateModel(id_date));
            } while (cursor.moveToNext());
        }

        // closing connection
        cursor.close();
        db.close();

        // returning lables
        return labels1;



    }

    public void setImageDataFromBitmap(Bitmap image) {
        if (image != null) {
            //bitmap to byte[]
            imageData = bitmapToByte(image);
        } else {
            imageData = null;
        }
    }

    public byte[] bitmapToByte(Bitmap bitmap) {
        try {
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            //bitmap to byte[] stream
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
            byte[] x = stream.toByteArray();
            //close stream to save memory
            stream.close();
            return x;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
    public String getDataBydate(String date){

        String rv = "";
        SQLiteDatabase db=this.getWritableDatabase();
        String whereclause = "LastPerformanceupdatedate=?";
        String[] whereargs = new String[]{String.valueOf(date)};
        Cursor csr = db.query(TABLE_NAME1,null,whereclause,whereargs,null,null,null);
        if (csr.moveToFirst()) {
            rv = csr.getString(1);
        }
        return rv;

    }


}
