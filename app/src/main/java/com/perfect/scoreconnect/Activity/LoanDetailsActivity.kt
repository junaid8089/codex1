package com.perfect.scoreconnect.Activity

import PermissionManager
import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import com.perfect.scoreconnect.session.SessionDialog
import android.app.ProgressDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.AnimationDrawable
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.StrictMode
import android.telephony.TelephonyManager
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import com.perfect.scoreconnect.session.BaseActivity
import androidx.cardview.widget.CardView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.widget.TextViewCompat
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.coolerfall.download.DownloadCallback
import com.coolerfall.download.DownloadRequest
import com.coolerfall.download.Logger
import com.coolerfall.download.OkHttpDownloader
import com.coolerfall.download.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayout
import com.google.gson.GsonBuilder
import com.google.i18n.phonenumbers.PhoneNumberUtil
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Adapter.DueListAdapter
import com.perfect.scoreconnect.Adapter.SpeacialInstructionAdapter
import com.perfect.scoreconnect.Adapter.TrackerListAdapter
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Helper.CustomAlertDialog
import com.perfect.scoreconnect.Model.DocumentModel
import com.perfect.scoreconnect.R
import com.perfect.scoreconnect.Service.PhoneCallStatesService
import kotlinx.android.synthetic.main.activity_loan_details.add_callremark
import kotlinx.android.synthetic.main.activity_loan_details.btn_due_info
import kotlinx.android.synthetic.main.activity_loan_details.btn_loan_info
import kotlinx.android.synthetic.main.activity_loan_details.btn_more
import kotlinx.android.synthetic.main.activity_loan_details.btn_surety
import kotlinx.android.synthetic.main.activity_loan_details.btn_tracker
import kotlinx.android.synthetic.main.activity_loan_details.btn_location
import kotlinx.android.synthetic.main.activity_loan_details.btn_notice
import kotlinx.android.synthetic.main.activity_loan_details.btn_history
import kotlinx.android.synthetic.main.activity_loan_details.call_lonee
import kotlinx.android.synthetic.main.activity_loan_details.cardLastTransDetail
import kotlinx.android.synthetic.main.activity_loan_details.fabItemCallInfo
import kotlinx.android.synthetic.main.activity_loan_details.fabItemHistory
import kotlinx.android.synthetic.main.activity_loan_details.fabItemNotice
import kotlinx.android.synthetic.main.activity_loan_details.fabItemShare
import kotlinx.android.synthetic.main.activity_loan_details.fabItemSiteVisit
import kotlinx.android.synthetic.main.activity_loan_details.fabItemStatement
import kotlinx.android.synthetic.main.activity_loan_details.fabItemSurety
import kotlinx.android.synthetic.main.activity_loan_details.fabMain
import kotlinx.android.synthetic.main.activity_loan_details.imgFabMain
import kotlinx.android.synthetic.main.activity_loan_details.llFabMenu
import kotlinx.android.synthetic.main.activity_loan_details.viewFabScrim
import kotlinx.android.synthetic.main.activity_loan_details.imHome
import kotlinx.android.synthetic.main.activity_loan_details.imback
import kotlinx.android.synthetic.main.activity_loan_details.llIntPeriod
import kotlinx.android.synthetic.main.activity_loan_details.llLastTransDetail
import kotlinx.android.synthetic.main.activity_loan_details.llROI
import kotlinx.android.synthetic.main.activity_loan_details.llacountshare
import kotlinx.android.synthetic.main.activity_loan_details.llqrshare
import kotlinx.android.synthetic.main.activity_loan_details.llstatement
import kotlinx.android.synthetic.main.activity_loan_details.ln_info
import kotlinx.android.synthetic.main.activity_loan_details.more_info
import kotlinx.android.synthetic.main.activity_loan_details.more_infotab
import kotlinx.android.synthetic.main.activity_loan_details.overdue_info
import kotlinx.android.synthetic.main.activity_loan_details.personal_img
import kotlinx.android.synthetic.main.activity_loan_details.swtrecCall
import kotlinx.android.synthetic.main.activity_loan_details.tvIntrest
import kotlinx.android.synthetic.main.activity_loan_details.tvLastTransAmount
import kotlinx.android.synthetic.main.activity_loan_details.tvLastTransAmountDot
import kotlinx.android.synthetic.main.activity_loan_details.tvLastTransAmountLabel
import kotlinx.android.synthetic.main.activity_loan_details.tvLastTransDate
import kotlinx.android.synthetic.main.activity_loan_details.tvLastTransDateDot
import kotlinx.android.synthetic.main.activity_loan_details.tvLastTransDateLabel
import kotlinx.android.synthetic.main.activity_loan_details.tvLoc
import kotlinx.android.synthetic.main.activity_loan_details.tvMsg
import kotlinx.android.synthetic.main.activity_loan_details.tvNotices
import kotlinx.android.synthetic.main.activity_loan_details.tvPenal
import kotlinx.android.synthetic.main.activity_loan_details.tvSanction
import kotlinx.android.synthetic.main.activity_loan_details.tvSurety
import kotlinx.android.synthetic.main.activity_loan_details.tv_CourtExpenseAmount
import kotlinx.android.synthetic.main.activity_loan_details.tv_CusAddress1
import kotlinx.android.synthetic.main.activity_loan_details.tv_Email
import kotlinx.android.synthetic.main.activity_loan_details.tv_Period
import kotlinx.android.synthetic.main.activity_loan_details.tv_Post
import kotlinx.android.synthetic.main.activity_loan_details.tv_acc_no
import kotlinx.android.synthetic.main.activity_loan_details.tv_acc_type
import kotlinx.android.synthetic.main.activity_loan_details.tv_address
import kotlinx.android.synthetic.main.activity_loan_details.tv_balance
import kotlinx.android.synthetic.main.activity_loan_details.tv_balance_amount
import kotlinx.android.synthetic.main.activity_loan_details.tv_branch
import kotlinx.android.synthetic.main.activity_loan_details.tv_court_action
import kotlinx.android.synthetic.main.activity_loan_details.tv_due_amount
import kotlinx.android.synthetic.main.activity_loan_details.tv_due_date
import kotlinx.android.synthetic.main.activity_loan_details.tv_insta_amount
import kotlinx.android.synthetic.main.activity_loan_details.tv_insta_period
import kotlinx.android.synthetic.main.activity_loan_details.tv_intrest
import kotlinx.android.synthetic.main.activity_loan_details.tv_lasttransamt
import kotlinx.android.synthetic.main.activity_loan_details.tv_lasttransdate
import kotlinx.android.synthetic.main.activity_loan_details.tv_loan_roi
import kotlinx.android.synthetic.main.activity_loan_details.tv_mob_no
import kotlinx.android.synthetic.main.activity_loan_details.tv_name
import kotlinx.android.synthetic.main.activity_loan_details.tv_number
import kotlinx.android.synthetic.main.activity_loan_details.tv_paid_amount
import kotlinx.android.synthetic.main.activity_loan_details.tv_penal_intrest
import kotlinx.android.synthetic.main.activity_loan_details.tv_pending_instalment
import kotlinx.android.synthetic.main.activity_loan_details.tv_renewelDue
import kotlinx.android.synthetic.main.activity_loan_details.tv_sanc_amount
import kotlinx.android.synthetic.main.activity_loan_details.tv_start_date
import kotlinx.android.synthetic.main.activity_loan_details.tv_tax_amount
import kotlinx.android.synthetic.main.activity_loan_details.tv_total_due
import kotlinx.android.synthetic.main.activity_loan_details.tv_total_expa
import kotlinx.android.synthetic.main.activity_loan_details.tv_total_overdue
import kotlinx.android.synthetic.main.activity_loan_details.tvbalance
import kotlinx.android.synthetic.main.activity_loan_details.tvdueamt
import kotlinx.android.synthetic.main.activity_loan_details.tvheading
import kotlinx.android.synthetic.main.activity_loan_details.tvtracker
import kotlinx.android.synthetic.main.activity_loan_details.tracker_info
import kotlinx.android.synthetic.main.activity_loan_details.llTrackerList
import kotlinx.android.synthetic.main.activity_loan_details.trkBtnDirect
import kotlinx.android.synthetic.main.activity_loan_details.trkBtnIndirect
import kotlinx.android.synthetic.main.activity_loan_details.llTrkClosedFilter
import kotlinx.android.synthetic.main.activity_loan_details.tvTrkClosedLabel
import kotlinx.android.synthetic.main.activity_loan_details.cbTrkClosed
import kotlinx.android.synthetic.main.activity_loan_details.tvTrackerEmpty
import kotlinx.android.synthetic.main.activity_loan_details.location_info
import kotlinx.android.synthetic.main.activity_loan_details.imLandMark1
import kotlinx.android.synthetic.main.activity_loan_details.tvLandMark1Label
import kotlinx.android.synthetic.main.activity_loan_details.tvLandMark1Empty
import kotlinx.android.synthetic.main.activity_loan_details.imLandMark2
import kotlinx.android.synthetic.main.activity_loan_details.tvLandMark2Label
import kotlinx.android.synthetic.main.activity_loan_details.tvLandMark2Empty
import kotlinx.android.synthetic.main.activity_loan_details.btnViewFullMap
import kotlinx.android.synthetic.main.activity_loan_details.cardMapPreview
import kotlinx.android.synthetic.main.activity_loan_details.tvMapLocationEmpty
import kotlinx.android.synthetic.main.activity_loan_details.tvLocationEmpty
import kotlinx.android.synthetic.main.activity_loan_details.notice_info
import kotlinx.android.synthetic.main.activity_loan_details.llNoticeList
import kotlinx.android.synthetic.main.activity_loan_details.tvNoticeEmpty
import kotlinx.android.synthetic.main.activity_loan_details.surety_info
import kotlinx.android.synthetic.main.activity_loan_details.llSuretyList
import kotlinx.android.synthetic.main.activity_loan_details.tvSuretyEmpty
import com.perfect.scoreconnect.Adapter.SuretyListAdapter
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.URLEncoder
import java.security.KeyManagementException
import java.security.KeyStore
import java.security.KeyStoreException
import java.security.NoSuchAlgorithmException
import java.security.cert.CertificateException
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.text.DateFormat
import java.text.DecimalFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.StringTokenizer
import java.util.concurrent.TimeUnit
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager


class LoanDetailsActivity : BaseActivity(), View.OnClickListener {

    val TAG: String = "LoanDetailsActivity";
    var bitmapt: Bitmap? = null
    lateinit var file: File
    var uri: Uri? = null
    private var tvtrackercount: TextView? = null
    // Inline Tracker tab filter state: "1"=Direct/"0"=Indirect liability, "1"/"0" closed toggle
    private var trackerDirectLiability: String = "0"
    private var trackerActive: String = "0"
    // Inline Location tab: the customer's real lat/long once fetched, used both for
    // the disabled-gesture map preview and for the "View full map" button's Intent.
    private var locationLat: String = ""
    private var locationLong: String = ""
    lateinit var dbHelper: DBHandler
    private var progressDialog: ProgressDialog? = null
    private var isFabExpanded: Boolean = false
    private var tabInactiveColor: Int = Color.parseColor("#6B7280")
    private var tabActiveColor: Int = Color.parseColor("#1976D2")
    var SubModule: String = ""
    var FK_Account: String = ""
    var ID_Customer: String = ""
    var mobileno: String = ""
    var emailid: String = ""
    var lat = ""
    var long = ""
    var date: String = ""
    var strtext: String = ""
    var subjectStr: String = "Intimation"
    lateinit var suretyJobjArrayList: JSONArray
    lateinit var SpcialInstructionDetails: JSONArray
    lateinit var actionSummaryJobjArrayList: JSONArray
    lateinit var personalJobjArrayList: JSONArray
    lateinit var securitypledgeArrayList: JSONArray
    lateinit var CourtActionJobjArrayList: JSONArray
    var accno: String = ""
    var customername: String = ""
    var txtv_noofinst: TextView? = null
    var tv_dueamount: TextView? = null
    var txtv_cusid: TextView? = null
    var txtv_submodle: TextView? = null
    var txtv_slctperd: TextView? = null
    var rv_split_details: RecyclerView? = null
    var card_acountshare: CardView? = null
    var card_qrshare: CardView? = null

    var Custname: String = ""
    var CusNumber: String = ""
    var membernumb: String = ""
    var address: String = ""
    var cusAddress1: String = ""
    var Place: String = ""
    var Post: String = ""
    var District: String = ""
    var CusMobile: String = ""
    var Email: String = ""
    var ShaNumber: String = ""
    private var txtv_custno: TextView? = null
    private var llduedates: LinearLayout? = null
    private var llmsgcalldetail: LinearLayout? = null
    private var llbottom: LinearLayout? = null

    private var llgdsdetls: LinearLayout? = null
    var rad_current_month: RadioButton? = null
    var rad_last_month: RadioButton? = null
    var rad_last_3_month: RadioButton? = null
    var rad_last_6_month: RadioButton? = null
    var rad_last_12_month: RadioButton? = null
    var rad_full_loan: RadioButton? = null
    var edt_fromDate: EditText? = null
    var edt_toDate: EditText? = null
    var r1: TextView? = null
    var r2: TextView? = null

    var ll_cancel: LinearLayout? = null
    var ll_share: LinearLayout? = null
    var ll_download: LinearLayout? = null
    var ll_view: LinearLayout? = null

    var ll1: LinearLayout? = null
    var lllasttransamt: LinearLayout? = null
    var lllasttransdate: LinearLayout? = null
    var llSanction: LinearLayout? = null
    var llnofinst: LinearLayout? = null
    var ll6: LinearLayout? = null
    var ll7: LinearLayout? = null
    var ll8: LinearLayout? = null
    var ll9: LinearLayout? = null
    var ll55: LinearLayout? = null
    var ll56: LinearLayout? = null

    var FromDate: String = ""
    var ToDate: String = ""
    var docType: String = ""
    val sdf = SimpleDateFormat("yyyy-MM-dd")
    var chk_whats: String = "fasle"
    var chk_email: String = "fasle"
    var chk_text: String = "fasle"

    val drawable = AnimationDrawable()
    val handler: Handler = Handler()

    private var mYear: Int = 0
    private var isSpecialFirst: Int = 0
    private var mMonth: Int = 0
    private var mDay: Int = 0
    val REQUEST_EXTERNAL_PERMISSION_CODE = 666
    private val REQUEST_READ_PHONE_STATE = 123


    var due_amount: String = ""
    var AccountNo: String = ""
    var DueDate: String = ""
    var Submode: String = ""
    var toEmail: String = ""
    var toNumber: String = ""
    var SmsIntimationContent: String = ""
    var SmsReminderContent: String = ""
    var SmsBhfooter: String = ""
    private var transDate: String? = null

    private var documentjarray: JSONArray? = null
    private var documentArrayList2 = ArrayList<DocumentModel>()
    private var ID_SecDocument:String?=""
    private var ID_Security: String?= ""
    private var ActionType: String?= ""
    private var Mode: String?= ""

    private var shareqrCode: String?= ""
    private var shareupid: String?= ""
    private var enableshareqr: String?= ""

    private lateinit var tabLayout: TabLayout
    private lateinit var viewPager: ViewPager2
//    private lateinit var adapter: PagerAdapterlocation

    @RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN)
    val PERMISSIONS_EXTERNAL_STORAGE = arrayOf(
        Manifest.permission.READ_EXTERNAL_STORAGE,
        Manifest.permission.WRITE_EXTERNAL_STORAGE
    )


    private lateinit var permissionManager: PermissionManager

    @SuppressLint("ResourceAsColor", "MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        setContentView(R.layout.activity_loan_details)
        applyColorTheme()
        val builder = StrictMode.VmPolicy.Builder()
        StrictMode.setVmPolicy(builder.build())
        SubModule = intent.getStringExtra("SubModule")!!
        FK_Account = intent.getStringExtra("FK_Account")!!
        ID_Customer = intent.getStringExtra("ID_Customer")!!
        accno = intent.getStringExtra("AccountNo")!!
        customername = intent.getStringExtra("Custname")!!
        ActionType = intent.getStringExtra("ActionType")!!
        Log.v("sdfsdfdsf", "ID_Customer " + ID_Customer)
        Log.v("sdfsdfdsf", "FK_Account " + FK_Account)
        Log.v("sdfsdfdsf", "ActionType " + ActionType)
        Log.i(TAG, "START  " + SubModule + "\n" + accno + "  " + ID_Customer)


        try {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.READ_PHONE_STATE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                // Permission is not granted, request it
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.READ_PHONE_STATE),
                    REQUEST_READ_PHONE_STATE
                )
            } else {
                val i = Intent(this@LoanDetailsActivity, PhoneCallStatesService::class.java)
                i.putExtra("SubModule", SubModule)
                i.putExtra("FK_Account", FK_Account)
                i.putExtra("AccountNo", accno)
                i.putExtra("Custname", customername)
                i.putExtra("ID_Customer", ID_Customer)
                i.putExtra("type", "loanee")
                startService(i)
            }

        } catch (e: Exception) {
            Log.v("dfdsfsdfddd", "exce  " + e)
        }
//
//        val i = Intent(this@LoanDetailsActivity, PhoneCallStatesServiceNew::class.java)
//        i.putExtra("SubModule",SubModule)
//        i.putExtra("FK_Account",FK_Account)
//        i.putExtra("AccountNo",accno)
//        i.putExtra("Custname",customername)
//        startService(i)


        setRegViews()


        if (SubModule.equals("SLJL")) {
            tvSurety!!.visibility = View.GONE
            tvNotices!!.visibility = View.GONE
            ll56!!.visibility = View.VISIBLE
            fabItemSurety.visibility = View.GONE
            fabItemNotice.visibility = View.GONE
            fabItemStatement.visibility = View.GONE


        }



        getqrShare()
        getPersonalDetail()
        gettrackerListcount()
        if (SubModule.equals("PDDD")) {

            llbottom!!.visibility = View.GONE
            llmsgcalldetail!!.visibility = View.GONE
            btn_due_info!!.visibility = View.GONE
            llduedates!!.visibility = View.GONE
            llgdsdetls!!.visibility = View.GONE
            ll6!!.visibility = View.GONE
            llnofinst!!.visibility = View.GONE
            ll7!!.visibility = View.GONE
            ll8!!.visibility = View.GONE
            llSanction!!.visibility = View.GONE
            ll9!!.visibility = View.GONE
            ll55!!.visibility = View.VISIBLE
            lllasttransdate!!.visibility = View.GONE
            lllasttransamt!!.visibility = View.GONE
        }
    }

    @SuppressLint("MissingInflatedId")
    private fun alertSpeacialInstruction(jsonArray: JSONArray) {
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 =
                getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.speacial_inst_popup, null)
            val txt_close = layout.findViewById<TextView>(R.id.txt_close)
            val txt_head = layout.findViewById<TextView>(R.id.txt_head)
            val recycler = layout.findViewById<RecyclerView>(R.id.recycler)

            var adapter = SpeacialInstructionAdapter(this@LoanDetailsActivity, jsonArray)
            recycler!!.setHasFixedSize(true)
            recycler!!.setLayoutManager(LinearLayoutManager(this@LoanDetailsActivity))
            recycler!!.setAdapter(adapter);

            builder.setView(layout)
//            txt_body.setText(message)
            val alertDialog = builder.create()
            txt_close.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View?) {
                    alertDialog.dismiss()
                }
            })
            alertDialog.window!!.setBackgroundDrawableResource(android.R.drawable.screen_background_light_transparent)
            alertDialog.show()
        } catch (e: Exception) {
            Log.v("dsfdsfdd", "exp1 " + e)
            e.printStackTrace()
        }
    }

    //    @SuppressLint("MissingInflatedId")
