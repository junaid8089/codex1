package com.perfect.scoreconnect.Helper;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.provider.CallLog;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.widget.Toast;

import com.perfect.scoreconnect.Activity.AddRemarkActivity;
import com.perfect.scoreconnect.Helper.Config;

import java.util.Date;

public class MyPhoneStateListener extends PhoneStateListener {

    private Context mContext;
    private static boolean isIncoming;
    private static Date callStartTime;
    private static String savedNumber;
    private String FK_Account,SubModule,CusNam,acctNo;
    private SharedPreferences cusName;
    public static Boolean phoneRinging = false;
    private static int lastState = TelephonyManager.CALL_STATE_IDLE;

    public MyPhoneStateListener(Context context) {
        this.mContext = context;
    }
    public MyPhoneStateListener(Context context,String fk_account,String submodule,String cusName,String AcctNo) {
        this.mContext = context;
        this.FK_Account = fk_account;
        this.SubModule = submodule;
        this.CusNam = cusName;
        this.acctNo = AcctNo;

    }

    public void onCallStateChanged(int state, String incomingNumber) {
        Log.e("MyPhoneStateListener", "CALL_STATES");
        cusName = mContext.getSharedPreferences(Config.SHARED_PREF11, 0);
        switch (state) {
            case TelephonyManager.CALL_STATE_IDLE:
                Log.d("DEBUG", "CALL_STATES");
                phoneRinging = false;

                if(lastState == TelephonyManager.CALL_STATE_RINGING){
                        //Ring but no pickup-  a miss
                        //Toast.makeText(mContext, "Ringing but no pickup" + savedNumber + " Call time " + callStartTime +" Date " + new Date() , Toast.LENGTH_SHORT).show();
                    }
                    else if(isIncoming){

                        //Toast.makeText(mContext, "Incoming " + savedNumber + " Call time " + callStartTime  , Toast.LENGTH_SHORT).show();
                    }
                    else{
                        //Toast.makeText(mContext, "outgoing " + savedNumber + " Call time " + callStartTime +" Date " + new Date() , Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(mContext, AddRemarkActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        intent.putExtra("FK_Account",FK_Account);
                        intent.putExtra("SubModule",SubModule);
                        intent.putExtra("CusNam",CusNam);
                        intent.putExtra("acctNo",acctNo);
                        intent.putExtra("Request",false);
                        intent.putExtra("CallType","1");
                        intent.putExtra("ReqTypeMode","1");
                        mContext.startActivity(intent);
                        //Toast.makeText(mContext, "No Call", Toast.LENGTH_LONG).show();

                    }
                break;
            case TelephonyManager.CALL_STATE_OFFHOOK:
                Log.d("DEBUG", "OFFHOOK");
                phoneRinging = false;
                isIncoming = false;
                //Toast.makeText(mContext, "Call Activated", Toast.LENGTH_LONG).show();
                break;
            case TelephonyManager.CALL_STATE_RINGING:
                Log.d("DEBUG", "RINGING");
                phoneRinging = true;
                isIncoming = true;
                //Toast.makeText(mContext, "Ringing", Toast.LENGTH_LONG).show();
                break;
        }
    }




}