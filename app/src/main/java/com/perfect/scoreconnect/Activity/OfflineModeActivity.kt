package com.perfect.scoreconnect.Activity

import android.app.ProgressDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import androidx.cardview.widget.CardView
import android.graphics.drawable.GradientDrawable
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Adapter.OfflineLoanListAdapter
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Model.AccountModel
import com.perfect.scoreconnect.Model.NoteModel
import com.perfect.scoreconnect.Model.SiteVisitModel
import com.perfect.scoreconnect.R
import com.perfect.scoreconnect.session.BaseActivity
import com.perfect.scoreconnect.session.SessionDialog
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.io.IOException
import java.security.KeyManagementException
import java.security.KeyStore
import java.security.KeyStoreException
import java.security.NoSuchAlgorithmException
import java.security.cert.CertificateException
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.text.SimpleDateFormat
import java.util.Date
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

class OfflineModeActivity : BaseActivity(), View.OnClickListener {

    public var TAG: String = "OfflineModeActivity"
    private var progressDialog: ProgressDialog? = null
    lateinit var dbHelper: DBHandler
    private var result: Boolean? = null
    internal var transactionlist = ArrayList<AccountModel>()
    internal var sitevisitlist = ArrayList<SiteVisitModel>()

    // Filter state (same as OfflineLoanListingActivity)
    var strModule: String? = ""
    var strSubModule: String? = ""
    var strPendingInst: String? = ""
    var strPendingInstname: String? = ""
    var PendingInstcriteria: String? = ">="
    var spinner: Spinner? = null