//    private fun alertSpeacialInstruction(message: String)
//    {
//        try {
//            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
//            val inflater1 =
//                getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
//            val layout = inflater1.inflate(R.layout.speacial_inst_popup, null)
//            val txt_close = layout.findViewById<TextView>(R.id.txt_close)
//            val txt_head = layout.findViewById<TextView>(R.id.txt_head)
//            val txt_body = layout.findViewById<TextView>(R.id.txt_body)
//            builder.setView(layout)
//            txt_body.setText(message)
//            val alertDialog = builder.create()
//            txt_close.setOnClickListener(object : View.OnClickListener {
//                override fun onClick(v: View?) {
//                    alertDialog.dismiss()
//                }
//            })
//            alertDialog.show()
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
    private fun applyColorTheme() {
        val isDark = com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this)
        val dp = resources.displayMetrics.density

        val screenBg      = if (isDark) "#0D1B2E" else "#F0F4F8"
        val toolbarBg     = if (isDark) "#0A1623" else "#FFFFFF"
        val toolbarBdr    = if (isDark) "#1A2E45" else "#E5E9EE"
        val btnBg         = if (isDark) "#1E3450" else "#FFFFFF"
        val btnBdr        = if (isDark) "#2A4060" else "#DDE4EE"
        val titleText     = if (isDark) "#FFFFFF" else "#1F2933"
        val lastTransCard = if (isDark) "#142233" else "#FFFFFF"
        val tabTrackBg    = if (isDark) "#1A2E45" else "#EEF2F7"
        val tabInactive   = if (isDark) "#9FB3C8" else "#6B7280"
        val loanTabActive = if (isDark) "#4FC3F7" else "#1976D2"
        val lastTransText = if (isDark) "#5FD68C" else "#146543"
        val tabSheetBg    = if (isDark) "#0F1D30" else "#FFFFFF"
        val cardBg        = if (isDark) "#15263D" else "#FFFFFF"
        val cardHeaderTxt = if (isDark) "#FFFFFF" else "#1F2933"
        val cardDividerCol= if (isDark) "#24405F" else "#EEF2F7"
        val cardValueTxt  = if (isDark) "#E8EEF5" else "#1F2933"
        val cardGreenTxt  = if (isDark) "#66E29B" else "#146543"
        val cardRedTxt    = if (isDark) "#FF7A7A" else "#C62828"

        // Root background
        findViewById<View>(R.id.rl_main)?.setBackgroundColor(Color.parseColor(screenBg))

        // Toolbar
        val toolbarShape = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            setColor(Color.parseColor(toolbarBg))
            setStroke((1f * dp).toInt(), Color.parseColor(toolbarBdr))
        }
        findViewById<LinearLayout>(R.id.header)?.background = toolbarShape

        // Toolbar back / home buttons
        val iconTint = if (isDark)
            android.content.res.ColorStateList.valueOf(Color.WHITE)
        else null
        listOf(R.id.imback, R.id.imHome).forEach { id ->
            val v = findViewById<View>(id)
            val btnShape = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                cornerRadius = 10f * dp
                setColor(Color.parseColor(btnBg))
                setStroke((1f * dp).toInt(), Color.parseColor(btnBdr))
            }
            v?.background = btnShape
            (v as? ImageView)?.imageTintList = iconTint
        }

        // Toolbar title
        findViewById<TextView>(R.id.tvHeaderTitle)?.setTextColor(Color.parseColor(titleText))

        // Call / message icons in the header: always white against the gradient card
        val whiteTint = android.content.res.ColorStateList.valueOf(Color.WHITE)
        listOf(R.id.call_lonee, R.id.tvMsg).forEach { id ->
            findViewById<TextView>(id)?.let { TextViewCompat.setCompoundDrawableTintList(it, whiteTint) }
        }

        // Personal info card: same blue-to-red gradient used by the To Do List home dashboard card
        findViewById<View>(R.id.llPersonalCardBg)?.background = android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(Color.parseColor("#073B78"), Color.parseColor("#0B6FB7"), Color.parseColor("#E43F4F"))
        )

        // Last-transaction card
        findViewById<View>(R.id.llLastTransDetail)?.setBackgroundColor(Color.parseColor(lastTransCard))
        listOf(
            R.id.tvLastTransDateLabel, R.id.tvLastTransDateDot, R.id.tvLastTransDate,
            R.id.tvLastTransAmountLabel, R.id.tvLastTransAmountDot, R.id.tvLastTransAmount
        ).forEach { id ->
            findViewById<TextView>(id)?.setTextColor(Color.parseColor(lastTransText))
        }

        // Account info / Over due info / Surety / Tracker / Location tab row divider + inactive tab text
        findViewById<View>(R.id.viewTabRowDivider)?.setBackgroundColor(Color.parseColor(tabTrackBg))
        tabInactiveColor = Color.parseColor(tabInactive)
        tabActiveColor = Color.parseColor(loanTabActive)
        listOf(
            R.id.btn_due_info, R.id.btn_surety, R.id.btn_tracker,
            R.id.btn_location, R.id.btn_notice, R.id.btn_history
        ).forEach { id ->
            findViewById<TextView>(id)?.setTextColor(tabInactiveColor)
        }
        findViewById<TextView>(R.id.btn_loan_info)?.setTextColor(tabActiveColor)

        // Account info / Over due info content sheet + section cards
        findViewById<View>(R.id.llTabContentSheet)?.setBackgroundColor(Color.parseColor(tabSheetBg))
        findViewById<View>(R.id.ln_info)?.setBackgroundColor(Color.parseColor(tabSheetBg))
        findViewById<View>(R.id.overdue_info)?.setBackgroundColor(Color.parseColor(tabSheetBg))
        findViewById<View>(R.id.tracker_info)?.setBackgroundColor(Color.parseColor(tabSheetBg))
        findViewById<TextView>(R.id.tvTrackerEmpty)?.setTextColor(Color.parseColor(tabInactive))
        refreshTrackerFilterStyles()

        findViewById<View>(R.id.location_info)?.setBackgroundColor(Color.parseColor(tabSheetBg))
        findViewById<TextView>(R.id.tvLocationEmpty)?.setTextColor(Color.parseColor(tabInactive))
        listOf(R.id.tvLandMark1Label, R.id.tvLandMark2Label).forEach { id ->
            findViewById<TextView>(id)?.setTextColor(Color.parseColor(cardHeaderTxt))
        }
        listOf(R.id.tvLandMark1Empty, R.id.tvLandMark2Empty).forEach { id ->
            findViewById<TextView>(id)?.setTextColor(Color.parseColor(tabInactive))
        }
        findViewById<TextView>(R.id.tvMapLocationEmpty)?.setTextColor(Color.parseColor(tabInactive))
        findViewById<View>(R.id.tvMapLocationEmpty)?.setBackgroundColor(Color.parseColor(cardBg))
        findViewById<View>(R.id.viewLocationDivider)?.setBackgroundColor(Color.parseColor(cardDividerCol))
        findViewById<androidx.cardview.widget.CardView>(R.id.cardMapPreview)?.setCardBackgroundColor(Color.parseColor(cardBg))

        findViewById<View>(R.id.notice_info)?.setBackgroundColor(Color.parseColor(tabSheetBg))
        findViewById<TextView>(R.id.tvNoticeEmpty)?.setTextColor(Color.parseColor(tabInactive))
        // Existing notice item cards (if the tab is already rendered) are re-themed
        // by re-rendering rather than patched in place here.
        if (notice_info.visibility == View.VISIBLE) {
            renderNoticeList()
        }

        findViewById<View>(R.id.surety_info)?.setBackgroundColor(Color.parseColor(tabSheetBg))
        findViewById<TextView>(R.id.tvSuretyEmpty)?.setTextColor(Color.parseColor(tabInactive))
        // Existing surety cards (if the tab is already rendered) are re-themed by
        // re-rendering rather than patched in place here - same as the Notice tab.
        if (surety_info.visibility == View.VISIBLE) {
            renderSuretyList()
        }

        listOf(
            R.id.cardCustomerDetails, R.id.cardLoanDetails, R.id.cardFinancialSummary,
            R.id.cardLoanSummary, R.id.cardChargesInterest, R.id.cardOutstandingLegal
        ).forEach { id ->
            findViewById<androidx.cardview.widget.CardView>(id)?.setCardBackgroundColor(Color.parseColor(cardBg))
        }

        listOf(
            R.id.tvCustomerDetailsHeader, R.id.tvLoanDetailsHeader, R.id.tvFinancialSummaryHeader,
            R.id.tvLoanSummaryHeader, R.id.tvChargesInterestHeader, R.id.tvOutstandingLegalHeader
        ).forEach { id ->
            findViewById<TextView>(id)?.setTextColor(Color.parseColor(cardHeaderTxt))
        }

        listOf(
            R.id.viewCustomerDetailsDivider, R.id.viewLoanDetailsDivider, R.id.viewFinancialSummaryDivider,
            R.id.viewLoanSummaryDivider, R.id.viewChargesInterestDivider, R.id.viewOutstandingLegalDivider
        ).forEach { id ->
            findViewById<View>(id)?.setBackgroundColor(Color.parseColor(cardDividerCol))
        }

        listOf(
            R.id.txtv_custno, R.id.tv_branch, R.id.tv_acc_type, R.id.tv_acc_no,
            R.id.tv_start_date, R.id.tv_Period, R.id.tv_insta_period, R.id.txtv_noofinst,
            R.id.tv_balance, R.id.tv_renewelDue, R.id.tv_loan_roi,
            R.id.tv_due_date, R.id.tv_lasttransdate, R.id.tv_sanc_amount, R.id.tv_lasttransamt,
            R.id.tv_paid_amount,
            R.id.tv_balance_amount, R.id.tv_pending_instalment, R.id.tv_due_amount,
            R.id.tv_intrest, R.id.tv_penal_intrest, R.id.tv_total_expa, R.id.tv_tax_amount
        ).forEach { id ->
            findViewById<TextView>(id)?.setTextColor(Color.parseColor(cardValueTxt))
        }

        findViewById<TextView>(R.id.tv_insta_amount)?.setTextColor(Color.parseColor(cardGreenTxt))

        listOf(
            R.id.tv_court_action, R.id.tv_CourtExpenseAmount, R.id.tv_total_overdue, R.id.tv_total_due
        ).forEach { id ->
            findViewById<TextView>(id)?.setTextColor(Color.parseColor(cardRedTxt))
        }
    }

    // Applies the underline-active style to the tapped tab (Account info / Over due info)
    // and resets the other toggle-able tab back to inactive. Surety/Tracker/Location are
    // pass-through action tabs and are handled separately in onClick().
    private fun setActiveTab(activeId: Int) {
        val activePairs = listOf(
            R.id.btn_loan_info to ln_info,
            R.id.btn_due_info to overdue_info,
            R.id.btn_tracker to tracker_info,
            R.id.btn_location to location_info,
            R.id.btn_notice to notice_info,
            R.id.btn_surety to surety_info
        )
        activePairs.forEach { (id, _) ->
            val tab = findViewById<TextView>(id)
            if (id == activeId) {
                tab?.setTextColor(tabActiveColor)
                tab?.setBackgroundResource(R.drawable.bg_tab_underline_active)
            } else {
                tab?.setTextColor(tabInactiveColor)
                tab?.background = null
            }
        }
    }

    // Shows the Tracker tab inline on this page (per reference image) instead of
    // navigating to the separate LoanHistoryTrackingActivity. Mirrors the
    // btn_loan_info / btn_due_info pane-toggle pattern above.
    private fun showTrackerTab() {
        setActiveTab(R.id.btn_tracker)

        ln_info.visibility = View.GONE
        overdue_info.visibility = View.GONE
        location_info.visibility = View.GONE
        notice_info.visibility = View.GONE
        surety_info.visibility = View.GONE
        more_infotab.visibility = View.GONE
        tracker_info.visibility = View.VISIBLE

        refreshTrackerFilterStyles()
        getTrackerList(trackerDirectLiability, trackerActive)
    }

    // Shows the Location tab inline on this page (landmark photos + a real map preview)
    // instead of the old getDocument()/popup behavior. Mirrors showTrackerTab() above.
    private fun showLocationTab() {
        setActiveTab(R.id.btn_location)

        ln_info.visibility = View.GONE
        overdue_info.visibility = View.GONE
        tracker_info.visibility = View.GONE
        notice_info.visibility = View.GONE
        surety_info.visibility = View.GONE
        more_infotab.visibility = View.GONE
        location_info.visibility = View.VISIBLE

        // Apply the dark/light map style right away (doesn't need network data), then
        // fetch the real marker position; getLocationDetails() calls this again once
        // the lat/long are known to drop the marker on top of the already-styled map.
        setupLocationMapPreview()
        getLocationDetails()
    }

    // Shows the Notice tab inline on this page (per reference image) instead of
    // navigating to the separate LoanNoticeActivity. Reuses the already-fetched
    // CourtActionJobjArrayList (part of the main loan details response) - no extra
    // network call needed. Mirrors showTrackerTab()/showLocationTab() above.
    private fun showNoticeTab() {
        setActiveTab(R.id.btn_notice)

        ln_info.visibility = View.GONE
        overdue_info.visibility = View.GONE
        tracker_info.visibility = View.GONE
        location_info.visibility = View.GONE
        surety_info.visibility = View.GONE
        more_infotab.visibility = View.GONE
        notice_info.visibility = View.VISIBLE

        renderNoticeList()
    }

    // Shows the Surety tab inline on this page, matching the personal-info-card
    // reference image (name/customer no/address/phone + call/message icons top-right,
    // 5-icon bottom row). Reuses the already-fetched suretyJobjArrayList (part of the
    // main loan details response) - no extra network call needed for the base list.
    // All 7 original per-surety actions (Call, Message, both Location variants,
    // History, Tracker, Call Info) are preserved by reusing the existing
    // SuretyListAdapter's onCreateViewHolder/onBindViewHolder directly rather than
    // duplicating that logic - only the item layout (surety_list.xml) was restyled.
    private fun showSuretyTab() {
        setActiveTab(R.id.btn_surety)

        ln_info.visibility = View.GONE
        overdue_info.visibility = View.GONE
        tracker_info.visibility = View.GONE
        location_info.visibility = View.GONE
        notice_info.visibility = View.GONE
        more_infotab.visibility = View.GONE
        surety_info.visibility = View.VISIBLE

        renderSuretyList()
    }

    // Plain LinearLayout renderer (same pattern as Tracker/Notice) - avoids the
    // RecyclerView-in-nested-ScrollView clipping bug seen earlier on this screen.
    // Manually drives SuretyListAdapter's ViewHolder lifecycle (onCreateViewHolder +
    // onBindViewHolder) so every existing click listener (Call/Message/Location x2/
    // History/Tracker/Call Info) keeps working exactly as it did in the standalone
    // LoanDetailsSuretyActivity screen, with zero logic duplicated here.
    private fun renderSuretyList() {
        llSuretyList.removeAllViews()
        if (!::suretyJobjArrayList.isInitialized || suretyJobjArrayList.length() == 0) {
            tvSuretyEmpty.visibility = View.VISIBLE
            return
        }
        tvSuretyEmpty.visibility = View.GONE

        var memberno = ""
        try {
            val jsonObject: JSONObject = personalJobjArrayList.getJSONObject(0)
            memberno = jsonObject.get("ShaNumber").toString()
        } catch (e: Exception) {
            Log.v(TAG, "renderSuretyList memberno exp " + e)
        }

        val sp1 = applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
        val fkOdMonUsers = sp1.getString("FK_OdMonUsers", null)?.toIntOrNull() ?: 0

        val adapter = SuretyListAdapter(
            this,
            suretyJobjArrayList,
            personalJobjArrayList,
            findViewById(R.id.rl_main),
            SubModule,
            FK_Account,
            fkOdMonUsers,
            customername,
            memberno,
            accno,
            suretyJobjArrayList.toString(),
            actionSummaryJobjArrayList.toString()
        )

        // NOTE: surety_list.xml (like item_notice_card.xml before it) ships with a static
        // app:cardBackgroundColor="@color/loan_tab_bg" and hardcoded @color/colorWhite text -
        // this app has no values-night resources, only the manual ThemeManager flag, so those
        // static XML defaults must be overridden here with the same isDark-aware palette used
        // for the other tabs, or the card is invisible/illegible in one of the two modes.
        val isDark = com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this)
        val cardBg = Color.parseColor(if (isDark) "#15263D" else "#FFFFFF")
        val textColor = Color.parseColor(if (isDark) "#FFFFFF" else "#1F2933")
        val dividerColor = Color.parseColor(if (isDark) "#24405F" else "#EEF2F7")

        for (i in 0 until suretyJobjArrayList.length()) {
            val vh = adapter.onCreateViewHolder(llSuretyList, 0)
            adapter.onBindViewHolder(vh, i)

            val itemView = vh.itemView
            (itemView as? CardView)?.setCardBackgroundColor(cardBg)
            listOf(
                R.id.tvsuretyname, R.id.txtv_cusid, R.id.tvsuretyaddress,
                R.id.tv_CusAddress1, R.id.tv_Post, R.id.tvsuretyphonenumber, R.id.tvsuretyemail
            ).forEach { id ->
                itemView.findViewById<TextView>(id)?.setTextColor(textColor)
            }
            itemView.findViewById<View>(R.id.viewSuretyDivider)?.setBackgroundColor(dividerColor)
            listOf(R.id.tvlocation, R.id.tvtracker, R.id.tvhistory, R.id.tvcallinfo, R.id.tvlocation1).forEach { containerId ->
                val container = itemView.findViewById<LinearLayout>(containerId)
                (container?.getChildAt(1) as? TextView)?.setTextColor(textColor)
            }

            llSuretyList.addView(itemView)
        }
    }

    private fun renderNoticeList() {
        llNoticeList.removeAllViews()
        val jarray = if (::CourtActionJobjArrayList.isInitialized) CourtActionJobjArrayList else null
        if (jarray == null || jarray.length() == 0) {
            tvNoticeEmpty.visibility = View.VISIBLE
            return
        }
        tvNoticeEmpty.visibility = View.GONE

        // NOTE: item_notice_card.xml's CardView ships with a static
        // app:cardBackgroundColor="@color/loan_tab_bg" (#EEF2F7, always light - this app
        // doesn't use values-night, only the manual ThemeManager flag). That static color
        // combined with white text in dark mode was invisible - so the card background,
        // badge pill, and every text color here are set programmatically to match the
        // same isDark-aware palette applyColorTheme() already uses for the other cards.
        val isDark = com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this)
        val cardBg = Color.parseColor(if (isDark) "#15263D" else "#FFFFFF")
        val titleColor = Color.parseColor(if (isDark) "#FFFFFF" else "#1F2933")
        val labelColor = Color.parseColor(if (isDark) "#9FB3C8" else "#6B7280")
        val dividerColor = Color.parseColor(if (isDark) "#24405F" else "#EEF2F7")
        val amountColor = Color.parseColor(if (isDark) "#66E29B" else "#146543")
        val badgeColor = Color.parseColor(if (isDark) "#6EC6F5" else "#145C8A")
        val dp = resources.displayMetrics.density
        val inflater = LayoutInflater.from(this)

        for (i in 0 until jarray.length()) {
            val obj = jarray.optJSONObject(i) ?: continue
            val itemView = inflater.inflate(R.layout.item_notice_card, llNoticeList, false)

            (itemView as? androidx.cardview.widget.CardView)?.setCardBackgroundColor(cardBg)

            itemView.findViewById<TextView>(R.id.tvNoticeTitle)?.apply {
                text = obj.optString("Typename")
                setTextColor(titleColor)
            }
            itemView.findViewById<TextView>(R.id.tvNoticeBadge)?.apply {
                val statusText = obj.optString("Status")
                text = statusText
                if (statusText.isNotEmpty() && statusText != "null" && statusText != "-") {
                    visibility = View.VISIBLE
                    setTextColor(badgeColor)
                    background = android.graphics.drawable.GradientDrawable().apply {
                        shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                        cornerRadius = 20f * dp
                        setColor(Color.TRANSPARENT)
                        setStroke((1f * dp).toInt(), badgeColor)
                    }
                } else {
                    background = null
                    visibility = View.GONE
                }
            }
            itemView.findViewById<TextView>(R.id.tvNoticeDate)?.apply {
                text = obj.optString("TransDate")
                setTextColor(titleColor)
            }
            itemView.findViewById<TextView>(R.id.tvNoticeAmount)?.apply {
                text = "₹" + obj.optString("Amount")
                setTextColor(amountColor)
            }
            listOf(R.id.tvNoticeDateLabel, R.id.tvNoticeAmountLabel).forEach { id ->
                itemView.findViewById<TextView>(id)?.setTextColor(labelColor)
            }
            itemView.findViewById<View>(R.id.viewNoticeDivider)?.setBackgroundColor(dividerColor)

            llNoticeList.addView(itemView)
        }
    }

    // Restyles the Direct Liability / Indirect Liability / Closed filter pills to reflect
    // trackerDirectLiability / trackerActive, theme-aware (matches applyColorTheme()'s pattern).
    private fun refreshTrackerFilterStyles() {
        val isDark = com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this)
        val dp = resources.displayMetrics.density
        val unselectedBgColor = Color.parseColor(if (isDark) "#15263D" else "#FFFFFF")
        val unselectedBdrColor = Color.parseColor(if (isDark) "#2A4060" else "#DEE2E6")
        val unselectedTextColor = Color.parseColor(if (isDark) "#9FB3C8" else "#6B7280")
        val selectedTextColor = Color.parseColor("#FFFFFF")

        fun unselectedPill(): GradientDrawable = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 10f * dp
            setColor(unselectedBgColor)
            setStroke((1f * dp).toInt(), unselectedBdrColor)
        }

        trkBtnDirect.background =
            if (trackerDirectLiability == "1") resources.getDrawable(R.drawable.bg_tracker_pill_active) else unselectedPill()
        trkBtnDirect.setTextColor(if (trackerDirectLiability == "1") selectedTextColor else unselectedTextColor)

        trkBtnIndirect.background =
            if (trackerDirectLiability == "0") resources.getDrawable(R.drawable.bg_tracker_pill_active) else unselectedPill()
        trkBtnIndirect.setTextColor(if (trackerDirectLiability == "0") selectedTextColor else unselectedTextColor)

        // "Closed" is now a plain label + real checkbox (not a pill): no row background,
        // only the checkbox itself turns green when checked.
        tvTrkClosedLabel.setTextColor(unselectedTextColor)
        cbTrkClosed.isChecked = trackerActive == "1"
        val closedCheckTint = android.content.res.ColorStateList(
            arrayOf(
                intArrayOf(android.R.attr.state_checked),
                intArrayOf(-android.R.attr.state_checked)
            ),
            intArrayOf(
                Color.parseColor(if (isDark) "#66E29B" else "#146543"),
                unselectedTextColor
            )
        )
        androidx.core.widget.CompoundButtonCompat.setButtonTintList(cbTrkClosed, closedCheckTint)
    }

    private fun setRegViews() {
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
        call_lonee.setOnClickListener(this)
        more_info.setOnClickListener(this)
        add_callremark.setOnClickListener(this)
        btn_loan_info.setOnClickListener(this)
        btn_due_info.setOnClickListener(this)
        btn_more.setOnClickListener(this)
        btn_surety.setOnClickListener(this)
        btn_tracker.setOnClickListener(this)
        btn_location.setOnClickListener(this)
        btn_notice.setOnClickListener(this)
        btn_history.setOnClickListener(this)
        tvSurety.setOnClickListener(this)
        tvMsg.setOnClickListener(this)
        tvLoc.setOnClickListener(this)
        tvNotices.setOnClickListener(this)
        tvtracker.setOnClickListener(this)
        trkBtnDirect.setOnClickListener(this)
        trkBtnIndirect.setOnClickListener(this)
        llTrkClosedFilter.setOnClickListener(this)
        btnViewFullMap.setOnClickListener(this)
        swtrecCall.setOnClickListener(this)
        llstatement.setOnClickListener(this)
        llacountshare.setOnClickListener(this)
        llqrshare.setOnClickListener(this)
        tvtrackercount = findViewById(R.id.tvtrackercount)
        llduedates = findViewById(R.id.llduedates)
        llgdsdetls = findViewById(R.id.llgdsdetls)
        llmsgcalldetail = findViewById(R.id.llmsgcalldetail)
        llbottom = findViewById(R.id.llbottom)
        card_acountshare = findViewById(R.id.card_acountshare)
        card_qrshare = findViewById(R.id.card_qrshare)

        txtv_custno = findViewById(R.id.txtv_custno)
        txtv_noofinst = findViewById(R.id.txtv_noofinst)

        ll1 = findViewById(R.id.ll1)
        lllasttransamt = findViewById(R.id.lllasttransamt)
        lllasttransdate = findViewById(R.id.lllasttransdate)
        llSanction = findViewById(R.id.llSanction)
        llnofinst = findViewById(R.id.llnofinst)
        ll6 = findViewById(R.id.ll6)
        ll7 = findViewById(R.id.ll7)
        ll8 = findViewById(R.id.ll8)
        ll9 = findViewById(R.id.ll9)
        ll55 = findViewById(R.id.ll55)
        ll56 = findViewById(R.id.ll56)
        llduedates!!.setOnClickListener(this)
        llgdsdetls!!.setOnClickListener(this)

        fabMain.setOnClickListener(this)
        viewFabScrim.setOnClickListener(this)
        fabItemNotice.setOnClickListener(this)
        fabItemSiteVisit.setOnClickListener(this)
        fabItemCallInfo.setOnClickListener(this)
        fabItemSurety.setOnClickListener(this)
        fabItemShare.setOnClickListener(this)
        fabItemStatement.setOnClickListener(this)
        fabItemHistory.setOnClickListener(this)

    }

    private fun toggleFabMenu() {
        isFabExpanded = !isFabExpanded
        if (isFabExpanded) {
            llFabMenu.visibility = View.VISIBLE
            viewFabScrim.visibility = View.VISIBLE
            imgFabMain.setImageResource(R.drawable.ic_close_black)
        } else {
            llFabMenu.visibility = View.GONE
            viewFabScrim.visibility = View.GONE
            imgFabMain.setImageResource(R.drawable.ic_plus)
        }
    }

    private fun openSiteVisit() {
        val i = Intent(this, SitevisitRemarkActivity::class.java)
        i.putExtra("SubModule", SubModule)
        i.putExtra("FK_Account", FK_Account)
        i.putExtra("AccountNo", accno)
        i.putExtra("Custname", customername)
        i.putExtra("ID_Customer", ID_Customer)
        i.putExtra("ReqTypeMode", "1")
        startActivity(i)
    }

    @SuppressLint("ResourceAsColor")
    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.imback -> {
                super.onBackPressed()
            }

            R.id.fabMain -> {
                toggleFabMenu()
            }

            R.id.viewFabScrim -> {
                toggleFabMenu()
            }

            R.id.fabItemNotice -> {
                toggleFabMenu()
                onClick(tvNotices)
            }

            R.id.fabItemSiteVisit -> {
                toggleFabMenu()
                openSiteVisit()
            }

            R.id.fabItemCallInfo -> {
                toggleFabMenu()
                onClick(add_callremark)
            }

            R.id.fabItemSurety -> {
                toggleFabMenu()
                onClick(tvSurety)
            }

            R.id.fabItemShare -> {
                toggleFabMenu()
                onClick(llacountshare)
            }

            R.id.fabItemStatement -> {
                toggleFabMenu()
                onClick(llstatement)
            }

            R.id.fabItemHistory -> {
                toggleFabMenu()
                onClick(more_info)
            }

            R.id.tvtracker -> {
                showTrackerTab()
            }

            R.id.tvSurety -> {
                val personalJob = applicationContext.getSharedPreferences(Config.SHARED_PREF25, 0)
                val repersonalJob = personalJob.edit()
                repersonalJob.putString("personalJobjArrayList", personalJobjArrayList.toString())
                repersonalJob.commit()

                //   val ss="[{\"CusName\": \"Mr. ADITHYA SUBRAMANIAN N\",\"CusNumber\": \"001001050850\",\"ParentName\": \"Mr. SUBRAMANIAN N\",\"ShaNumber\": \"A-001001012098\",\"CusAddress1\": \"NADUKANDIYIL HOUSE\",\"CusMobile\": \"9947474747\",\"Place\": \"POYIL THAZHAM.\",\"Post\": \"PAYAMBRA\",\"District\": \"KOZHIKODE\",\"Email\": \"\",\"CusImage\": \"\",\"LocationLandMark1\": null,\"LocationLandMark2\": null,\"LocationLatitude\": \"\",\"LocationLongitude\": \"\"}]"
                var JobjArrayList: JSONArray
                JobjArrayList = personalJobjArrayList;
                //  Log.e(TAG,"JobjArrayList    342    "+JobjArrayList)

                val jsonObject: JSONObject = JobjArrayList.getJSONObject(0)
                val CusImage = jsonObject.get("CusImage")
                jsonObject.put("CusImage", "")
                val CusImage1 = jsonObject.get("CusImage")

                var memberno = ""
                try {
                    val list2 = personalJobjArrayList as JSONArray
                    val jsonObject: JSONObject = list2.getJSONObject(0)
                    memberno = jsonObject.get("ShaNumber").toString()

                } catch (e: Exception) {
                    Log.v("dsfdsfdsfd", "exp " + e);
                }
                Log.v(
                    "dsfdsfdsfd",
                    "actionSummaryJobjArrayList " + actionSummaryJobjArrayList.length()
                );
                val i = Intent(this, LoanDetailsSuretyActivity::class.java)
                i.putExtra("suretyJobjArrayList", suretyJobjArrayList.toString())
                i.putExtra("Callsummarydetails", actionSummaryJobjArrayList.toString())
                i.putExtra("personalJobjArrayList", JobjArrayList.toString())
                i.putExtra("SubModule", SubModule)
                i.putExtra("FK_Account", FK_Account)
                i.putExtra("AccountNo", accno)
                i.putExtra("ShaNumber", memberno)
                i.putExtra("Custname", customername)
                //     i.putExtra("ShaNumber",ShaNumber)
                startActivity(i)
            }

            R.id.tvNotices -> {

                var memberno = ""
                try {
                    val list2 = personalJobjArrayList as JSONArray
                    val jsonObject: JSONObject = list2.getJSONObject(0)
                    memberno = jsonObject.get("ShaNumber").toString()

                } catch (e: Exception) {
                    Log.v("dsfdsfdsfd", "exp " + e);
                }

                val i = Intent(this, LoanNoticeActivity::class.java)
                i.putExtra("CourtActionJobjArrayList", CourtActionJobjArrayList.toString())
//                i.putExtra("personalJobjArrayList", personalJobjArrayList.toString())
                i.putExtra("ShaNumber", memberno)
                i.putExtra("SubModule", SubModule)
                i.putExtra("FK_Account", FK_Account)
                i.putExtra("AccountNo", accno)
                i.putExtra("Custname", customername)
                // i.putExtra("ShaNumber",ShaNumber)
                startActivity(i)
            }

            R.id.tvMsg -> {
                Config.disableClick1(v)
                toNumber = tv_mob_no.text.toString()
                toNumber = toNumber.replace("Mobile No : ", "")
                toEmail = tv_Email.text.toString()
                toEmail = toEmail.replace("Email Id : ", "")
                //  sendMessage(toNumber, toEmail)
                Log.e("email...","tomail...."+toEmail)
                Log.e("email...","tomail1223...."+toNumber)
                Mode = "0"
                getMessage()
            }

            R.id.btn_loan_info -> {
                setActiveTab(R.id.btn_loan_info)

                ln_info.visibility = View.VISIBLE
                overdue_info.visibility = View.GONE
                tracker_info.visibility = View.GONE
                location_info.visibility = View.GONE
                notice_info.visibility = View.GONE
                surety_info.visibility = View.GONE
                more_infotab.visibility = View.GONE
            }

            R.id.btn_due_info -> {
                setActiveTab(R.id.btn_due_info)

                ln_info.visibility = View.GONE
                overdue_info.visibility = View.VISIBLE
                tracker_info.visibility = View.GONE
                location_info.visibility = View.GONE
                notice_info.visibility = View.GONE
                surety_info.visibility = View.GONE
                more_infotab.visibility = View.GONE
            }

            R.id.btn_surety -> {
                showSuretyTab()
            }

            R.id.btn_tracker -> {
                showTrackerTab()
            }

            R.id.trkBtnDirect -> {
                trackerDirectLiability = "1"
                refreshTrackerFilterStyles()
                getTrackerList(trackerDirectLiability, trackerActive)
            }

            R.id.trkBtnIndirect -> {
                trackerDirectLiability = "0"
                refreshTrackerFilterStyles()
                getTrackerList(trackerDirectLiability, trackerActive)
            }

            R.id.llTrkClosedFilter -> {
                trackerActive = if (trackerActive == "1") "0" else "1"
                refreshTrackerFilterStyles()
                getTrackerList(trackerDirectLiability, trackerActive)
            }

            R.id.btn_location -> {
                showLocationTab()
            }

            R.id.btnViewFullMap -> {
                val i = Intent(this, MapsActivity::class.java)
                i.putExtra("reqmode", "")
                i.putExtra("lat", locationLat)
                i.putExtra("long", locationLong)
                startActivity(i)
            }

            R.id.btn_notice -> {
                showNoticeTab()
            }

            R.id.btn_history -> {
                onClick(more_info)
            }

            R.id.btn_more -> {

                btn_loan_info.setTextColor(tabInactiveColor)
                btn_due_info.setTextColor(tabInactiveColor)
                btn_more.setTextColor(resources.getColor(R.color.colorWhite))

                btn_loan_info.setBackgroundResource(0)
                btn_due_info.setBackgroundResource(0)
                btn_more.setBackgroundResource(R.drawable.bg_tab_pill_active)

                ln_info.visibility = View.GONE
                overdue_info.visibility = View.GONE
                tracker_info.visibility = View.GONE
                location_info.visibility = View.GONE
                notice_info.visibility = View.GONE
                surety_info.visibility = View.GONE
                more_infotab.visibility = View.VISIBLE

                if (SubModule.equals("SLJL")) {
                    llstatement!!.visibility = View.GONE
                    llgdsdetls!!.visibility = View.GONE

                }


            }

            R.id.call_lonee -> {
                Log.e(TAG, "  MOBILE_NO  " + mobileno);
                if (mobileno.isEmpty()) {
                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                        this@LoanDetailsActivity,
                        R.style.MyDialogTheme
                    )
                    dialogBuilder.setMessage("No Mobile number registered in this account.")
                        .setCancelable(false)
                        .setPositiveButton(
                            "OK",
                            DialogInterface.OnClickListener { dialog, id ->
                                dialog.dismiss()
                            })
                    val alert = dialogBuilder.create()
                    alert.show()
                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                    pbutton.setTextColor(Color.BLUE)
                }
                else {
                    Log.e(TAG, "  MOBILE_NO 282 " + mobileno);
                    val ALL_PERMISSIONS = 101

                    val permissions = arrayOf(
                        Manifest.permission.CALL_PHONE,
                        Manifest.permission.READ_CALL_LOG,
                        Manifest.permission.RECORD_AUDIO
                    )
                    if (ContextCompat.checkSelfPermission(
                            this@LoanDetailsActivity,
                            Manifest.permission.CALL_PHONE
                        ) + ContextCompat.checkSelfPermission(
                            this@LoanDetailsActivity,
                            Manifest.permission.RECORD_AUDIO
                        )
                        + ContextCompat.checkSelfPermission(
                            this@LoanDetailsActivity,
                            Manifest.permission.READ_CALL_LOG
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        ActivityCompat.requestPermissions(this, permissions, ALL_PERMISSIONS)
                    } else {
                        Log.e(TAG, "personalJobjArrayList  336   " + personalJobjArrayList);
                        if (swtrecCall.isChecked) {
                            val recCall = applicationContext.getSharedPreferences(
                                Config.SHARED_PREF23,
                                0
                            )
                            val CallRec = recCall.edit()
                            CallRec.putString("SCall", "ScCall")
                            CallRec.putString("Record", "Yes")
                            CallRec.commit()
                            var JobjArrayList: JSONArray
                            JobjArrayList = personalJobjArrayList;
                            val jsonObject: JSONObject = JobjArrayList.getJSONObject(0)
                            val CusImage = jsonObject.get("CusImage")
                            jsonObject.put("CusImage", "")
                            val CusImage1 = jsonObject.get("CusImage")
                            Log.e(TAG, "jImage   34221 " + CusImage)
                            Log.e(TAG, "JobjArrayList   34222 " + JobjArrayList)
                            val personalJob = applicationContext.getSharedPreferences(
                                Config.SHARED_PREF25,
                                0
                            )
                            val repersonalJob = personalJob.edit()
                            repersonalJob.putString(
                                "personalJobjArrayList",
                                JobjArrayList.toString()
                            )
                            repersonalJob.commit()
                            Log.e(TAG, "  MOBILE_NO 302 " + mobileno);
                            intent = Intent(
                                Intent.ACTION_CALL,
                                Uri.parse("tel:" + "+91" + mobileno)
                            )
                            startActivity(intent)
                        }
                        else {
                            val recCall = applicationContext.getSharedPreferences(
                                Config.SHARED_PREF23,
                                0
                            )
                            val CallRec = recCall.edit()
                            CallRec.putString("SCall", "ScCall")
                            CallRec.putString("Record", "")
                            CallRec.commit()
                            var JobjArrayList: JSONArray
                            JobjArrayList = personalJobjArrayList;
                            val jsonObject: JSONObject = JobjArrayList.getJSONObject(0)
                            val CusImage = jsonObject.get("CusImage")
                            jsonObject.put("CusImage", "")
                            val CusImage1 = jsonObject.get("CusImage")
                            Log.e(TAG, "jImage   34221 " + CusImage)
                            Log.e(TAG, "JobjArrayList   34222 " + JobjArrayList)
                            val personalJob = applicationContext.getSharedPreferences(
                                Config.SHARED_PREF25,
                                0
                            )
                            val repersonalJob = personalJob.edit()
                            repersonalJob.putString(
                                "personalJobjArrayList",
                                JobjArrayList.toString()
                            )
                            repersonalJob.commit()

                            Log.e(TAG, "  MOBILE_NO 302 " + mobileno);
                            intent = Intent(
                                Intent.ACTION_CALL,
                                Uri.parse("tel:" + "+91" + mobileno)
                            )
                            startActivity(intent)
                        }
                    }
                }
            }

            R.id.tvMsg -> {
                CustomAlertDialog.showOpenDialog(this)
            }

            R.id.more_info -> {

                Log.e(
                    TAG, "History" + "\n"
                            + "Callsummarydetails    " + actionSummaryJobjArrayList.toString() + "\n"
                            + "AccountNo    " + accno + "\n"
                            + "Custname    " + Custname + "\n"
                            + "personal    " + personalJobjArrayList.toString()
                )
                var memberno = ""
                try {
                    val list2 = personalJobjArrayList as JSONArray
                    val jsonObject: JSONObject = list2.getJSONObject(0)
                    memberno = jsonObject.get("ShaNumber").toString()

                } catch (e: Exception) {
                    Log.v("dsfdsfdsfd", "exp " + e);
                }
                Log.v(
                    "dsfdsfdsfd",
                    "actionSummaryJobjArrayList " + actionSummaryJobjArrayList.length()
                );
                val intent = Intent(this, LoanActionSummaryActivity::class.java)
                intent.putExtra("Callsummarydetails", actionSummaryJobjArrayList.toString())
//                intent.putExtra("personalJobjArrayList", personalJobjArrayList.toString())
                intent.putExtra("ShaNumber", memberno)
                intent.putExtra("AccountNo", accno)
                intent.putExtra("Custname", Custname)
                intent.putExtra("ShaNumber", ShaNumber)
                intent.putExtra("fk_account", FK_Account)
                intent.putExtra("ID_Customer", ID_Customer)
                intent.putExtra("SubModule", SubModule)
                startActivity(intent)


            }

            R.id.add_callremark -> {
                when (ConnectivityUtils.isConnected(this)) {
                    false -> {
                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                            this@LoanDetailsActivity,
                            R.style.MyDialogTheme
                        )
                        dialogBuilder.setMessage("No Internet Connection!! Go to offline mode for Further Purpose.")
                            .setCancelable(false)
                            .setPositiveButton(
                                "OK",
                                DialogInterface.OnClickListener { dialog, id ->
                                    dialog.dismiss()
                                    val fromSP = applicationContext.getSharedPreferences(
                                        Config.SHARED_PREF14,
                                        0
                                    )
                                    val fromEditer = fromSP.edit()
                                    fromEditer.putString("From", "MPIN")
                                    fromEditer.commit()
                                    intent = Intent(
                                        applicationContext,
                                        OfflineModeActivity::class.java
                                    )
                                    startActivity(intent)
                                    finish()
                                })
                            .setNegativeButton(
                                "cancel",
                                DialogInterface.OnClickListener { dialog, id ->
                                    dialog.dismiss()
                                })
                        val alert = dialogBuilder.create()
                        alert.show()
                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                        pbutton.setTextColor(Color.BLUE)
                        val nbutton = alert.getButton(DialogInterface.BUTTON_NEGATIVE)
                        nbutton.setTextColor(Color.BLUE)

                    }

                    true -> {

                        var JobjArrayList: JSONArray
                        JobjArrayList = personalJobjArrayList;
                        val jsonObject: JSONObject = JobjArrayList.getJSONObject(0)
                        val CusImage = jsonObject.get("CusImage")
                        jsonObject.put("CusImage", "")
                        val CusImage1 = jsonObject.get("CusImage")
                        Log.e(TAG, "SubModule       3200001 " + SubModule)
                        Log.e(TAG, "FK_Account      3200002 " + FK_Account)
                        Log.e(TAG, "JobjArrayList   3200003 " + JobjArrayList)
                        Log.e(TAG, "accno           3200004 " + accno)
                        Log.e(TAG, "customername    3200005 " + customername)
                        Log.e(TAG, "ID_Customer     3200006 " + ID_Customer)
                        Log.e(TAG, "ShaNumber       3200007 " + ShaNumber)


                        val intent = Intent(this, AddRemarkActivity::class.java)
                        intent.putExtra("SubModule", SubModule)
                        intent.putExtra("FK_Account", FK_Account)
                        //  intent.putExtra("personalJobjArrayList", personalJobjArrayList.toString())
                        intent.putExtra("personalJobjArrayList", JobjArrayList.toString())
                        intent.putExtra("Request", true)
                        intent.putExtra("AccountNo", accno)
                        intent.putExtra("Custname", customername)
                        intent.putExtra("ID_Customer", ID_Customer)
                        intent.putExtra("CallType", "2")
                        intent.putExtra("ReqTypeMode", "1")
                        intent.putExtra("ShaNumber", ShaNumber)
                        startActivity(intent)
                    }
                }

            }

            /*  {
                  val intent = Intent(this, AddRemarkActivity::class.java)
                  intent.putExtra("SubModule",SubModule)
                  intent.putExtra("FK_Account",FK_Account)
                  intent.putExtra("Request",true)
                  intent.putExtra("AccountNo",accno)
                  intent.putExtra("Custname",customername)
                  startActivity(intent)
              }*/
            R.id.imHome -> {
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }

            R.id.imback -> {
                onBackPressed()
            }

            R.id.tvLoc -> {
                Config.disableClick1(v)
                // Was: getDocument() / a WhatsApp-Email-Text popup (both disabled below).
                // Now shows the inline Location tab (landmark photos + map preview),
                // matching the same redesign already applied to the Tracker tab.
                showLocationTab()
            }

            R.id.swtrecCall -> {

//                if (swtrecCall.isChecked){
//                    Toast.makeText(this,"Cheked",Toast.LENGTH_LONG).show()
//                }
//                else{
//                    Toast.makeText(this,"UnCheked",Toast.LENGTH_LONG).show()
//                }
            }

            R.id.llstatement -> {
                Config.disableClick1(v)
                Log.e(TAG, "llstatement  ")
                StatementPopup()
            }

            R.id.llacountshare -> {
                Config.disableClick1(v)
                Log.e(TAG, "llacountshare  ")
                //  AccountShare()
//                val i = Intent(this@LoanDetailsActivity, AccountShareActivity::class.java)
//
//                intent.putExtra("ID_Customer", ID_Customer)
//                startActivity(i)

                getAccountShare()
            }

            R.id.llqrshare -> {
                Config.disableClick1(v)
                Log.i("anusreee......",shareupid+", "+shareqrCode)
                if (shareqrCode != null ) {
                    shareQR()
                } else {
                    Toast.makeText(
                        getApplicationContext(),
                        "QR Code not available",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            R.id.llduedates -> {
                //   DueDetails()
                Config.disableClick1(v)
                Config.Utils.hideSoftKeyBoard(this@LoanDetailsActivity, v)
                dateSelector()
            }

            R.id.llgdsdetls -> {
                getPersonalDetail1()


            }

            R.id.rad_current_month -> {

                FromDate = ""
                ToDate = ""
                edt_fromDate!!.setText("")
                edt_toDate!!.setText("")

                val calendar: Calendar = Calendar.getInstance()
                calendar.add(Calendar.MONTH, 0)
                calendar.set(Calendar.DATE, calendar.getActualMinimum(Calendar.DAY_OF_MONTH))
                val FirstDay: Date = calendar.getTime()
                ll_view!!.visibility = View.VISIBLE
                calendar.set(Calendar.DATE, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
                val LastDay: Date = calendar.getTime()

                rad_current_month!!.isChecked = true
                rad_last_month!!.isChecked = false
                rad_last_3_month!!.isChecked = false
                rad_last_6_month!!.isChecked = false
                rad_last_12_month!!.isChecked = false
                rad_full_loan!!.isChecked = false

                FromDate = sdf.format(FirstDay)
                ToDate = sdf.format(LastDay)

                Log.e(TAG, "rad_current_month    1061   " + FirstDay + "  " + FromDate)
                Log.e(TAG, "rad_current_month    1061   " + LastDay + "   " + ToDate)
            }

            R.id.rad_last_month -> {

                FromDate = ""
                ToDate = ""
                edt_fromDate!!.setText("")
                edt_toDate!!.setText("")
                ll_view!!.visibility = View.VISIBLE
                val calendar: Calendar = Calendar.getInstance()
                calendar.add(Calendar.MONTH, -1)
                calendar.set(Calendar.DATE, calendar.getActualMinimum(Calendar.DAY_OF_MONTH))
                val FirstDay: Date = calendar.getTime()

                calendar.set(Calendar.DATE, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
                val LastDay: Date = calendar.getTime()

                rad_current_month!!.isChecked = false
                rad_last_month!!.isChecked = true
                rad_last_3_month!!.isChecked = false
                rad_last_6_month!!.isChecked = false
                rad_last_12_month!!.isChecked = false
                rad_full_loan!!.isChecked = false

                FromDate = sdf.format(FirstDay)
                ToDate = sdf.format(LastDay)

                Log.e(TAG, "rad_last_month    1061   " + FirstDay + "  " + FromDate)
                Log.e(TAG, "rad_last_month    1061   " + LastDay + "   " + ToDate)
            }

            R.id.rad_last_3_month -> {

                FromDate = ""
                ToDate = ""
                edt_fromDate!!.setText("")
                edt_toDate!!.setText("")
                ll_view!!.visibility = View.VISIBLE
                val calendar: Calendar = Calendar.getInstance()
                calendar.add(Calendar.MONTH, -3)
                calendar.set(Calendar.DATE, calendar.getActualMinimum(Calendar.DAY_OF_MONTH))
                val FirstDay: Date = calendar.getTime()

                val calendar1: Calendar = Calendar.getInstance()
                calendar1.add(Calendar.MONTH, -1)
                calendar1.set(Calendar.DATE, calendar1.getActualMaximum(Calendar.DAY_OF_MONTH))
                val LastDay: Date = calendar1.getTime()

                rad_current_month!!.isChecked = false
                rad_last_month!!.isChecked = false
                rad_last_3_month!!.isChecked = true
                rad_last_6_month!!.isChecked = false
                rad_last_12_month!!.isChecked = false
                rad_full_loan!!.isChecked = false


                FromDate = sdf.format(FirstDay)
                ToDate = sdf.format(LastDay)

                Log.e(TAG, "rad_last_3_month    1063   " + FirstDay + "  " + FromDate)
                Log.e(TAG, "rad_last_3_month    1063   " + LastDay + "   " + ToDate)
            }

            R.id.rad_last_6_month -> {


                FromDate = ""
                ToDate = ""
                edt_fromDate!!.setText("")
                edt_toDate!!.setText("")
                ll_view!!.visibility = View.VISIBLE
                val calendar: Calendar = Calendar.getInstance()
                calendar.add(Calendar.MONTH, -6)
                calendar.set(Calendar.DATE, calendar.getActualMinimum(Calendar.DAY_OF_MONTH))
                val FirstDay: Date = calendar.getTime()

                val calendar1: Calendar = Calendar.getInstance()
                calendar1.add(Calendar.MONTH, -1)
                calendar1.set(Calendar.DATE, calendar1.getActualMaximum(Calendar.DAY_OF_MONTH))
                val LastDay: Date = calendar1.getTime()

                rad_current_month!!.isChecked = false
                rad_last_month!!.isChecked = false
                rad_last_3_month!!.isChecked = false
                rad_last_6_month!!.isChecked = true
                rad_last_12_month!!.isChecked = false
                rad_full_loan!!.isChecked = false

                FromDate = sdf.format(FirstDay)
                ToDate = sdf.format(LastDay)

                Log.e(TAG, "rad_last_6_month    1066   " + FirstDay + "  " + FromDate)
                Log.e(TAG, "rad_last_6_month    1066   " + LastDay + "   " + ToDate)
            }

            R.id.rad_last_12_month -> {

                FromDate = ""
                ToDate = ""
                edt_fromDate!!.setText("")
                edt_toDate!!.setText("")
                ll_view!!.visibility = View.VISIBLE
                val calendar: Calendar = Calendar.getInstance()
                calendar.add(Calendar.MONTH, -12)
                calendar.set(Calendar.DATE, calendar.getActualMinimum(Calendar.DAY_OF_MONTH))
                val FirstDay: Date = calendar.getTime()

                val calendar1: Calendar = Calendar.getInstance()
                calendar1.add(Calendar.MONTH, -1)
                calendar1.set(Calendar.DATE, calendar1.getActualMaximum(Calendar.DAY_OF_MONTH))
                val LastDay: Date = calendar1.getTime()

                rad_current_month!!.isChecked = false
                rad_last_month!!.isChecked = false
                rad_last_3_month!!.isChecked = false
                rad_last_6_month!!.isChecked = false
                rad_last_12_month!!.isChecked = true
                rad_full_loan!!.isChecked = false

                FromDate = sdf.format(FirstDay)
                ToDate = sdf.format(LastDay)

                Log.e(TAG, "rad_last_12_month    10612   " + FirstDay + "  " + FromDate)
                Log.e(TAG, "rad_last_12_month    10612   " + LastDay + "   " + ToDate)
            }

            R.id.rad_full_loan -> {
                try {
                    edt_fromDate!!.setText("")
                    edt_toDate!!.setText("")
                    ll_view!!.visibility = View.GONE
                    rad_current_month!!.isChecked = false
                    rad_last_month!!.isChecked = false
                    rad_last_3_month!!.isChecked = false
                    rad_last_6_month!!.isChecked = false
                    rad_last_12_month!!.isChecked = false
                    rad_full_loan!!.isChecked = true
                    val calendar: Calendar = Calendar.getInstance()
                    calendar.add(Calendar.MONTH, 0)
                    calendar.set(Calendar.DATE, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
                    val LastDay: Date = calendar.getTime()
                    val inputFormat = SimpleDateFormat("dd-MM-yyyy")
                    val outputFormat = SimpleDateFormat("yyyy-MM-dd")
                    val date: Date = inputFormat.parse(tv_start_date.text.toString())
                    FromDate = outputFormat.format(date)
                    ToDate = sdf.format(LastDay)
                    Log.e(TAG, "rad_full_loan    10612   " + FromDate)
                    Log.e(TAG, "rad_full_loan    10612   " + ToDate)
                } catch (e: java.lang.Exception) {
                    Toast.makeText(applicationContext, "Something went wrong", Toast.LENGTH_SHORT)
                        .show()
                }

            }

            R.id.edt_fromDate -> {
                rad_current_month!!.isChecked = false
                rad_last_month!!.isChecked = false
                rad_last_3_month!!.isChecked = false
                rad_last_6_month!!.isChecked = false
                rad_last_12_month!!.isChecked = false
                rad_full_loan!!.isChecked = false

                fromDatePicker()
            }

            R.id.edt_toDate -> {
                rad_current_month!!.isChecked = false
                rad_last_month!!.isChecked = false
                rad_last_3_month!!.isChecked = false
                rad_last_6_month!!.isChecked = false
                rad_last_12_month!!.isChecked = false
                rad_full_loan!!.isChecked = false

                toDatePicker()
            }


        }


    }

    private fun getDocument() {

        when(ConnectivityUtils.isConnected(this)) {
            true -> {
                val CommonAPIpref: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)

                val CommonAPIURLpref: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)

                val CommonCodepref: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)

                val FK_Customer: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF2, 0)
                val FK_CustomerSP = FK_Customer.getString("FK_Customer", null)

//                val SubModule: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF9, 0)
//                val SubModuleSP = SubModule.getString("SubModule", null)

//                progressDialog = ProgressDialog(this@SitevisitRemarkActivity, R.style.Progress)
//                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
//                progressDialog!!.setCancelable(false)
//                progressDialog!!.setIndeterminate(true)
//                progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
//                progressDialog!!.show()
                try {
                    val client = OkHttpClient.Builder()
                        .sslSocketFactory(getSSLSocketFactory())
                        .hostnameVerifier(getHostnameVerifier())
                        .build()
                    val gson = GsonBuilder()
                        .setLenient()
                        .create()
                    val retrofit = Retrofit.Builder()
                        .baseUrl(Config.BASE_URL)
                        .addConverterFactory(ScalarsConverterFactory.create())
                        .addConverterFactory(GsonConverterFactory.create(gson))
                        .client(client)
                        .build()

                    val sharedPref: SharedPreferences =
                        getSharedPreferences(Config.SHARED_PREF1, 0)
                    var odmonuser = sharedPref.getString("FK_OdMonUsers", null)

                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1:String=""
                    try {

                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!

                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("Reqmode", "27")
                        requestObject1.put("FK_OdMonUsers", odmonuser)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("FK_Customer", FK_CustomerSP)
                        requestObject1.put("FK_Account", FK_Account)
                        requestObject1.put("SubModule", SubModule)



                        Log.e(TAG, "requestObject1  0011213322     " + requestObject1)

                    } catch (e: Exception) {
//                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }
                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getOdMonPropertyDetails("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        @SuppressLint("NewApi")
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
                                Log.e(TAG, "BODY   61612  " + response.body())
//                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())

                                val jobj = jObject.getJSONObject("OdMonPropertyDetails")

                                if (jObject.getInt("StatusCode").equals(0)) {
                                    if (jobj.getString("PropertyDetails") == "null") {

                                        ID_SecDocument = jobj.getString("ID_Security")
                                        Log.e(TAG,"jbsfbkbgkb  .......  1"+ID_SecDocument)
                                        documentArrayList2 = ArrayList<DocumentModel>()
                                        documentArrayList2.add(DocumentModel("0","Loanee"))

                                        addTab(documentArrayList2)


                                    } else {

                                        documentjarray = jobj.getJSONArray("PropertyDetails")
                                        Log.e(TAG, "documentjarray   628  " + documentjarray!!.length())

                                        if (documentjarray!!.length() > 0) {

                                            getDocumentList(documentjarray)

                                        } else {

                                            documentArrayList2 = ArrayList<DocumentModel>()
                                            documentArrayList2.add(DocumentModel("0","Loanee"))
                                            Log.e(TAG,"jbsfbkbgkb  .......  2")
                                            addTab(documentArrayList2)

                                        }
                                    }
                                }else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoanDetailsActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage("Token Mismatch")
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            dologoutchanges()
                                            startActivity(Intent(this@LoanDetailsActivity, SplashActivity::class.java))

                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                                 else {
                                    documentArrayList2 = ArrayList<DocumentModel>()
                                    documentArrayList2.add(DocumentModel("0","Loanee"))
//                                    documentArrayList2.add(
//                                        DocumentModel("1","Loanee1"))
//                                    documentArrayList2.add(
//                                        DocumentModel("2","Loanee2"))
//                                    documentArrayList2.add(
//                                        DocumentModel("3","Loanee3"))
//                                    documentArrayList2.add(
//                                        DocumentModel("4","Loanee4"))
//                                    documentArrayList2.add(
//                                        DocumentModel("5","Loanee5"))
                                    Log.e(TAG,"jbsfbkbgkb  .......  3")
                                    addTab(documentArrayList2)
                                }

                            } catch (e: Exception) {
//                                progressDialog!!.dismiss()
                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
//                            progressDialog!!.dismiss()
                            val mySnackbar = Snackbar.make(findViewById(R.id.rl_main), " Some technical issues.", Snackbar.LENGTH_SHORT)
                            mySnackbar.show()
                        }
                    })

                } catch (e: Exception) {
//                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(findViewById(R.id.rl_main), " Some technical issues.", Snackbar.LENGTH_SHORT)
                    mySnackbar.show()
                }
            }
            false -> {
                val mySnackbar = Snackbar.make(findViewById(R.id.rl_main), "No Internet Connection!!", Snackbar.LENGTH_SHORT)
                mySnackbar.show()
            }
        }
    }


    private fun getDocumentList(jarray: JSONArray?) {

        documentArrayList2 = ArrayList<DocumentModel>()
        documentArrayList2.add(
            DocumentModel("0","Loanee")
        )

        for (k in 0 until jarray!!.length()) {
            val jsonObject = jarray!!.getJSONObject(k)
            if (jsonObject.getString("SecImage").equals("true")){

                    documentArrayList2.add(
                        DocumentModel(
                            jsonObject.getString("ID_Security"),
                            jsonObject.getString("SecNumber")
                        )
                    )
                }
           }
        addTab(documentArrayList2)
    }



