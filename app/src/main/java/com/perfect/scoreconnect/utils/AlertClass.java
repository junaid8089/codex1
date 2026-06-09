package com.perfect.scoreconnect.utils;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.perfect.scoreconnect.R;


public class AlertClass {

    private int checkMScore;
    private View dialogView;
    public void alertMessage1(String msg1, String msg2, int type, Context context, Activity activity) {

        try{


            com.perfect.scoreconnect.session.SessionAlertDialogBuilder dialogBuilder = new com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context);

            LayoutInflater inflater = activity.getLayoutInflater();

                dialogView = inflater.inflate(R.layout.alert_layout_new, null);


//        View dialogView = inflater.inflate(R.layout.alert_layout_lite, null);
            dialogBuilder.setView(dialogView);

            AlertDialog alertDialog = dialogBuilder.create();
            Button btn_ok =  dialogView.findViewById(R.id.btn_ok);
            TextView txt_title =  dialogView.findViewById(R.id.txt_title);
            TextView txt_content =  dialogView.findViewById(R.id.txt_content);
            ImageView img_pop = dialogView.findViewById(R.id.img_pop);
            //    btn_ok.setAllCaps(false);

            if (msg1.isEmpty())
            {
                txt_title.setVisibility(View.INVISIBLE);
            }
            else
            {
                txt_title.setText(msg1);
            }
//        txt_title.setText(msg1+".!!!");
            txt_content.setText(msg2);



//        SharedPreferences imageurlSP = context.getSharedPreferences(Config.SHARED_PREF13, 0);
//        String IMAGEURL = imageurlSP.getString("imageurl","");
//        SharedPreferences AppIconImageCodeSP = context.getSharedPreferences(Config.SHARED_PREF3, 0);
//        String AppIconImageCodePath =IMAGEURL+AppIconImageCodeSP.getString("AppIconImageCode","");
//        PicassoTrustAll.getInstance(context).load(AppIconImageCodePath).error(R.drawable.no_network).into(img_applogo);


            img_pop.setImageResource(R.drawable.ic_message);

//        Log.i("responseMsg","type="+type);
//        if (type==0)
//        {
//            img_pop.setImageResource(R.drawable.ic_warning_one);
//        }
//
//        if (type==1)
//        {
//            img_pop.setImageResource(R.drawable.no_network);
//        }
//        if (type==2)
//        {
//            img_pop.setImageResource(R.drawable.ic_success_one2);
//        }
//        if (type==3)
//        {
//            img_pop.setImageResource(R.drawable.ic_failed_one);
//        }


            //  TextView tv_cancel =  dialogView.findViewById(R.id.tv_cancel);
//        tv_cancel.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                alertDialog.dismiss();
//            }
//        });
            btn_ok.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    alertDialog.dismiss();

                    if (type==8){
                        activity.onBackPressed();
                    }


//
//                if ( Build.VERSION.SDK_INT >= Build.VERSION_CODES.N ){
//                    try{
//                        final Uri data = FileProvider.getUriForFile(
//                                context, BuildConfig.APPLICATION_ID + ".fileprovider", new File( msg2 )
//                        );
//                        context.grantUriPermission( context.getPackageName(), data, Intent.FLAG_GRANT_READ_URI_PERMISSION);
//                        final Intent intent = new Intent(Intent.ACTION_VIEW)
//                                .setDataAndType(data, "application/pdf")
//                                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//                        context.startActivity(intent);
//                    }catch ( Exception e ){
//                        if ( IScoreApplication.DEBUG ){
//                            Log.e("error", e.toString() );
//                        }
//                    }
//                }
//                else {
//                    File file = new File(msg2);
//                    Intent target = new Intent( Intent.ACTION_VIEW );
//                    target.setDataAndType(Uri.fromFile(file), "application/pdf");
//                    target.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
//
//                    Intent intent = Intent.createChooser(target, "Open File");
//                    try {
//                        context.startActivity(intent);
//                    } catch (ActivityNotFoundException e) {
//                        //  alertMessage1("", "Please install App to open PDF file");
//
//                        new AlertClass().alertMessage1("Alert","Please install App to open PDF file",0,context,activity);
//
//                        /*DialogUtil.showAlert(LoanMinistatement.this,
//                                "Please install App to open PDF file");*/
//                    }
//                }



                }
            });
            alertDialog.setCanceledOnTouchOutside(false);
            alertDialog.getWindow().setBackgroundDrawableResource(R.color.color_transparent);
            alertDialog.show();
        }catch (Exception e){

            Log.e("0022002200   ","00  "+e.toString());
        }


    }

    public void alertMessage2(String msg1, String msg2, int type, Context context, Activity activity) {

        try{


            com.perfect.scoreconnect.session.SessionAlertDialogBuilder dialogBuilder = new com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context);

            LayoutInflater inflater = activity.getLayoutInflater();

                dialogView = inflater.inflate(R.layout.alert_layout_new, null);


//        View dialogView = inflater.inflate(R.layout.alert_layout_lite, null);
            dialogBuilder.setView(dialogView);

            AlertDialog alertDialog = dialogBuilder.create();
            Button btn_ok =  dialogView.findViewById(R.id.btn_ok);
            TextView txt_title =  dialogView.findViewById(R.id.txt_title);
            TextView txt_content =  dialogView.findViewById(R.id.txt_content);
            ImageView img_pop = dialogView.findViewById(R.id.img_pop);
            //    btn_ok.setAllCaps(false);

            if (msg1.isEmpty())
            {
                txt_title.setVisibility(View.INVISIBLE);
            }
            else
            {
                txt_title.setText(msg1);
            }
//        txt_title.setText(msg1+".!!!");
            txt_content.setText(msg2);



//        SharedPreferences imageurlSP = context.getSharedPreferences(Config.SHARED_PREF13, 0);
//        String IMAGEURL = imageurlSP.getString("imageurl","");
//        SharedPreferences AppIconImageCodeSP = context.getSharedPreferences(Config.SHARED_PREF3, 0);
//        String AppIconImageCodePath =IMAGEURL+AppIconImageCodeSP.getString("AppIconImageCode","");
//        PicassoTrustAll.getInstance(context).load(AppIconImageCodePath).error(R.drawable.no_network).into(img_applogo);


            img_pop.setImageResource(R.drawable.ic_message);

//        Log.i("responseMsg","type="+type);
//        if (type==0)
//        {
//            img_pop.setImageResource(R.drawable.ic_warning_one);
//        }
//
//        if (type==1)
//        {
//            img_pop.setImageResource(R.drawable.no_network);
//        }
//        if (type==2)
//        {
//            img_pop.setImageResource(R.drawable.ic_success_one2);
//        }
//        if (type==3)
//        {
//            img_pop.setImageResource(R.drawable.ic_failed_one);
//        }


            //  TextView tv_cancel =  dialogView.findViewById(R.id.tv_cancel);
//        tv_cancel.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                alertDialog.dismiss();
//            }
//        });
            btn_ok.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    alertDialog.dismiss();
                    activity.finish();


//
//                if ( Build.VERSION.SDK_INT >= Build.VERSION_CODES.N ){
//                    try{
//                        final Uri data = FileProvider.getUriForFile(
//                                context, BuildConfig.APPLICATION_ID + ".fileprovider", new File( msg2 )
//                        );
//                        context.grantUriPermission( context.getPackageName(), data, Intent.FLAG_GRANT_READ_URI_PERMISSION);
//                        final Intent intent = new Intent(Intent.ACTION_VIEW)
//                                .setDataAndType(data, "application/pdf")
//                                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//                        context.startActivity(intent);
//                    }catch ( Exception e ){
//                        if ( IScoreApplication.DEBUG ){
//                            Log.e("error", e.toString() );
//                        }
//                    }
//                }
//                else {
//                    File file = new File(msg2);
//                    Intent target = new Intent( Intent.ACTION_VIEW );
//                    target.setDataAndType(Uri.fromFile(file), "application/pdf");
//                    target.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
//
//                    Intent intent = Intent.createChooser(target, "Open File");
//                    try {
//                        context.startActivity(intent);
//                    } catch (ActivityNotFoundException e) {
//                        //  alertMessage1("", "Please install App to open PDF file");
//
//                        new AlertClass().alertMessage1("Alert","Please install App to open PDF file",0,context,activity);
//
//                        /*DialogUtil.showAlert(LoanMinistatement.this,
//                                "Please install App to open PDF file");*/
//                    }
//                }



                }
            });
            alertDialog.setCanceledOnTouchOutside(false);
            alertDialog.getWindow().setBackgroundDrawableResource(R.color.color_transparent);
            alertDialog.show();
        }catch (Exception e){

            Log.e("0022002200   ","00  "+e.toString());
        }


    }
    public void alertSucess(String msg1, String msg2, int type, Context context, Activity activity) {

        com.perfect.scoreconnect.session.SessionAlertDialogBuilder dialogBuilder = new com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context);

        LayoutInflater inflater = activity.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.alert_layout_new, null);
        dialogBuilder.setView(dialogView);

        AlertDialog alertDialog = dialogBuilder.create();
        Button btn_ok =  dialogView.findViewById(R.id.btn_ok);
        TextView txt_title =  dialogView.findViewById(R.id.txt_title);
        TextView cancel_txt =  dialogView.findViewById(R.id.cancel_txt);
        TextView txt_content =  dialogView.findViewById(R.id.txt_content);
    //    btn_ok.setVisibility(View.GONE);
