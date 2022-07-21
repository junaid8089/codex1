package com.perfect.scoreconnect.Service

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Environment
import android.os.IBinder
import android.support.v4.app.ActivityCompat
import android.support.v4.content.ContextCompat
import android.telephony.PhoneStateListener
import android.telephony.TelephonyManager
import android.util.Log
import android.widget.Toast
import com.perfect.scoreconnect.Activity.AddRemarkActivity
import com.perfect.scoreconnect.Activity.OfflineCallRemarkActivity
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import java.io.File
import java.io.IOException

class PhoneCallStatesServiceNew : Service() {

    val TAG : String="PhoneCallStatesServiceNew";
    private var telephonyManager: TelephonyManager? = null
    private var listener: PhoneStateListener? = null
    private var isOnCall = false

    private var FK_Account: String? = null
    private var SubModule: String? = null
    private var CusNam: String? = null
    private var acctNo: String? = null

    private var ScCall: String? = null
    private var CallRecord: String? = null

    private var mPlayer: MediaPlayer? = null
    private var fileName: String? = null
    private var mRecorder: MediaRecorder?=null


    override fun onBind(intent: Intent?): IBinder? {
       return null
    }

    override fun onCreate() {
        super.onCreate()
        isOnCall = false
        telephonyManager = getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
    }


    @SuppressLint("LongLogTag")
    override fun onStartCommand(intent: Intent, flags: Int, startId: Int): Int {

        SubModule = intent.getStringExtra("SubModule")
        FK_Account = intent.getStringExtra("FK_Account")
        CusNam = intent.getStringExtra("Custname")
        acctNo = intent.getStringExtra("AccountNo")

        Log.e(TAG,"onStartCommand   "+acctNo);

        listener = object : PhoneStateListener(){
            override fun onCallStateChanged(state: Int, phoneNumber: String?) {
                Log.e(TAG,"onStartCommand  53 "+acctNo);

                val recCall = applicationContext.getSharedPreferences(Config.SHARED_PREF23, 0)
                CallRecord = recCall.getString("Record", "")
                ScCall = recCall.getString("SCall", "")
                Log.e(TAG,"onStartCommand  74 "+CallRecord);

                if (ScCall!!.isNotEmpty()){

                    if (state!!.equals(TelephonyManager.CALL_STATE_IDLE)){
                        if (isOnCall){
                            isOnCall=false
                            stopRecording()
                            ScCall=""
                            when(ConnectivityUtils.isConnected(applicationContext)){
                                true->{
                                    Log.e(TAG,"CALL_STATE_IDLE  92  ");
                                    // Internet Available
                                    val intent = Intent(applicationContext, AddRemarkActivity::class.java)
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
                                    applicationContext.startActivity(intent)

                                }
                                false->{
                                    Log.e(TAG,"CALL_STATE_IDLE  109  "+TelephonyManager.CALL_STATE_IDLE);
                                    //No internet
                                    //HIDE 20.07.2022
//                                    val intOffline = Intent(applicationContext, OfflineCallRemarkActivity::class.java)
//                                    intOffline.flags = Intent.FLAG_ACTIVITY_NEW_TASK
//                                    intOffline.putExtra("FK_Account", FK_Account)
//                                    intOffline.putExtra("SubModule", SubModule)
//                                    intOffline.putExtra("Custname", CusNam)
//                                    intOffline.putExtra("AccountNo", acctNo)
//                                    intOffline.putExtra("Request", false)
//                                    // intOffline.putExtra("Request", isRecord)
//                                    intOffline.putExtra("CallType", "1")
//                                    intOffline.putExtra("ReqTypeMode", "1")
//                                    applicationContext.startActivity(intOffline)

                                    //ADD 20.07.2022

                                    val intent = Intent(applicationContext, AddRemarkActivity::class.java)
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
                                    applicationContext.startActivity(intent)
                                }
                            }
                        }


                        CallRecord="";

                        val cRec = applicationContext.getSharedPreferences(Config.SHARED_PREF23,0)
                        val cR = cRec.edit()
                        cR.putString("Record", "")
                        cR.putString("SCall", "")
                        cR.commit()


                    }else if (state!!.equals(TelephonyManager.CALL_STATE_OFFHOOK)){


                        if (!isOnCall){
                            isOnCall=true
                            val permission = ContextCompat.checkSelfPermission(applicationContext,
                                Manifest.permission.RECORD_AUDIO)
                            if (permission!= PackageManager.PERMISSION_GRANTED) {
                                showToast("Plaese Enable Record Permission")
                                ActivityCompat.requestPermissions(
                                    applicationContext as Activity,
                                    arrayOf(Manifest.permission.RECORD_AUDIO), 1
                                )
                            } else {
                                if(CallRecord!!.isNotEmpty()){
                                    CallRecord=""
                                    startRecording();
                                }
                                //startRecording();
                            }
                        }

                    }

                }

                //////////
            }
        }

        telephonyManager!!.listen(listener, PhoneStateListener.LISTEN_CALL_STATE)
        return 1
    }

    private fun showToast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        super.onDestroy()
    }

    private fun startRecording() {
        //we use the MediaRecorder class to record
        mRecorder = MediaRecorder()
        mRecorder!!.setAudioSource(MediaRecorder.AudioSource.VOICE_COMMUNICATION)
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
            mRecorder!!.prepare()
            mRecorder!!.start()
        } catch (e: IOException) {
            e.printStackTrace()
        }
        stopPlaying()
    }

    private fun stopPlaying() {
        try {
            mPlayer!!.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        mPlayer = null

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
            Toast.makeText(this, "Recording saved successfully.", Toast.LENGTH_SHORT).show()
        }

    }
}