//    private fun addtab(documentArrayList2: java.util.ArrayList<DocumentModel>) {
//
//        try {
//            Log.e(TAG,"ewewweew....... in")
//            // Clear existing tabs before adding new ones
//            tabLayout.removeAllTabs()
//
//            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
//            val inflater1 =
//                getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
//            val layout = inflater1.inflate(R.layout.loc_popup, null)
//            val llWhatsup = layout.findViewById<LinearLayout>(R.id.llWhatsup)
//            val llEmail = layout.findViewById<LinearLayout>(R.id.llEmail)
//            val llTextMsg = layout.findViewById<LinearLayout>(R.id.llTextMsg)
//            builder.setView(layout)
//            val alertDialog = builder.create()
//            llWhatsup.setOnClickListener(object : View.OnClickListener {
//                override fun onClick(v: View?) {
//                    alertDialog.dismiss()
//                    imageIntent("1")
//                }
//            })
//            llEmail.setOnClickListener(object : View.OnClickListener {
//                override fun onClick(v: View?) {
//                    alertDialog.dismiss()
//                    imageIntent("2")
//
//                }
//            })
//            llTextMsg.setOnClickListener(object : View.OnClickListener {
//                override fun onClick(v: View?) {
//                    alertDialog.dismiss()
//                    locIntent()
//                }
//            })
//            alertDialog.show()
//
//
//            // Add tabs dynamically based on documentList
//            documentArrayList2.forEachIndexed { index, doc ->
//                val tab = tabLayout.newTab().setText(doc.SecNumber)
//                tabLayout.addTab(tab, index)
//                Log.e(TAG,"ewewweew....... in232"+documentArrayList2)
//            }
//
//            // Handle tab selection
//            tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
//                override fun onTabSelected(tab: TabLayout.Tab?) {
//                    tab?.let {
//                        val index = it.position
//                        val selectedID = documentArrayList2[index].ID_Security
//                        Log.d("SelectedTab", "ID_Security: $selectedID")
//                        viewPager.setCurrentItem(index, true)
//                    }
//                }
//
//                override fun onTabUnselected(tab: TabLayout.Tab?) {}
//                override fun onTabReselected(tab: TabLayout.Tab?) {}
//            })
//
//            // Sync ViewPager with TabLayout
//            viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
//                override fun onPageSelected(position: Int) {
//                    super.onPageSelected(position)
//                    tabLayout.getTabAt(position)?.select()
//                }
//            })
//        }catch (e: Exception) {
//            e.printStackTrace()
//            Log.e(TAG,"exption.. "+e)
//        }
//
//    }


//    private fun addTab(documentArrayList2: ArrayList<DocumentModel>) {
//        try {
//            Log.e(TAG, "Entering addTab function. List size: ${documentArrayList2.size}")
//
//            var selectedID: String? = ""
//            // Inflate the popup layout
//            val layoutInflater = LayoutInflater.from(this)
//            val layout = layoutInflater.inflate(R.layout.loc_popup, null)
//
//            tabLayout = layout.findViewById(R.id.tabLayout)
//            viewPager = layout.findViewById(R.id.viewPager)
//
//            // Enable scrolling in TabLayout
//            tabLayout.tabMode = TabLayout.MODE_SCROLLABLE
//
//            tabLayout.removeAllTabs()
//            viewPager.currentItem = 2
//
//
//            val alertDialog = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
//                .setView(layout)
//                .create()
//
//            layout.findViewById<LinearLayout>(R.id.llWhatsup).setOnClickListener {
//                alertDialog.dismiss()
//                Submode = "3"
//                imageIntent("1",selectedID)
//
//                Log.e("SelectedTab", "ID_Security121: $selectedID")
//            }
//            layout.findViewById<LinearLayout>(R.id.llEmail).setOnClickListener {
//                alertDialog.dismiss()
//                Submode = "4"
//                imageIntent("2",selectedID)
//
//                Log.e("SelectedTab", "ID_Security122: $selectedID")
//            }
//            layout.findViewById<LinearLayout>(R.id.llTextMsg).setOnClickListener {
//                alertDialog.dismiss()
//                locIntent()
//
//                Log.e("SelectedTab", "ID_Security123: $selectedID")
//            }
//
//            alertDialog.show()
//
//            // Add tabs dynamically based on documentList
//            documentArrayList2.forEachIndexed { index, doc ->
//                tabLayout.addTab(tabLayout.newTab().setText(doc.SecNumber), index)
//            }
//
//            // Handle tab selection
//            tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
//                override fun onTabSelected(tab: TabLayout.Tab?) {
//                    tab?.let {
//                        val index = it.position
//                        selectedID = documentArrayList2.getOrNull(index)?.ID_Security
//                        Log.e("SelectedTab", "ID_Security: $selectedID")
//                        viewPager.setCurrentItem(index, true)
//                        Log.e("SelectedTab", "index....: $index")
//
//                    }
//                }
//
//                override fun onTabUnselected(tab: TabLayout.Tab?) {}
//                override fun onTabReselected(tab: TabLayout.Tab?) {}
//            })
//
//            // Sync ViewPager with TabLayout
//            viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
//                override fun onPageSelected(position: Int) {
//                    super.onPageSelected(position)
//                    tabLayout.getTabAt(position)?.select()
//                }
//            })
//
//        } catch (e: Exception) {
//            Log.e(TAG, "Exception in addTab: ${e.localizedMessage}", e)
//        }
//    }


    private fun addTab(documentArrayList2: ArrayList<DocumentModel>) {
        try {
            Log.e(TAG, "Entering addTab function. List size: ${documentArrayList2.size}")

            var selectedID: String? = ""

            // Inflate the popup layout
            val layoutInflater = LayoutInflater.from(this)
            val layout = layoutInflater.inflate(R.layout.loc_popup, null)

            tabLayout = layout.findViewById(R.id.tabLayout)
            viewPager = layout.findViewById(R.id.viewPager)

            // Enable scrolling in TabLayout
            tabLayout.tabMode = TabLayout.MODE_SCROLLABLE

            tabLayout.removeAllTabs()

            val alertDialog = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
                .setView(layout)
                .create()

            layout.findViewById<LinearLayout>(R.id.llWhatsup).setOnClickListener {
                alertDialog.dismiss()
                Submode = "3"
                imageIntent("1", selectedID,Submode)
                Log.e("SelectedTab", "ID_Security121: $selectedID")
            }
            layout.findViewById<LinearLayout>(R.id.llEmail).setOnClickListener {
                alertDialog.dismiss()
                Submode = "4"
                imageIntent("2", selectedID,Submode)
                Log.e("SelectedTab", "ID_Security122: $selectedID")
            }
            layout.findViewById<LinearLayout>(R.id.llTextMsg).setOnClickListener {
                alertDialog.dismiss()
                if (selectedID.equals("0")){
                    locIntent("",selectedID)
                    Log.e("SelectedTab", "ID_Security123: $selectedID")
                }else{
                    locIntent("5",selectedID)
                    Log.e("SelectedTab", "ID_Security123: $selectedID")
                }

            }

            alertDialog.show()

            // Add tabs dynamically based on documentList
            documentArrayList2.forEachIndexed { index, doc ->
                tabLayout.addTab(tabLayout.newTab().setText(doc.SecNumber), index)
            }

            // **Set default selection to index 2**
            if (documentArrayList2.size > 0) {
                tabLayout.getTabAt(0)?.select()  // Select the third tab
                viewPager.setCurrentItem(0, false)  // Set ViewPager to the third item
                selectedID = documentArrayList2[0].ID_Security  // Store selected ID
                Log.e("SelectedTab", "Default selected tab: ID_Security = $selectedID")
            }

            // Handle tab selection
            tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
                override fun onTabSelected(tab: TabLayout.Tab?) {
                    tab?.let {
                        val index = it.position
                        selectedID = documentArrayList2.getOrNull(index)?.ID_Security
                        Log.e("SelectedTab", "ID_Security: $selectedID")
                        viewPager.setCurrentItem(index, true)
                    }
                }

                override fun onTabUnselected(tab: TabLayout.Tab?) {}
                override fun onTabReselected(tab: TabLayout.Tab?) {}
            })

            // Sync ViewPager with TabLayout
            viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    super.onPageSelected(position)
                    tabLayout.getTabAt(position)?.select()
                }
            })

        } catch (e: Exception) {
            Log.e(TAG, "Exception in addTab: ${e.localizedMessage}", e)
        }
    }


    @SuppressLint("MissingInflatedId")
    private fun StatementPopup() {
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.statement_popup, null)
            builder.setCancelable(false)
            rad_current_month = layout.findViewById<RadioButton>(R.id.rad_current_month)
            rad_last_month = layout.findViewById<RadioButton>(R.id.rad_last_month)
            rad_last_3_month = layout.findViewById<RadioButton>(R.id.rad_last_3_month)
            rad_last_6_month = layout.findViewById<RadioButton>(R.id.rad_last_6_month)
            rad_last_12_month = layout.findViewById<RadioButton>(R.id.rad_last_12_month)
            rad_full_loan = layout.findViewById<RadioButton>(R.id.rad_full_loan)

            edt_fromDate = layout.findViewById<EditText>(R.id.edt_fromDate)
            edt_toDate = layout.findViewById<EditText>(R.id.edt_toDate)

            ll_cancel = layout.findViewById<LinearLayout>(R.id.ll_cancel)
            ll_download = layout.findViewById<LinearLayout>(R.id.ll_download)
            ll_view = layout.findViewById<LinearLayout>(R.id.ll_view)

            rad_current_month!!.setOnClickListener(this)
            rad_last_month!!.setOnClickListener(this)
            rad_last_3_month!!.setOnClickListener(this)
            rad_last_6_month!!.setOnClickListener(this)
            rad_last_12_month!!.setOnClickListener(this)
            rad_full_loan!!.setOnClickListener(this)

            edt_fromDate!!.setOnClickListener(this)
            edt_toDate!!.setOnClickListener(this)

            if (SubModule.equals("PDDD")) {
                ll_download!!.visibility = View.GONE
            } else {
                ll_download!!.visibility = View.VISIBLE

            }

            builder.setView(layout)
            val alertDialog = builder.create()
            ll_cancel!!.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View?) {
                    alertDialog.dismiss()

                }
            })
            ll_download!!.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View?) {
                    docType = "1"
                    Log.e(TAG, "SubModule  811   " + SubModule)
                    Log.e(TAG, "accno      811   " + accno)
                    validation1(alertDialog)

                }


            })
            ll_view!!.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View?) {
                    docType = "2"
                    Log.e(TAG, "SubModule  811   " + SubModule)
                    Log.e(TAG, "accno      811   " + accno)
                    if (rad_full_loan!!.isChecked) {
                        Toast.makeText(
                            this@LoanDetailsActivity,
                            "View is not available",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        validation1(alertDialog)
                    }

                }
            })