//        cancel_txt.setVisibility(View.VISIBLE);
//        cancel_txt.setText("Ok");

        if (msg1.isEmpty())
        {
            txt_title.setVisibility(View.INVISIBLE);
        }
        else
        {
            txt_title.setText(msg1+".!!!");
        }
//        txt_title.setText(msg1+".!!!");
        txt_content.setText(msg2);
        ImageView img_pop = dialogView.findViewById(R.id.img_pop);


//        SharedPreferences imageurlSP = context.getSharedPreferences(Config.SHARED_PREF13, 0);
//        String IMAGEURL = imageurlSP.getString("imageurl","");
//        SharedPreferences AppIconImageCodeSP = context.getSharedPreferences(Config.SHARED_PREF3, 0);
//        String AppIconImageCodePath =IMAGEURL+AppIconImageCodeSP.getString("AppIconImageCode","");
//        PicassoTrustAll.getInstance(context).load(AppIconImageCodePath).error(R.drawable.no_network).into(img_applogo);


        img_pop.setImageResource(R.drawable.ic_message);

//        Log.i("responseMsg","type="+type);
//
//        if (type==0)
//        {
//            img_pop.setImageResource(R.drawable.ic_success_one2);
//        }
//        if (type==1)
//        {
//            img_pop.setImageResource(R.drawable.ic_failed_one);
//        }


        //  TextView tv_cancel =  dialogView.findViewById(R.id.tv_cancel);
//        tv_cancel.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                alertDialog.dismiss();
//            }
//        });
        btn_ok.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                //  finishAffinity();
                alertDialog.dismiss();

            }
        });
        cancel_txt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                //  finishAffinity();
                alertDialog.dismiss();

            }
        });
        alertDialog.setCanceledOnTouchOutside(false);
        alertDialog.getWindow().setBackgroundDrawableResource(R.color.color_transparent);
        alertDialog.show();
    }
}