    // View refs
    private lateinit var tvLastsync: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_offline_mode)
        dbHelper = DBHandler(this)

        tvLastsync = findViewById(R.id.tvLastsync)

        // Top-bar click listeners (original)
        findViewById<View>(R.id.offline_actions).setOnClickListener(this)
        findViewById<View>(R.id.llarchives).setOnClickListener(this)
        findViewById<View>(R.id.lnrLoanListing).setOnClickListener(this)
        findViewById<View>(R.id.imback).setOnClickListener(this)
        findViewById<View>(R.id.imHome).setOnClickListener(this)

        // Refresh button → sync confirmation dialog (original condition)
        findViewById<View>(R.id.btnSyncRefresh).setOnClickListener {
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OfflineModeActivity, R.style.MyDialogTheme)
            dialogBuilder.setMessage("Please do data synchronization while online, to get data for accessing in offline mode.")
                .setCancelable(false)
                .setPositiveButton("SYNC", DialogInterface.OnClickListener { dialog, id ->
                    dataSync()
                    dialog.dismiss()
                })
            val alert = dialogBuilder.create()
            alert.show()
            alert.getButton(DialogInterface.BUTTON_POSITIVE).setTextColor(Color.RED)
        }

        // Back/home visibility (original logic)
        val from = applicationContext.getSharedPreferences(Config.SHARED_PREF14, 0)
        if (!from.getString("From", null).equals("HOME")) {
            findViewById<View>(R.id.imback).visibility = View.GONE
            findViewById<View>(R.id.imHome).visibility = View.GONE
        } else {
            findViewById<View>(R.id.imback).visibility = View.VISIBLE
            findViewById<View>(R.id.imHome).visibility = View.VISIBLE
        }

        // Last sync date (original logic)
        val s = "Last Synced On : " + applicationContext.getSharedPreferences(Config.SHARED_PREF15, 0).getString("LastSync", null)
        if (s.contains("null")) {
            tvLastsync.visibility = View.GONE
        } else {
            tvLastsync.text = s
            tvLastsync.visibility = View.VISIBLE
        }

        // Status picker (EditText popup — hidden spPending kept for reference)
        spinner = findViewById(R.id.spPending)
        val etStatus = findViewById<EditText>(R.id.edt_txt_status)
        etStatus.keyListener = null
        etStatus.setOnClickListener { getStatusCriteria() }

        // Module dropdown (same as OfflineLoanListingActivity)
        val etModule = findViewById<EditText>(R.id.edt_txt_module)
        etModule.keyListener = null
        etModule.setOnClickListener { getModule() }

        // Pending installment dropdown (same as OfflineLoanListingActivity)
        val etPendingInst = findViewById<EditText>(R.id.edt_txt_pendingInstallment)
        etPendingInst.keyListener = null
        etPendingInst.setOnClickListener { getPendingInstallment() }

        // Overdue criteria spinner (inside llOverdue — shown when Installment OD selected)
        val spOverdue = findViewById<Spinner>(R.id.spPendingOverdue)
        val overdueOptions = arrayListOf(">=", "<=", "=", "<", ">")
        spOverdue.adapter = ArrayAdapter(this, R.layout.spinner_item1, overdueOptions)
        spOverdue.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                PendingInstcriteria = when (position) {
                    0 -> ">="
                    1 -> "<="
                    2 -> "="
                    3 -> "<"
                    else -> ">"
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Reset + Search buttons
        findViewById<View>(R.id.btnReset).setOnClickListener(this)
        findViewById<View>(R.id.btnSearch).setOnClickListener(this)

        applyTheme()
    }

    override fun onResume() {
        super.onResume()
        applyTheme()
    }

    override fun onClick(v: View?) {
        when (v?.id) {

            // ── Original conditions unchanged ──────────────────────────────

            R.id.lnrLoanListing -> {
                when (ConnectivityUtils.isConnected(this)) {
                    true -> {
                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OfflineModeActivity, R.style.MyDialogTheme)
                        dialogBuilder.setMessage("You are in online mode, so you can't access it")
                            .setCancelable(false)
                            .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id -> dialog.dismiss() })
                        val alert = dialogBuilder.create()
                        alert.show()
                        alert.getButton(DialogInterface.BUTTON_POSITIVE).setTextColor(Color.BLUE)
                    }
                    false -> {
                        if (ArrayList(dbHelper.readAllUsers()).size != 0) {
                            val i = Intent(this, OfflineLoanListingActivity::class.java)
                            startActivity(i)
                        } else {
                            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OfflineModeActivity, R.style.MyDialogTheme)
                            dialogBuilder.setMessage("No data to display.")
                                .setCancelable(false)
                                .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id -> dialog.dismiss() })
                            val alert = dialogBuilder.create()
                            alert.show()
                            alert.getButton(DialogInterface.BUTTON_POSITIVE).setTextColor(Color.BLUE)
                        }
                    }
                }
            }

            R.id.offline_actions -> {
                offlineSearch()
            }

            R.id.llarchives -> {
                val archsitevisitlist = ArrayList(dbHelper.readAllArchData())
                if (archsitevisitlist.size != 0) {
                    val i = Intent(this, OfflineArchActionSummaryActivity::class.java)
                    startActivity(i)
                } else {
                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OfflineModeActivity, R.style.MyDialogTheme)
                    dialogBuilder.setMessage("No data to display.")
                        .setCancelable(false)
                        .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id -> dialog.dismiss() })
                    val alert = dialogBuilder.create()
                    alert.show()
                    alert.getButton(DialogInterface.BUTTON_POSITIVE).setTextColor(Color.BLUE)
                }
            }

            R.id.imHome -> {
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }

            R.id.imback -> {
                onBackPressed()
            }

            // ── Filter conditions (from OfflineLoanListingActivity) ────────

            R.id.btnSearch -> {
                Config.Utils.hideSoftKeyBoard(this@OfflineModeActivity, v)
                if (!strModule!!.isEmpty()) {
                    if (strPendingInst.equals("1")) {
                        transactionlist = ArrayList(dbHelper.getFitlerFullODData(strSubModule!!, strPendingInst!!))
                    } else if (strPendingInst.equals("0")) {
                        transactionlist = ArrayList(dbHelper.getFitlerInstODData(
                            strSubModule!!, strPendingInst!!,
                            findViewById<EditText>(R.id.edt_txt_pending).text.toString(),
                            PendingInstcriteria!!
                        ))
                    } else {
                        transactionlist = ArrayList(dbHelper.getFitlerOnlyModule(strSubModule!!))
                    }
                    val rv = findViewById<RecyclerView>(R.id.offline_data_list)
                    val cardList = findViewById<CardView>(R.id.cardLoanList)
                    val llNoData = findViewById<View>(R.id.llNoData)
                    if (transactionlist.size != 0) {
                        llNoData?.visibility = View.GONE
                        cardList?.visibility = View.VISIBLE
                        rv.visibility = View.VISIBLE
                        val gson = Gson()
                        val listString = gson.toJson(transactionlist, object : TypeToken<ArrayList<AccountModel>>() {}.type)
                        val jsnarray = JSONArray(listString)
                        rv.layoutManager = GridLayoutManager(this@OfflineModeActivity, 1)
                        rv.setHasFixedSize(true)
                        rv.adapter = OfflineLoanListAdapter(this@OfflineModeActivity, jsnarray)
                    } else {
                        rv.visibility = View.GONE
                        cardList?.visibility = View.GONE
                        llNoData?.visibility = View.VISIBLE
                    }
                } else {
                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OfflineModeActivity, R.style.MyDialogTheme)
                    dialogBuilder.setMessage("Please Select Module.")
                        .setCancelable(false)
                        .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id -> dialog.dismiss() })
                    val alert = dialogBuilder.create()
                    alert.show()
                    alert.getButton(DialogInterface.BUTTON_POSITIVE).setTextColor(Color.RED)
                }
            }

            R.id.btnReset -> {
                Config.Utils.hideSoftKeyBoard(this@OfflineModeActivity, v)
                resetAll()
            }
        }
    }

    // ── Filter helpers (from OfflineLoanListingActivity) ────────────────────

    private fun getModule() {
        if (ConnectivityUtils.isConnected(this)) {
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OfflineModeActivity, R.style.MyDialogTheme)
            dialogBuilder.setMessage("Internet is on, please switch to offline mode to use this feature.")
                .setCancelable(false)
                .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            val alert = dialogBuilder.create()
            alert.show()
            alert.getButton(android.content.DialogInterface.BUTTON_POSITIVE).setTextColor(android.graphics.Color.BLUE)
            return
        }
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.module_popup, null)
            val listView = layout.findViewById<ListView>(R.id.listView)
            builder.setView(layout)
            // Apply dark/light theme to popup
            val _isDark = com.perfect.scoreconnect.Helper.ThemeManager.resolve(this).isDark
            val _dp = resources.displayMetrics.density
            val _bodyBg = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                cornerRadius = 14f * _dp
                setColor(android.graphics.Color.parseColor(if (_isDark) "#162233" else "#FFFFFF"))
            }
            layout.findViewById<android.widget.LinearLayout>(R.id.popup_body)?.background = _bodyBg
            layout.findViewById<android.widget.TextView>(R.id.tv_section_label)
                ?.setTextColor(android.graphics.Color.parseColor(if (_isDark) "#4B5563" else "#9AA3AE"))
            val alertDialog = builder.create()
            layout.findViewById<android.widget.ImageView>(R.id.ivClose)?.setOnClickListener { alertDialog.dismiss() }
            val listItem = resources.getStringArray(R.array.module)
            val _textColor = if (_isDark) android.graphics.Color.WHITE else android.graphics.Color.parseColor("#111827")
            val _dividerColor = android.graphics.Color.parseColor(if (_isDark) "#1E3450" else "#F3F4F6")
            val adapter = object : ArrayAdapter<String>(this, R.layout.spinner_item, android.R.id.text1, listItem.toList()) {
                override fun getView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup): android.view.View {
                    val v = super.getView(position, convertView, parent)
                    (v as? android.widget.TextView)?.apply {
                        setTextColor(_textColor)
                        setBackgroundColor(android.graphics.Color.TRANSPARENT)
                    }
                    return v
                }
            }
            listView.divider = android.graphics.drawable.ColorDrawable(_dividerColor)
            listView.dividerHeight = (1f * _dp).toInt()
            listView.adapter = adapter
            listView.setOnItemClickListener { _, _, position, _ ->
                val value = adapter.getItem(position)
                findViewById<EditText>(R.id.edt_txt_module).setText(value)
                if (position == 0) { strModule = "Member Loan";          strSubModule = "TLML" }
                if (position == 1) { strModule = "Cash Credit Loan";     strSubModule = "TLOD" }
                if (position == 2) { strModule = "Group Deposit Scheme"; strSubModule = "ODGD" }
                alertDialog.dismiss()
            }
            alertDialog.show()
            alertDialog.window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))
        } catch (e: Exception) { e.printStackTrace() }
    }

    private fun getStatusCriteria() {
        try {
            val options = arrayOf(">=", "<=", "=", "<", ">")
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.module_popup, null)
            val listView = layout.findViewById<ListView>(R.id.listView)
            builder.setView(layout)
            // Header text
            layout.findViewById<android.widget.TextView>(R.id.tv_popuptitle)?.text = "Select Status"
            layout.findViewById<android.widget.TextView>(R.id.tv_popup_subtitle)?.text = "Choose comparison criteria"
            layout.findViewById<android.widget.TextView>(R.id.tv_section_label)?.text = "STATUS"
            // Apply dark/light theme
            val _isDark = com.perfect.scoreconnect.Helper.ThemeManager.resolve(this).isDark
            val _dp = resources.displayMetrics.density
            val _bodyBg = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                cornerRadius = 14f * _dp
                setColor(android.graphics.Color.parseColor(if (_isDark) "#162233" else "#FFFFFF"))
            }
            layout.findViewById<android.widget.LinearLayout>(R.id.popup_body)?.background = _bodyBg
            layout.findViewById<android.widget.TextView>(R.id.tv_section_label)
                ?.setTextColor(android.graphics.Color.parseColor(if (_isDark) "#4B5563" else "#9AA3AE"))
            val alertDialog = builder.create()
            layout.findViewById<android.widget.ImageView>(R.id.ivClose)?.setOnClickListener { alertDialog.dismiss() }
            val _textColor = if (_isDark) android.graphics.Color.WHITE else android.graphics.Color.parseColor("#111827")
            val _dividerColor = android.graphics.Color.parseColor(if (_isDark) "#1E3450" else "#F3F4F6")
            val adapter = object : ArrayAdapter<String>(this, R.layout.spinner_item, android.R.id.text1, options.toList()) {
                override fun getView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup): android.view.View {
                    val v = super.getView(position, convertView, parent)
                    (v as? android.widget.TextView)?.apply {
                        setTextColor(_textColor)
                        setBackgroundColor(android.graphics.Color.TRANSPARENT)
                    }
                    return v
                }
            }
            listView.divider = android.graphics.drawable.ColorDrawable(_dividerColor)
            listView.dividerHeight = (1f * _dp).toInt()
            listView.adapter = adapter
            listView.setOnItemClickListener { _, _, which, _ ->
                val selected = options[which]
                PendingInstcriteria = selected
                spinner?.setSelection(which)
                findViewById<EditText>(R.id.edt_txt_status).setText(selected)
                alertDialog.dismiss()
            }
            alertDialog.show()
            alertDialog.window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))
        } catch (e: Exception) { e.printStackTrace() }
    }

    private fun getPendingInstallment() {
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this)
            val inflater1 = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.pendinginst_popup, null)
            val listView = layout.findViewById<ListView>(R.id.listView)
            builder.setView(layout)
            // Apply dark/light theme to popup
            val _isDark = com.perfect.scoreconnect.Helper.ThemeManager.resolve(this).isDark
            val _dp = resources.displayMetrics.density
            val _bodyBg = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                cornerRadius = 14f * _dp
                setColor(android.graphics.Color.parseColor(if (_isDark) "#162233" else "#FFFFFF"))
            }
            layout.findViewById<android.widget.LinearLayout>(R.id.popup_body)?.background = _bodyBg
            layout.findViewById<android.widget.TextView>(R.id.tv_section_label)
                ?.setTextColor(android.graphics.Color.parseColor(if (_isDark) "#4B5563" else "#9AA3AE"))
            val alertDialog = builder.create()
            layout.findViewById<android.widget.ImageView>(R.id.ivClose)?.setOnClickListener { alertDialog.dismiss() }
            val listItem = resources.getStringArray(R.array.pending_inst)
            val _textColor = if (_isDark) android.graphics.Color.WHITE else android.graphics.Color.parseColor("#111827")
            val _dividerColor = android.graphics.Color.parseColor(if (_isDark) "#1E3450" else "#F3F4F6")
            val adapter = object : ArrayAdapter<String>(this, R.layout.spinner_item, android.R.id.text1, listItem.toList()) {
                override fun getView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup): android.view.View {
                    val v = super.getView(position, convertView, parent)
                    (v as? android.widget.TextView)?.apply {
                        setTextColor(_textColor)
                        setBackgroundColor(android.graphics.Color.TRANSPARENT)
                    }
                    return v
                }
            }
            listView.divider = android.graphics.drawable.ColorDrawable(_dividerColor)
            listView.dividerHeight = (1f * _dp).toInt()
            listView.adapter = adapter
            listView.setOnItemClickListener { _, _, position, _ ->
                val value = adapter.getItem(position)
                findViewById<EditText>(R.id.edt_txt_pendingInstallment).setText(value)
                if (position == 0) {
                    strPendingInst = "1"
                    strPendingInstname = "Full OD"
                    findViewById<View>(R.id.llStatusColumn).visibility = View.GONE
                }
                if (position == 1) {
                    strPendingInst = "0"
                    strPendingInstname = "Installment OD"
                    findViewById<View>(R.id.llStatusColumn).visibility = View.VISIBLE
                }
                alertDialog.dismiss()
            }
            alertDialog.show()
            alertDialog.window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))
        } catch (e: Exception) { e.printStackTrace() }
    }

    private fun resetAll() {
        findViewById<EditText>(R.id.edt_txt_module).text = null
        findViewById<EditText>(R.id.edt_txt_pendingInstallment).text = null
        findViewById<EditText>(R.id.edt_txt_pending).text = null
        findViewById<EditText>(R.id.edt_txt_status).text = null
        findViewById<View>(R.id.llStatusColumn).visibility = View.GONE
        strModule = ""
        strSubModule = ""
        strPendingInst = ""
        PendingInstcriteria = ">="
        spinner?.setSelection(0)
        findViewById<Spinner>(R.id.spPendingOverdue).setSelection(0)
        // Hide results and empty state on reset
        findViewById<View>(R.id.llNoData)?.visibility = View.GONE
        findViewById<CardView>(R.id.cardLoanList)?.visibility = View.GONE
        findViewById<RecyclerView>(R.id.offline_data_list)?.visibility = View.GONE
    }

    // ── Original functions unchanged ─────────────────────────────────────────

    private fun applyTheme() {
        val c = com.perfect.scoreconnect.Helper.ThemeManager.resolve(this)
        val isDark = c.isDark

        val rootBg       = com.perfect.scoreconnect.Helper.ThemeManager.parseColor(if (isDark) "#0D1B2E" else "#F3F4F6")
        val topBarBg     = com.perfect.scoreconnect.Helper.ThemeManager.parseColor(if (isDark) "#162233" else "#FFFFFF")
        val cardBg       = com.perfect.scoreconnect.Helper.ThemeManager.parseColor(if (isDark) "#162233" else "#FFFFFF")
        val boxBg        = com.perfect.scoreconnect.Helper.ThemeManager.parseColor(if (isDark) "#1E2D42" else "#FFFFFF")
        val boxBorder    = com.perfect.scoreconnect.Helper.ThemeManager.parseColor(if (isDark) "#2A3F5C" else "#E5E7EB")
        val textPrimary  = com.perfect.scoreconnect.Helper.ThemeManager.parseColor(c.textPrimary)
        val tvresetLabel  = com.perfect.scoreconnect.Helper.ThemeManager.parseColor(c.textPrimary)
        val textHint     = com.perfect.scoreconnect.Helper.ThemeManager.parseColor(c.inputHintColor)
        val dp = resources.displayMetrics.density

        fun boxDrawable(): GradientDrawable = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 12f * dp
            setColor(boxBg)
            setStroke((1f * dp).toInt(), boxBorder)
        }

        val toolbarBg  = if (isDark) "#0A1623" else "#FFFFFF"
        val toolbarBdr = if (isDark) "#1A2E45" else "#E5E9EE"
        val btnBg      = if (isDark) "#1E3450" else "#FFFFFF"
        val btnBdr     = if (isDark) "#2A4060" else "#DDE4EE"

        // Root background
        findViewById<View>(R.id.rl_main)?.setBackgroundColor(rootBg)

        // Top bar — styled shape matching other screens
        val toolbarShape = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(android.graphics.Color.parseColor(toolbarBg))
            setStroke((1f * dp).toInt(), android.graphics.Color.parseColor(toolbarBdr))
        }
        findViewById<android.widget.LinearLayout>(R.id.offlineTopBar)?.background = toolbarShape

        // Title
        findViewById<android.widget.TextView>(R.id.tvOfflineTitle)?.setTextColor(textPrimary)

        // Back button — same styled shape + tint as other screens
        val btnShape = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 10f * dp
            setColor(android.graphics.Color.parseColor(btnBg))
            setStroke((1f * dp).toInt(), android.graphics.Color.parseColor(btnBdr))
        }
        findViewById<android.widget.ImageView>(R.id.imback)?.apply {
            background = btnShape
            imageTintList = if (isDark)
                android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE) else null
        }

        // Top bar icon buttons — same shape + tint as back button
        listOf(R.id.offline_actions, R.id.llarchives).forEach { id ->
            val btnShape2 = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 10f * dp
                setColor(android.graphics.Color.parseColor(btnBg))
                setStroke((1f * dp).toInt(), android.graphics.Color.parseColor(btnBdr))
            }
            findViewById<android.widget.ImageView>(id)?.apply {
                background = btnShape2
                imageTintList = if (isDark)
                    android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE) else null
            }
        }

        // Last synced card
        findViewById<CardView>(R.id.cardLastSynced)?.setCardBackgroundColor(cardBg)
        findViewById<android.widget.TextView>(R.id.tvLastSyncedLabel)?.setTextColor(textPrimary)
        findViewById<android.widget.TextView>(R.id.tvresetLabel)?.setTextColor(textPrimary)
        findViewById<android.widget.TextView>(R.id.tvLastsync)?.setTextColor(textHint)

        // Filter boxes
        listOf(R.id.llModuleBox, R.id.llStatusBox, R.id.llPendingInstBox).forEach {
            findViewById<View>(it)?.background = boxDrawable()
        }


        // Filter EditTexts
        listOf(R.id.edt_txt_module, R.id.edt_txt_status, R.id.edt_txt_pendingInstallment).forEach {
            val et = findViewById<EditText>(it)
            et?.setTextColor(textPrimary)
            et?.setHintTextColor(textHint)
        }

        // Reset button box
        findViewById<View>(R.id.btnReset)?.background = boxDrawable()

        // Overdue row
        findViewById<View>(R.id.llOverdue)?.background = boxDrawable()
        findViewById<EditText>(R.id.edt_txt_pending)?.setTextColor(textPrimary)
        findViewById<EditText>(R.id.edt_txt_pending)?.setHintTextColor(textHint)

        // Loan list card
        findViewById<CardView>(R.id.cardLoanList)?.setCardBackgroundColor(cardBg)
    }

    fun offlineSearch() {
        sitevisitlist = ArrayList(dbHelper.readAllData())
        if (sitevisitlist.size != 0) {
            val i = Intent(this, OfflineActionSummaryActivity::class.java)
            startActivity(i)
        } else {
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OfflineModeActivity, R.style.MyDialogTheme)
            dialogBuilder.setMessage("No data to display.")
                .setCancelable(false)
                .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id -> dialog.dismiss() })
            val alert = dialogBuilder.create()
            alert.show()
            alert.getButton(DialogInterface.BUTTON_POSITIVE).setTextColor(Color.BLUE)
        }
    }

    private fun dataSync() {
        when (ConnectivityUtils.isConnected(this)) {
            true -> {
                val CommonAPIpref: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                val CommonAPIURLpref: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                val CommonCodepref: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)
                progressDialog = ProgressDialog(this@OfflineModeActivity, R.style.Progress)
                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialog!!.setCancelable(false)
                progressDialog!!.setIndeterminate(true)
                progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                progressDialog!!.show()
                try {
                    val client = OkHttpClient.Builder().sslSocketFactory(getSSLSocketFactory()).hostnameVerifier(getHostnameVerifier()).build()
                    val gson = GsonBuilder().setLenient().create()
                    val retrofit = Retrofit.Builder().baseUrl(Config.BASE_URL)
                        .addConverterFactory(ScalarsConverterFactory.create())
                        .addConverterFactory(GsonConverterFactory.create(gson))
                        .client(client).build()
                    val sharedPref1: SharedPreferences = getSharedPreferences(Config.SHARED_PREF1, 0)
                    var odmonuser = sharedPref1.getString("FK_OdMonUsers", null)
                    val apiService = retrofit.create(ApiInterface::class.java)
                    val requestObject1 = JSONObject()
                    var token1: String = ""
                    try {
                        requestObject1.put("FK_OdMonUsers", odmonuser)
                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1 = TokenSP.getString("Token", null)!!
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        Log.e(TAG, "requestObject1   293   $requestObject1")
                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        Snackbar.make(findViewById(R.id.rl_main), " Some technical issues.", Snackbar.LENGTH_SHORT).show()
                    }
                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getOffLineProcessDataDetails("perfect_url", token1, body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response: Response<String>) {
                            try {
                                Log.e(TAG, "response   293   " + response.body())
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response.body())
                                if (jObject.getString("StatusCode") == "0") {
                                    dbHelper.deleteOfflineData()
                                    val jobjt = jObject.getJSONObject("OffLineProcessDataDetails")
                                    val jobjtArray = jobjt.getJSONArray("OffLineProcessDataDetailsList")
                                    for (i in 0..jobjtArray.length() - 1) {
                                        val jsonObject = jobjtArray.getJSONObject(i)
                                        result = dbHelper.insertCustomer(AccountModel(
                                            branchcode = jsonObject.getString("BranchCode"),
                                            branchname = jsonObject.getString("BraName"),
                                            cusname = jsonObject.getString("CusName"),
                                            cusaddress = jsonObject.getString("ParentName") + "\n" + jsonObject.getString("CusAddress1") + "\n" + jsonObject.getString("Place") + "\n" + jsonObject.getString("Post") + "\n" + jsonObject.getString("District"),
                                            mobilenumber = jsonObject.getString("CusMobile"),
                                            email = jsonObject.getString("Email"),
                                            submodule = jsonObject.getString("SubModule"),
                                            fkaccountno = jsonObject.getString("Fk_AccountNo"),
                                            loannumber = jsonObject.getString("AccountNo"),
                                            startdate = jsonObject.getString("StartDate"),
                                            duedate = jsonObject.getString("DueDate"),
                                            period = jsonObject.getString("Period"),
                                            sanctionamount = jsonObject.getString("SanctionAmount"),
                                            balance = jsonObject.getString("Balance"),
                                            prndueamount = jsonObject.getString("PrnDueAmount"),
                                            pendinginst = jsonObject.getString("PendingInst"),
                                            interest = jsonObject.getString("Interest"),
                                            penalinterest = jsonObject.getString("PenalInterest"),
                                            totalexp = jsonObject.getString("TotalExp"),
                                            taxamount = jsonObject.getString("TaxAmount"),
                                            totaldue = jsonObject.getString("TotalDue"),
                                            typename = jsonObject.getString("TypeName"),
                                            typecode = jsonObject.getString("TypeCode"),
                                            odstatus = jsonObject.getString("ODStatus"),
                                            membernumb = jsonObject.getString("ShareNumber")
                                        ))
                                    }
                                    NoteSync()
                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OfflineModeActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage("Token Mismatch").setCancelable(false)
                                        .setPositiveButton("OK") { dialog, _ -> dialog.dismiss(); dologoutchanges(); startActivity(Intent(this@OfflineModeActivity, SplashActivity::class.java)) }
                                    val alert = dialogBuilder.create(); alert.show()
                                    alert.getButton(DialogInterface.BUTTON_POSITIVE).setTextColor(Color.RED)
                                } else {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OfflineModeActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage("Data synchronization failed.").setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id -> dialog.dismiss() })
                                    val alert = dialogBuilder.create(); alert.show()
                                    alert.getButton(DialogInterface.BUTTON_POSITIVE).setTextColor(Color.RED)
                                }
                            } catch (e: Exception) {
                                progressDialog!!.dismiss()
                                Snackbar.make(findViewById(R.id.rl_main), " Some technical issues.", Snackbar.LENGTH_SHORT).show()
                                e.printStackTrace()
                            }
                        }
                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            progressDialog!!.dismiss()
                            Snackbar.make(findViewById(R.id.rl_main), " Some technical issues.", Snackbar.LENGTH_SHORT).show()
                        }
                    })
                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    Snackbar.make(findViewById(R.id.rl_main), " Some technical issues.", Snackbar.LENGTH_SHORT).show()
                }
            }
            false -> {
                Snackbar.make(findViewById(R.id.rl_main), "No Internet Connection!!", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun NoteSync() {
        when (ConnectivityUtils.isConnected(this)) {
            true -> {
                val CommonAPIpref: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                val CommonAPIURLpref: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                val CommonCodepref: SharedPreferences = applicationContext.getApplicationContext().getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)
                progressDialog = ProgressDialog(this@OfflineModeActivity, R.style.Progress)
                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialog!!.setCancelable(false)
                progressDialog!!.setIndeterminate(true)
                progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                progressDialog!!.show()
                try {
                    val client = OkHttpClient.Builder().sslSocketFactory(getSSLSocketFactory()).hostnameVerifier(getHostnameVerifier()).build()
                    val gson = GsonBuilder().setLenient().create()
                    val retrofit = Retrofit.Builder().baseUrl(Config.BASE_URL)
                        .addConverterFactory(ScalarsConverterFactory.create())
                        .addConverterFactory(GsonConverterFactory.create(gson))
                        .client(client).build()
                    val sharedPref1: SharedPreferences = getSharedPreferences(Config.SHARED_PREF1, 0)
                    var odmonuser = sharedPref1.getString("FK_OdMonUsers", null)
                    val apiService = retrofit.create(ApiInterface::class.java)
                    val requestObject1 = JSONObject()
                    var token1: String = ""
                    try {
                        val TokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1 = TokenSP.getString("Token", null)!!
                        val sharedPref: SharedPreferences = getSharedPreferences(Config.SHARED_PREF1, 0)
                        requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("Reqmode", "25")
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        Log.e(TAG, "requestObject1  506   $requestObject1")
                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        Snackbar.make(findViewById(R.id.rl_main), " Some technical issues.", Snackbar.LENGTH_SHORT).show()
                    }
                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call = apiService.getAgentNoteHistoryDetailedList("perfect_url", token1, body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(call: retrofit2.Call<String>, response: Response<String>) {
                            try {
                                progressDialog!!.dismiss()
                                Log.e(TAG, "response  5062   " + response.body())
                                val jObject = JSONObject(response.body())
                                if (jObject.getString("StatusCode") == "0") {
                                    dbHelper.deleteNoteHistoryData()
                                    val jobjt = jObject.getJSONObject("AgentNoteHistoryDetailedList")
                                    val jobjtArray = jobjt.getJSONArray("AgentNoteHistoryList")
                                    Log.e(TAG, "jobjtArray  5063 $jobjtArray")
                                    for (i in 0..jobjtArray.length() - 1) {
                                        val jsonObject = jobjtArray.getJSONObject(i)
                                        result = dbHelper.insertNote(NoteModel(
                                            agentnote = jsonObject.getString("AgentNote"),
                                            customernote = jsonObject.getString("CustomerNote"),
                                            agentnotetype = jsonObject.getString("AgentNoteType"),
                                            customernotetype = jsonObject.getString("CustomerType")
                                        ))
                                    }
                                    val sdf = SimpleDateFormat("dd-MM-yyyy hh:mm a")
                                    val currentDate = sdf.format(Date())
                                    val currentDateSP = applicationContext.getSharedPreferences(Config.SHARED_PREF15, 0)
                                    val currentDateEditer = currentDateSP.edit()
                                    currentDateEditer.putString("LastSync", currentDate)
                                    currentDateEditer.commit()
                                    tvLastsync.text = "Last Synced On : $currentDate"
                                    tvLastsync.visibility = View.VISIBLE
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OfflineModeActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage("Data synchronized Successfully.").setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id -> dialog.dismiss() })
                                    val alert = dialogBuilder.create(); alert.show()
                                    alert.getButton(DialogInterface.BUTTON_POSITIVE).setTextColor(Color.RED)
                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OfflineModeActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage("Token Mismatch").setCancelable(false)
                                        .setPositiveButton("OK") { dialog, _ -> dialog.dismiss(); dologoutchanges(); startActivity(Intent(this@OfflineModeActivity, SplashActivity::class.java)) }
                                    val alert = dialogBuilder.create(); alert.show()
                                    alert.getButton(DialogInterface.BUTTON_POSITIVE).setTextColor(Color.RED)
                                } else {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(this@OfflineModeActivity, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage("Data synchronization failed.").setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id -> dialog.dismiss() })
                                    val alert = dialogBuilder.create(); alert.show()
                                    alert.getButton(DialogInterface.BUTTON_POSITIVE).setTextColor(Color.RED)
                                }
                            } catch (e: Exception) {
                                progressDialog!!.dismiss()
                                Snackbar.make(findViewById(R.id.rl_main), " Some technical issues.", Snackbar.LENGTH_SHORT).show()
                                e.printStackTrace()
                            }
                        }
                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            progressDialog!!.dismiss()
                            Snackbar.make(findViewById(R.id.rl_main), " Some technical issues.", Snackbar.LENGTH_SHORT).show()
                        }
                    })
                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    Snackbar.make(findViewById(R.id.rl_main), " Some technical issues.", Snackbar.LENGTH_SHORT).show()
                }
            }
            false -> {
                Snackbar.make(findViewById(R.id.rl_main), "No Internet Connection!!", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun getHostnameVerifier(): HostnameVerifier {
        return HostnameVerifier { hostname, session -> true }
    }

    private fun getWrappedTrustManagers(trustManagers: Array<TrustManager>): Array<TrustManager> {
        val originalTrustManager = trustManagers[0] as X509TrustManager
        return arrayOf(object : X509TrustManager {
            override fun getAcceptedIssuers(): Array<X509Certificate> = originalTrustManager.acceptedIssuers
            override fun checkClientTrusted(certs: Array<X509Certificate>?, authType: String) {
                try { if (certs != null && certs.isNotEmpty()) certs[0].checkValidity() else originalTrustManager.checkClientTrusted(certs, authType) } catch (e: CertificateException) { Log.w("checkClientTrusted", e.toString()) }
            }
            override fun checkServerTrusted(certs: Array<X509Certificate>?, authType: String) {
                try { if (certs != null && certs.isNotEmpty()) certs[0].checkValidity() else originalTrustManager.checkServerTrusted(certs, authType) } catch (e: CertificateException) { Log.w("checkServerTrusted", e.toString()) }
            }
        })
    }

    @Throws(CertificateException::class, KeyStoreException::class, IOException::class, NoSuchAlgorithmException::class, KeyManagementException::class)
    private fun getSSLSocketFactory(): SSLSocketFactory {
        val cf = CertificateFactory.getInstance("X.509")
        val caInput = applicationContext.assets.open(Config.CERT_NAME)
        val ca = cf.generateCertificate(caInput)
        caInput.close()
        val keyStore = KeyStore.getInstance("BKS")
        keyStore.load(null, null)
        keyStore.setCertificateEntry("ca", ca)
        val tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm())
        tmf.init(keyStore)
        val sslContext = SSLContext.getInstance("TLS")
        sslContext.init(null, getWrappedTrustManagers(tmf.trustManagers), null)
        return sslContext.socketFactory
    }

    private fun dologoutchanges() {
        val loginSP = applicationContext.getSharedPreferences(Config.SHARED_PREF, 0)
        loginSP.edit().putString("loginsession", "No").commit()
        applicationContext.getSharedPreferences(Config.SHARED_PREF1, 0).edit().putString("FK_OdMonUsersEditer", "").commit()
        applicationContext.getSharedPreferences(Config.SHARED_PREF2, 0).edit().putString("FK_Customer", "").commit()
        applicationContext.getSharedPreferences(Config.SHARED_PREF3, 0).edit().putString("Token", "").commit()
        applicationContext.getSharedPreferences(Config.SHARED_PREF4, 0).edit().putString("CustomerName", "").commit()
        applicationContext.getSharedPreferences(Config.SHARED_PREF5, 0).edit().putString("ID_Area", "").commit()
        applicationContext.getSharedPreferences(Config.SHARED_PREF6, 0).edit().putString("AreaName", "").commit()
        applicationContext.getSharedPreferences(Config.SHARED_PREF7, 0).edit().putString("TypeCode", "").commit()
        applicationContext.getSharedPreferences(Config.SHARED_PREF8, 0).edit().putString("TypeName", "").commit()
        applicationContext.getSharedPreferences(Config.SHARED_PREF9, 0).edit().putString("SubModule", "").commit()
        applicationContext.getSharedPreferences(Config.SHARED_PREF10, 0).edit().putString("Branch", "").commit()
        applicationContext.getSharedPreferences(Config.SHARED_PREF11, 0).edit().putString("Designation", "").commit()
        applicationContext.getSharedPreferences(Config.SHARED_PREF, 0).edit().putString("CusImage", "").commit()
        applicationContext.getSharedPreferences(Config.SHARED_PREF13, 0).edit().putString("Mpin", "").commit()
        applicationContext.getSharedPreferences(Config.SHARED_PREF14, 0).edit().putString("From", "").commit()
        applicationContext.getSharedPreferences(Config.SHARED_PREF15, 0).edit().putString("LastSync", "").commit()
        dbHelper = DBHandler(this)
        dbHelper.deleteOfflineData()
        dbHelper.deleteSiteVisitData()
        dbHelper.deleteArchSiteVisitData()
    }

    override fun onBackPressed() {
        val from = applicationContext.getSharedPreferences(Config.SHARED_PREF14, 0)
        if (from.getString("From", null) == "HOME") {
            val i = Intent(this, HomeActivity::class.java)
            startActivity(i)
            finish()
        } else {
            quit()
        }
    }

    private fun quit() {
        try {
            val dialog1 = com.google.android.material.bottomsheet.BottomSheetDialog(this, R.style.CompactBottomSheetDialog)
            dialog1.setContentView(R.layout.quit_popup)
            dialog1.setCancelable(false)
            com.perfect.scoreconnect.Helper.PopupThemeHelper.applyQuitLogout(
                dialog1.findViewById<android.view.View>(R.id.rl_main)!!,
                com.perfect.scoreconnect.Helper.ThemeManager.isDarkMode(this),
                dialog1.window
            )

            val btn_Yes = dialog1.findViewById<Button>(R.id.btn_Yes)!!
            val btn_No  = dialog1.findViewById<Button>(R.id.btn_No)!!
            btn_No.setOnClickListener { dialog1.dismiss() }
            btn_Yes.setOnClickListener {
                dialog1.dismiss()
                finish()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
                    finishAffinity()
                }
            }
            dialog1.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
