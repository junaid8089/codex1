package com.perfect.scoreconnect.Service

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.os.Environment
import android.os.IBinder
import android.telephony.PhoneStateListener
import android.telephony.TelephonyManager
import android.util.Log
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.perfect.scoreconnect.Activity.AddRemarkActivity
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import java.io.File
import java.io.IOException


class PhoneCallStatesService : Service() {

    val TAG : String="PhoneCallStatesService";

    private var telephonyManager: TelephonyManager? = null
    private var listener: PhoneStateListener? = null
    private var isOnCall = false
    private var FK_Account: String? = null
    private var SubModule: String? = null
    private var CusNam: String? = null
    private var acctNo: String? = null
    private var mPlayer: MediaPlayer? = null
    private var fileName: String? = null

    private var ID_Customer: String? = null
    private var type: String? = null
    private var ScCall: String? = null
    private var CallRecord: String? = null
    private var personalJobDet: String? = null
    private var mRecorder: MediaRecorder? = null

    private var mAudioManager: AudioManager? = null

    override fun onBind(arg0: Intent): IBinder? {
        return null
    }

    override fun onCreate() {
        super.onCreate()
        isOnCall = false
        telephonyManager = getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
    }

    /** Wraps telephonyManager.listen() — guards against "telephony service is null" crash. */
    private fun safeListenCallState(listenEvents: Int) {
        try {
            if (telephonyManager == null) {
                Log.e(TAG, "safeListenCallState: telephonyManager unavailable, skipping")
                return
            }
            telephonyManager!!.listen(listener, listenEvents)
        } catch (e: Exception) {
            Log.e(TAG, "safeListenCallState: " + e.message)
        }
    }

    @SuppressLint("WrongConstant")
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        // intent can be null when the OS restarts the service after it was killed.
        // listener is null at this point so re-registering is a no-op; stop cleanly.
        if (intent == null) {
            Log.e(TAG, "onStartCommand: null intent (OS restart) - stopping self")
            stopSelf()
            return START_NOT_STICKY
        }

        SubModule   = intent.getStringExtra("SubModule")
        FK_Account  = intent.getStringExtra("FK_Account")
        acctNo = intent.getStringExtra("AccountNo")
        CusNam = intent.getStringExtra("Custname")
        type = intent.getStringExtra("type")
        ID_Customer = intent.getStringExtra("ID_Customer")

