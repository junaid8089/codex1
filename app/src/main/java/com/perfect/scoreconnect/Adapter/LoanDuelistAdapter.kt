package com.perfect.scoreconnect.Adapter


import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager.widget.ViewPager
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Activity.LoanDetailsActivity
import com.perfect.scoreconnect.Activity.OfflineModeActivity
import com.perfect.scoreconnect.Activity.SitevisitRemarkActivity
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Helper.ItemClickListener
import com.perfect.scoreconnect.Model.UserDetailsListItem
import com.perfect.scoreconnect.Model.UserList
import com.perfect.scoreconnect.R
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.security.KeyStore
import java.security.cert.CertificateException
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.text.DecimalFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager


class LoanDuelistAdapter(internal var context: Context, internal var jsonArray: JSONArray, internal var strUsername: String, internal var isDark: Boolean = false) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    internal var jsonObject: JSONObject? = null
    var viewpager: ViewPager? = null
    private var progressDialog: ProgressDialog? = null
    private var array_sort1 = java.util.ArrayList<UserDetailsListItem>()
    var Useradapter: UserListViewAdapter? = null
    var jsArray = JSONArray()
    val TAG: String = "LoanDuelistAdapter"
    lateinit var dbHelper: DBHandler
    var lstChk = ArrayList<String>()
    var sharedPreferences: SharedPreferences? = null
    private var clickListener: ItemClickListener? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        sharedPreferences = context.getSharedPreferences("AccountNo", MODE_PRIVATE)
        val v = LayoutInflater.from(parent.context).inflate(R.layout.overdue_list, parent, false)
        return MainViewHolder(v)
    }

    @SuppressLint("ResourceAsColor")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            val editor = sharedPreferences!!.edit()
            editor.clear()
            editor.commit()

            jsonObject = jsonArray.getJSONObject(position)

            if (holder is MainViewHolder) {

                applyRowTheme(holder)
                holder.tvStatus.visibility = View.GONE
                holder.tvStatus.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0)
                holder.tvStatus.setBackgroundResource(R.drawable.defaulter_status_blue_bg)
                holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.defaulter_primary))
                holder.tvPending.setTextColor(ContextCompat.getColor(context, if (isDark) R.color.defaulter_primary1 else R.color.defaulter_green))
                holder.tvLastcall.visibility = View.VISIBLE
                holder.tvLastvisit.visibility = View.GONE

                holder.tvAvatar.setBackgroundResource(
                    when (position % 3) {
                        1 -> R.drawable.defaulter_avatar_pink_bg
                        2 -> R.drawable.defaulter_avatar_gold_bg
                        else -> R.drawable.defaulter_avatar_blue_bg
                    }
                )

                if (position == 0) {
                    Log.e(TAG, "00000011  :  POS 0  :  " + jsonObject!!.getString("Fk_AccountNo"))
                }
                if (position == 1) {
                    Log.e(TAG, "00000022  : POS 1  :  " + jsonObject)
                }

                if (jsonObject!!.getString("LoanNew").equals("true")) {
                    holder.imNew.visibility = View.VISIBLE
                } else {
                    holder.imNew.visibility = View.INVISIBLE
                }

                if (jsonObject!!.getString("LastCallDays").equals("0")) {
                    holder.tvLastcall.visibility = View.GONE
                } else if (jsonObject!!.getString("LastCallDays").equals("-5")) {
                    holder.tvLastcall.text = "Last call: Today"
                } else {
                    holder.tvLastcall.text =
                        "Last call: " + jsonObject!!.getString("LastCallDays") + " Days ago."
                }

                if (!jsonObject!!.getString("LastSiteVisitDate").isEmpty()) {
                    holder.tvLastvisit.visibility = View.VISIBLE
                    holder.tvLastvisit.text =
                        "Last Site visited On: " + jsonObject!!.getString("LastSiteVisitDate")
                }

                holder.tvLoanid.text = "" + jsonObject!!.getString("AccountNo")
                holder.tvName.text = jsonObject!!.getString("Custname")
                holder.tvAvatar.text = jsonObject!!.getString("Custname").trim().take(1).toUpperCase(Locale.US)
                holder.tvMemberNo.text = "" + jsonObject!!.getString("MemberNumber") + ""

                if (jsonObject!!.getInt("PendingInstalments") == 0) {
                    holder.tvPending!!.setTextColor(ContextCompat.getColor(context!!, R.color.defaulter_green))
                }
                holder.tvPending.text = "" + jsonObject!!.getInt("PendingInstalments")

                if (jsonObject!!.getString("Status").equals("0")) {
                    if (jsonObject!!.getString("CallStatus").equals("0")) {
                        holder.tvStatus.visibility = View.GONE
                        holder.rl_main.setCardBackgroundColor(ContextCompat.getColor(context, R.color.defaulter_card))
                    }
                } else if (jsonObject!!.getString("Status").equals("2")) {
                    holder.tvStatus.text = "Site visited"
                    holder.tvStatus.visibility = View.VISIBLE
                    holder.tvStatus.setBackgroundResource(R.drawable.defaulter_status_blue_bg)
                    holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.defaulter_primary))
                    holder.tvStatus.setCompoundDrawablesWithIntrinsicBounds(R.drawable.loan_site_visited, 0, 0, 0)
                } else if (jsonObject!!.getString("Status").equals("1")) {
                    // please don't comment this condition its mandatory
                    if (jsonObject!!.getString("CallStatus").equals("0")) {
                        holder.tvStatus.visibility = View.GONE
                        holder.rl_main.setCardBackgroundColor(ContextCompat.getColor(context, R.color.colorWhite))
                    } else if (jsonObject!!.getString("CallStatus").equals("2")) {
                        Log.i("Status", jsonObject!!.getString("CallStatus"))
                        holder.tvStatus.text = "Not Connected"
                        holder.tvStatus.visibility = View.VISIBLE
                        holder.tvStatus.setBackgroundResource(R.drawable.defaulter_status_red_bg)
                        holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.defaulter_red))
                        holder.rl_main.setCardBackgroundColor(ContextCompat.getColor(context, R.color.defaulter_card))
                    } else if (jsonObject!!.getString("CallStatus").equals("1")) {
                        Log.i("Status", jsonObject!!.getString("CallStatus"))
                        holder.tvStatus.text = "Attended"
                        holder.tvStatus.visibility = View.VISIBLE
                        holder.tvStatus.setBackgroundResource(R.drawable.defaulter_status_green_bg)
                        holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.defaulter_green))
                        holder.rl_main.setCardBackgroundColor(ContextCompat.getColor(context, R.color.defaulter_card))
                    } else if (jsonObject!!.getString("CallStatus").equals("3")) {
                        Log.i("Status", jsonObject!!.getString("CallStatus"))
                        holder.tvStatus.text = "Not Attended"
                        holder.tvStatus.visibility = View.VISIBLE
                        holder.tvStatus.setBackgroundResource(R.drawable.defaulter_status_orange_bg)
                        holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.defaulter_orange))
                        holder.rl_main.setCardBackgroundColor(ContextCompat.getColor(context, R.color.defaulter_card))
                    } else {
                        holder.rl_main.setCardBackgroundColor(ContextCompat.getColor(context, R.color.defaulter_card))
                    }
                }

                if (jsonObject!!.getString("SiteVisitRequest").equals("2")) {
                    holder.llNeedsitevisit.visibility = View.VISIBLE
                    holder.tvLastvisit.visibility = View.GONE
                }
                // please don't comment this condition its mandatory
                else if (jsonObject!!.getString("SiteVisitRequest").equals("0")) {
                    holder.llNeedsitevisit.visibility = View.GONE
                    holder.tvLastvisit.visibility = View.GONE
                }

                val s = jsonObject!!.getString("TotalDueAmount")
                val p = s.indexOf('.')
                if (p >= 0) {
                    val left = s.substring(0, p)
                    val right = s.substring(p + 1)
                    if (right.equals("0")) {
                        holder.tvAmount.text = "Rs " + commSeperator(left)
                    } else {
                        holder.tvAmount.text = "Rs " + commSeperator(left) + "." + right
                    }
                }

                // ── Set Intimation button: restore state and handle click ──
                val accountNo = jsonObject!!.getString("AccountNo")
                val isSelected = lstChk.contains(accountNo)
                updateIntimationButton(holder, isSelected)

                holder.llSetIntimation.setOnClickListener {
                    val accNo = jsonArray.getJSONObject(position).getString("AccountNo")
                    val nowSelected = !lstChk.contains(accNo)
                    if (nowSelected) lstChk.add(accNo) else lstChk.remove(accNo)
                    val json = Gson().toJson(lstChk)
                    sharedPreferences!!.edit().putString("Set", json).apply()
                    updateIntimationButton(holder, nowSelected)
                    Log.e(TAG, "lstChk_size  ${lstChk.size}")
                }

                // ── Card click ──
                holder.lnLayout!!.setOnClickListener {
                    clickListener!!.onClick(position, "LoanListClick")
                }

                // ── Notification icon ──
                holder.imgNotification.setOnClickListener {
                    // LoanNotificaationPopup("" + jsonArray.getJSONObject(position).getString("AccountNo"))
                }

                // ── Site visit click ──
                holder.llNeedsitevisit!!.setOnClickListener {
                    clickListener!!.onClick(position, "LoanSiteVisitClick")
                }
            }

        } catch (e: Exception) {
            e.printStackTrace()
            Log.e(TAG, "001122444  " + e.toString())
        }
    }

    // ── Toggle the Set Intimation pill appearance ──
    private fun updateIntimationButton(holder: MainViewHolder, selected: Boolean) {
        holder.llSetIntimation.isSelected = selected
        if (selected) {
            holder.tvIntimationLabel.text = "Selected"
            holder.tvIntimationLabel.setTextColor(Color.WHITE)
            holder.imgIntimationIcon.setColorFilter(Color.WHITE)
        } else {
            holder.tvIntimationLabel.text = "Set Intimation"
            holder.tvIntimationLabel.setTextColor(Color.parseColor("#888888"))
            holder.imgIntimationIcon.setColorFilter(Color.parseColor("#888888"))
        }
    }

    private fun LoanNotificaationPopup(AccountNo: String) {
        try {
            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context)
            val inflater1 = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.notification_popup, null)

            val btnSubmit = layout.findViewById<Button>(R.id.btnSubmit)
            val rv_recycler_view = layout.findViewById<RecyclerView>(R.id.rv_recycler_view)
            val tv_agentnote = layout.findViewById<EditText>(R.id.tv_agentnote)

            builder.setView(layout)
            val alertDialog = builder.create()

            getTabData(layout, rv_recycler_view)
            tv_agentnote.setText("Loan Account : $AccountNo")
            btnSubmit.setOnClickListener {
                CheckValidation(tv_agentnote, alertDialog)
            }
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun CheckValidation(tv_agentnote: EditText, alertDialog: AlertDialog) {
        val jsUserList = context.getSharedPreferences(Config.SHARED_PREF22, 0)
        val jsData = jsUserList.getString("jsData", null)
        if (tv_agentnote.text.toString().isEmpty()) {
            tv_agentnote.setError("Please Enter notification note")
        } else if (jsData == null) {
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context, R.style.MyDialogTheme)
            dialogBuilder.setMessage("Please select recipient.")
                .setCancelable(false)
                .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, id -> dialog.dismiss() })
            val alert = dialogBuilder.create()
            alert.show()
            alert.getButton(DialogInterface.BUTTON_POSITIVE).setTextColor(Color.RED)
        } else {
            getNotificationResult(jsData, tv_agentnote, alertDialog)
        }
    }

    private fun getNotificationResult(jsData: String?, tv_agentnote: EditText, alertDialog: AlertDialog) {
        val userListData = context!!.getSharedPreferences(Config.SHARED_PREF22, 0)
        userListData.edit().clear().apply()

        when (ConnectivityUtils.isConnected(context)) {
            true -> {
                val CommonAPI = context!!.applicationContext
                    .getSharedPreferences(Config.SHARED_PREF32, 0).getString("CommonAPI", null)
                val CommonAPIURL = context!!.applicationContext
                    .getSharedPreferences(Config.SHARED_PREF33, 0).getString("CommonAPIURL", null)
                val commonCode = context!!.applicationContext
                    .getSharedPreferences(Config.SHARED_PREF30, 0).getString("commonappcode", null)
                try {
                    progressDialog = ProgressDialog(context, R.style.Progress)
                    progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                    progressDialog!!.setCancelable(false)
                    progressDialog!!.setIndeterminate(true)
                    progressDialog!!.setIndeterminateDrawable(context.resources.getDrawable(R.drawable.progress))
                    progressDialog!!.show()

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
                    var token1 = ""
                    try {
                        jsArray = JSONArray()
                        val TokenSP = context.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1 = TokenSP.getString("Token", null)!!
                        val sharedPref = context.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val formattedDate = SimpleDateFormat("yyyy-MM-dd").format(Calendar.getInstance().time)
                        jsArray = JSONArray(jsData)

                        requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("TransDate", formattedDate)
                        requestObject1.put("List", jsArray)
                        requestObject1.put("NotificationMessage", tv_agentnote.text.toString())
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        Log.e(TAG, "requestObject1   $requestObject1")
                    } catch (e: java.lang.Exception) {
                        e.printStackTrace()
                    }

                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getNotificationData("perfect_url", token1, body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(call: Call<String>?, response: Response<String>?) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response!!.body())
                                when (jObject.getString("StatusCode")) {
                                    "0" -> {
                                        val jsonObj = jObject.getJSONObject("notificationDetailsUpdateInfo")
                                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context, R.style.MyDialogTheme)
                                        dialogBuilder.setIcon(R.drawable.applogo)
                                        dialogBuilder.setTitle(R.string.app_name)
                                        dialogBuilder.setMessage(jsonObj.getString("Message"))
                                            .setCancelable(false)
                                            .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, _ ->
                                                dialog.dismiss()
                                                alertDialog.dismiss()
                                            })
                                        dialogBuilder.create().show()
                                    }
                                    "1" -> {
                                        progressDialog!!.dismiss()
                                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context, R.style.MyDialogTheme)
                                        dialogBuilder.setMessage("Token Mismatch.")
                                            .setCancelable(false)
                                            .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, _ ->
                                                dialog.dismiss()
                                                dologoutchanges()
                                                alertDialog.dismiss()
                                            })
                                        val alert = dialogBuilder.create()
                                        alert.show()
                                        alert.getButton(DialogInterface.BUTTON_POSITIVE).setTextColor(Color.RED)
                                    }
                                    else -> {
                                        progressDialog!!.dismiss()
                                        val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context, R.style.MyDialogTheme)
                                        dialogBuilder.setMessage("Data Synchronization Failed.")
                                            .setCancelable(false)
                                            .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, _ ->
                                                dialog.dismiss()
                                                alertDialog.dismiss()
                                            })
                                        val alert = dialogBuilder.create()
                                        alert.show()
                                        alert.getButton(DialogInterface.BUTTON_POSITIVE).setTextColor(Color.BLUE)
                                    }
                                }
                            } catch (e: java.lang.Exception) {
                                progressDialog!!.dismiss()
                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: Call<String>?, t: Throwable?) {
                            progressDialog!!.dismiss()
                        }
                    })
                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                }
            }
            false -> {
                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context, R.style.MyDialogTheme)
                dialogBuilder.setMessage("No Internet Connection, Please try later.")
                    .setCancelable(false)
                    .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, _ -> dialog.dismiss() })
                val alert = dialogBuilder.create()
                alert.show()
                alert.getButton(DialogInterface.BUTTON_POSITIVE).setTextColor(Color.MAGENTA)
            }
        }
    }

    private fun getTabData(view: View, rv_recycler_view: RecyclerView) {
        when (ConnectivityUtils.isConnected(context!!)) {
            true -> {
                try {
                    progressDialog = ProgressDialog(context!!, R.style.Progress)
                    progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                    progressDialog!!.setCancelable(false)
                    progressDialog!!.setIndeterminate(true)
                    progressDialog!!.setIndeterminateDrawable(context.resources.getDrawable(R.drawable.progress))
                    progressDialog!!.show()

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
                    var token1 = ""
                    try {
                        val TokenSP = context!!.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1 = TokenSP.getString("Token", null)!!
                        val sharedPref = context!!.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val BranchCodesp = context!!.getSharedPreferences(Config.SHARED_PREF17, 0)
                        requestObject1.put("Reqmode", "14")
                        requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("BranchCode", BranchCodesp.getString("BranchCode", null))
                        requestObject1.put("BankKey", context.resources.getString(R.string.BankKey))
                    } catch (e: java.lang.Exception) {
                        e.printStackTrace()
                    }

                    val body = RequestBody.create(
                        okhttp3.MediaType.parse("application/json; charset=utf-8"),
                        requestObject1.toString()
                    )
                    val call = apiService.getHigerAutList("perfect_url", token1, body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(call: Call<String>?, response: Response<String>?) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response!!.body())
                                val jobj = jObject.getJSONObject("UserDetailsInfo")
                                if (jObject.getString("StatusCode") == "0") {
                                    val jArray = jobj.getJSONArray("UserDetailsList")
                                    if (jobj.getString("UserDetailsList") != "null") {
                                        val jarray = jobj.getJSONArray("UserDetailsList")
                                        array_sort1 = java.util.ArrayList()
                                        for (k in 0 until jarray.length()) {
                                            val jsonObject = jarray.getJSONObject(k)
                                            array_sort1.add(
                                                UserDetailsListItem(
                                                    jsonObject.getString("User_ID"),
                                                    jsonObject.getString("UserName")
                                                )
                                            )
                                        }
                                        rv_recycler_view.layoutManager = LinearLayoutManager(context!!, RecyclerView.VERTICAL, false)
                                        Useradapter = UserListViewAdapter(context!!, jArray,
                                            UserList { ListData ->
                                                val jsonData = JSONObject()
                                                val userListData = context!!.getSharedPreferences(Config.SHARED_PREF22, 0)
                                                if (ListData.size == 0) {
                                                    userListData.edit().clear().apply()
                                                } else {
                                                    var mStringArray = arrayOfNulls<String>(ListData!!.size)
                                                    mStringArray = ListData.toArray(mStringArray)
                                                    for (i in 0 until mStringArray.size) {
                                                        jsonData.put("User_ID", mStringArray[i])
                                                    }
                                                    jsArray.put(jsonData)
                                                    userListData.edit().putString("jsData", jsArray.toString()).apply()
                                                }
                                            })
                                        rv_recycler_view.adapter = Useradapter
                                    }
                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context!!, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage("Token Mismatch.")
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, _ ->
                                            dialog.dismiss()
                                            dologoutchanges()
                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    alert.getButton(DialogInterface.BUTTON_POSITIVE).setTextColor(Color.RED)
                                } else {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context!!, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage("Data Synchronization Failed.")
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, _ -> dialog.dismiss() })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    alert.getButton(DialogInterface.BUTTON_POSITIVE).setTextColor(Color.BLUE)
                                }
                            } catch (e: java.lang.Exception) {
                                progressDialog!!.dismiss()
                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: Call<String>?, t: Throwable?) {
                            progressDialog!!.dismiss()
                        }
                    })
                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                }
            }
            false -> {
                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context!!, R.style.MyDialogTheme)
                dialogBuilder.setMessage("No Internet Connection, Please try later.")
                    .setCancelable(false)
                    .setPositiveButton("OK", DialogInterface.OnClickListener { dialog, _ -> dialog.dismiss() })
                val alert = dialogBuilder.create()
                alert.show()
                alert.getButton(DialogInterface.BUTTON_POSITIVE).setTextColor(Color.MAGENTA)
            }
        }
    }

    private fun dologoutchanges() {
        val loginSP = context.getSharedPreferences(Config.SHARED_PREF, 0)
        loginSP.edit().putString("loginsession", "No").commit()

        context.getSharedPreferences(Config.SHARED_PREF1, 0).edit().putString("FK_OdMonUsersEditer", "").commit()
        context.getSharedPreferences(Config.SHARED_PREF2, 0).edit().putString("FK_Customer", "").commit()
        context.getSharedPreferences(Config.SHARED_PREF3, 0).edit().putString("Token", "").commit()
        context.getSharedPreferences(Config.SHARED_PREF4, 0).edit().putString("CustomerName", "").commit()
        context.getSharedPreferences(Config.SHARED_PREF5, 0).edit().putString("ID_Area", "").commit()
        context.getSharedPreferences(Config.SHARED_PREF6, 0).edit().putString("AreaName", "").commit()
        context.getSharedPreferences(Config.SHARED_PREF7, 0).edit().putString("TypeCode", "").commit()
        context.getSharedPreferences(Config.SHARED_PREF8, 0).edit().putString("TypeName", "").commit()
        context.getSharedPreferences(Config.SHARED_PREF9, 0).edit().putString("SubModule", "").commit()
        context.getSharedPreferences(Config.SHARED_PREF10, 0).edit().putString("Branch", "").commit()
        context.getSharedPreferences(Config.SHARED_PREF11, 0).edit().putString("Designation", "").commit()
        context.getSharedPreferences(Config.SHARED_PREF, 0).edit().putString("CusImage", "").commit()
        context.getSharedPreferences(Config.SHARED_PREF13, 0).edit().putString("Mpin", "").commit()
        context.getSharedPreferences(Config.SHARED_PREF14, 0).edit().putString("From", "").commit()
        context.getSharedPreferences(Config.SHARED_PREF15, 0).edit().putString("LastSync", "").commit()

        dbHelper = DBHandler(context)
        dbHelper.deleteOfflineData()
        dbHelper.deleteSiteVisitData()
        dbHelper.deleteArchSiteVisitData()
    }

    private fun getHostnameVerifier(): HostnameVerifier {
        return HostnameVerifier { _, _ -> true }
    }

    private fun getSSLSocketFactory(): SSLSocketFactory? {
        val cf = CertificateFactory.getInstance("X.509")
        val caInput = context!!.assets.open(Config.CERT_NAME)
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

    private fun getWrappedTrustManagers(trustManagers: Array<TrustManager>): Array<TrustManager> {
        val originalTrustManager = trustManagers[0] as X509TrustManager
        return arrayOf(object : X509TrustManager {
            override fun getAcceptedIssuers(): Array<X509Certificate> = originalTrustManager.acceptedIssuers

            override fun checkClientTrusted(certs: Array<X509Certificate>?, authType: String) {
                try {
                    if (certs != null && certs.isNotEmpty()) certs[0].checkValidity()
                    else originalTrustManager.checkClientTrusted(certs, authType)
                } catch (e: CertificateException) {
                    Log.w("checkClientTrusted", e.toString())
                }
            }

            override fun checkServerTrusted(certs: Array<X509Certificate>?, authType: String) {
                try {
                    if (certs != null && certs.isNotEmpty()) certs[0].checkValidity()
                    else originalTrustManager.checkServerTrusted(certs, authType)
                } catch (e: CertificateException) {
                    Log.w("checkServerTrusted", e.toString())
                }
            }
        })
    }

    override fun getItemCount(): Int = jsonArray.length()

    override fun getItemId(position: Int): Long = super.getItemId(position)

    override fun getItemViewType(position: Int): Int = position

    private fun applyRowTheme(holder: MainViewHolder) {
        val dp = context.resources.displayMetrics.density
        val cardBg    = if (isDark) "#142233" else "#FFFFFF"
        val cardBdr   = if (isDark) "#1E3450" else "#DDE4EE"
        val textMain  = if (isDark) "#FFFFFF" else "#1F2933"
        val textMuted = if (isDark) "#6B84A0" else "#7B8794"
        val divColor  = if (isDark) "#1E3450" else "#DDE4EE"
        val amtColor  = if (isDark) "#FF6B72" else "#D92D20"

        // Card and inner layout
        holder.rl_main.setCardBackgroundColor(android.graphics.Color.parseColor(cardBg))
        val lnShape = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            cornerRadius = 12f * dp
            setColor(android.graphics.Color.parseColor(cardBg))
            setStroke((1f * dp).toInt(), android.graphics.Color.parseColor(cardBdr))
        }
        holder.lnLayout.background = lnShape

        // Text colors
        holder.tvName.setTextColor(android.graphics.Color.parseColor(textMain))
        holder.tvMemberNo.setTextColor(android.graphics.Color.parseColor(textMain))
        holder.tvLoanid.setTextColor(android.graphics.Color.parseColor(textMain))
        holder.tvLastcall.setTextColor(android.graphics.Color.parseColor(textMuted))
        holder.tvLastvisit.setTextColor(android.graphics.Color.parseColor(textMuted))
        holder.tvAmount.setTextColor(android.graphics.Color.parseColor(amtColor))

        // Dividers
        holder.itemView.findViewById<android.view.View?>(R.id.divider1)
            ?.setBackgroundColor(android.graphics.Color.parseColor(divColor))
        holder.itemView.findViewById<android.view.View?>(R.id.divider2)
            ?.setBackgroundColor(android.graphics.Color.parseColor(divColor))
    }

    private inner class MainViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        internal var tvLoanid: TextView
        internal var tvName: TextView
        internal var tvAvatar: TextView
        internal var tvMemberNo: TextView
        internal var tvAmount: TextView
        internal var tvLastcall: TextView
        internal var tvLastvisit: TextView
        internal var tvStatus: TextView
        internal var tvPending: TextView
        internal var llValues: LinearLayout
        internal var lnLayout: LinearLayout
        internal var llNeedsitevisit: LinearLayout
        internal var imgNotification: ImageView
        internal var imNew: ImageView
        internal var checkbox: CheckBox
        internal var rl_main: CardView
        // Set Intimation pill views
        internal var llSetIntimation: LinearLayout
        internal var tvIntimationLabel: TextView
        internal var imgIntimationIcon: ImageView

        init {
            rl_main           = v.findViewById<View>(R.id.rl_main) as CardView
            tvLoanid          = v.findViewById<View>(R.id.tvLoanid) as TextView
            tvName            = v.findViewById<View>(R.id.tvName) as TextView
            tvAvatar          = v.findViewById<View>(R.id.tvAvatar) as TextView
            tvMemberNo        = v.findViewById<View>(R.id.tvMemberNo) as TextView
            tvAmount          = v.findViewById<View>(R.id.tvAmount) as TextView
            tvLastcall        = v.findViewById<View>(R.id.tvLastcall) as TextView
            tvLastvisit       = v.findViewById<View>(R.id.tvLastvisit) as TextView
            tvStatus          = v.findViewById<View>(R.id.tvStatus) as TextView
            tvPending         = v.findViewById<View>(R.id.tvPending) as TextView
            llValues          = v.findViewById<View>(R.id.llValues) as LinearLayout
            lnLayout          = v.findViewById<View>(R.id.lnLayout) as LinearLayout
            llNeedsitevisit   = v.findViewById<View>(R.id.llNeedsitevisit) as LinearLayout
            imgNotification   = v.findViewById<View>(R.id.imgNotification) as ImageView
            imNew             = v.findViewById<View>(R.id.imNew) as ImageView
            checkbox          = v.findViewById<View>(R.id.checkbox) as CheckBox
            llSetIntimation   = v.findViewById(R.id.llSetIntimation)
            tvIntimationLabel  = v.findViewById(R.id.tvIntimationLabel)
            imgIntimationIcon  = v.findViewById(R.id.imgIntimationIcon)

            dbHelper = DBHandler(context)
        }
    }

    fun commSeperator(originalString: String?): String {
        var originalString = originalString
        if (originalString == null || originalString.isEmpty()) return ""
        if (originalString.contains(",")) {
            originalString = originalString.replace(",".toRegex(), "")
        }
        val longval = java.lang.Long.parseLong(originalString)
        val formatter = NumberFormat.getInstance(Locale.US) as DecimalFormat
        formatter.applyPattern("#,##,##,##,###")
        return formatter.format(longval)
    }

    fun setClickListener(itemClickListener: ItemClickListener?) {
        clickListener = itemClickListener
    }

    fun updateData(newJsonArray: JSONArray, pos: Int) {
        this.jsonArray = newJsonArray
        notifyItemChanged(pos)
        Log.e(TAG, "001112222  " + newJsonArray.getString(pos))
    }
}