//            llTextMsg.setOnClickListener(object : View.OnClickListener{
//                override fun onClick(v: View?) {
//                    alertDialog.dismiss()
//                    locIntent()
//                }})
            alertDialog.show()

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    private fun DueDetails(date: JSONArray, accno: String, dat: String, typ: String) {
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.duedate_popup, null)
            builder.setCancelable(false)
            txtv_cusid = layout.findViewById<TextView>(R.id.txtv_cusid)
            txtv_submodle = layout.findViewById<TextView>(R.id.txtv_submodle)

            txtv_cusid!!.setText(accno)
            txtv_submodle!!.setText(typ)

            txtv_slctperd = layout.findViewById<TextView>(R.id.txtv_slctperd)
            tv_dueamount = layout.findViewById<TextView>(R.id.tv_dueamount)
            r1 = layout.findViewById<TextView>(R.id.rad_last_month)


            val df = SimpleDateFormat("yyyy-MM-dd")
            Log.e(TAG, "date  1053    " + dat)

            val dates: Date = df.parse(dat)
            Log.i("Dates", dates.toString())
            val outputFormatter: DateFormat = SimpleDateFormat("dd-MM-yyyy")
            val output = outputFormatter.format(dates)
            txtv_slctperd!!.setText("Due Details as on " + output)
            r2 = layout.findViewById<TextView>(R.id.rad_last_6_month)
            ll_share = layout.findViewById<LinearLayout>(R.id.ll_share)
            val lnr_success = layout.findViewById(R.id.lnr_success) as LinearLayout
            ll_cancel = layout.findViewById<LinearLayout>(R.id.ll_cancel)
            rv_split_details = layout.findViewById(R.id.rv_split_details)
            rv_split_details!!.visibility = View.VISIBLE


            val lLayout = GridLayoutManager(this@LoanDetailsActivity, 1)
            rv_split_details!!.layoutManager = lLayout
            rv_split_details!!.setHasFixedSize(true)
            val adapter = DueListAdapter(this@LoanDetailsActivity, date, dat)
            rv_split_details!!.adapter = adapter
            builder.setView(layout)
            val alertDialog = builder.create()

            ll_cancel!!.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View?) {
                    alertDialog.dismiss()

                }
            })


            ll_share!!.setOnClickListener {
                Config.disableClick(it)

                val bitmap = Bitmap.createBitmap(
                    lnr_success.width,
                    lnr_success.height,
                    Bitmap.Config.ARGB_8888
                )
                val canvas = Canvas(bitmap)
                canvas.drawColor(Color.WHITE)
                lnr_success.draw(canvas)

                try {
                    val file = saveBitmap(
                        bitmap,
                        "Deposit_${System.currentTimeMillis()}.png"
                    )

                    file?.let {
                        val contentUri: Uri = FileProvider.getUriForFile(
                            this@LoanDetailsActivity,
                            "$packageName.provider",
                            it
                        )

                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "image/png"
                            putExtra(Intent.EXTRA_STREAM, contentUri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }

                        if (shareIntent.resolveActivity(packageManager) != null) {
                            alertDialog.dismiss()
                            startActivity(Intent.createChooser(shareIntent, "Share File"))
                        } else {

                            Log.e("ShareError", "No app available to share image ")
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Log.e("ShareError", "Error: ${e.message}")
                }
            }
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun saveBitmap(bitmap: Bitmap, fileName: String): File? {
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val scoreDir = File(downloadsDir, "Score Connect")

        if (!scoreDir.exists()) {
            scoreDir.mkdirs()
        }

        val file = File(scoreDir, fileName)

        return try {
            val outputStream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
            outputStream.flush()
            outputStream.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }


    /*    private fun saveBitmap(bm: Bitmap, fileName: String): File? {

            //deprecated issue solved -changes in manifest(legacy)
            val docsFolder =
                File(Environment.getExternalStorageDirectory().toString() + "/Download" + "/")

            Log.e("photoURI", "StatementDownloadViewActivity   5682   ")
            if (!docsFolder.exists()) {
                // isPresent = docsFolder.mkdir();
                docsFolder.mkdir()
                Log.e("photoURI", "StatementDownloadViewActivity   5683   ")
            }
            val file = File(docsFolder, fileName)
            Log.i("Filess", file.toString())
            if (file.exists()) {
                file.delete()
            }
            try {
                val fOut = FileOutputStream(file)
                bm.setHasAlpha(true)
                bm.compress(Bitmap.CompressFormat.PNG, 100, fOut)
                fOut.flush()
                fOut.close()
            } catch (e: java.lang.Exception) {
                e.printStackTrace()
            }
            return file
        }*/

    private fun fromDatePicker() {
        val c = Calendar.getInstance()
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)

        val dpd = DatePickerDialog(
            this,
            DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                // Display Selected date in TextView
                val mnt = monthOfYear + 1
                edt_fromDate!!.setText("" + dayOfMonth + "-" + mnt + "-" + year)
                FromDate = year.toString() + "-" + mnt.toString() + "-" + dayOfMonth.toString()
            },
            year,
            month,
            day
        )
        dpd.show()
    }

    private fun toDatePicker() {
        val c = Calendar.getInstance()
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)

        val dpd = DatePickerDialog(
            this,
            DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                // Display Selected date in TextView
                val mnt = monthOfYear + 1
                edt_toDate!!.setText("" + dayOfMonth + "-" + mnt + "-" + year)
                ToDate = year.toString() + "-" + mnt.toString() + "-" + dayOfMonth.toString()
            },
            year,
            month,
            day
        )
        dpd.show()
    }

    private fun validation1(alertDialog : AlertDialog) {
        if (rad_current_month!!.isChecked || rad_last_month!!.isChecked || rad_last_3_month!!.isChecked || rad_last_6_month!!.isChecked || rad_last_12_month!!.isChecked || rad_full_loan!!.isChecked) {
            if (rad_full_loan!!.isChecked) {
                validation2(alertDialog)
            } else {
                validation(alertDialog)
            }
        } else if (edt_fromDate!!.text.toString().equals("")) {

            Toast.makeText(applicationContext, "Select From Date", Toast.LENGTH_SHORT).show()

            // CustomBottomSheeet.Show(this@StatementActivity,"Select From Date","0")
        } else if (edt_toDate!!.text.toString().equals("")) {

            Toast.makeText(applicationContext, "Select To Date", Toast.LENGTH_SHORT).show()

        } else {
            if (rad_full_loan!!.isChecked) {
                validation2(alertDialog)
            } else {
                validation(alertDialog)
            }
        }
    }

    private fun validation(alertDialog : AlertDialog) {

        var FromNo = accno

        val sdf = SimpleDateFormat("yyyy-MM-dd")

        if (FromNo.equals("")) {
            Toast.makeText(applicationContext, "Select Account", Toast.LENGTH_SHORT).show()

        } else if (FromDate.equals("") || ToDate.equals("")) {
            Toast.makeText(applicationContext, "Select a Period OR Date", Toast.LENGTH_SHORT).show()

        } else if (sdf.parse(FromDate).after(sdf.parse(ToDate))) {
            Toast.makeText(applicationContext, "Check Date", Toast.LENGTH_SHORT).show()

        }
//        else if(sdf.parse(FromDate).equals(sdf.parse(ToDate)))
//        {
//            Toast.makeText(applicationContext, "Check Dates", Toast.LENGTH_SHORT).show()
//        }
        else {
            Log.e(
                TAG, "VALIDATION   405"
                        + "\n" + "SubModule   " + SubModule
                        + "\n" + "FromNo   " + accno
                        + "\n" + "FromDate   " + FromDate
                        + "\n" + "ToDate   " + ToDate
            )
            //  alertDialog!!.dismiss()
            Log.e(
                TAG, "VALIDATION   405"
                        + "\n" + "SubModule   " + SubModule
                        + "\n" + "FromNo   " + accno
                        + "\n" + "FromDate   " + FromDate
                        + "\n" + "ToDate   " + ToDate
            )
            alertDialog.dismiss()

            if (docType.equals("1")) {


                // download
                if (checkExternalStoragePermission(this@LoanDetailsActivity)) {
                    DownloadStatementUrl(SubModule, accno, FromDate, ToDate)
                }
            }

            if (docType.equals("2")) {
                // View
                val i = Intent(this@LoanDetailsActivity, StatementViewActivity::class.java)
                i.putExtra("SubModule", SubModule)
                i.putExtra("accno", accno)
                i.putExtra("FromDate", FromDate)
                i.putExtra("ToDate", ToDate)
                startActivity(i)
            }

            //  getStatementOfAccountDocs(FromNo)

        }
    }

    private fun validation2(alertDialog : AlertDialog) {

        var FromNo = accno

        val sdf = SimpleDateFormat("yyyy-MM-dd")

        if (FromNo.equals("")) {
            Toast.makeText(applicationContext, "Select Account", Toast.LENGTH_SHORT).show()

        } else {
            Log.e(
                TAG, "VALIDATION   405"
                        + "\n" + "SubModule   " + SubModule
                        + "\n" + "FromNo   " + accno
                        + "\n" + "FromDate   " + FromDate
                        + "\n" + "ToDate   " + ToDate
            )
              alertDialog!!.dismiss()
            Log.e(
                TAG, "VALIDATION   405"
                        + "\n" + "SubModule   " + SubModule
                        + "\n" + "FromNo   " + accno
                        + "\n" + "FromDate   " + FromDate
                        + "\n" + "ToDate   " + ToDate
            )

            if (docType.equals("1")) {
                // download
                if (checkExternalStoragePermission(this@LoanDetailsActivity)) {
                    DownloadStatementUrl(SubModule, accno, FromDate, ToDate)
                }
            }

            if (docType.equals("2")) {
                // View
                val i = Intent(this@LoanDetailsActivity, StatementViewActivity::class.java)
                i.putExtra("SubModule", SubModule)
                i.putExtra("accno", accno)
                i.putExtra("FromDate", FromDate)
                i.putExtra("ToDate", ToDate)
                startActivity(i)
            }

            //  getStatementOfAccountDocs(FromNo)

        }
    }

    private fun locIntent(reqmode: String,selectedID: String?) {

        val intent = Intent(this, MapsActivity::class.java)
        intent.putExtra("lat", lat)
        intent.putExtra("long", long)
        intent.putExtra("ID_Customer", ID_Customer)
        intent.putExtra("reqmode", reqmode)
        intent.putExtra("selectedID", selectedID)
        startActivity(intent)
    }

    private fun imageIntent(reqmode: String, selectedID: String?,Submode: String) {

        val intent = Intent(this, LandmarkImageActivity::class.java)
        intent.putExtra("ReqMode", reqmode)
        intent.putExtra("selectedID", selectedID)
        intent.putExtra("Submode", Submode)
        intent.putExtra("ID_Customer", ID_Customer)
        intent.putExtra("personalJobjArrayList", personalJobjArrayList.toString())
        startActivity(intent)
    }

    private fun getPersonalDetail() {
        llLastTransDetail!!.visibility = View.GONE
        cardLastTransDetail!!.visibility = View.GONE
        when (ConnectivityUtils.isConnected(this)) {
            true -> {
                val CommonAPIpref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                val CommonAPIURLpref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                val CommonCodepref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)
                progressDialog = ProgressDialog(this@LoanDetailsActivity, R.style.Progress)
                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialog!!.setCancelable(false)
                progressDialog!!.setIndeterminate(true)
                progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                progressDialog!!.show()
                try {
                    val client = OkHttpClient.Builder()
                        .sslSocketFactory(getSSLSocketFactory())
                        .hostnameVerifier(getHostnameVerifier())
                        .build()
                    val gson = GsonBuilder()
                        .setLenient()
                        .create()
                    val retrofit = Retrofit.Builder()
                        .baseUrl(Config.BASE_URL)
                        .addConverterFactory(ScalarsConverterFactory.create())
                        .addConverterFactory(GsonConverterFactory.create(gson))
                        .client(client)
                        .build()
                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1: String = ""
                    try {
                        val todayDate = Calendar.getInstance().getTime()
                        val formatter = SimpleDateFormat("yyyy-MM-dd")
                        val TokenSP = applicationContext.getSharedPreferences(
                            Config.SHARED_PREF3,
                            0
                        )
                        token1 = TokenSP.getString("Token", null)!!
                        val sharedPref: SharedPreferences = getSharedPreferences(
                            Config.SHARED_PREF1,
                            0
                        )
                        requestObject1.put(
                            "FK_OdMonUsers", sharedPref.getString(
                                "FK_OdMonUsers",
                                null
                            )
                        )
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("SubModule", SubModule)
                        requestObject1.put("FK_Account", FK_Account)
                        requestObject1.put("FK_customer", ID_Customer)
                        requestObject1.put("Todate", formatter.format(todayDate))
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("ReqTypeMode", "1")
                        //  requestObject1.put("LoanNumber", LoanNumber)

                        Log.e(TAG, "requestObject loanindividual0000   " + requestObject1)
                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(
                            findViewById(R.id.rl_main),
                            " Some technical issues.",
                            Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }
                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getOdMonLoanIndividualDetails("perfect_url", token1, body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(
                            call: retrofit2.Call<String>,
                            response: Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                Log.e(TAG, "HHHHHHHH   " + response.body())
                                val jObject = JSONObject(response.body())
                                val jobjt = jObject.getJSONObject("OdMonLoanDetailsinfo")
                                if (jObject.getString("StatusCode") == "0") {

                                    tvheading.visibility = View.VISIBLE
                                    val dateFormat = SimpleDateFormat("dd MMM yyyy")

                                    tvheading.text = "* Data showing as on " + dateFormat.format(
                                        Date()
                                    )

                                    personalJobjArrayList = jobjt.getJSONArray("personalDetailsList")

                                    lat = personalJobjArrayList.getJSONObject(0).getString("LocationLatitude")
                                    long = personalJobjArrayList.getJSONObject(0).getString("LocationLongitude")

                                    /*   if(!lat.equals("") && !long.equals(""))
                                    {
                                        tvLoc.visibility = View.VISIBLE
                                    }else{
                                        tvLoc.visibility = View.GONE
                                    }*/



                                    Custname = personalJobjArrayList.getJSONObject(0).getString("CusName")
                                    CusNumber = personalJobjArrayList.getJSONObject(0).getString("CusNumber")

                                    address = personalJobjArrayList.getJSONObject(0).getString("ParentName")
                                    cusAddress1 = personalJobjArrayList.getJSONObject(0).getString("CusAddress1")
                                    Place = personalJobjArrayList.getJSONObject(0).getString("Place")
                                    Post = personalJobjArrayList.getJSONObject(0).getString("Post")
                                    District = personalJobjArrayList.getJSONObject(0).getString("District")
                                    CusMobile = personalJobjArrayList.getJSONObject(0).getString("CusMobile")
                                    Email = personalJobjArrayList.getJSONObject(0).getString("Email")
                                    ShaNumber = personalJobjArrayList.getJSONObject(0).getString("ShaNumber")

                                    txtv_custno!!.text = CusNumber



                                    tv_name.text = personalJobjArrayList.getJSONObject(0).getString("CusName")
                                    tv_number.text = "Member No : " + personalJobjArrayList.getJSONObject(0).getString("ShaNumber")
                                    tv_address.text = personalJobjArrayList.getJSONObject(0).getString("ParentName")
                                    tv_CusAddress1.text = personalJobjArrayList.getJSONObject(0).getString("CusAddress1") + ", " + personalJobjArrayList.getJSONObject(0).getString("Place")
                                    tv_Post.text = personalJobjArrayList.getJSONObject(0).getString("Post") + ", " + personalJobjArrayList.getJSONObject(0).getString("District")
                                    if (!personalJobjArrayList.getJSONObject(0).getString("CusMobile").isEmpty()) {
                                        //  tv_mob_no.text = "Mobile No : " + "8075283549"
                                        tv_mob_no.text = "Mobile No : " + personalJobjArrayList.getJSONObject(0).getString("CusMobile")
                                        mobileno = personalJobjArrayList.getJSONObject(0).getString("CusMobile")
                                        // mobileno = "8075283549"
                                        //  mobileno = "7034992220"
                                    }
                                    if (!personalJobjArrayList.getJSONObject(0).getString("Email").isEmpty()) {
                                        tv_Email.text = "Email Id : " + personalJobjArrayList.getJSONObject(0).getString("Email")
                                        emailid = personalJobjArrayList.getJSONObject(0).getString("Email")
                                    }

                                    val CusImage = personalJobjArrayList.getJSONObject(0).getString("CusImage")

                                    Log.e(TAG, "     1511      " + personalJobjArrayList.getJSONObject(0).getString("CusImage").length)

                                    Log.i("Image", CusImage)
                                    if (!CusImage!!.isEmpty()) {
                                        try {
                                            val decodedString = Base64.decode(
                                                CusImage,
                                                Base64.DEFAULT
                                            )
                                            ByteArrayToBitmap(decodedString)
                                            val decodedByte = BitmapFactory.decodeByteArray(
                                                decodedString,
                                                0,
                                                decodedString.size
                                            )
                                            val stream = ByteArrayOutputStream()
                                            decodedByte.compress(
                                                Bitmap.CompressFormat.PNG,
                                                100,
                                                stream
                                            )
                                            Glide.with(this@LoanDetailsActivity)
                                                .load(stream.toByteArray()).placeholder(
                                                    R.drawable.person
                                                ).error(R.drawable.person).circleCrop().into(personal_img)
                                        } catch (e: Exception) {
                                            e.printStackTrace()
                                        }
                                    }

                                    val loanDueJobjArrayList = jobjt.getJSONArray("LoanDetailsList")

                                    if (SubModule.equals("ODGD")) {
                                        tvSanction.setText("Sala Amount")
                                        tvbalance.setText("Installment Amount")
                                        tvIntrest.setText("Fine")
                                        tvdueamt.setText("Bonus Amount")
                                        tvPenal.setText("Forfeit")
                                        llIntPeriod.visibility = View.GONE
                                        llROI.visibility = View.GONE
                                    } else if (SubModule.equals("PDDD")) {
                                        llIntPeriod.visibility = View.GONE
                                        llROI.visibility = View.GONE
                                    } else {
                                        tvSanction.setText("Sanction Amount")
                                        tvbalance.setText("Principal Balance")
                                        tvIntrest.setText("Interest")
                                        tvdueamt.setText("Principal Due")
                                        tvPenal.setText("Penal Interest")
                                        llIntPeriod.visibility = View.VISIBLE
                                        llROI.visibility = View.VISIBLE
                                    }

                                    var EnableAccountShare = loanDueJobjArrayList.getJSONObject(0)
                                        .getString("EnableAccountShare")


                                    if (EnableAccountShare.equals("true")) {
                                        card_acountshare!!.visibility = View.VISIBLE
                                    } else {
                                        card_acountshare!!.visibility = View.GONE
                                    }

                                    tv_branch.text =
                                        loanDueJobjArrayList.getJSONObject(0).getString(
                                            "BraName"
                                        )
                                    tv_acc_type.text =
                                        loanDueJobjArrayList.getJSONObject(0).getString(
                                            "TypeName"
                                        )
                                    tv_acc_no.text =
                                        loanDueJobjArrayList.getJSONObject(0).getString(
                                            "AccountNo"
                                        )
//                                    AccountNo = loanDueJobjArrayList.getJSONObject(0).getString("AccountNo")

                                    tv_start_date.text =
                                        loanDueJobjArrayList.getJSONObject(0).getString(
                                            "StartDate"
                                        )
                                    tv_due_date.text =
                                        loanDueJobjArrayList.getJSONObject(0).getString(
                                            "DueDate"
                                        )
                                    DueDate = loanDueJobjArrayList.getJSONObject(0).getString("DueDate")

                                    val periodtype =
                                        loanDueJobjArrayList.getJSONObject(0).getString(
                                            "PeriodType"
                                        )
                                    Log.i(
                                        "Peroid", "" + loanDueJobjArrayList.getJSONObject(0).getInt(
                                            "Period"
                                        ) + periodtype
                                    )
                                    tv_Period.text =
                                        "" + loanDueJobjArrayList.getJSONObject(0).getInt(
                                            "Period"
                                        ) + periodtype
                                    //    tv_sanc_amount.text = "₹ "+loanDueJobjArrayList.getJSONObject(0).getString("SanctionAmount")

                                    val SanctionAmount =
                                        loanDueJobjArrayList.getJSONObject(0).getString(
                                            "SanctionAmount"
                                        )
                                    val pSanctionAmount = SanctionAmount.indexOf('.')
                                    if (pSanctionAmount >= 0) {
                                        val left = SanctionAmount.substring(0, pSanctionAmount)
                                        val right = SanctionAmount.substring(pSanctionAmount + 1)
                                        if (right.equals("0")) {
                                            tv_sanc_amount.text = "₹ " + commSeperator(left)
                                        } else {
                                            tv_sanc_amount.text =
                                                "₹ " + commSeperator(left) + "." + right
                                        }
                                    }
                                    //  tv_paid_amount.text = "₹ "+loanDueJobjArrayList.getJSONObject(0).getString("PaidAmount")
                                    val PaidAmounts =
                                        loanDueJobjArrayList.getJSONObject(0).getString(
                                            "PaidAmount"
                                        )
                                    val pPaidAmount = PaidAmounts.indexOf('.')
                                    if (pPaidAmount >= 0) {
                                        val left = PaidAmounts.substring(0, pPaidAmount)
                                        val right = PaidAmounts.substring(pPaidAmount + 1)
                                        if (right.equals("0")) {
                                            tv_paid_amount.text = "₹ " + commSeperator(left)
                                        } else {
                                            tv_paid_amount.text =
                                                "₹ " + commSeperator(left) + "." + right
                                        }
                                    }

                                    tv_insta_amount.text =
                                        "₹ " + loanDueJobjArrayList.getJSONObject(
                                            0
                                        ).getString("InstallmentAmount")
                                    tv_insta_period.text =
                                        "" + loanDueJobjArrayList.getJSONObject(0).getInt(
                                            "InstallmentPeriod"
                                        )
                                    tv_loan_roi.text =
                                        loanDueJobjArrayList.getJSONObject(0).getString(
                                            "LoanRoi"
                                        ) + " %"
                                    tv_lasttransdate.text =
                                        loanDueJobjArrayList.getJSONObject(0).getString(
                                            "LastTransactionDate"
                                        )
                                    tv_lasttransamt.text =
                                        "₹ " + loanDueJobjArrayList.getJSONObject(
                                            0
                                        ).getString("LastTransactionAmount")

                                    if (!loanDueJobjArrayList.getJSONObject(0)
                                            .getString("LastTransactionDate").equals("")
                                    ) {

                                        val datte = loanDueJobjArrayList.getJSONObject(0)
                                            .getString("LastTransactionDate")
                                        llLastTransDetail!!.visibility = View.VISIBLE
                                        cardLastTransDetail!!.visibility = View.VISIBLE
                                        tvLastTransDate!!.text =
                                            loanDueJobjArrayList.getJSONObject(0)
                                                .getString("LastTransactionDate")
                                        tvLastTransAmount!!.text =
                                            loanDueJobjArrayList.getJSONObject(0)
                                                .getString("LastTransactionAmount")

                                        blinkLayOut(datte)
                                    }

                                    txtv_noofinst!!.text =
                                        loanDueJobjArrayList.getJSONObject(0).getString(
                                            "Noofinst"
                                        )
                                    tv_balance.text =
                                        "₹ " + loanDueJobjArrayList.getJSONObject(
                                            0
                                        ).getString("Balance")
                                    tv_balance_amount.text =
                                        "₹ " + loanDueJobjArrayList.getJSONObject(
                                            0
                                        ).getString("Balance")
                                    tv_renewelDue.text =
                                        "₹ " + loanDueJobjArrayList.getJSONObject(
                                            0
                                        ).getString("RenewalDue")
                                    tv_due_amount.text =
                                        "₹ " + loanDueJobjArrayList.getJSONObject(0).getString(
                                            "DueAmount"
                                        )

//                                    due_amount = loanDueJobjArrayList.getJSONObject(0).getString("DueAmount")

                                    tv_pending_instalment.text =
                                        "" + loanDueJobjArrayList.getJSONObject(
                                            0
                                        ).getInt("PendingInstalments")
                                    tv_intrest.text =
                                        "₹ " + loanDueJobjArrayList.getJSONObject(0).getString(
                                            "Interest"
                                        )
                                    tv_penal_intrest.text =
                                        "₹ " + loanDueJobjArrayList.getJSONObject(
                                            0
                                        ).getString("PenalInterest")
                                    tv_total_expa.text =
                                        "₹ " + loanDueJobjArrayList.getJSONObject(0).getString(
                                            "TotalExp"
                                        )
                                    tv_tax_amount.text =
                                        "₹ " + loanDueJobjArrayList.getJSONObject(0).getString(
                                            "TaxAmount"
                                        )
                                    tv_court_action.text =
                                        loanDueJobjArrayList.getJSONObject(0).getString(
                                            "CourtExpense"
                                        )
                                    tv_CourtExpenseAmount.text =
                                        loanDueJobjArrayList.getJSONObject(0).getString(
                                            "CourtExpenseAmount"
                                        )
                                    tv_total_due.text =
                                        "₹ " + loanDueJobjArrayList.getJSONObject(0).getString(
                                            "TotalDue"
                                        )
                                    tv_total_overdue.text =
                                        "₹ " + loanDueJobjArrayList.getJSONObject(
                                            0
                                        ).getString("TotalOverdue")

                                    suretyJobjArrayList = jobjt.getJSONArray("securityDetailsList")
                                    SpcialInstructionDetails =
                                        jobjt.getJSONArray("SpcialInstructionDetails")
                                    Log.v(
                                        "dsfdsfdd",
                                        "SpcialInstructionDetails size " + SpcialInstructionDetails.length()
                                    )
                                    if (isSpecialFirst == 0) {
                                        isSpecialFirst = 1
                                        if (SpcialInstructionDetails.length() > 0) {
                                            alertSpeacialInstruction(SpcialInstructionDetails)
                                        }
                                    }
                                    actionSummaryJobjArrayList =
                                        jobjt.getJSONArray("CallSummaryDetailsinfo")
                                    CourtActionJobjArrayList =
                                        jobjt.getJSONArray("CourtActionDetails")
                                    securitypledgeArrayList =
                                        jobjt.getJSONArray("SecuritypledgedDetails")
                                    if (jobjt.getJSONArray("SecuritypledgedDetails") != null && jobjt.getJSONArray(
                                            "SecuritypledgedDetails"
                                        ).length() != 0
                                    ) {

                                        /*if (securitypledgeArrayList.equals("")||securitypledgeArrayList.equals("null")) {*/
                                        if (SubModule.equals("PDDD")) {
                                            llgdsdetls!!.visibility = View.GONE
                                        } else {
                                            llgdsdetls!!.visibility = View.VISIBLE

                                        }
                                        //   tvSurety!!.visibility=View.GONE
                                        //   tvNotices!!.visibility=View.GONE
                                    } else {
                                        // tvSurety!!.visibility=View.VISIBLE
                                        llgdsdetls!!.visibility = View.GONE
                                        //   tvNotices!!.visibility=View.VISIBLE
                                    }


                                } else {
                                    progressDialog!!.dismiss()
                                    llbottom!!.visibility = View.GONE
                                    llmsgcalldetail!!.visibility = View.GONE
                                    btn_more!!.visibility = View.GONE
                                    progressDialog!!.dismiss()

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@LoanDetailsActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                            } catch (e: Exception) {
                                progressDialog!!.dismiss()
                                val mySnackbar = Snackbar.make(
                                    findViewById(R.id.rl_main),
                                    "Some technical issues.", Snackbar.LENGTH_SHORT
                                )
                                mySnackbar.show()
                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            progressDialog!!.dismiss()
                            val mySnackbar = Snackbar.make(
                                findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })
                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(
                        findViewById(R.id.rl_main),
                        " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()
                }
            }

            false -> {
                val mySnackbar = Snackbar.make(
                    findViewById(R.id.rl_main),
                    "No Internet Connection!!",
                    Snackbar.LENGTH_SHORT
                )
                mySnackbar.show()
            }
        }

    }

    private fun blinkLayOut(date: String) {


//        val dateFormat = SimpleDateFormat("dd-MM-yyyy")
//
        //   getCalculatedDate(date, "dd-MM-yyyy", -10)

        val dateFormat = SimpleDateFormat("dd-MM-yyyy")
        val today = Date()
        val cDates: String = dateFormat.format(today)
        val curDates: Date = dateFormat.parse(cDates)


        val bDate: Date = dateFormat.parse(cDates)
        val calendar = Calendar.getInstance()

        calendar.time = bDate
        calendar.add(Calendar.DATE, +1)
        val afterStr = dateFormat!!.format(calendar.time)
        val afterDates: Date = dateFormat.parse(afterStr)

        calendar.time = bDate
        calendar.add(Calendar.DATE, -2)
        val beforeStr = dateFormat!!.format(calendar.time)
        val beforeDates: Date = dateFormat.parse(beforeStr)

        val transDates: Date = dateFormat.parse(date)

        Log.e(TAG, "18331   " + cDates + "       :  " + curDates)
        Log.e(TAG, "18332   " + beforeStr + "    :  " + beforeDates)
        Log.e(TAG, "18333   " + date + "         :  " + transDates)
        Log.e(TAG, "18334   " + afterStr + "         :  " + afterDates)


//        if (da1.equals(da) || da2.before(da)){
//        if (curDates.equals(transDates) || beforeDates.before(transDates)){
        if (afterDates.after(transDates) && beforeDates.before(transDates)) {
            Log.e(TAG, "183211    " + beforeDates + "  :   " + transDates + "  :   " + curDates)

            tvLastTransDateLabel!!.setTextColor(resources.getColor(R.color.red))
            tvLastTransDateDot!!.setTextColor(resources.getColor(R.color.red))
            tvLastTransDate!!.setTextColor(resources.getColor(R.color.red))

            tvLastTransAmountLabel!!.setTextColor(resources.getColor(R.color.red))
            tvLastTransAmountDot!!.setTextColor(resources.getColor(R.color.red))
            tvLastTransAmount!!.setTextColor(resources.getColor(R.color.red))

            drawable.addFrame(ColorDrawable(resources.getColor(R.color.blink_color)), 400)
            drawable.addFrame(ColorDrawable(resources.getColor(R.color.colorWhite)), 400)
            drawable.setOneShot(false)

            llLastTransDetail!!.setBackgroundDrawable(drawable)
            handler.postDelayed(Runnable { drawable.start() }, 500)
        } else {
            Log.e(TAG, "183212    " + beforeDates + "  :   " + transDates + "  :   " + curDates)
        }


    }

    fun getCalculatedDate(date: String?, dateFormat: String?, days: Int): Boolean? {

        try {

            val dateFormat = SimpleDateFormat("dd-MM-yyyy")
            val da1: Date = dateFormat.parse("23-08-2022")
            val da2: Date = dateFormat.parse("21-08-2022")
            val da: Date = dateFormat.parse("22-08-2022")
//            if (curDates.equals(transDates) && beforeDates.before(transDates)){
            if (da1.equals(da) || da2.before(da)) {
                Log.e(TAG, "183751    " + da + "  :   " + da1 + "  :   " + da2)
            } else {
                Log.e(TAG, "183752    " + da + "  :   " + da1 + "  :   " + da2)
            }

//            if (da1.equals(da)){
//                Log.e(TAG,"18371    "+da+"  :   "+da1)
//            }else{
//                Log.e(TAG,"18372    "+da+"  :   "+da1)
//            }
//
//            if (da2.before(da)){
//                Log.e(TAG,"18373    "+da+"  :   "+da2)
//            }else{
//                Log.e(TAG,"18374    "+da+"  :   "+da2)
//            }

            val today = Date()
            val sDate: String = dateFormat.format(today)

            val curDates: Date = dateFormat.parse(sDate)
            val calendar = Calendar.getInstance()
            calendar.time = curDates
            calendar.add(Calendar.DATE, -2)

            val beforeDates = dateFormat!!.format(calendar.time)

            Log.e(TAG, "183753    " + sDate + "  :   " + beforeDates)


        } catch (e: Exception) {
            Log.e(TAG, "1844    " + e.toString())
        }

//        var result = false
//        val cal = Calendar.getInstance()
//        val s = SimpleDateFormat(dateFormat)
//        cal.add(Calendar.DAY_OF_YEAR, days)
//        try {
//            s.format(Date(s.parse(date).time))
//            Log.e(TAG,"1847    "+s.format(Date(s.parse(date).time)))
//        } catch (e: ParseException) {
//            // TODO Auto-generated catch block
//            Log.e("TAG", "Error in Parsing Date : " + e.toString())
//        }
        return null
    }


    private fun dologoutchanges() {


        val loginSP = applicationContext.getSharedPreferences(Config.SHARED_PREF, 0)
        val loginEditer = loginSP.edit()
        loginEditer.putString("loginsession", "No")
        loginEditer.commit()

        val FK_OdMonUsersSP = applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
        val FK_OdMonUsersEditer = FK_OdMonUsersSP.edit()
        FK_OdMonUsersEditer.putString("FK_OdMonUsersEditer", "")
        FK_OdMonUsersEditer.commit()

        val FK_CustomerSP = applicationContext.getSharedPreferences(Config.SHARED_PREF2, 0)
        val FK_CustomerEditer = FK_CustomerSP.edit()
        FK_CustomerEditer.putString("FK_Customer", "")
        FK_CustomerEditer.commit()

        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
        val TokenEditer = TokenSP.edit()
        TokenEditer.putString("Token", "")
        TokenEditer.commit()

        val CustomerNameSP = applicationContext.getSharedPreferences(Config.SHARED_PREF4, 0)
        val CustomerNameEditer = CustomerNameSP.edit()
        CustomerNameEditer.putString("CustomerName", "")
        CustomerNameEditer.commit()

        val ID_AreaSP = applicationContext.getSharedPreferences(Config.SHARED_PREF5, 0)
        val ID_AreaEditer = ID_AreaSP.edit()
        ID_AreaEditer.putString("ID_Area", "")
        ID_AreaEditer.commit()

        val AreaNameSP = applicationContext.getSharedPreferences(Config.SHARED_PREF6, 0)
        val AreaNameEditer = AreaNameSP.edit()
        AreaNameEditer.putString("AreaName", "")
        AreaNameEditer.commit()

        val TypeCodeSP = applicationContext.getSharedPreferences(Config.SHARED_PREF7, 0)
        val TypeCodeEditer = TypeCodeSP.edit()
        TypeCodeEditer.putString("TypeCode", "")
        TypeCodeEditer.commit()

        val TypeNameSP = applicationContext.getSharedPreferences(Config.SHARED_PREF8, 0)
        val TypeNameEditer = TypeNameSP.edit()
        TypeNameEditer.putString("TypeName", "")
        TypeNameEditer.commit()

        val SubModuleSP = applicationContext.getSharedPreferences(Config.SHARED_PREF9, 0)
        val SubModuleEditer = SubModuleSP.edit()
        SubModuleEditer.putString("SubModule", "")
        SubModuleEditer.commit()

        val BranchSP = applicationContext.getSharedPreferences(Config.SHARED_PREF10, 0)
        val BranchEditer = BranchSP.edit()
        BranchEditer.putString("Branch", "")
        BranchEditer.commit()

        val DesignationEditerSP = applicationContext.getSharedPreferences(Config.SHARED_PREF11, 0)
        val DesignationEditer = DesignationEditerSP.edit()
        DesignationEditer.putString("Designation", "")
        DesignationEditer.commit()


        val CusImageSP = applicationContext.getSharedPreferences(Config.SHARED_PREF, 0)
        val CusImageEditer = CusImageSP.edit()
        CusImageEditer.putString("CusImage", "")
        CusImageEditer.commit()

        val MpinSP = applicationContext.getSharedPreferences(Config.SHARED_PREF13, 0)
        val MpinEditer = MpinSP.edit()
        MpinEditer.putString("Mpin", "")
        MpinEditer.commit()

        val FromSP = applicationContext.getSharedPreferences(Config.SHARED_PREF14, 0)
        val FromEditer = FromSP.edit()
        FromEditer.putString("From", "")
        FromEditer.commit()

        val LastSyncSP = applicationContext.getSharedPreferences(Config.SHARED_PREF15, 0)
        val LastSyncEditer = LastSyncSP.edit()
        LastSyncEditer.putString("LastSync", "")
        LastSyncEditer.commit()

        dbHelper = DBHandler(this)
        dbHelper.deleteOfflineData()
        dbHelper.deleteSiteVisitData()
        dbHelper.deleteArchSiteVisitData()
    }

    fun ByteArrayToBitmap(byteArray: ByteArray): Bitmap {
        val arrayInputStream = ByteArrayInputStream(byteArray)
        return BitmapFactory.decodeStream(arrayInputStream)
    }

    private fun getHostnameVerifier(): HostnameVerifier {
        return HostnameVerifier { hostname, session -> true }
    }

    private fun getWrappedTrustManagers(trustManagers: Array<TrustManager>): Array<TrustManager> {
        val originalTrustManager = trustManagers[0] as X509TrustManager
        return arrayOf(object : X509TrustManager {
            override fun getAcceptedIssuers(): Array<X509Certificate> {
                return originalTrustManager.acceptedIssuers
            }

            override fun checkClientTrusted(certs: Array<X509Certificate>?, authType: String) {
                try {
                    if (certs != null && certs.size > 0) {
                        certs[0].checkValidity()
                    } else {
                        originalTrustManager.checkClientTrusted(certs, authType)
                    }
                } catch (e: CertificateException) {
                    Log.w("checkClientTrusted", e.toString())
                }

            }

            override fun checkServerTrusted(certs: Array<X509Certificate>?, authType: String) {
                try {
                    if (certs != null && certs.size > 0) {
                        certs[0].checkValidity()
                    } else {
                        originalTrustManager.checkServerTrusted(certs, authType)
                    }
                } catch (e: CertificateException) {
                    Log.w("checkServerTrusted", e.toString())
                }

            }
        })
    }

    @Throws(
        CertificateException::class, KeyStoreException::class, IOException::class,
        NoSuchAlgorithmException::class, KeyManagementException::class
    )

    private fun getSSLSocketFactory(): SSLSocketFactory {
        val cf = CertificateFactory.getInstance("X.509")
        //  InputStream caInput = getResources().openRawResource(Common.getCertificateAssetName());
        // File path: app\src\main\res\raw\your_cert.cer
        val caInput =
            applicationContext.assets.open(Config.CERT_NAME)
        val ca = cf.generateCertificate(caInput)
        caInput.close()
        val keyStore = KeyStore.getInstance("BKS")
        keyStore.load(null, null)
        keyStore.setCertificateEntry("ca", ca)
        val tmfAlgorithm = TrustManagerFactory.getDefaultAlgorithm()
        val tmf = TrustManagerFactory.getInstance(tmfAlgorithm)
        tmf.init(keyStore)
        val wrappedTrustManagers = getWrappedTrustManagers(tmf.trustManagers)
        val sslContext = SSLContext.getInstance("TLS")
        sslContext.init(null, wrappedTrustManagers, null)
        return sslContext.socketFactory
    }


    private fun sendMessage(Mobile: String, Mailid: String) {
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.msg_popup, null)
            val llWhatsup = layout.findViewById<LinearLayout>(R.id.llWhatsup)
            val llEmail = layout.findViewById<LinearLayout>(R.id.llEmail)
            val llTextMsg = layout.findViewById<LinearLayout>(R.id.llTextMsg)
            builder.setView(layout)
            val alertDialog = builder.create()
            llWhatsup.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View?) {
                    alertDialog.dismiss()
                    whtsuppopup(Mobile)
                }
            })
            llEmail.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View?) {
                    alertDialog.dismiss()
                    if (Mailid.equals("")) {

                        val mAlertDialog = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoanDetailsActivity)
                        mAlertDialog.setMessage("There is no EMail id saved against this surety")
                        mAlertDialog.setNegativeButton("cancel") { dialogInterface: DialogInterface,
                                                                   i: Int ->
                            dialogInterface.dismiss()
                        }
                        mAlertDialog.show()
                    } else {
                        sendEmail(Mailid)
                    }
                }
            })
            llTextMsg.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View?) {
                    alertDialog.dismiss()
                    sendMsg(Mobile)
                }
            })
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    private fun whtsuppopup(Mobile: String) {
        val dialog = SessionDialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.alert_layout)
        val send = dialog.findViewById(R.id.btn_send) as Button
        val etxtmsg = dialog.findViewById(R.id.txtMsg) as EditText

        send.setOnClickListener(View.OnClickListener {
            Config.Utils.hideSoftKeyBoard(this@LoanDetailsActivity, it)
            var msg = etxtmsg.text.toString()
            openWhatsApp(msg, Mobile)
            dialog.dismiss()
        })
        dialog.show()
    }

    private fun openWhatsApp(msg: String, Mobile: String) {
        val pm = packageManager
        try {

            val isWhatsappInstalled = whatsappInstalledOrNot(this)
            if (isWhatsappInstalled) {

                var toNumber = Mobile
                toNumber = toNumber.replace("+", "").replace(" ", "")

                sendData(5, "", "", msg, Mobile)

                val sendIntent = Intent("android.intent.action.MAIN")
                sendIntent.putExtra("jid", "$toNumber@s.whatsapp.net")
                sendIntent.putExtra(Intent.EXTRA_TEXT, msg)
                sendIntent.action = Intent.ACTION_SEND
                sendIntent.setPackage("com.whatsapp")
                sendIntent.type = "text/plain"
                startActivity(sendIntent)

            } else {
                val uri = Uri.parse("market://details?id=com.whatsapp")
                val goToMarket = Intent(Intent.ACTION_VIEW, uri)
                Toast.makeText(
                    this, "WhatsApp not Installed",
                    Toast.LENGTH_SHORT
                ).show()
                startActivity(goToMarket)
            }

        } catch (e: PackageManager.NameNotFoundException) {
            Toast.makeText(this, "WhatsApp not Installed", Toast.LENGTH_SHORT)
                .show()
        }
    }