        // Create a new PhoneStateListener
        listener = object : PhoneStateListener() {
            override fun onCallStateChanged(
                state: Int,
                incomingNumber: String
            ) {

                val recCall = applicationContext.getSharedPreferences(Config.SHARED_PREF23, 0)
                CallRecord = recCall.getString("Record", "")

                val personalJob = applicationContext.getSharedPreferences(Config.SHARED_PREF25, 0)
                personalJobDet = personalJob.getString("personalJobjArrayList","")

                  //  Log.e(TAG,"personalJobjArrayList  336   "+personalJobDet);


                ScCall = recCall.getString("SCall", "")

                    Log.e(TAG,"onStartCommand  72 "+CallRecord);





                if (ScCall!!.isNotEmpty()){
                    if (state!!.equals(TelephonyManager.CALL_STATE_IDLE)){
                        if (isOnCall){
                            isOnCall=false
                            stopRecording()
                            ScCall=""
                            when(ConnectivityUtils.isConnected(applicationContext)){
                                true->{
                                    Log.e(TAG,"CALL_STATE_IDLE   1531   ")
                                  //  Log.e(TAG,"CALL_STATE_IDLE  83  ");
                                    // Internet Available
                                    try {

                                        Log.v("sdfsdfdsfd","onStartCommand  90001 "
                                                +"\n"+"FK_Account   "+FK_Account
                                                +"\n"+"personalJobDet   "+personalJobDet
                                                +"\n"+"SubModule   "+SubModule
                                                +"\n"+"acctNo   "+acctNo
                                                +"\n"+"fileName   "+fileName
                                                +"\n"+"false   ");

//                                        val myClassInstance = PhoneCallServiceSupport() // Create an instance of MyClass
//                                        myClassInstance.myFunction(applicationContext,FK_Account!!,personalJobDet,SubModule!!,CusNam!!,acctNo!!,fileName,false,ID_Customer!!,"1","1")

                                        val intent = Intent(applicationContext, AddRemarkActivity::class.java)
                                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                        intent.putExtra("FK_Account", FK_Account)
                                        intent.putExtra("personalJobjArrayList", personalJobDet)
                                        intent.putExtra("SubModule", SubModule)
                                        intent.putExtra("Custname", CusNam)
                                        intent.putExtra("AccountNo", acctNo)
                                        intent.putExtra("audiofile",fileName)
                                        intent.putExtra("Request", false)
                                        intent.putExtra("ID_Customer", ID_Customer)
                                        intent.putExtra("CallType", "1")
                                        intent.putExtra("ReqTypeMode", "1")
                                        applicationContext.startActivity(intent)


//                                        val intent = Intent(applicationContext, AddRemarkActivity::class.java)
//                                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
//                                        intent.putExtra("FK_Account", FK_Account)
//                                        intent.putExtra("personalJobjArrayList", personalJobDet)
//                                        intent.putExtra("SubModule", SubModule)
//                                        intent.putExtra("Custname", CusNam)
//                                        intent.putExtra("AccountNo", acctNo)
//                                        intent.putExtra("audiofile",fileName)
//                                        intent.putExtra("Request", false)
//                                        intent.putExtra("ID_Customer", ID_Customer)
//                                        intent.putExtra("CallType", "1")
//                                        intent.putExtra("ReqTypeMode", "1")
//                                        applicationContext.startActivity(intent)


                                    }
                                    catch (e: Exception){
                                        Log.v("sdfsdfdsfd","Exception   118   "+e.toString())
                                    }

                                }
                                false->{
                                    Log.e(TAG,"CALL_STATE_IDLE   1532   ")
                                    val intent = Intent(applicationContext, AddRemarkActivity::class.java)
                                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                    intent.putExtra("FK_Account", FK_Account)
                                    intent.putExtra("personalJobjArrayList", personalJobDet)
                                    intent.putExtra("SubModule", SubModule)
                                    intent.putExtra("Custname", CusNam)
                                    intent.putExtra("AccountNo", acctNo)
                                    intent.putExtra("ID_Customer", ID_Customer)
                                    intent.putExtra("audiofile",fileName)
                                    intent.putExtra("Request", false)
                                    // intent.putExtra("Request", isRecord)
                                    intent.putExtra("CallType", "1")
                                    intent.putExtra("ReqTypeMode", "1")
                                    applicationContext.startActivity(intent)

                                }
                            }

                            CallRecord="";

                            val cRec = applicationContext.getSharedPreferences(Config.SHARED_PREF23,0)
                            val cR = cRec.edit()
                            cR.putString("Record", "")
                            cR.putString("SCall", "")
                            cR.commit()

                            val personalJob = applicationContext.getSharedPreferences(Config.SHARED_PREF25,0)
                            val repersonalJob = personalJob.edit()
                            repersonalJob.putString("personalJobjArrayList","")
                            repersonalJob.commit()
                        }

                    }

                    if (state!!.equals(TelephonyManager.CALL_STATE_OFFHOOK)){

                        Log.e(TAG,"CALL_STATE_OFFHOOK   1533   ")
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

                ///  HIDE 27.10.2020

//                when (state) {
//                    TelephonyManager.CALL_STATE_IDLE -> if (isOnCall) {
//                        showToast("Call state: idle")
//                        isOnCall = false
//                        stopRecording()
//
//                        when(ConnectivityUtils.isConnected(applicationContext)){
//                            true->{
//                                // Internet Available
//                                val intent = Intent(applicationContext, AddRemarkActivity::class.java)
//                                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
//                                intent.putExtra("FK_Account", FK_Account)
//                                intent.putExtra("SubModule", SubModule)
//                                intent.putExtra("Custname", CusNam)
//                                intent.putExtra("AccountNo", acctNo)
//                                intent.putExtra("audiofile",fileName)
//                                intent.putExtra("Request", false)
//                                intent.putExtra("CallType", "1")
//                                intent.putExtra("ReqTypeMode", "1")
//                                applicationContext.startActivity(intent)
//                            }
//                            false->{
//                                //No internet
//                                val intOffline = Intent(applicationContext, OfflineCallRemarkActivity::class.java)
//                                intOffline.flags = Intent.FLAG_ACTIVITY_NEW_TASK
//                                intOffline.putExtra("FK_Account", FK_Account)
//                                intOffline.putExtra("SubModule", SubModule)
//                                intOffline.putExtra("Custname", CusNam)
//                                intOffline.putExtra("AccountNo", acctNo)
//                                intOffline.putExtra("Request", false)
//                                intent.putExtra("CallType", "1")
//                                intent.putExtra("ReqTypeMode", "1")
//                                applicationContext.startActivity(intOffline)
//                            }
//                        }
//
//
//
//                    }
//                    TelephonyManager.CALL_STATE_OFFHOOK -> {
//                        showToast("Call state: offhook")
//                        isOnCall = true
//                        val permission = ContextCompat.checkSelfPermission(applicationContext,
//                            Manifest.permission.RECORD_AUDIO)
//                        if (permission!= PackageManager.PERMISSION_GRANTED) {
//                            showToast("Plaese Enable Record Permission")
//                            ActivityCompat.requestPermissions(
//                                applicationContext as Activity,
//                                arrayOf(Manifest.permission.RECORD_AUDIO), 1
//                            )
//                        } else {
//                            startRecording();
//                        }
//                    }
//                    TelephonyManager.CALL_STATE_RINGING -> showToast("call state: ringing")
//                }

                ///  HIDE 27.10.2020
            }
        }

        // Register the listener with the telephony manager
        safeListenCallState(PhoneStateListener.LISTEN_CALL_STATE)
        return 1
    }

    private fun showToast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
    private fun startRecording() {
        //we use the MediaRecorder class to record
        mRecorder = MediaRecorder()

//        mRecorder!!.setAudioSource(MediaRecorder.AudioSource.MIC) // hide
//        mRecorder!!.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP) // hIDE
//        mRecorder!!.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)

  //      mRecorder!!.setAudioSource(MediaRecorder.AudioSource.VOICE_CALL)  // add
//        mRecorder!!.setAudioSource(MediaRecorder.AudioSource.VOICE_COMMUNICATION) // add
        val manufacturer = Build.MANUFACTURER
      //  Log.e(TAG,"MANUFACTURER   "+manufacturer)
//        mRecorder!!.setAudioSource(MediaRecorder.AudioSource.MIC) // hide
//   //     mRecorder!!.setAudioSource(MediaRecorder.AudioSource.VOICE_RECOGNITION) // add
//        mRecorder!!.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP) // hIDE
//        mRecorder!!.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
        /*In the lines below, we create a directory named VoiceRecorderSimplifiedCoding/Audios in the phone storage
         * and the audios are being stored in the Audios folder  */

        // Record Realme phone
        mRecorder!!.setAudioSource(MediaRecorder.AudioSource.VOICE_COMMUNICATION);
      //  mRecorder!!.setAudioSource(MediaRecorder.AudioSource.MIC);
        mRecorder!!.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
        mRecorder!!.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);

        val root = Environment.getExternalStorageDirectory()
        val file =
//            File(root.absolutePath + "/VoiceRecorderSimplifiedCoding/Audios")
            File(root.absolutePath + "/ScoreCoonectCalling/Audios")
        if (!file.exists()) {
            file.mkdirs()
        }
        Log.e(TAG,"Cuurent_Time_Mills   "+System.currentTimeMillis().toString())
        //         fileName = root.absolutePath + "/VoiceRecorderSimplifiedCoding/Audios/" + (System.currentTimeMillis()
        fileName = root.absolutePath + "/ScoreCoonectCalling/Audios/" + (System.currentTimeMillis()
            .toString() + ".mp3")
        Log.d("filename", fileName!!)
        mRecorder!!.setOutputFile(fileName)

        // ADD
//        mRecorder!!.setAudioEncodingBitRate(96000);
//        mRecorder!!.setAudioSamplingRate(44100);
//        mRecorder!!.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
//        mRecorder!!.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);

        // HIDE
     //   mRecorder!!.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)

        val errorListener =
            MediaRecorder.OnErrorListener { arg0, arg1, arg2 ->
                Log.e(TAG, "OnErrorListener $arg1,$arg2")
               // terminateAndEraseFile()
            }

        mRecorder!!.setOnErrorListener(errorListener)

        val infoListener =
            MediaRecorder.OnInfoListener { arg0, arg1, arg2 ->
                Log.e(TAG, "OnInfoListener $arg1,$arg2")
                //terminateAndEraseFile()
            }
        mRecorder!!.setOnInfoListener(infoListener)
        try {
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
        //showing the play button
        if (CallRecord!!.isNotEmpty()){
            Toast.makeText(this, "Recording saved successfully.", Toast.LENGTH_SHORT).show()
        }

    }

    private fun stopPlaying() {
        try {
            mPlayer!!.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        mPlayer = null

    }

    override fun onDestroy() {}
}
/*
package com.perfect.scoreconnect.Service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.os.IBinder
import android.telephony.PhoneStateListener
import android.telephony.TelephonyManager
import android.widget.Toast
import com.perfect.scoreconnect.Activity.AddRemarkActivity
import com.perfect.scoreconnect.Activity.OfflineCallRemarkActivity
import com.perfect.scoreconnect.Helper.ConnectivityUtils


class PhoneCallStatesService : Service() {
    private var telephonyManager: TelephonyManager? = null
    private var listener: PhoneStateListener? = null
    private var isOnCall = false
    private var FK_Account: String? = null
    private var SubModule: String? = null
    private var CusNam: String? = null
    private var acctNo: String? = null
    override fun onBind(arg0: Intent): IBinder? {
        return null
    }

    override fun onCreate() {
        super.onCreate()
        isOnCall = false
        telephonyManager = getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
    }

    override fun onStartCommand(intent: Intent, flags: Int, startId: Int): Int {

        SubModule   = intent.getStringExtra("SubModule")
        FK_Account  = intent.getStringExtra("FK_Account")
        acctNo = intent.getStringExtra("AccountNo")
        CusNam = intent.getStringExtra("Custname")

        // Create a new PhoneStateListener
        listener = object : PhoneStateListener() {
            override fun onCallStateChanged(
                state: Int,
                incomingNumber: String
            ) {
                when (state) {
                    TelephonyManager.CALL_STATE_IDLE -> if (isOnCall) {
                        showToast("Call state: idle")
                        isOnCall = false

                        when(ConnectivityUtils.isConnected(applicationContext)){
                            true->{
                                // Internet Available
                                val intent = Intent(applicationContext, AddRemarkActivity::class.java)
                                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                intent.putExtra("FK_Account", FK_Account)
                                intent.putExtra("SubModule", SubModule)
                                intent.putExtra("Custname", CusNam)
                                intent.putExtra("AccountNo", acctNo)
                                intent.putExtra("Request", false)
                                applicationContext.startActivity(intent)
                            }
                            false->{
                                //No internet
                                val intOffline = Intent(applicationContext, OfflineCallRemarkActivity::class.java)
                                intOffline.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                intOffline.putExtra("FK_Account", FK_Account)
                                intOffline.putExtra("SubModule", SubModule)
                                intOffline.putExtra("Custname", CusNam)
                                intOffline.putExtra("AccountNo", acctNo)
                                intOffline.putExtra("Request", false)
                                applicationContext.startActivity(intOffline)
                            }
                        }



                    }
                    TelephonyManager.CALL_STATE_OFFHOOK -> {
                        showToast("Call state: offhook")
                        isOnCall = true
                    }
                    TelephonyManager.CALL_STATE_RINGING -> showToast("call state: ringing")
                }
            }
        }

        // Register the listener with the telephony manager
        telephonyManager!!.listen(listener, PhoneStateListener.LISTEN_CALL_STATE)
        return 1
    }

    private fun showToast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {}
}
*/
