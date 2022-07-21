package com.perfect.scoreconnect.Service

import android.Manifest
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Environment
import android.support.v4.app.ActivityCompat
import android.support.v4.content.ContextCompat
import android.telephony.TelephonyManager
import android.util.Log
import android.widget.Toast
import com.perfect.scoreconnect.Activity.AddRemarkActivity
import com.perfect.scoreconnect.Activity.OfflineCallRemarkActivity
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import java.io.File
import java.io.IOException


class PhonecallReceiver : BroadcastReceiver() {

    private var FK_Account: String? = null
    private var SubModule: String? = null
    private var CusNam: String? = null
    private var acctNo: String? = null

    private var ScCall: String? = null
    private var CallRecord: String? = null

    private var Hook: Int? = 0
    private var Idle: Int? = 0

    private var mPlayer: MediaPlayer? = null
    private var fileName: String? = null
    private var mRecorder:MediaRecorder?=null

    override fun onReceive(context: Context?, intent: Intent?) {

//        if (intent != null) {
//            Log.e("PhonecallReceiver",""+intent.getStringExtra("VALUE"))
//        }; // here "value" = 0.
//        val recCall = a
        Log.e("PhonecallReceiver_START","CALL_STATE_IDLE  ")
        val recCall = context!!.getSharedPreferences(Config.SHARED_PREF23, 0)

        FK_Account = recCall.getString("SubModule", "")
        SubModule = recCall.getString("FK_Account", "")
        CusNam = recCall.getString("AccountNo", "")
        acctNo = recCall.getString("Custname", "")
        CallRecord = recCall.getString("Record", "")
        ScCall = recCall.getString("SCall", "")
        Hook = recCall.getInt("Hook", 0)
        Idle = recCall.getInt("Idle", 0)

        val tm = context!!.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        if (tm.callState!!.equals(TelephonyManager.CALL_STATE_IDLE)){
            Log.e("PhonecallReceiver","CALL_STATE_IDLE  ")
            Log.e("PhonecallReceiver","  "+FK_Account +"  "+SubModule+"  "+CusNam +recCall.getInt("Hook",0 ))
            if (ScCall!!.isNotEmpty()){

                if (Idle==0){
                    ScCall ="";
                    Idle  =Idle!!+1
                    stopRecording()
                    when(ConnectivityUtils.isConnected(context)){
                        true->{
                            //  Log.e(TAG,"CALL_STATE_IDLE  92  ");
                            // Internet Available

                            val intent = Intent(context, AddRemarkActivity::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            intent.putExtra("FK_Account", FK_Account)
                            intent.putExtra("SubModule", SubModule)
                            intent.putExtra("Custname", CusNam)
                            intent.putExtra("AccountNo", acctNo)
                            intent.putExtra("audiofile",fileName)
                            intent.putExtra("Request", false)
                            // intent.putExtra("Request", isRecord)
                            intent.putExtra("CallType", "1")
                            intent.putExtra("ReqTypeMode", "1")
                            context.startActivity(intent)

                        }
                        false->{
                            //  Log.e(TAG,"CALL_STATE_IDLE  109  "+TelephonyManager.CALL_STATE_IDLE);
                            //No internet
                            //HIDE 20.07.2022

//                            val intOffline = Intent(context, OfflineCallRemarkActivity::class.java)
//                            intOffline.flags = Intent.FLAG_ACTIVITY_NEW_TASK
//                            intOffline.putExtra("FK_Account", FK_Account)
//                            intOffline.putExtra("SubModule", SubModule)
//                            intOffline.putExtra("Custname", CusNam)
//                            intOffline.putExtra("AccountNo", acctNo)
//                            intOffline.putExtra("Request", false)
//                            // intOffline.putExtra("Request", isRecord)
//                            intOffline.putExtra("CallType", "1")
//                            intOffline.putExtra("ReqTypeMode", "1")
//                            context.startActivity(intOffline)

                            //ADD 20.07.2022
                            val intent = Intent(context, AddRemarkActivity::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            intent.putExtra("FK_Account", FK_Account)
                            intent.putExtra("SubModule", SubModule)
                            intent.putExtra("Custname", CusNam)
                            intent.putExtra("AccountNo", acctNo)
                            intent.putExtra("audiofile",fileName)
                            intent.putExtra("Request", false)
                            // intent.putExtra("Request", isRecord)
                            intent.putExtra("CallType", "1")
                            intent.putExtra("ReqTypeMode", "1")
                            context.startActivity(intent)

                        }
                    }

                    CallRecord="";

                    val cRec = context.getSharedPreferences(Config.SHARED_PREF23,0)
                    val cR = cRec.edit()
                    cR.putString("SubModule", "")
                    cR.putString("FK_Account", "")
                    cR.putString("AccountNo", "")
                    cR.putString("Custname", "")
                    cR.putString("Record", "")
                    cR.putString("SCall", "")
                    cR.commit()
                }

            }
        }
        if (tm.callState!!.equals(TelephonyManager.CALL_STATE_OFFHOOK)){
            Log.e("PhonecallReceiver","CALL_STATE_OFFHOOK  ")
            Log.e("PhonecallReceiver","  "+FK_Account +"  "+SubModule+"  "+CusNam)
            Log.e("PhonecallReceiver_Hook","  "+Hook )
            if (Hook == 0){
                Hook = Hook!! +1
                Log.e("PhonecallReceiver_Hook","  "+Hook )
                val permission = ContextCompat.checkSelfPermission(context,
                    Manifest.permission.RECORD_AUDIO)
                if (permission!= PackageManager.PERMISSION_GRANTED) {
                    showToast("Plaese Enable Record Permission")
                    ActivityCompat.requestPermissions(
                        context as Activity,
                        arrayOf(Manifest.permission.RECORD_AUDIO), 1
                    )
                } else {
                    if(CallRecord!!.isNotEmpty()){
                        startRecording();
                    }
                    // startRecording();
                }
            }


        }



    }
    private fun showToast(msg: String) {
       // Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    private fun startRecording() {
        //we use the MediaRecorder class to record
        mRecorder = MediaRecorder()
        mRecorder!!.setAudioSource(MediaRecorder.AudioSource.MIC)
        mRecorder!!.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
        /*In the lines below, we create a directory named VoiceRecorderSimplifiedCoding/Audios in the phone storage
         * and the audios are being stored in the Audios folder  */
        val root = Environment.getExternalStorageDirectory()
        val file =
            File(root.absolutePath + "/VoiceRecorderSimplifiedCoding/Audios")
        if (!file.exists()) {
            file.mkdirs()
        }
        fileName = root.absolutePath + "/VoiceRecorderSimplifiedCoding/Audios/" + (System.currentTimeMillis()
            .toString() + ".mp3")
        Log.d("filename", fileName)
        mRecorder!!.setOutputFile(fileName)
        mRecorder!!.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
        try {
          //  Log.e(TAG,"CALL_STATES   187")
            mRecorder!!.prepare()
            mRecorder!!.start()
        } catch (e: IOException) {
            e.printStackTrace()
        }
        stopPlaying()
    }

    private fun stopRecording() {
        try {
            mRecorder!!.stop()
            mRecorder!!.release()
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }
        mRecorder = null
        if(CallRecord!!.isNotEmpty()){
         //   Toast.makeText(this, "Recording saved successfully.", Toast.LENGTH_SHORT).show()

        }
        // Toast.makeText(this, "Recording saved successfully.", Toast.LENGTH_SHORT).show()

    }

    private fun stopPlaying() {
        try {
            mPlayer!!.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        mPlayer = null

    }
}