//    private fun whatsappInstalledOrNot(uri: String): Boolean {
//        val pm = packageManager
//        var app_installed = false
//        try {
//            pm.getPackageInfo(uri, PackageManager.GET_ACTIVITIES)
//            app_installed = true
//        } catch (e: PackageManager.NameNotFoundException) {
//            app_installed = false
//        }
//        return app_installed
//    }

    fun whatsappInstalledOrNot(context: Context): Boolean {
        val packageManager = context.packageManager
        return try {
            packageManager.getPackageInfo("com.whatsapp", PackageManager.GET_ACTIVITIES)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    private fun sendMsg(Mobile: String) {
        val dialog = SessionDialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.alert_layout1)
        val send = dialog.findViewById(R.id.btn_send) as Button
        val Msg = dialog.findViewById(R.id.txtMsg) as EditText
        send.setOnClickListener {
            if (Msg.text.toString().trim().length > 0) {

                Config.Utils.hideSoftKeyBoard(this@LoanDetailsActivity, it)
                sendData(3, "", "", Msg.text.toString(), Mobile)

                dialog.dismiss()
            } else {
                Config.Utils.hideSoftKeyBoard(this@LoanDetailsActivity, it)
                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                    this@LoanDetailsActivity,
                    R.style.MyDialogTheme
                )
                dialogBuilder.setMessage("Please Enter Message to Send.")
                    .setCancelable(false)
                    .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
                        dialog.dismiss()
                    })
                val alert = dialogBuilder.create()
                alert.show()
                val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                pbutton.setTextColor(Color.RED)
            }
        }
        dialog.show()
    }

    private fun sendEmail(Mailid: String) {
        val dialog = SessionDialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.emailalert_layout)
        val send = dialog.findViewById(R.id.btn_send) as Button
        val Msg = dialog.findViewById(R.id.txtMsg) as EditText
        val rbIntimation = dialog.findViewById(R.id.rbIntimation) as RadioButton
        rbIntimation.setOnClickListener {
            subjectStr = "Intimation"
        }
        val rbReminder = dialog.findViewById(R.id.rbReminder) as RadioButton
        rbReminder.setOnClickListener {
            subjectStr = "Reminder"
        }
        val rbOthers = dialog.findViewById(R.id.rbOthers) as RadioButton
        rbOthers.setOnClickListener {
            subjectStr = "Others"
        }

        send.setOnClickListener {
            Config.Utils.hideSoftKeyBoard(this@LoanDetailsActivity, it)
            if (Msg.text.toString().trim().length <= 0) {
                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                    this@LoanDetailsActivity,
                    R.style.MyDialogTheme
                )
                dialogBuilder.setMessage("Please Enter Message to Send.")
                    .setCancelable(false)
                    .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
                        dialog.dismiss()
                    })
                val alert = dialogBuilder.create()
                alert.show()
                val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                pbutton.setTextColor(Color.RED)
            } else {
                sendData(4, Mailid, subjectStr, Msg.text.toString(), "")

                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun sendData(
        Reqmode: Int,
        Mailid: String,
        messagesubdata: String,
        messagedata: String,
        Mobile: String
    ) {
        when (ConnectivityUtils.isConnected(this)) {
            true -> {
                val CommonAPIpref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                val CommonAPIURLpref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                val CommonCodepref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)
                progressDialog = ProgressDialog(this@LoanDetailsActivity, R.style.Progress)
                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialog!!.setCancelable(false)
                progressDialog!!.setIndeterminate(true)
                progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                progressDialog!!.show()
                try {
                    val client = OkHttpClient.Builder()
                        .sslSocketFactory(getSSLSocketFactory())
                        .hostnameVerifier(getHostnameVerifier())
                        .build()
                    val gson = GsonBuilder()
                        .setLenient()
                        .create()
                    val retrofit = Retrofit.Builder()
                        .baseUrl(Config.BASE_URL)
                        .addConverterFactory(ScalarsConverterFactory.create())
                        .addConverterFactory(GsonConverterFactory.create(gson))
                        .client(client)
                        .build()

                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1: String = ""
                    try {
                        var sp1 = applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val TokenSP = applicationContext.getSharedPreferences(
                            Config.SHARED_PREF3,
                            0
                        )
                        token1 = TokenSP.getString("Token", null)!!
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("Reqmode", Reqmode)
                        requestObject1.put("FK_Customer", ID_Customer)
                        requestObject1.put("SubModule", SubModule)
                        requestObject1.put("FK_Account", FK_Account)
                        requestObject1.put("Mailid", Mailid)
                        requestObject1.put("Subject", messagesubdata)
                        requestObject1.put("CustomerMessage", messagedata)
                        requestObject1.put("Mobile", Mobile)
                        requestObject1.put(
                            "FK_OdMonUsers",
                            sp1.getString("FK_OdMonUsers", null)!!.toInt()
                        )
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)


                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(
                            findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }
                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getCustomerSendMessage("perfect_url", token1, body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(
                            call: retrofit2.Call<String>, response:
                            Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                if (Reqmode != 5) {
                                    val jobjt = jObject.getJSONObject("CustomerSendMessage")
                                    if (jObject.getString("StatusCode") == "0") {
                                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                            this@LoanDetailsActivity,
                                            R.style.MyDialogTheme
                                        )
                                        dialogBuilder.setMessage(jobjt.getString("Message"))
                                            .setCancelable(false)
                                            .setPositiveButton(
                                                "OK",
                                                DialogInterface.OnClickListener { dialog, id ->
                                                    dialog.dismiss()
                                                })
                                        val alert = dialogBuilder.create()
                                        alert.show()
                                        val pbutton =
                                            alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                        pbutton.setTextColor(Color.RED)
                                    }
                                    if (jObject.getString("StatusCode") == "1") {
                                        progressDialog!!.dismiss()

                                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                            this@LoanDetailsActivity,
                                            R.style.MyDialogTheme
                                        )
                                        dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                            .setCancelable(false)
                                            .setPositiveButton(
                                                "OK",
                                                DialogInterface.OnClickListener { dialog, id ->
                                                    dialog.dismiss()
                                                    dologoutchanges()
                                                    startActivity(
                                                        Intent(
                                                            this@LoanDetailsActivity,
                                                            SplashActivity::class.java
                                                        )
                                                    )

                                                })
                                        val alert = dialogBuilder.create()
                                        alert.show()
                                        val pbutton =
                                            alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                        pbutton.setTextColor(Color.RED)
                                    } else {
                                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                            this@LoanDetailsActivity,
                                            R.style.MyDialogTheme
                                        )
                                        dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                            .setCancelable(false)
                                            .setPositiveButton(
                                                "OK",
                                                DialogInterface.OnClickListener { dialog, id ->
                                                    dialog.dismiss()
                                                })
                                        val alert = dialogBuilder.create()
                                        alert.show()
                                        val pbutton =
                                            alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                        pbutton.setTextColor(Color.RED)
                                    }
                                }
                            } catch (e: Exception) {
                                progressDialog!!.dismiss()
                                val mySnackbar = Snackbar.make(
                                    findViewById(R.id.rl_main),
                                    " Some technical issues.", Snackbar.LENGTH_SHORT
                                )
                                mySnackbar.show()
                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            progressDialog!!.dismiss()
                            val mySnackbar = Snackbar.make(
                                findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })
                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(
                        findViewById(R.id.rl_main),
                        " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()
                }
            }

            false -> {
                val mySnackbar = Snackbar.make(
                    findViewById(R.id.rl_main),
                    "No Internet Connection!!",
                    Snackbar.LENGTH_SHORT
                )
                mySnackbar.show()
            }
        }
    }

    fun commSeperator(originalString: String?): String {
        var originalString = originalString
        if (originalString == null || originalString.isEmpty())
            return ""
        val longval: Long?
        if (originalString.contains(",")) {
            originalString = originalString.replace(",".toRegex(), "")
        }
        longval = java.lang.Long.parseLong(originalString)

        val formatter = NumberFormat.getInstance(Locale.US) as DecimalFormat
        formatter.applyPattern("#,##,##,##,###")
        return formatter.format(longval)
    }

    override fun onRestart() {
        super.onRestart()
        Log.e(TAG, "onRestart   1302")
        val recCall = this!!.getSharedPreferences(Config.SHARED_PREF24, 0)

        val mode = recCall.getString("callInfod", "")
        if (mode.equals("0")) {
//            finish()
//            onBackPressed()

            getPersonalDetail()
            gettrackerListcount()
        }


    }

    private fun gettrackerListcount() {
        when (ConnectivityUtils.isConnected(this)) {
            true -> {
                try {

                    val CommonAPIpref: SharedPreferences =
                        applicationContext.getApplicationContext()
                            .getSharedPreferences(Config.SHARED_PREF32, 0)
                    val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                    val CommonAPIURLpref: SharedPreferences =
                        applicationContext.getApplicationContext()
                            .getSharedPreferences(Config.SHARED_PREF33, 0)
                    val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                    val CommonCodepref: SharedPreferences =
                        applicationContext.getApplicationContext()
                            .getSharedPreferences(Config.SHARED_PREF30, 0)
                    val commonCode = CommonCodepref.getString("commonappcode", null)
                    val client = OkHttpClient.Builder()
                        .sslSocketFactory(getSSLSocketFactory())
                        .hostnameVerifier(getHostnameVerifier())
                        .build()
                    val gson = GsonBuilder()
                        .setLenient()
                        .create()
                    val retrofit = Retrofit.Builder()
                        .baseUrl(Config.BASE_URL)
                        .addConverterFactory(ScalarsConverterFactory.create())
                        .addConverterFactory(GsonConverterFactory.create(gson))
                        .client(client)
                        .build()

                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1: String = ""
                    try {

                        val tokens = StringTokenizer(accno, "(")
                        val acc1 = tokens.nextToken() // this will contain "Fruit"

                        val FK_OdMonUsers = applicationContext.getSharedPreferences(
                            Config.SHARED_PREF1,
                            0
                        )
                        val Token = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1 = Token.getString("Token", null)!!
                        requestObject1.put("Token", Token.getString("Token", null))
                        requestObject1.put(
                            "FK_OdMonUsers", FK_OdMonUsers.getString(
                                "FK_OdMonUsers",
                                null
                            )
                        )
                        requestObject1.put("SubModule", SubModule)
//                        requestObject1.put("LoanNumber", accno)
                        requestObject1.put("LoanNumber", acc1)
                        requestObject1.put("FK_Customer", ID_Customer)
                        requestObject1.put("DirectLiability", "1")
                        requestObject1.put("Active", "0")
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                        Log.e(TAG, "requestObject1   2361   " + requestObject1)

                    } catch (e: Exception) {

                        // progressDialog!!.dismiss()
                        e.printStackTrace()
                        /*  val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()*/
                    }

                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getLoanHistoryDetails("perfect_url", token1, body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(
                            call: retrofit2.Call<String>, response:
                            Response<String>
                        ) {
                            try {
                                //    progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                Log.i("Response", response.body());
                                val jobjt = jObject.getJSONObject("LoanHistoryDetails")
                                if (jObject.getString("StatusCode") == "0") {
                                    val jarray = jobjt.getJSONArray("LoanHistoryDetailsList")
                                    val count = "" + jarray.length()
                                    tvtrackercount!!.setText("" + jarray.length())

                                } else {
                                    tvtrackercount!!.setText("0")

                                }
                            } catch (e: Exception) {
                                //  progressDialog!!.dismiss()
                                tvtrackercount!!.setText("0")
                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            tvtrackercount!!.setText("0")

                        }
                    })

                } catch (e: Exception) {
                    tvtrackercount!!.setText("0")
                    e.printStackTrace()

                }
            }

            false -> {

            }
        }

    }

    // Fetches the Tracker tab's list of Head Office loan records inline on this page,
    // reusing the same apiService.getLoanHistoryDetails() call and request fields as
    // gettrackerListcount() / LoanHistoryTrackingActivity's getdirectList()/getIndirectList().
    private fun getTrackerList(directLiability: String, active: String) {
        when (ConnectivityUtils.isConnected(this)) {
            true -> {
                try {
                    val CommonAPIpref: SharedPreferences =
                        applicationContext.getApplicationContext()
                            .getSharedPreferences(Config.SHARED_PREF32, 0)
                    val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                    val CommonAPIURLpref: SharedPreferences =
                        applicationContext.getApplicationContext()
                            .getSharedPreferences(Config.SHARED_PREF33, 0)
                    val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                    val CommonCodepref: SharedPreferences =
                        applicationContext.getApplicationContext()
                            .getSharedPreferences(Config.SHARED_PREF30, 0)
                    val commonCode = CommonCodepref.getString("commonappcode", null)
                    val client = OkHttpClient.Builder()
                        .sslSocketFactory(getSSLSocketFactory())
                        .hostnameVerifier(getHostnameVerifier())
                        .build()
                    val gson = GsonBuilder()
                        .setLenient()
                        .create()
                    val retrofit = Retrofit.Builder()
                        .baseUrl(Config.BASE_URL)
                        .addConverterFactory(ScalarsConverterFactory.create())
                        .addConverterFactory(GsonConverterFactory.create(gson))
                        .client(client)
                        .build()

                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1: String = ""
                    try {
                        val tokens = StringTokenizer(accno, "(")
                        val acc1 = tokens.nextToken()

                        val FK_OdMonUsers = applicationContext.getSharedPreferences(
                            Config.SHARED_PREF1,
                            0
                        )
                        val Token = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1 = Token.getString("Token", null)!!
                        requestObject1.put("Token", Token.getString("Token", null))
                        requestObject1.put(
                            "FK_OdMonUsers", FK_OdMonUsers.getString(
                                "FK_OdMonUsers",
                                null
                            )
                        )
                        requestObject1.put("SubModule", SubModule)
                        requestObject1.put("LoanNumber", acc1)
                        requestObject1.put("FK_Customer", ID_Customer)
                        requestObject1.put("DirectLiability", directLiability)
                        requestObject1.put("Active", active)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                        Log.e(TAG, "getTrackerList requestObject1   " + requestObject1)

                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getLoanHistoryDetails("perfect_url", token1, body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(
                            call: retrofit2.Call<String>, response:
                            Response<String>
                        ) {
                            try {
                                val jObject = JSONObject(response.body())
                                val jobjt = jObject.getJSONObject("LoanHistoryDetails")
                                if (jObject.getString("StatusCode") == "0") {
                                    val jarray = jobjt.getJSONArray("LoanHistoryDetailsList")
                                    tvTrackerEmpty.visibility =
                                        if (jarray.length() == 0) View.VISIBLE else View.GONE
                                    // llTrackerList is a plain LinearLayout (not a RecyclerView):
                                    // render() inflates every item directly into it, so the
                                    // page's own ScrollView always sees the true full content
                                    // height - no wrap_content/nested-scroll measurement gap.
                                    TrackerListAdapter(
                                        this@LoanDetailsActivity,
                                        jarray,
                                        com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this@LoanDetailsActivity)
                                    ).render(llTrackerList)
                                } else {
                                    tvTrackerEmpty.visibility = View.VISIBLE
                                    llTrackerList.removeAllViews()
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                                tvTrackerEmpty.visibility = View.VISIBLE
                                llTrackerList.removeAllViews()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            tvTrackerEmpty.visibility = View.VISIBLE
                            llTrackerList.removeAllViews()
                        }
                    })

                } catch (e: Exception) {
                    e.printStackTrace()
                    tvTrackerEmpty.visibility = View.VISIBLE
                }
            }

            false -> {
                val mySnackbar = Snackbar.make(
                    findViewById(R.id.rl_main),
                    "No Internet Connection!!", Snackbar.LENGTH_SHORT
                )
                mySnackbar.show()
            }
        }
    }

    // Fetches the Location tab's landmark photos + real lat/long inline on this page.
    // Reuses the same getDashBoardcustlocationdets (Reqmode 20) call and field names
    // (CuslocLandMark1/2, CuslocLatitude/Longitude) as LocationDetailsSurety.kt.
    private fun getLocationDetails() {
        when (ConnectivityUtils.isConnected(this)) {
            true -> {
                try {
                    val CommonAPIpref = applicationContext.getSharedPreferences(Config.SHARED_PREF32, 0)
                    val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                    val CommonAPIURLpref = applicationContext.getSharedPreferences(Config.SHARED_PREF33, 0)
                    val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                    val CommonCodepref = applicationContext.getSharedPreferences(Config.SHARED_PREF30, 0)
                    val commonCode = CommonCodepref.getString("commonappcode", null)
                    val client = OkHttpClient.Builder()
                        .sslSocketFactory(getSSLSocketFactory())
                        .hostnameVerifier(getHostnameVerifier())
                        .build()
                    val gson = GsonBuilder().setLenient().create()
                    val retrofit = Retrofit.Builder()
                        .baseUrl(Config.BASE_URL)
                        .addConverterFactory(ScalarsConverterFactory.create())
                        .addConverterFactory(GsonConverterFactory.create(gson))
                        .client(client)
                        .build()

                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1: String = ""
                    try {
                        val FK_OdMonUsers = applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val Token = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1 = Token.getString("Token", null)!!
                        requestObject1.put("Token", Token.getString("Token", null))
                        requestObject1.put("FK_OdMonUsers", FK_OdMonUsers.getString("FK_OdMonUsers", null))
                        requestObject1.put("Reqmode", "20")
                        requestObject1.put("FK_Customer", ID_Customer)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getDashBoardcustlocationdets("perfect_url", token1, body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(
                            call: retrofit2.Call<String>, response:
                            Response<String>
                        ) {
                            try {
                                val jObject = JSONObject(response.body())
                                if (jObject.getString("StatusCode") == "0") {
                                    val jobjt = jObject.getJSONObject("CustomerLoactionDets")
                                    tvLocationEmpty.visibility = View.GONE

                                    bindLandmarkImage(jobjt.optString("CuslocLandMark1"), imLandMark1, tvLandMark1Empty)
                                    bindLandmarkImage(jobjt.optString("CuslocLandMark2"), imLandMark2, tvLandMark2Empty)

                                    locationLat = jobjt.optString("CuslocLatitude")
                                    locationLong = jobjt.optString("CuslocLongitude")
                                    setupLocationMapPreview()
                                } else {
                                    tvLocationEmpty.visibility = View.VISIBLE
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                                tvLocationEmpty.visibility = View.VISIBLE
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            tvLocationEmpty.visibility = View.VISIBLE
                        }
                    })

                } catch (e: Exception) {
                    e.printStackTrace()
                    tvLocationEmpty.visibility = View.VISIBLE
                }
            }

            false -> {
                val mySnackbar = Snackbar.make(
                    findViewById(R.id.rl_main),
                    "No Internet Connection!!", Snackbar.LENGTH_SHORT
                )
                mySnackbar.show()
            }
        }
    }

    // Decodes a base64 landmark image (empty/"null" means not captured) into an
    // ImageView. When there's no image data, hides the image and shows the
    // "No Image available" text instead (emptyLabel) rather than a placeholder.
    private fun bindLandmarkImage(base64: String, target: ImageView, emptyLabel: TextView) {
        if (base64.isNotEmpty() && base64 != "null") {
            try {
                val decodedString = Base64.decode(base64, Base64.DEFAULT)
                val decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.size)
                val stream = ByteArrayOutputStream()
                decodedByte.compress(Bitmap.CompressFormat.PNG, 100, stream)
                target.visibility = View.VISIBLE
                emptyLabel.visibility = View.GONE
                Glide.with(this@LoanDetailsActivity)
                    .load(stream.toByteArray())
                    .placeholder(R.drawable.person)
                    .error(R.drawable.person)
                    .into(target)
            } catch (e: Exception) {
                e.printStackTrace()
                target.visibility = View.GONE
                emptyLabel.visibility = View.VISIBLE
            }
        } else {
            target.visibility = View.GONE
            emptyLabel.visibility = View.VISIBLE
        }
    }

    // Non-interactive map "snapshot": gestures disabled so it doesn't fight the page's
    // ScrollView, showing the customer's real location - tap "View full map" for the
    // full interactive MapsActivity.
    private fun setupLocationMapPreview() {
        if (locationLat.isEmpty() || locationLong.isEmpty() ||
            locationLat == "null" || locationLong == "null"
        ) {
            tvMapLocationEmpty.visibility = View.VISIBLE
            btnViewFullMap.visibility = View.GONE
            return
        }
        tvMapLocationEmpty.visibility = View.GONE
        btnViewFullMap.visibility = View.VISIBLE

        try {
            val mapFragment =
                supportFragmentManager.findFragmentById(R.id.mapLocationPreview) as? SupportMapFragment
            mapFragment?.getMapAsync { googleMap ->
                googleMap.uiSettings.setAllGesturesEnabled(false)
                googleMap.clear()

                // Match the map's own visual style to the app's dark/light mode.
                try {
                    val isDark = com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this@LoanDetailsActivity)
                    val styleSuccess = if (isDark) {
                        googleMap.setMapStyle(
                            com.google.android.gms.maps.model.MapStyleOptions.loadRawResourceStyle(
                                this@LoanDetailsActivity, R.raw.map_style_dark
                            )
                        )
                    } else {
                        googleMap.setMapStyle(null)
                    }
                    if (!styleSuccess) {
                        Log.e(TAG, "Map style parsing failed.")
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                if (locationLat.isNotEmpty() && locationLong.isNotEmpty()) {
                    try {
                        val latLng = LatLng(locationLat.toDouble(), locationLong.toDouble())
                        googleMap.addMarker(
                            MarkerOptions().position(latLng)
                                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE))
                        )
                        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 14f))
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun dateSelector() {
        val c = Calendar.getInstance()
        mYear = c.get(Calendar.YEAR)
        mMonth = c.get(Calendar.MONTH)
        mDay = c.get(Calendar.DAY_OF_MONTH)
        val datePickerDialog = DatePickerDialog(
            this@LoanDetailsActivity,
            DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                Config.disableClick1(view)
                var days = dayOfMonth.toString()
                var months = (monthOfYear + 1).toString()
                if (dayOfMonth.toString().length == 1) {
                    days = "0" + dayOfMonth
                }

                if (months.length == 1) {
                    months = "0" + months
                }

                //  date = days + "-" + months + "-" + year
                date = year.toString() + "-" + months + "-" + days

                //  date = dayOfMonth.toString() + "-" + (monthOfYear + 1) + "-" + year
                Log.i("Date", date)
                getDuedetails(date)
                // DueDetails(date)
                /*  tv_custdate.setText(
                        dayOfMonth.toString() + "-" + (monthOfYear + 1) + "-" + year
                )*/

            }, mYear, mMonth, mDay
        )
        datePickerDialog.datePicker.minDate = System.currentTimeMillis() - 1000
        val maxDate = Calendar.getInstance()
        maxDate.set(Calendar.DAY_OF_MONTH, mDay)
        maxDate.set(Calendar.MONTH, mMonth)
        maxDate.set(Calendar.YEAR, mYear)
        datePickerDialog.show()
    }

    private fun getDuedetails(date: String) {
        when (ConnectivityUtils.isConnected(this)) {
            true -> {
                val CommonAPIpref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                val CommonAPIURLpref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                val CommonCodepref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)
                try {
                    // val sdf = SimpleDateFormat("dd-MM-yyyy")
                    // val sdf = SimpleDateFormat("yyyy-MM-dd")
                    val currentDate = sdf.format(Date())

                    val client = OkHttpClient.Builder()
                        .sslSocketFactory(getSSLSocketFactory())
                        .hostnameVerifier(getHostnameVerifier())
                        .build()
                    val gson = GsonBuilder()
                        .setLenient()
                        .create()
                    val retrofit = Retrofit.Builder()
                        .baseUrl(Config.BASE_URL)
                        .addConverterFactory(ScalarsConverterFactory.create())
                        .addConverterFactory(GsonConverterFactory.create(gson))
                        .client(client)
                        .build()

                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1: String = ""
                    try {
                        val FK_OdMonUsers = applicationContext.getSharedPreferences(
                            Config.SHARED_PREF1,
                            0
                        )
                        val Token = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1 = Token.getString("Token", null)!!
                        requestObject1.put("Reqmode", "22")
                        requestObject1.put("Token", Token.getString("Token", null))
                        requestObject1.put(
                            "FK_OdMonUsers", FK_OdMonUsers.getString(
                                "FK_OdMonUsers",
                                null
                            )
                        )
                        requestObject1.put("SubModule", SubModule)
                        requestObject1.put("FromNo", accno)


                        requestObject1.put("FromDate", currentDate)
                        // requestObject1.put("ToDate", date)
                        requestObject1.put("Todate", date)
                        //   requestObject1.put("FK_Account", ID_Customer)
                        requestObject1.put("FK_Account", FK_Account)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                        Log.e("TAG", "requestObject1  Duedet   " + requestObject1)

                    } catch (e: Exception) {

                        // progressDialog!!.dismiss()
                        e.printStackTrace()
                        /*  val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),
                                  " Some technical issues.", Snackbar.LENGTH_SHORT
                          )
                          mySnackbar.show()*/
                    }

                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getduelistAccnts("perfect_url", token1, body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(
                            call: retrofit2.Call<String>, response:
                            Response<String>
                        ) {
                            try {
                                //    progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                Log.i("ResponseDue", response.body())
                                val jobjt = jObject.getJSONObject("GetDueListOfAccountsDets")
                                val jarray: JSONArray = jobjt.getJSONArray("Data")
                                var typ = jobjt.getString("TypeName")
                                Log.i("Type", typ)

                                if (jarray.length() != 0) {
                                    val jsonObject = jarray.getJSONObject(0)
                                    val jsonObjectjarray = jsonObject.getJSONArray("Details")
                                    var dat = date
                                    DueDetails(jsonObjectjarray, accno, dat, typ)

                                }
                            } catch (e: Exception) {
                                //  progressDialog!!.dismiss()

                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {


                        }
                    })

                } catch (e: Exception) {

                    e.printStackTrace()

                }
            }

            false -> {

            }
        }
    }

//    fun checkExternalStoragePermission(activity: Activity?): Boolean {
//        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.JELLY_BEAN) {
//            return true
//        }
//        val readStoragePermissionState =
//            ContextCompat.checkSelfPermission(activity!!, Manifest.permission.READ_EXTERNAL_STORAGE)
//        val writeStoragePermissionState =
//            ContextCompat.checkSelfPermission(activity, Manifest.permission.WRITE_EXTERNAL_STORAGE)
//        val externalStoragePermissionGranted =
//            readStoragePermissionState == PackageManager.PERMISSION_GRANTED &&
//                    writeStoragePermissionState == PackageManager.PERMISSION_GRANTED
//        if (!externalStoragePermissionGranted) {
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//                requestPermissions(PERMISSIONS_EXTERNAL_STORAGE, REQUEST_EXTERNAL_PERMISSION_CODE)
//            }
//        }
//        return externalStoragePermissionGranted
//    }

    fun checkExternalStoragePermission(activity: Activity?): Boolean {
        if (activity == null) return false

        // For Android versions below API 16, permissions are automatically granted.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.JELLY_BEAN) {
            return true
        }

        val externalStoragePermissionGranted: Boolean

        // Handle permissions based on Android version
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // For Android 13+ (API 33), check for specific media permissions
            val readMediaImagesPermission = ContextCompat.checkSelfPermission(
                activity, Manifest.permission.READ_MEDIA_IMAGES
            )
            val readMediaVideoPermission = ContextCompat.checkSelfPermission(
                activity, Manifest.permission.READ_MEDIA_VIDEO
            )
            val readMediaAudioPermission = ContextCompat.checkSelfPermission(
                activity, Manifest.permission.READ_MEDIA_AUDIO
            )

            externalStoragePermissionGranted =
                readMediaImagesPermission == PackageManager.PERMISSION_GRANTED &&
                        readMediaVideoPermission == PackageManager.PERMISSION_GRANTED &&
                        readMediaAudioPermission == PackageManager.PERMISSION_GRANTED

            if (!externalStoragePermissionGranted) {
                ActivityCompat.requestPermissions(
                    activity,
                    arrayOf(
                        Manifest.permission.READ_MEDIA_IMAGES,
                        Manifest.permission.READ_MEDIA_VIDEO,
                        Manifest.permission.READ_MEDIA_AUDIO
                    ),
                    REQUEST_EXTERNAL_PERMISSION_CODE
                )
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // For Android 6 to Android 12 (API 23-32), check READ/WRITE_EXTERNAL_STORAGE
            val readStoragePermissionState = ContextCompat.checkSelfPermission(
                activity, Manifest.permission.READ_EXTERNAL_STORAGE
            )
            val writeStoragePermissionState = ContextCompat.checkSelfPermission(
                activity, Manifest.permission.WRITE_EXTERNAL_STORAGE
            )

            externalStoragePermissionGranted =
                readStoragePermissionState == PackageManager.PERMISSION_GRANTED &&
                        writeStoragePermissionState == PackageManager.PERMISSION_GRANTED

            if (!externalStoragePermissionGranted) {
                ActivityCompat.requestPermissions(
                    activity,
                    arrayOf(
                        Manifest.permission.READ_EXTERNAL_STORAGE,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    ),
                    REQUEST_EXTERNAL_PERMISSION_CODE
                )
            }
        } else {
            // Below Android 6, permissions are automatically granted
            externalStoragePermissionGranted = true
        }

        return externalStoragePermissionGranted
    }


    private fun DownloadStatementUrl(
        SubModule: String,
        accno: String,
        FromDate: String,
        ToDate: String
    ) {
        when (ConnectivityUtils.isConnected(this)) {
            true -> {
                val CommonAPIpref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                val CommonAPIURLpref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                val CommonCodepref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)
                progressDialog = ProgressDialog(this@LoanDetailsActivity, R.style.Progress)
                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialog!!.setCancelable(false)
                progressDialog!!.setIndeterminate(true)
                progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                progressDialog!!.show()
                try {
                    val client = OkHttpClient.Builder()
                        .sslSocketFactory(getSSLSocketFactory())
                        .hostnameVerifier(getHostnameVerifier())
                        .build()
                    val gson = GsonBuilder()
                        .setLenient()
                        .create()
                    val retrofit = Retrofit.Builder()
                        .baseUrl(Config.BASE_URL)
                        .addConverterFactory(ScalarsConverterFactory.create())
                        .addConverterFactory(GsonConverterFactory.create(gson))
                        .client(client)
                        .build()
                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1: String = ""
                    try {

                        val TokenSP = applicationContext.getSharedPreferences(
                            Config.SHARED_PREF3,
                            0
                        )
                        token1 = TokenSP.getString("Token", null)!!
                        val sharedPref: SharedPreferences = getSharedPreferences(
                            Config.SHARED_PREF1,
                            0
                        )

                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put(
                            "FK_OdMonUsers", sharedPref.getString(
                                "FK_OdMonUsers",
                                null
                            )
                        )
                        requestObject1.put("SubModule", this.SubModule)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("FromNo", accno)
                        requestObject1.put("FromDate", FromDate)
                        requestObject1.put("ToDate", ToDate)
                        requestObject1.put("BankHeader", resources.getString(R.string.BankName))


                        Log.e(TAG, "requestObject1 1984     " + requestObject1)
                        Log.e(TAG, "base 1984     " +Config.BASE_URL )

                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(
                            findViewById(R.id.rl_main),
                            " Some technical issues.",
                            Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }
                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getStatementOfAccountReport("perfect_url", token1, body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(
                            call: retrofit2.Call<String>,
                            response: Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                Log.e(TAG, "response  2008   " + response.body())
                                val jObject = JSONObject(response.body())
//                                val jobjt = jObject.getJSONObject("OdMonLoanDetailsinfo")
                                if (jObject.getString("StatusCode") == "0") {

                                    val jsonObj1: JSONObject =
                                        jObject.getJSONObject("StatementOfAccountDet")
                                    Log.i("First ", jsonObj1.toString())
                                    val `object` = JSONObject(jsonObj1.toString())
                                    Log.i("First1 ", `object`.toString())
                                    val filename = `object`.getString("FilePath")
                                    val filename1 = `object`.getString("FileName")


                                    Log.e(TAG, "filename  20081   " + filename)
                                    Log.e(TAG, "filename1  20082   " + filename1)

//                                    val strNew: String? =
//                                            filename.substringAfterLast("ScoreConnectAPI\\")
                                    val strNew1: String? =
                                        filename.substringAfterLast("\\Statement")
//                                    val strNew: String? = filename.substringAfterLast("NBFC\\")
                                    val strNew = "\\Statement" + strNew1
                                    Log.e(TAG, "strNew  20083   " + strNew)

                                    //  val filename2: String = Config.STATEMENT_URL + "" + strNew + "\\"+filename1
                                    val filename2: String = Config.STATEMENT_URL + "" + strNew
                                    Log.e(TAG, "filename2  20084   " + filename2)

                                    downloadFile(filename1, filename2)

                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@LoanDetailsActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage(jObject.getString("EXMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                                dologoutchanges()
                                                startActivity(
                                                    Intent(
                                                        this@LoanDetailsActivity,
                                                        SplashActivity::class.java
                                                    )
                                                )

                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                } else {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@LoanDetailsActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage(jObject.getString("EXMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                            } catch (e: Exception) {
                                progressDialog!!.dismiss()
                                val mySnackbar = Snackbar.make(
                                    findViewById(R.id.rl_main),
                                    "Some technical issues.", Snackbar.LENGTH_SHORT
                                )
                                mySnackbar.show()
                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            progressDialog!!.dismiss()
                            val mySnackbar = Snackbar.make(
                                findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })
                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(
                        findViewById(R.id.rl_main),
                        " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()
                }
            }

            false -> {
                val mySnackbar = Snackbar.make(
                    findViewById(R.id.rl_main),
                    "No Internet Connection!!",
                    Snackbar.LENGTH_SHORT
                )
                mySnackbar.show()
            }
        }

    }


    private fun downloadFile(filename1: String, filename2: String) {

        val progressDown = ProgressDialog(this@LoanDetailsActivity)
        //progressDown.setTitle("Statement")
        progressDown.setMessage("Downloading, please wait..")
        progressDown!!.setCancelable(false)
        progressDown!!.setIndeterminate(true)
        progressDown.show()
        try {

            val client = OkHttpClient.Builder()
                .sslSocketFactory(getSSLSocketFactory())
                .hostnameVerifier(getHostnameVerifier())
                .build()

            //  val downloadManager = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val manager: com.coolerfall.download.DownloadManager? =
                com.coolerfall.download.DownloadManager.Builder().context(
                    this
                )
                    .downloader(OkHttpDownloader.create(client))
                    .threadPoolSize(3)
                    .logger(object : Logger {
                        override fun log(message: String?) {
                            Log.e("TAG", "  675   " + message!!)
                        }
                    })
                    .build()
//        val dir =
//            File(Environment.getExternalStorageDirectory().toString() + "/Download/AldoFiles")
            val appName = getResources().getString(R.string.app_name)

//            val dir =
//                File(Environment.getExternalStorageDirectory().toString() + "/Download" + "/")

            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val dir = File(downloadsDir, appName)
            //  val dir = File(Environment.getExternalStorageDirectory().toString() + "/" + appName)
            if (!dir.exists()) {
                dir.mkdir()
            }
            val destPath = File(dir, filename1)

            Log.e(TAG, "destPath  6752      " + destPath)
            Log.e(TAG, "Download  6753      " + appName)
            val request: DownloadRequest = DownloadRequest.Builder()
//            .url("https://202.164.150.65:14262/NbfcAndroidAPI/Statement/ASD7.pdf")
                .url(filename2)
                .retryTime(5)
                .retryInterval(2, TimeUnit.SECONDS)
                .progressInterval(1, TimeUnit.SECONDS)
                .priority(Priority.HIGH)
                .allowedNetworkTypes(DownloadRequest.NETWORK_ALL)
                .destinationFilePath(destPath.toString())
                .downloadCallback(object : DownloadCallback {
                    override fun onStart(downloadId: Int, totalBytes: Long) {
                        Log.e(TAG, "onStart  6754      " + totalBytes)
//                    pDialog.setMessage("Downloading...!");
//                    pDialog.setCancelable(false);
//                    pDialog.show();
                    }

                    override fun onRetry(downloadId: Int) {
                        Log.e(TAG, "destPath  6755      " + destPath)
//                    pDialog.setMessage("Downloading...!");
//                    pDialog.setCancelable(false);
//                    pDialog.show();
                    }

                    override fun onProgress(downloadId: Int, bytesWritten: Long, totalBytes: Long) {
                        Log.e(TAG, "onProgress  6756      " + bytesWritten + "    " + totalBytes)
                    }

                    override fun onSuccess(downloadId: Int, filePath: String) {
                        Log.e(TAG, "onSuccess  6757      " + filePath)
                        //pDialog.dismiss()
                        //  StatementPopup(filePath,"1")
                        progressDown!!.dismiss()
                        // shareStatement(filePath)

                        downloadLocation(filePath)
                    }

                    override fun onFailure(downloadId: Int, statusCode: Int, errMsg: String) {
                        Log.e(TAG, "onFailure  6758      " + statusCode + "    " + errMsg)
                        //   pDialog.dismiss()
                        //  StatementPopup(errMsg,"0")
                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                            this@LoanDetailsActivity,
                            R.style.MyDialogTheme
                        )
                        dialogBuilder.setMessage("" + errMsg)
                            .setCancelable(false)
                            .setPositiveButton(
                                "OK",
                                DialogInterface.OnClickListener { dialog, id ->
                                    dialog.dismiss()


                                })
                        val alert = dialogBuilder.create()
                        alert.show()
                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                        pbutton.setTextColor(Color.RED)
                        progressDown!!.dismiss()
                    }
                })
                .build()

            val downloadId = manager!!.add(request)

        } catch (e: Exception) {
            progressDown!!.dismiss()
        }


    }

    private fun downloadLocation(filePath: String) {
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            builder.setTitle("Download Successful")
            builder.setMessage(filePath)

            builder.setPositiveButton("View Document") { dialogInterface, _ ->
                dialogInterface.dismiss()

                // Open the downloaded document (assumed PDF)
                try {
                    val file = File(filePath)
                    val uri: Uri = FileProvider.getUriForFile(
                        this,
                        applicationContext.packageName + ".provider", // Ensure this matches your manifest
                        file
                    )

                    val intent = Intent(Intent.ACTION_VIEW)
                    intent.setDataAndType(uri, "application/pdf")
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_GRANT_READ_URI_PERMISSION

                    startActivity(Intent.createChooser(intent, "Open with"))

                } catch (e: Exception) {
                    e.printStackTrace()
                    Log.e("DDDDDDDDDSSSSS ","popoppopoopopp "+e)
                    Toast.makeText(this, "Unable to open document", Toast.LENGTH_SHORT).show()
                }
            }

            builder.setNegativeButton("Cancel") { dialogInterface, _ ->
                dialogInterface.dismiss()
            }

            val alertDialog: AlertDialog = builder.create()
            alertDialog.setCancelable(false)
            alertDialog.show()

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

//    private fun downloadLocation(filePath: String) {
//        try {
////            val dialog1 = SessionDialog(this)
////            dialog1 .requestWindowFeature(Window.FEATURE_NO_TITLE)
////            dialog1 .setCancelable(false)
////            dialog1 .setContentView(R.layout.statement_location)
////            dialog1.setCancelable(false)
////            val btn_Yes = dialog1 .findViewById(R.id.btn_Yes) as Button
////            val tv_location = dialog1 .findViewById(R.id.tv_location) as TextView
////
////            tv_location.text = filePath
////            btn_Yes.setOnClickListener {
////                dialog1.dismiss()
////              //  finish()
////
////            }
////            dialog1.show()
//
//            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
//            //set title for alert dialog
//            builder.setTitle("Download successfully")
//            //set message for alert dialog
//            builder.setMessage("" + filePath)
//            // builder.setIcon(android.R.drawable.ic_dialog_alert)
//
//
//            //performing positive action
//            builder.setPositiveButton("OK") { dialogInterface, which ->
//                //  Toast.makeText(applicationContext,"clicked yes",Toast.LENGTH_LONG).show()
//
//                dialogInterface.dismiss()
//
////                val pdfFile = File(filePath, "")
////                val uri = Uri.fromFile(pdfFile)
////                val intent = Intent(Intent.ACTION_GET_CONTENT)
////              //  val uri = Uri.parse(Environment.getExternalStorageDirectory().path + File.separator + "myFolder" + File.separator)
////               // intent.setDataAndType(uri, "text/csv")
////                intent.putExtra(Intent.EXTRA_STREAM, uri)
////                intent.type = "application/pdf"
////                startActivity(Intent.createChooser(intent, "Open folder"))
//
//            }
//            //performing cancel action
////            builder.setNeutralButton("Cancel"){dialogInterface , which ->
////               // Toast.makeText(applicationContext,"clicked cancel\n operation cancel",Toast.LENGTH_LONG).show()
////
////            }
////            //performing negative action
////            builder.setNegativeButton("No"){dialogInterface, which ->
////                Toast.makeText(applicationContext,"clicked No",Toast.LENGTH_LONG).show()
////            }
////            // Create the AlertDialog
//
//            val alertDialog: AlertDialog = builder.create()
//            // Set other dialog properties
//            alertDialog.setCancelable(false)
//            alertDialog.show()
//
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }

    private fun shareStatement(filePath: String) {

        val builder = StrictMode.VmPolicy.Builder()
        StrictMode.setVmPolicy(builder.build())

//        val sharingIntent = Intent(Intent.ACTION_SEND)
//       // val screenshotUri = Uri.fromFile(filePath)
//        sharingIntent.type = "application/pdf"
//        sharingIntent.putExtra(Intent.EXTRA_STREAM, screenshotUri)
//        startActivity(Intent.createChooser(sharingIntent, "Share via"))


        Log.e(TAG, "filePath   2779   " + filePath)
        val pdfFile = File(filePath, "")
        val uri = Uri.fromFile(pdfFile)
        if (pdfFile.exists()) {
            //Do something
            Log.e(TAG, "pdfFile   27791   " + pdfFile)
            Log.e(TAG, "uri   277912   " + uri)
        }


//        val shareIntent = Intent()
//        shareIntent.action = Intent.ACTION_SEND
//        shareIntent.type = "application/pdf"
//        shareIntent.putExtra(Intent.EXTRA_STREAM, uri)
//        startActivity(Intent.createChooser(shareIntent, "Share via"))
//        //startActivity(shareIntent);


//        try {
//            val shareIntent = Intent()
//            shareIntent.action = Intent.ACTION_VIEW
//            shareIntent.type = "application/pdf"
//            shareIntent.putExtra(Intent.EXTRA_STREAM, uri)
//            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//            shareIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
//            startActivity(Intent.createChooser(shareIntent, "Share via"))
//        }
//        catch (e :  Exception){
//            Log.e(TAG,"Exception  27793   "+e.toString())
//        }


    }


    @SuppressLint("SuspiciousIndentation")
    private fun sendMessageValidation(Mobile: String, Mailid: String) {

        Log.e(TAG,"maillll....."+Mailid)
        chk_whats = "fasle"
        chk_email = "fasle"
        chk_text = "fasle"

        try {
            val dialog = com.google.android.material.bottomsheet.BottomSheetDialog(this, R.style.FullScreenBottomSheetDialog)
            dialog.setContentView(R.layout.send_message)
            dialog.setCancelable(true)

            val rbIntimation = dialog.findViewById<RadioButton>(R.id.rbIntimation)!!
            val rbReminder0 = dialog.findViewById<RadioButton>(R.id.rbReminder)!!
            val rbOthers0 = dialog.findViewById<RadioButton>(R.id.rbOthers)!!
            var txtMsg = dialog.findViewById<EditText>(R.id.txtMsg)!!
            val cb_whatsapp = dialog.findViewById<CheckBox>(R.id.cb_whatsapp)!!
            val cb_mail = dialog.findViewById<CheckBox>(R.id.cb_mail)!!
            val cb_message = dialog.findViewById<CheckBox>(R.id.cb_message)!!

            val ll_send = dialog.findViewById<LinearLayout>(R.id.ll_send)!!
            val ll_cancel = dialog.findViewById<LinearLayout>(R.id.ll_cancel)!!

            val cardIntimation = dialog.findViewById<LinearLayout>(R.id.cardIntimation)
            val cardReminder = dialog.findViewById<LinearLayout>(R.id.cardReminder)
            val cardOthers = dialog.findViewById<LinearLayout>(R.id.cardOthers)
            val chipWhatsapp = dialog.findViewById<LinearLayout>(R.id.chipWhatsapp)
            val chipMail = dialog.findViewById<LinearLayout>(R.id.chipMail)
            val chipMessage = dialog.findViewById<LinearLayout>(R.id.chipMessage)

            // Theme (matches the To Do feedback bottom sheet pattern)
            val isDarkMsg   = com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this)
            val msgDp       = resources.displayMetrics.density
            val msgSheetBg   = Color.parseColor(if (isDarkMsg) "#162233" else "#FFFFFF")
            val msgTextMain  = Color.parseColor(if (isDarkMsg) "#FFFFFF" else "#17212B")
            val msgTextMuted = Color.parseColor(if (isDarkMsg) "#7A9AB8" else "#687483")
            val msgHandleCol = Color.parseColor(if (isDarkMsg) "#2E4460" else "#DEE2E6")
            val msgCardNormBg  = if (isDarkMsg) "#1A2E45" else "#F8F9FA"
            val msgCardNormBdr = if (isDarkMsg) "#2A4060" else "#DDE4EE"
            val msgCardSelBg   = if (isDarkMsg) "#1B3A5C" else "#EEF2FF"
            val msgCardSelBdr  = "#3B5BDB"
            val msgInputBg     = if (isDarkMsg) "#1A2E45" else "#F8F9FA"
            val msgInputBdr    = if (isDarkMsg) "#2A4060" else "#DDE4EE"
            dialog.findViewById<View>(R.id.rl_main)?.setBackgroundColor(msgSheetBg)
            dialog.findViewById<View>(R.id.msgHandleBar)?.setBackgroundColor(msgHandleCol)
            dialog.findViewById<TextView>(R.id.tvMsgTitle)?.setTextColor(msgTextMain)
            dialog.findViewById<TextView>(R.id.tvMsgSubtitle)?.setTextColor(msgTextMuted)
            dialog.findViewById<TextView>(R.id.tvMsgTypeLabel)?.setTextColor(msgTextMain)
            dialog.findViewById<TextView>(R.id.tvMsgContentLabel)?.setTextColor(msgTextMain)
            dialog.findViewById<TextView>(R.id.tvSendViaLabel)?.setTextColor(msgTextMain)
            txtMsg.setTextColor(msgTextMain)
            txtMsg.setHintTextColor(msgTextMuted)
            txtMsg.background = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                cornerRadius = 10f * msgDp
                setColor(Color.parseColor(msgInputBg))
                setStroke((1f * msgDp).toInt(), Color.parseColor(msgInputBdr))
            }

            // Message-type card labels + send-via chip labels (were hardcoded dark text,
            // invisible against the dark card backgrounds applied below in dark mode)
            listOf(
                R.id.tvCardIntimationLabel, R.id.tvCardReminderLabel, R.id.tvCardOthersLabel,
                R.id.tvChipWhatsappLabel, R.id.tvChipMailLabel, R.id.tvChipMessageLabel
            ).forEach { id ->
                dialog.findViewById<TextView>(id)?.setTextColor(msgTextMain)
            }

            // Radio / checkbox control tint so the circles/boxes stay visible on dark cards
            val msgControlTint = android.content.res.ColorStateList(
                arrayOf(
                    intArrayOf(android.R.attr.state_checked),
                    intArrayOf(-android.R.attr.state_checked)
                ),
                intArrayOf(
                    Color.parseColor("#3B5BDB"),
                    Color.parseColor(if (isDarkMsg) "#7A9AB8" else "#9AA5B1")
                )
            )
            listOf(rbIntimation, rbReminder0, rbOthers0).forEach {
                androidx.core.widget.CompoundButtonCompat.setButtonTintList(it, msgControlTint)
            }
            listOf(cb_whatsapp, cb_mail, cb_message).forEach {
                androidx.core.widget.CompoundButtonCompat.setButtonTintList(it, msgControlTint)
            }

            fun cardBg(isSelected: Boolean): android.graphics.drawable.GradientDrawable {
                val bg  = if (isSelected) msgCardSelBg  else msgCardNormBg
                val bdr = if (isSelected) msgCardSelBdr else msgCardNormBdr
                return android.graphics.drawable.GradientDrawable().apply {
                    shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                    cornerRadius = 10f * msgDp
                    setColor(Color.parseColor(bg))
                    setStroke((1f * msgDp).toInt(), Color.parseColor(bdr))
                }
            }

            fun selectMsgTypeCard(selected: Int) {
                cardIntimation?.background = cardBg(selected == 0)
                cardReminder?.background = cardBg(selected == 1)
                cardOthers?.background = cardBg(selected == 2)
                rbIntimation.isChecked = selected == 0
                rbReminder0.isChecked = selected == 1
                rbOthers0.isChecked = selected == 2
            }

            fun selectChip(view: LinearLayout?, checkBox: CheckBox) {
                view?.background = cardBg(checkBox.isChecked)
            }

            ll_cancel.background = cardBg(false)
            chipWhatsapp?.background = cardBg(false)
            chipMail?.background = cardBg(false)
            chipMessage?.background = cardBg(false)

            var Cust_name: String = ""

            subjectStr = "Intimation"

//            val jsonObject: JSONObject = personalJobjArrayList.getJSONObject(0)
//            Log.e(TAG,"dfdfddff "+jsonObject.getString("CusName"))
//            Cust_name = jsonObject.getString("CusName")
            txtMsg.isEnabled = false
            txtMsg.setText(SmsIntimationContent)
            cb_message.visibility = View.VISIBLE
            selectMsgTypeCard(0)
//            txtMsg.setText("Dear $Cust_name, your payment of ₹$due_amount for $AccountNo is due.Kindly make the payment by $DueDate to avoid any penalties")

            cardIntimation?.setOnClickListener { rbIntimation.performClick() }
            cardReminder?.setOnClickListener { rbReminder0.performClick() }
            cardOthers?.setOnClickListener { rbOthers0.performClick() }

            rbIntimation.setOnClickListener {
                selectMsgTypeCard(0)
                subjectStr = "Intimation"
                txtMsg.isEnabled = false
                txtMsg.setText(SmsIntimationContent)
                cb_message.visibility = View.VISIBLE
//                txtMsg.setText("Dear $Cust_name, your payment of ₹$due_amount for $AccountNo is due.Kindly make the payment by $DueDate to avoid any penalties")
            }
            rbReminder0.setOnClickListener {
                selectMsgTypeCard(1)
                subjectStr = "Reminder"
                txtMsg.isEnabled = false
                txtMsg.setText(SmsReminderContent)
                cb_message.visibility = View.VISIBLE
//                txtMsg.setText("Dear $Cust_name, this is a friendly reminder that your payment of ₹$due_amount is due. Kindly make the payment by $DueDate to avoid any penalties.")
            }
            rbOthers0.setOnClickListener {
                selectMsgTypeCard(2)
                subjectStr = "Others"
                txtMsg.isEnabled = true
                txtMsg.setText("")
                cb_message.visibility = View.GONE
            }

            chipWhatsapp?.setOnClickListener { cb_whatsapp.performClick() }
            chipMail?.setOnClickListener { cb_mail.performClick() }
            chipMessage?.setOnClickListener { cb_message.performClick() }

            cb_whatsapp.setOnClickListener {
                if (cb_whatsapp.isChecked()) {
                    chk_whats = "true"
                } else {
                    chk_whats = "false"
                }
                selectChip(chipWhatsapp, cb_whatsapp)
            }

            cb_mail.setOnClickListener {

                if (cb_mail.isChecked()) {
                    chk_email = "true"
                } else {
                    chk_email = "false"
                }
                selectChip(chipMail, cb_mail)
            }

            cb_message.setOnClickListener {

                if (cb_message.isChecked()) {
                    chk_text = "true"
                } else {
                    chk_text = "false"
                }
                selectChip(chipMessage, cb_message)
            }

            val alertDialog = dialog


            ll_send.setOnClickListener {
                Config.Utils.hideSoftKeyBoard(this@LoanDetailsActivity, it)
                val isWhatsappInstalled = whatsappInstalledOrNot(this)

                val emailPattern = "[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+".toRegex()
                val isMobileValid = Mobile.length == 10 && Mobile.all { it.isDigit() }
                val isEmailValid = Mailid.matches(emailPattern)

                   if (cb_whatsapp.isChecked() && cb_mail.isChecked() && cb_message.isChecked()){

                        if (!isWhatsappInstalled) {
                            alertCommen("WhatsApp is not installed")

                        }else if (Mailid.equals("")){

                            alertCommen("Mail not registered")
                            Log.e(TAG,"sffdgsdfgbdbnku....  1")

                        }else if (!isEmailValid) {

                            alertCommen("Enter a valid email address")
                        }else if (Mobile.equals("")){

                            alertCommen("Mobile number not registered")
                        }else if (!isMobileValid) {
                            alertCommen("Enter a valid 10-digit mobile number")
                        }else{

                            alertDialog.dismiss()
                            sendData1(
                                Mobile,
                                Mailid,
                                subjectStr,
                                txtMsg.text.toString(),
                                chk_whats,
                                chk_email,
                                chk_text
                            )
                        }

                   } else if  (cb_whatsapp.isChecked() && cb_mail.isChecked()){

                       if (!isWhatsappInstalled) {
                           alertCommen("WhatsApp is not installed")

                       }else if (Mailid.equals("")){

                           alertCommen("Mail not registered")
                           Log.e(TAG,"sffdgsdfgbdbnku....  2")

                       }else if (!isEmailValid) {

                           alertCommen("Enter a valid email address")
                       }else{
                           alertDialog.dismiss()
                           sendData1(
                               Mobile,
                               Mailid,
                               subjectStr,
                               txtMsg.text.toString(),
                               chk_whats,
                               chk_email,
                               chk_text
                           )
                       }

                    }
                   else if  (cb_whatsapp.isChecked() && cb_message.isChecked()){

                       if (!isWhatsappInstalled) {
                           alertCommen("WhatsApp is not installed")

                       }else if (Mobile.equals("")){

                           alertCommen("Mobile not registered")

                       } else if (!isMobileValid) {

                           alertCommen("Enter a valid 10-digit mobile number")

                       }else{
                           alertDialog.dismiss()
                           sendData1(
                               Mobile,
                               Mailid,
                               subjectStr,
                               txtMsg.text.toString(),
                               chk_whats,
                               chk_email,
                               chk_text
                           )
                       }


                   }
                   else if  (cb_mail.isChecked() && cb_message.isChecked()){

                       if (Mailid.equals("")) {
                           alertCommen("Mail not registered")
                           Log.e(TAG,"sffdgsdfgbdbnku....  3")

                       }else if (!isEmailValid) {

                           alertCommen("Enter a valid email address")
                       } else if (Mobile.equals("")){

                           alertCommen("Mobile not registered")

                       }else if (!isMobileValid) {
                           alertCommen("Enter a valid 10-digit mobile number")
                       }
                       else{
                           alertDialog.dismiss()
                           sendData1(
                               Mobile,
                               Mailid,
                               subjectStr,
                               txtMsg.text.toString(),
                               chk_whats,
                               chk_email,
                               chk_text
                           )
                       }


                   }
                   else if(cb_whatsapp.isChecked()){

                       if (!isWhatsappInstalled) {
                           alertCommen("WhatsApp is not installed")

                       }else{
                           alertDialog.dismiss()
                           sendData1(
                               Mobile,
                               Mailid,
                               subjectStr,
                               txtMsg.text.toString(),
                               chk_whats,
                               chk_email,
                               chk_text
                           )
                       }

                   }
                   else if(cb_mail.isChecked()){
                       if (Mailid.equals("")) {
                           alertCommen("Mail not registered")
                           Log.e(TAG,"sffdgsdfgbdbnku....  1")

                       }else if (!isEmailValid) {

                           alertCommen("Enter a valid email address")
                       }
                       else{
                           alertDialog.dismiss()
                           sendData1(
                               Mobile,
                               Mailid,
                               subjectStr,
                               txtMsg.text.toString(),
                               chk_whats,
                               chk_email,
                               chk_text
                           )
                       }
                   }
                   else if(cb_message.isChecked()){

                       if (Mobile.equals("")) {
                           alertCommen("Mobile not registered")

                       }else if (!isMobileValid) {

                           alertCommen("Enter a valid 10-digit mobile number")
                       }
                       else{
                           alertDialog.dismiss()
                           sendData1(
                               Mobile,
                               Mailid,
                               subjectStr,
                               txtMsg.text.toString(),
                               chk_whats,
                               chk_email,
                               chk_text
                           )
                       }

                   }
                   else{
                       alertCommen("Please select sending option")
//                    Toast.makeText(applicationContext,"not selected", Toast.LENGTH_SHORT).show()
                }



//////////////////////////////////////***********************/////////////////////////////////////////////


//                if (txtMsg.text.toString().trim().length <= 0) {
//                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
//                        this@LoanDetailsActivity,
//                        R.style.MyDialogTheme
//                    )
//                    dialogBuilder.setMessage("Please Enter Message to Send.")
//                        .setCancelable(false)
//                        .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
//                            dialog.dismiss()
//
//
//                        })
//                    val alert = dialogBuilder.create()
//                    alert.show()
//                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
//                    pbutton.setTextColor(Color.RED)
//                } else if (!cb_whatsapp.isChecked() && !cb_mail.isChecked() && !cb_message.isChecked()) {
//
//                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
//                        this@LoanDetailsActivity,
//                        R.style.MyDialogTheme
//                    )
//                    dialogBuilder.setMessage("Please select sending option")
//                        .setCancelable(false)
//                        .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id ->
//                            dialog.dismiss()
//                        })
//                    val alert = dialogBuilder.create()
//                    alert.show()
//                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
//                    pbutton.setTextColor(Color.RED)
//                    Log.e(TAG, "NOT CHECKED")
//                }
//                else {
//                    if (cb_whatsapp.isChecked()){
//
//                        val isWhatsappInstalled = whatsappInstalledOrNot(this)
//
//                        Log.d(TAG, "Is WhatsApp Installed: $isWhatsappInstalled")
//                        if (isWhatsappInstalled) {
//                            Log.e(TAG, "WhatsApp is installed.")
////                            // Open WhatsApp with a message (Optional)
////                            try {
////                                val intent = Intent(Intent.ACTION_VIEW)
////                                intent.data = Uri.parse("https://api.whatsapp.com/send?phone=$Mobile&text=${Uri.encode(txtMsg.text.toString())}")
////                                intent.setPackage("com.whatsapp")
////                                startActivity(intent)
////                            } catch (e: Exception) {
////                                Log.e(TAG, "Error opening WhatsApp: ${e.message}")
////                            }
//                            alertDialog.dismiss()
//
//                            sendData1(
//                                Mobile,
//                                Mailid,
//                                subjectStr,
//                                txtMsg.text.toString(),
//                                chk_whats,
//                                chk_email,
//                                chk_text
//                            )
//                        } else {
//                            Log.e(TAG, "WhatsApp is not installed.")
//
//                            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoanDetailsActivity, R.style.MyDialogTheme)
//                            dialogBuilder.setMessage("WhatsApp not Installed")
//                                .setCancelable(false)
//                                .setPositiveButton("OK") { dialog, _ ->
//                                    dialog.dismiss()
//                                }
//
//                            val alert = dialogBuilder.create()
//                            alert.show()
//
//                            val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
//                            pbutton.setTextColor(Color.RED)
//                        }
//
//                    }else if (cb_mail.isChecked() && Email.equals("")){
//
//                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoanDetailsActivity, R.style.MyDialogTheme)
//                        dialogBuilder.setMessage("Mail not Registered")
//                            .setCancelable(false)
//                            .setPositiveButton("OK") { dialog, _ ->
//                                dialog.dismiss()
//                            }
//
//                        val alert = dialogBuilder.create()
//                        alert.show()
//
//                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
//                        pbutton.setTextColor(Color.RED)
//
//                    }else if (cb_message.isChecked() && Mobile.equals("")){
//
//                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoanDetailsActivity, R.style.MyDialogTheme)
//                        dialogBuilder.setMessage("Mobile Number not Registered")
//                            .setCancelable(false)
//                            .setPositiveButton("OK") { dialog, _ ->
//                                dialog.dismiss()
//                            }
//
//                        val alert = dialogBuilder.create()
//                        alert.show()
//
//                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
//                        pbutton.setTextColor(Color.RED)
//
//                    }else{
//
//                        alertDialog.dismiss()
//                            Log.e(TAG, "SEND MESSAGE   16692  " + Mobile + "  " + Mailid + "  " + subjectStr + "  " + txtMsg.text.toString() + "  " + chk_whats + "  " + chk_email + "  " + chk_text)
//                            sendData1(
//                                Mobile,
//                                Mailid,
//                                subjectStr,
//                                txtMsg.text.toString(),
//                                chk_whats,
//                                chk_email,
//                                chk_text
//                            )
//                    }
//
////                      sendData(4,Mailid,subjectStr,Msg.text.toString(),"")
////                    Log.e(TAG, "CHECKED")
////                    val isWhatsappInstalled = whatsappInstalledOrNot("com.whatsapp")
////                    if (isWhatsappInstalled) {
////                        alertDialog.dismiss()
////                        Log.e(
////                            TAG,
////                            "SEND MESSAGE   16691  " + Mobile + "  " + Mailid + "  " + subjectStr + "  " + txtMsg.text.toString() + "  " + chk_whats + "  " + chk_email + "  " + chk_text
////                        )
////
////                        sendData1(
////                            Mobile,
////                            Mailid,
////                            subjectStr,
////                            txtMsg.text.toString(),
////                            chk_whats,
////                            chk_email,
////                            chk_text
////                        )
////
////                    } else {
////
////                        if (cb_whatsapp.isChecked()) {
////                            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
////                                this@LoanDetailsActivity,
////                                R.style.MyDialogTheme
////                            )
////                            dialogBuilder.setMessage("WhatsApp not Installed")
////                                .setCancelable(false)
////                                .setPositiveButton(
////                                    "OK",
////                                    DialogInterface.OnClickListener { dialog, id ->
////                                        dialog.dismiss()
////                                    })
////                            val alert = dialogBuilder.create()
////                            alert.show()
////                            val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
////                            pbutton.setTextColor(Color.RED)
////                        }
////                        else {
////                            alertDialog.dismiss()
////                            Log.e(
////                                TAG,
////                                "SEND MESSAGE   16692  " + Mobile + "  " + Mailid + "  " + subjectStr + "  " + txtMsg.text.toString() + "  " + chk_whats + "  " + chk_email + "  " + chk_text
////                            )
////                            sendData1(
////                                Mobile,
////                                Mailid,
////                                subjectStr,
////                                txtMsg.text.toString(),
////                                chk_whats,
////                                chk_email,
////                                chk_text
////                            )
////
////                        }
////
////                    }
//
//                }
            }

            ll_cancel.setOnClickListener {
                alertDialog.dismiss()
            }

            dialog.findViewById<View>(R.id.btnMsgClose)?.setOnClickListener {
                alertDialog.dismiss()
            }

            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    private fun alertCommen(content: String){

        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoanDetailsActivity, R.style.MyDialogTheme)
        dialogBuilder.setMessage(content)
            .setCancelable(false)
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }

        val alert = dialogBuilder.create()
        alert.show()

        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
        pbutton.setTextColor(Color.RED)
    }

    private fun getMessage() {
        when(ConnectivityUtils.isConnected(this)) {
            true -> {
                val CommonAPIpref: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)

                val CommonAPIURLpref: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)

                val CommonCodepref: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)

//                progressDialog = ProgressDialog(this@LoanDetailsActivity, R.style.Progress)
//                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
//                progressDialog!!.setCancelable(false)
//                progressDialog!!.setIndeterminate(true)
//                progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
//                progressDialog!!.show()
                try{
                    val client = OkHttpClient.Builder()
                        .sslSocketFactory(getSSLSocketFactory())
                        .hostnameVerifier(getHostnameVerifier())
                        .build()
                    val gson = GsonBuilder()
                        .setLenient()
                        .create()
                    val retrofit = Retrofit.Builder()
                        .baseUrl(Config.BASE_URL)
                        .addConverterFactory(ScalarsConverterFactory.create())
                        .addConverterFactory(GsonConverterFactory.create(gson))
                        .client(client)
                        .build()

                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1:String=""
                    try {

//                        val parser = SimpleDateFormat("dd-MM-yyyy")
//                        val formatter = SimpleDateFormat("yyyy-MM-dd")
//                        transDate=formatter.format(parser.parse(tv_date.text.toString()))

                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        val transDate = sdf.format(Date())

                        Log.e(TAG,"date....... "+transDate)

                        val FK_OdMonUsers = applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!

                        requestObject1.put("SubModule",SubModule)
                        requestObject1.put("FK_Customer",ID_Customer)
                        requestObject1.put("FK_Account",FK_Account)
                        requestObject1.put("TransDate",transDate)
                        requestObject1.put("ActionType",ActionType)
                        requestObject1.put("ReqTypeMode","0")
                        requestObject1.put("Mode",Mode)
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("FK_OdMonUsers", FK_OdMonUsers.getString("FK_OdMonUsers", null))
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                        Log.e(TAG,"requestObject1....  "+requestObject1)

                    } catch (e: Exception) {
//                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(
                            findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }

                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getOdMonSmsContentTemplate("perfect_url",token1,body)
                    call.enqueue(object: retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response:
                        Response<String>
                        ) {
                            try {
//                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                val jobjt = jObject.getJSONObject("OdMonSmsContentTemplate")
                                if (jObject.getString("StatusCode") == "0") {


                                    SmsIntimationContent = jobjt.getString("SmsIntimationContent")
                                    SmsReminderContent = jobjt.getString("SmsReminderContent")
                                    SmsBhfooter = jobjt.getString("SmsBhfooter")

                                    Log.e(TAG,"smsmsms21   "+SmsIntimationContent)
                                    Log.e(TAG,"smsmsms12   "+SmsReminderContent)
                                    Log.e(TAG,"smsmsms13   "+SmsBhfooter)
                                    sendMessageValidation(toNumber, toEmail)

                                }
                                else if(jObject.getString("StatusCode") == "1") {
//                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoanDetailsActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            dologoutchanges()
                                            startActivity(Intent(this@LoanDetailsActivity, SplashActivity::class.java))
                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }else {
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoanDetailsActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.MAGENTA)
                                }
                            } catch (e: Exception) {
//                                progressDialog!!.dismiss()
                                val mySnackbar = Snackbar.make(
                                    findViewById(R.id.rl_main),
                                    " Some technical issues.", Snackbar.LENGTH_SHORT
                                )
                                mySnackbar.show()
                                e.printStackTrace()
                            }
                        }
                        override fun onFailure(call: retrofit2.Call<String>, t:Throwable) {
//                            progressDialog!!.dismiss()
                            val mySnackbar = Snackbar.make(
                                findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })

                } catch (e: Exception) {
//                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(
                        findViewById(R.id.rl_main),
                        " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()
                }
            }
            false -> {
                val mySnackbar = Snackbar.make(findViewById(R.id.rl_main),"No Internet Connection!!", Snackbar.LENGTH_SHORT)
                mySnackbar.show()
            }
        }
    }


    private fun sendData1(
        mobile: String,
        mailid: String,
        subject: String,
        message: String,
        chkWhats: String,
        chkEmail: String,
        chkText: String
    ) {
        Log.e(TAG,"checckckckck........."+mailid)
        Log.e(TAG,"checckckckck........."+mobile)

        Log.e(
            TAG,
            "sendData 16693    " + mobile + "  " + mailid + "  " + subject + "  " + message + "  " + chkWhats + "  " + chkEmail + "  " + chkText
        )

        when (ConnectivityUtils.isConnected(this)) {
            true -> {
                val CommonAPIpref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                val CommonAPIURLpref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                val CommonCodepref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)
                progressDialog = ProgressDialog(this@LoanDetailsActivity, R.style.Progress)
                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialog!!.setCancelable(false)
                progressDialog!!.setIndeterminate(true)
                progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                progressDialog!!.show()
                try {
                    val client = OkHttpClient.Builder()
                        .sslSocketFactory(getSSLSocketFactory())
                        .hostnameVerifier(getHostnameVerifier())
                        .build()
                    val gson = GsonBuilder()
                        .setLenient()
                        .create()
                    val retrofit = Retrofit.Builder()
                        .baseUrl(Config.BASE_URL)
                        .addConverterFactory(ScalarsConverterFactory.create())
                        .addConverterFactory(GsonConverterFactory.create(gson))
                        .client(client)
                        .build()

                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1: String = ""
                    try {
                        var sp1 = applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val TokenSP =
                            applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1 = TokenSP.getString("Token", null)!!
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("Reqmode", "0")
                        requestObject1.put("FK_Customer", ID_Customer)
                        requestObject1.put("SubModule", SubModule)
                        requestObject1.put("FK_Account", FK_Account)
                        requestObject1.put("Mailid", mailid)
                        requestObject1.put("Subject", subject)
                        requestObject1.put("CustomerMessage", message)
                        requestObject1.put("Mobile", mobile)
                        requestObject1.put(
                            "FK_OdMonUsers",
                            sp1.getString("FK_OdMonUsers", null)!!.toInt()
                        )
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("EnabledSMS", chkText)
                        requestObject1.put("EnabledEMAIL", chkEmail)
                        requestObject1.put("EnabledSMEDIA", chkWhats)

                        Log.e(TAG, "requestObject1  1860   " + requestObject1)

//                        {"Token":"5F780EAC-7BC1-4F13-9CAC-DEF84A8B3A0F","Reqmode":0,
//                            "FK_Customer":"10060","SubModule":"TLML","FK_Account":"1057",
//                            "Mailid":"","Subject":"","CustomerMessage":"whats test",
//                            "Mobile":"9456328197","FK_OdMonUsers":13,"BankKey":"-500","EnabledSMS":false,
//                            "EnabledEMAIL":false,"EnabledSMEDIA":false}


                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(findViewById(R.id.rl_main), " Some technical issues.", Snackbar.LENGTH_SHORT)
                        mySnackbar.show()
                    }
                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getCustomerSendMessage("perfect_url", token1, body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response: Response<String>) {
                            try {
                                progressDialog!!.dismiss()
                                Log.e(TAG, "response  1860   " + response.body())
                                val jObject = JSONObject(response.body())
                                val jobjt = jObject.getJSONObject("CustomerSendMessage")
                                if (jObject.getString("StatusCode") == "0") {
//                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
//                                        this@LoanDetailsActivity,
//                                        R.style.MyDialogTheme
//                                    )
//                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
//                                        .setCancelable(false)
//                                        .setPositiveButton(
//                                            "OK",
//                                            DialogInterface.OnClickListener { dialog, id ->
//                                                dialog.dismiss()
                                                if (chkWhats.equals("true")) {
                                                    val isWhatsappInstalled = whatsappInstalledOrNot(this@LoanDetailsActivity)
                                                    if (isWhatsappInstalled) {
                                                        Log.e(TAG,"checckckckck.....mobile...."+mobile)
//                                                        val sendIntent = Intent("android.intent.action.MAIN")
//                                                        sendIntent.putExtra("", "$mobile@s.whatsapp.net")
//                                                        sendIntent.putExtra(Intent.EXTRA_TEXT, message)
//                                                        sendIntent.action = Intent.ACTION_SEND
//                                                        sendIntent.setPackage("com.whatsapp")
//                                                        sendIntent.type = "text/plain"
//                                                        startActivity(sendIntent)
                                                        val url = "https://wa.me/$mobile?text=${URLEncoder.encode(message +"\n \n"+SmsBhfooter, "UTF-8")}"
                                                        val intent = Intent(Intent.ACTION_VIEW)
                                                        intent.setPackage("com.whatsapp")
                                                        intent.data = Uri.parse(url)
                                                        startActivity(intent)
                                                    }
                                                }

                                                getPersonalDetail()
                                                gettrackerListcount()
//                                            })
//                                    val alert = dialogBuilder.create()
//                                    alert.show()
//                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
//                                    pbutton.setTextColor(Color.RED)
                                }
                                if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()

                                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                            this@LoanDetailsActivity,
                                            R.style.MyDialogTheme
                                        )
                                        dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                            .setCancelable(false)
                                            .setPositiveButton(
                                                "OK",
                                                DialogInterface.OnClickListener { dialog, id ->
                                                    dialog.dismiss()
                                                    dologoutchanges()
                                                    startActivity(
                                                        Intent(
                                                            this@LoanDetailsActivity,
                                                            SplashActivity::class.java
                                                        )
                                                    )

                                                })
                                        val alert = dialogBuilder.create()
                                        alert.show()
                                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                        pbutton.setTextColor(Color.RED)

                                } else {

                                    if (chkWhats.equals("true")) {
                                        Log.e(TAG,"checkkckckckck.......")
                                    }else{
                                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                            this@LoanDetailsActivity,
                                            R.style.MyDialogTheme
                                        )
                                        dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                            .setCancelable(false)
                                            .setPositiveButton(
                                                "OK",
                                                DialogInterface.OnClickListener { dialog, id ->
                                                    dialog.dismiss()
                                                })
                                        val alert = dialogBuilder.create()
                                        alert.show()
                                        val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                        pbutton.setTextColor(Color.RED)
                                    }

                                }

                            } catch (e: Exception) {
                                progressDialog!!.dismiss()
                                val mySnackbar = Snackbar.make(
                                    findViewById(R.id.rl_main),
                                    " Some technical issues.", Snackbar.LENGTH_SHORT
                                )
                                mySnackbar.show()
                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            progressDialog!!.dismiss()
                            val mySnackbar = Snackbar.make(
                                findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })
                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(
                        findViewById(R.id.rl_main),
                        " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()
                }
            }

            false -> {
                val mySnackbar = Snackbar.make(
                    findViewById(R.id.rl_main),
                    "No Internet Connection!!",
                    Snackbar.LENGTH_SHORT
                )
                mySnackbar.show()
            }
        }


    }

    private fun getPersonalDetail1() {
        when (ConnectivityUtils.isConnected(this)) {
            true -> {
                val CommonAPIpref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                val CommonAPIURLpref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                val CommonCodepref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)
                progressDialog = ProgressDialog(this@LoanDetailsActivity, R.style.Progress)
                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialog!!.setCancelable(false)
                progressDialog!!.setIndeterminate(true)
                progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                progressDialog!!.show()
                try {
                    val client = OkHttpClient.Builder()
                        .sslSocketFactory(getSSLSocketFactory())
                        .hostnameVerifier(getHostnameVerifier())
                        .build()
                    val gson = GsonBuilder()
                        .setLenient()
                        .create()
                    val retrofit = Retrofit.Builder()
                        .baseUrl(Config.BASE_URL)
                        .addConverterFactory(ScalarsConverterFactory.create())
                        .addConverterFactory(GsonConverterFactory.create(gson))
                        .client(client)
                        .build()
                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1: String = ""
                    try {
                        val todayDate = Calendar.getInstance().getTime()
                        val formatter = SimpleDateFormat("yyyy-MM-dd")
                        val TokenSP = applicationContext.getSharedPreferences(
                            Config.SHARED_PREF3,
                            0
                        )
                        token1 = TokenSP.getString("Token", null)!!
                        val sharedPref: SharedPreferences = getSharedPreferences(
                            Config.SHARED_PREF1,
                            0
                        )
                        requestObject1.put(
                            "FK_OdMonUsers", sharedPref.getString(
                                "FK_OdMonUsers",
                                null
                            )
                        )
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("SubModule", SubModule)
                        requestObject1.put("FK_Account", FK_Account)
                        requestObject1.put("Todate", formatter.format(todayDate))
                        requestObject1.put("FK_customer", ID_Customer)
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("ReqTypeMode", "1")
                        //  requestObject1.put("LoanNumber", LoanNumber)

                        Log.e(TAG, "requestObject1 33661  " + requestObject1)
                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        /*  val mySnackbar = Snackbar.make(
                                  findViewById(R.id.rl_main),
                                  " Some technical issues.",
                                  Snackbar.LENGTH_SHORT
                          )
                          mySnackbar.show()*/
                    }
                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getOdMonLoanIndividualDetails("perfect_url", token1, body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(
                            call: retrofit2.Call<String>,
                            response: Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                Log.e(TAG, "response 33662  " + response.body())
                                val jObject = JSONObject(response.body())
                                val jobjt = jObject.getJSONObject("OdMonLoanDetailsinfo")
                                if (jObject.getString("StatusCode") == "0") {

                                    securitypledgeArrayList =
                                        jobjt.getJSONArray("SecuritypledgedDetails")
                                    /* if (securitypledgeArrayList.equals("")) {
                                        llgdsdetls!!.visibility=View.GONE
                                    }

                                    else
                                    {
                                        llgdsdetls!!.visibility=View.VISIBLE
                                    }*/
                                    // Log.i("Pledge",jObject.toString())
                                    /*   val jarray = jobjt.getJSONArray("odMonitoringProcessDataLists")

                                    val lLayout = GridLayoutManager(this@LoanListingActivity, 1)
                                    rvOverduelist!!.layoutManager =
                                            lLayout as RecyclerView.LayoutManager?
                                    rvOverduelist!!.setHasFixedSize(true)
                                    val adapter = LoanDuelistAdapter(applicationContext, jarray)
                                    rvOverduelist!!.adapter = adapter*/
                                    try {
                                        Log.e(TAG, "response 33663  " + jObject.toString())
                                        val i = Intent(
                                            this@LoanDetailsActivity,
                                            PledgedDetailsActivity::class.java
                                        )
                                        i.putExtra("pledge", jObject.toString())
                                        startActivity(i)
                                    } catch (e: Exception) {
                                        Log.e(TAG, "Exception 33664  " + e.toString())
                                    }

                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@LoanDetailsActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                                dologoutchanges()
                                                startActivity(
                                                    Intent(
                                                        this@LoanDetailsActivity,
                                                        SplashActivity::class.java
                                                    )
                                                )

                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                } else {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
                                        this@LoanDetailsActivity,
                                        R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                            })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                            } catch (e: Exception) {
                                progressDialog!!.dismiss()
                                val mySnackbar = Snackbar.make(
                                    findViewById(R.id.rl_main),
                                    "Some technical issues.", Snackbar.LENGTH_SHORT
                                )
                                mySnackbar.show()
                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            progressDialog!!.dismiss()
                            val mySnackbar = Snackbar.make(
                                findViewById(R.id.rl_main),
                                " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })
                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(
                        findViewById(R.id.rl_main),
                        " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()
                }
            }

            false -> {
                val mySnackbar = Snackbar.make(
                    findViewById(R.id.rl_main),
                    "No Internet Connection!!",
                    Snackbar.LENGTH_SHORT
                )
                mySnackbar.show()
            }
        }
    }


    private fun getAccountShare() {

        when (ConnectivityUtils.isConnected(this)) {
            true -> {
                val CommonAPIpref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                val CommonAPIURLpref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                val CommonCodepref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)
                try {
                    val sdf = SimpleDateFormat("dd-MM-yyyy")
                    val currentDate = sdf.format(Date())

                    val client = OkHttpClient.Builder()
                        .sslSocketFactory(getSSLSocketFactory())
                        .hostnameVerifier(getHostnameVerifier())
                        .build()
                    val gson = GsonBuilder()
                        .setLenient()
                        .create()
                    val retrofit = Retrofit.Builder()
                        .baseUrl(Config.BASE_URL)
                        .addConverterFactory(ScalarsConverterFactory.create())
                        .addConverterFactory(GsonConverterFactory.create(gson))
                        .client(client)
                        .build()

                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1: String = ""
                    try {
                        val FK_OdMonUsers = applicationContext.getSharedPreferences(
                            Config.SHARED_PREF1,
                            0
                        )
                        val Token = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1 = Token.getString("Token", null)!!
                        requestObject1.put("Token", Token.getString("Token", null))
                        requestObject1.put(
                            "FK_OdMonUsers", FK_OdMonUsers.getString(
                                "FK_OdMonUsers",
                                null
                            )
                        )
                        requestObject1.put("Reqmode", "23")
                        requestObject1.put("FK_Customer", ID_Customer)
                        requestObject1.put("SubModule", SubModule)
                        requestObject1.put("SubMode", "1")
                        requestObject1.put("AccStatus", "1")
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("FK_Account", FK_Account)

                        Log.e(
                            "TAG",
                            "requestObject1  DuedetrequestObject1  Duedet   " + requestObject1
                        )

                    } catch (e: Exception) {

                        e.printStackTrace()
                    }

                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getAccntshare("perfect_url", token1, body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(
                            call: retrofit2.Call<String>, response:
                            Response<String>
                        ) {
                            try {
                                //    progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                Log.i("ResponseAccShare", response.body())


                                if (jObject.getString("StatusCode") == "0") {
                                    val jobjt =
                                        jObject.getJSONObject("CustomerLoanAndDepositDetails")
                                    val jarray =
                                        jobjt.getJSONArray("CustomerLoanAndDepositDetailsList")
                                    val jsonObject = jarray.getJSONObject(0)
                                    if (jarray!!.length() != 0) {
                                        val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoanDetailsActivity)
                                        val inflater1 =
                                            getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
                                        val layout: View =
                                            inflater1.inflate(R.layout.share_popup4, null)
                                        val tv_msg = layout.findViewById<TextView>(R.id.txtv_name)
                                        val tv_acc = layout.findViewById<TextView>(R.id.txtv_acc)
                                        val tv_cancel =
                                            layout.findViewById<TextView>(R.id.tv_cancel)
                                        val tv_share = layout.findViewById<TextView>(R.id.tv_share)
                                        tv_msg.text =
                                            "Beneficiary Name : ${jsonObject.getString("Name")}"
                                        tv_acc.text =
                                            "Account Type : ${jsonObject.getString("LoanType")}" +
                                                    "\nBranch Name : ${jsonObject.getString("BranchName")}" +
                                                    "\nBeneficiary Account : ${
                                                        jsonObject.getString(
                                                            "FundTransferAccount"
                                                        )
                                                    }" +
                                                    "\nIFSC Code : ${jsonObject.getString("IFSCCode")}"
                                        builder.setView(layout)
                                        val alertDialog = builder.create()
                                        tv_cancel.setOnClickListener { alertDialog.dismiss() }
//                                        tv_share.setOnClickListener {
//                                            val sendIntent = Intent()
//                                            sendIntent.action = Intent.ACTION_SEND
//                                            sendIntent.putExtra(
//                                                Intent.EXTRA_TEXT,
//                                                "${tv_msg.text}" + "\n${tv_acc.text}"
//                                            )
//                                            sendIntent.type = "text/plain"
//                                            startActivity(sendIntent)
//                                            alertDialog.dismiss()
//                                        }
                                        tv_share.setOnClickListener {
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                putExtra(Intent.EXTRA_TEXT, "${tv_msg.text}\n${tv_acc.text}")
                                                type = "text/plain"

                                            }

                                            val chooser = Intent.createChooser(shareIntent, "Share via")
                                            if (shareIntent.resolveActivity(packageManager) != null) {
                                                startActivity(chooser)
                                            }

                                            alertDialog.dismiss()
                                        }

                                        alertDialog.show()
                                    }
                                } else {
                                    try {
                                        val jobj: JSONObject =
                                            jObject.getJSONObject("CustomerLoanAndDepositDetails")
                                        val ResponseMessage = jobj.getString("ResponseMessage")
                                        val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoanDetailsActivity)
                                        builder.setMessage(ResponseMessage) //                                builder.setMessage("No data found.")
                                            .setPositiveButton("Ok") { dialog, which -> dialog.dismiss() }
                                        val alert = builder.create()
                                        alert.show()
                                    } catch (e: JSONException) {
                                        val EXMessage: String = jObject.getString("EXMessage")
                                        val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoanDetailsActivity)
                                        builder.setMessage(EXMessage) //                                builder.setMessage("No data found.")
                                            .setPositiveButton("Ok") { dialog, which -> dialog.dismiss() }
                                        val alert = builder.create()
                                        alert.show()
                                    }
                                }
                            } catch (e: Exception) {
                                //  progressDialog!!.dismiss()

                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                        }
                    })

                } catch (e: Exception) {

                    e.printStackTrace()

                }
            }

            false -> {

            }
        }
    }

    private fun getqrShare() {

        when (ConnectivityUtils.isConnected(this)) {
            true -> {
                val CommonAPIpref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                val CommonAPIURLpref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                val CommonCodepref: SharedPreferences = applicationContext.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)
                try {
                    val sdf = SimpleDateFormat("dd-MM-yyyy")
                    val currentDate = sdf.format(Date())

                    val client = OkHttpClient.Builder()
                        .sslSocketFactory(getSSLSocketFactory())
                        .hostnameVerifier(getHostnameVerifier())
                        .build()
                    val gson = GsonBuilder()
                        .setLenient()
                        .create()
                    val retrofit = Retrofit.Builder()
                        .baseUrl(Config.BASE_URL)
                        .addConverterFactory(ScalarsConverterFactory.create())
                        .addConverterFactory(GsonConverterFactory.create(gson))
                        .client(client)
                        .build()

                    val apiService = retrofit.create(ApiInterface::class.java!!)
                    val requestObject1 = JSONObject()
                    var token1: String = ""
                    try {
                        val FK_OdMonUsers = applicationContext.getSharedPreferences(
                            Config.SHARED_PREF1,
                            0
                        )
                        val Token = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1 = Token.getString("Token", null)!!
                        requestObject1.put("Token", Token.getString("Token", null))
                        requestObject1.put(
                            "FK_OdMonUsers", FK_OdMonUsers.getString(
                                "FK_OdMonUsers",
                                null
                            )
                        )
                        requestObject1.put("Reqmode", "30")
                        requestObject1.put("FK_Customer", ID_Customer)
                        requestObject1.put("SubModule", SubModule)
                        requestObject1.put("SubMode", "1")
                        //  requestObject1.put("AccStatus", "1")
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("FK_Account", FK_Account)


                        Log.e(
                            "TAG",
                            "requestObject1  DuedetrequestObject1  Duedet   " + requestObject1
                        )

                    } catch (e: Exception) {

                        e.printStackTrace()
                    }

                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getAccntqrshare("perfect_url", token1, body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(
                            call: retrofit2.Call<String>, response:
                            Response<String>
                        ) {
                            try {
                                //    progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                Log.i("ResponseAccShare", response.body())


                                if (jObject.getString("StatusCode") == "0") {
                                    val jobjt =
                                        jObject.getJSONObject("AccountQRDetails")

                                    shareqrCode = jobjt.getString("QR")
                                    shareupid = jobjt.getString("UPIID")
                                    enableshareqr = jobjt.getString("QREnabled")
                                    if (enableshareqr.equals("true")) {
                                        card_qrshare!!.visibility = View.VISIBLE
                                    } else {
                                        card_qrshare!!.visibility = View.GONE
                                    }


                                } /*else {
                                    try {
                                        val jobj: JSONObject =
                                            jObject.getJSONObject("CustomerLoanAndDepositDetails")
                                        val ResponseMessage = jobj.getString("ResponseMessage")
                                        val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoanDetailsActivity)
                                        builder.setMessage(ResponseMessage) //                                builder.setMessage("No data found.")
                                            .setPositiveButton("Ok") { dialog, which -> dialog.dismiss() }
                                        val alert = builder.create()
                                        alert.show()
                                    }
                                    catch (e: JSONException) {
                                        val EXMessage: String = jObject.getString("EXMessage")
                                        val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@LoanDetailsActivity)
                                        builder.setMessage(EXMessage) //                                builder.setMessage("No data found.")
                                            .setPositiveButton("Ok") { dialog, which -> dialog.dismiss() }
                                        val alert = builder.create()
                                        alert.show()
                                    }
                                }*/
                            } catch (e: Exception) {
                                //  progressDialog!!.dismiss()

                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                        }
                    })

                } catch (e: Exception) {

                    e.printStackTrace()

                }
            }

            false -> {

            }
        }
    }

    private fun shareQR() {
        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
        val inflater = this.getLayoutInflater()
        val dialogView = inflater.inflate(R.layout.shareqr, null)
        dialogBuilder.setView(dialogView)
        dialogBuilder.setCancelable(false)

        val rltv_share = dialogView.findViewById<LinearLayout?>(R.id.rltv_share)
        val tv_cancel = dialogView.findViewById<TextView?>(R.id.tv_cancel)
        val tv_share = dialogView.findViewById<TextView?>(R.id.tv_share)
        val tv_accno = dialogView.findViewById<TextView?>(R.id.tv_accno)
        val tv_upi_id = dialogView.findViewById<TextView?>(R.id.tv_upi_id)
        val img_copy_upi = dialogView.findViewById<ImageView?>(R.id.img_copy_upi)
        val img_qr = dialogView.findViewById<ImageView?>(R.id.img_qr)

        val alertDialog = dialogBuilder.create()
        val customerNameSP = getApplicationContext().getSharedPreferences(Config.SHARED_PREF28, 0)
        tv_accno.setText("" + customerNameSP.getString("customerName", "") + "")
        tv_upi_id.setText(shareupid)
        val upiId = tv_upi_id.getText().toString()

        if (shareqrCode!!.contains("base64,")) {
            shareqrCode = shareqrCode!!.split("base64,".toRegex()).dropLastWhile { it.isEmpty() }
                .toTypedArray()[1]
        }
        val decodedString = Base64.decode(shareqrCode, Base64.DEFAULT)
        val decodedBitmap = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.size)
        img_qr.setImageBitmap(decodedBitmap)

        // Copy UPI ID on click
        img_copy_upi.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                var clipboard: ClipboardManager? = null
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager?
                }
                val clip = ClipData.newPlainText("UPI ID", upiId)
                clipboard!!.setPrimaryClip(clip)
                Toast.makeText(
                    this@LoanDetailsActivity,
                    "UPI ID copied!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })

        try {
            tv_share.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View?) {
                    Log.e("img_share", "img_share   1170   ")

                    // Hide the copy icon before capturing the bitmap
                    img_copy_upi.setVisibility(View.GONE)

                    val bitmap = Bitmap.createBitmap(
                        rltv_share.getWidth(),
                        rltv_share.getHeight(), Bitmap.Config.ARGB_8888
                    )
                    val canvas = Canvas(bitmap)
                    canvas.drawColor(Color.WHITE)

                    rltv_share.draw(canvas)

                    // Show the copy icon again after capturing
                    img_copy_upi.setVisibility(View.VISIBLE)

                    try {
                        val file: File = saveBitmap1(bitmap, "QRcodeaccount" + ".png")
                        Log.e("chase  2044   ", "filepath: " + file.getAbsolutePath())
                        val bmpUri = Uri.fromFile(file)

                        val contentUri = FileProvider.getUriForFile(
                            this@LoanDetailsActivity,
                            getApplicationContext().getPackageName() + ".provider",
                            file
                        )

                        val shareIntent = Intent(Intent.ACTION_SEND)
                        shareIntent.setType("image/png")
                        shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri)
                        // Add UPI ID as text to share along with image
                        shareIntent.putExtra(Intent.EXTRA_TEXT, "UPI ID: " + upiId)
                        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

                        if (shareIntent.resolveActivity(getPackageManager()) != null) {
                            startActivity(Intent.createChooser(shareIntent, "Share QR Code"))
                        } else {
                            Toast.makeText(
                                this@LoanDetailsActivity,
                                "No app available to share",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } catch (e: java.lang.Exception) {
                        e.printStackTrace()
                        Log.e("Exception", "Exception   117   " + e.toString())
                    }
                    alertDialog.dismiss()
                }
            })

            tv_cancel.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View?) {
                    alertDialog.dismiss()
                }
            })
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }

        alertDialog.setCanceledOnTouchOutside(false)
        alertDialog.getWindow()!!.setBackgroundDrawableResource(R.color.color_activity_transparent)
        alertDialog.show()
    }
    private fun saveBitmap1(bm: Bitmap, fileName: String): File {
        // Use internal cache directory — private to app, no external storage permission needed
        val cacheDir = cacheDir // or getCacheDir()
        if (!cacheDir.exists()) cacheDir.mkdirs()

        val file = File(cacheDir, fileName)
        if (file.exists()) file.delete()

        try {
            val fOut = FileOutputStream(file)
            bm.compress(Bitmap.CompressFormat.PNG, 90, fOut)
            fOut.flush()
            fOut.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return file
    }


}

fun openWhatsAppChooser(context: Context, phoneNumber: String, message: String) {
    val pm = context.packageManager
    val isWhatsAppInstalled = isAppInstalled(pm, "com.whatsapp")
    val isWhatsAppBusinessInstalled = isAppInstalled(pm, "com.whatsapp.w4b")

    // WhatsApp link format: wa.me/<number>?text=<msg>
    val encodedMsg = Uri.encode(message)
    val url = "https://wa.me/$phoneNumber?text=$encodedMsg"

    val targetedIntents = ArrayList<Intent>()

    if (isWhatsAppInstalled) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setPackage("com.whatsapp")
            data = Uri.parse(url)
        }
        targetedIntents.add(intent)
    }else{
        Log.e("bhjhjhjhjhj","1")
    }

    if (isWhatsAppBusinessInstalled) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setPackage("com.whatsapp.w4b")
            data = Uri.parse(url)
        }
        targetedIntents.add(intent)
    }else{
        Log.e("bhjhjhjhjhj","2")
    }

    if (targetedIntents.isNotEmpty()) {
        val chooser = Intent.createChooser(targetedIntents.removeAt(0), "Send via WhatsApp")
        chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, targetedIntents.toTypedArray())
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "WhatsApp is not installed", Toast.LENGTH_SHORT).show()
    }
}

// Utility function
fun isAppInstalled(pm: PackageManager, packageName: String): Boolean {
    return try {
        pm.getPackageInfo(packageName, 0)
        true
    } catch (e: PackageManager.NameNotFoundException) {
        false
    }
}

fun formatMobileNumber(mobile: String,context: Context): String? {
    // Remove all non-digit characters first
    val digitsOnly = mobile.replace("\\D".toRegex(), "")

    // Step 1: Validate mobile number has at least 10 digits
    if (digitsOnly.length < 10) {
        println("Invalid mobile number: Less than 10 digits")
        return null
    }

    // Step 2: Check if it already contains country code (e.g., starts with + or has more than 10 digits)
    return if (mobile.startsWith("+")) {
        // Already has a country code
        mobile
    } else {
        // Add country code based on device locale
        val countryCode = getDialingCode(context)
        "+$countryCode$digitsOnly"
    }
}

fun getDialingCode(context: Context): String {
    val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
    var regionCode = tm.networkCountryIso.uppercase(Locale.getDefault())

    if (regionCode.isEmpty()) {
        regionCode = Locale.getDefault().country
    }

    val phoneUtil = PhoneNumberUtil.getInstance()
    val countryCode = phoneUtil.getCountryCodeForRegion(regionCode)

    return "+$countryCode"
}
