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


class LoanDuelistAdapter(internal var context: Context, internal var jsonArray: JSONArray, internal var strUsername: String) :


    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    internal var jsonObject: JSONObject? = null
    var viewpager : ViewPager?=null
    private var progressDialog: ProgressDialog? = null
    private var array_sort1 = java.util.ArrayList<UserDetailsListItem>()
    var Useradapter: UserListViewAdapter?=null
    var jsArray = JSONArray()
    val TAG: String="LoanDuelistAdapter"
    lateinit var dbHelper : DBHandler
    var lstChk = ArrayList<String>()
//   var loanData : LoanListingActivity?=null
    var sharedPreferences: SharedPreferences? =null
    private var clickListener: ItemClickListener? = null


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val vh: RecyclerView.ViewHolder
        sharedPreferences =context.getSharedPreferences("AccountNo", MODE_PRIVATE)
        val v = LayoutInflater.from(parent.context).inflate(
            R.layout.overdue_list, parent, false
        )
        vh = MainViewHolder(v)

        return vh
    }

    @SuppressLint("ResourceAsColor")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            val editor = sharedPreferences!!.edit()
            editor.clear()
            editor.commit()

            jsonObject = jsonArray.getJSONObject(position)




            if (holder is MainViewHolder) {
                if (position == 0){
                    Log.e(TAG,"00000011  :  POS 0  :  "+jsonObject!!.getString("Fk_AccountNo"))
                }
                if (position == 1){
                    Log.e(TAG,"00000022  : POS 1  :  "+jsonObject)
                }
                if(strUsername.equals("ALL")) {
                    holder.tvAssignee.text ="Assign To: "+jsonObject!!.getString("AgentName")
                }else {
                    holder.tvAssignee.visibility=View.GONE
                }
                    if(jsonObject!!.getString("LoanNew").equals("true")){
                        holder.imNew.visibility=View.VISIBLE
                    }else{

                        holder.imNew.visibility=View.INVISIBLE
                    }
                if(jsonObject!!.getString("LastCallDays").equals("0")) {
                    holder.tvLastcall.visibility=View.GONE
                }else if(jsonObject!!.getString("LastCallDays").equals("-5")) {
                    holder.tvLastcall.text ="Last call: Today"
                }else {
                    holder.tvLastcall.text =
                        "Last call: " + jsonObject!!.getString("LastCallDays") + " Days ago."
                }

                if(!jsonObject!!.getString("LastSiteVisitDate").isEmpty()) {
                    holder.tvLastvisit.visibility=View.VISIBLE
                    holder.tvLastvisit.text =
                        "Last Site visited On: " + jsonObject!!.getString("LastSiteVisitDate")
                }
                holder.tvLoanid.text = "A/C No : "+jsonObject!!.getString("AccountNo")
                holder.tvName.text = jsonObject!!.getString("Custname")
                holder.tvMemberNo.text = "Mem No : "+jsonObject!!.getString("MemberNumber")+""
                if (jsonObject!!.getInt("PendingInstalments") == 0 ){
                    holder.tvPending!!.setTextColor(ContextCompat.getColor(context!!, R.color.light_green))
//                    holder.tvPending!!.setBackgroundColor(ContextCompat.getColor(context!!, R.color.green))
                }
                holder.tvPending.text = "Pending Installments: "+jsonObject!!.getInt("PendingInstalments")

                      if(jsonObject!!.getString("Status").equals("0")) {
                    if(jsonObject!!.getString("CallStatus").equals("0")){
                        holder.tvStatus.visibility=View.GONE
                        holder.rl_main.setCardBackgroundColor(ContextCompat.getColor(context, R.color.colorWhite))
                       // holder.tvStatus.text = ""Visibility
                    }
                }
                   if(jsonObject!!.getString("Status").equals("0")) {
                    if(jsonObject!!.getString("CallStatus").equals("0")){
                        holder.tvStatus.visibility=View.GONE
                        holder.rl_main.setCardBackgroundColor(ContextCompat.getColor(context, R.color.colorWhite))
                       // holder.tvStatus.text = ""Visibility
                    }
                }
                   else  if(jsonObject!!.getString("Status").equals("2")){
                    holder.tvStatus.text = "SiteVisited"
                    //holder.tvStatus.setBackgroundResource(R.drawable.bg2)
                    holder.tvStatus.setCompoundDrawablesWithIntrinsicBounds(R.drawable.loan_site_visited, 0, 0, 0)
                }else if(jsonObject!!.getString("Status").equals("1")){
                       //please don't comment this condition its mandatory
                      if(jsonObject!!.getString("CallStatus").equals("0")){
                         holder.tvStatus.visibility=View.GONE
                         holder.rl_main.setCardBackgroundColor(ContextCompat.getColor(context, R.color.colorWhite))
                     }
                       else if(jsonObject!!.getString("CallStatus").equals("2")){
                         Log.i("Status",jsonObject!!.getString("CallStatus"))
                        holder.tvStatus.text = "Not Connected"
                         holder.tvStatus.visibility=View.VISIBLE
                      //  holder.tvStatus.setBackgroundResource(R.drawable.bg1)
                         holder.tvStatus.setCompoundDrawablesWithIntrinsicBounds(R.drawable.loan_not_connected, 0, 0, 0)
                         holder.rl_main.setCardBackgroundColor(ContextCompat.getColor(context, R.color.colorWhite))

                     }else if(jsonObject!!.getString("CallStatus").equals("1")){
                         Log.i("Status",jsonObject!!.getString("CallStatus"))
                        holder.tvStatus.text = "Attended"
                         holder.tvStatus.visibility=View.VISIBLE
                         holder.rl_main.setCardBackgroundColor(ContextCompat.getColor(context, R.color.babypink))
                        // holder.tvStatus.setTextColor(context.getResources().getColor(R.color.color_dash1))
                       // holder.tvStatus.setBackgroundResource(R.drawable.bg3)
                         holder.tvStatus.setCompoundDrawablesWithIntrinsicBounds(R.drawable.loan_attended, 0, 0, 0)
                    }else if(jsonObject!!.getString("CallStatus").equals("3")){
                         Log.i("Status",jsonObject!!.getString("CallStatus"))
                        holder.tvStatus.text = "Not Attended"
                         holder.tvStatus.visibility=View.VISIBLE
                         holder.rl_main.setCardBackgroundColor(ContextCompat.getColor(context, R.color.colorWhite))
                         // holder.tvStatus.setBackgroundResource(R.drawable.bg4)
                         holder.tvStatus.setCompoundDrawablesWithIntrinsicBounds(R.drawable.loan_not_attend, 0, 0, 0)
                    }else{
                         holder.rl_main.setCardBackgroundColor(ContextCompat.getColor(context, R.color.colorWhite))
                    }
                }

                if(jsonObject!!.getString("SiteVisitRequest").equals("2")){
                    holder.llNeedsitevisit.visibility=View.VISIBLE
                    holder.tvLastvisit.visibility=View.GONE

                }
                //please don't comment this condition its mandatory
               else if(jsonObject!!.getString("SiteVisitRequest").equals("0"))

                {
                    holder.llNeedsitevisit.visibility=View.GONE
                    holder.tvLastvisit.visibility=View.GONE
                }
                val s = jsonObject!!.getString("TotalDueAmount")
                val p = s.indexOf('.')
                if (p >= 0) {
                    val left = s.substring(0, p)
                    val right = s.substring(p + 1)
                    if (right.equals("0")) {
                        holder.tvAmount.text = "Due Amt : ₹ " + commSeperator(left)
                    } else{
                        holder.tvAmount.text = "Due Amt : ₹ " + commSeperator(left) + "." + right
                        }
                } else {
                    // s does not contain '-'
                }

               // holder.checkbox.setTag(position)
                holder.checkbox.setOnCheckedChangeListener { buttonView, isChecked ->
                    if (isChecked) {
                        jsonObject = jsonArray.getJSONObject(position)
                       // lstChk.add(jsonObject!!.getString("AccountNo"))
//                        (context as LoanListingActivity).setR
                     //   loanData!!.addRemoveList(jsonObject!!.getString("AccountNo"),true)
                        lstChk.add(jsonObject!!.getString("AccountNo"));
                        val gson = Gson()
                        val json = gson.toJson(lstChk)
                        val editor = sharedPreferences!!.edit()
                        editor.putString("Set",json );
                        editor.commit();
                        Log.e(TAG,"lstChk_size  "+lstChk.size)


                    }
                    else
                    {
                        jsonObject = jsonArray.getJSONObject(position)
                       // lstChk.remove(jsonObject!!.getString("AccountNo"))
                     //   loanData!!.addRemoveList(jsonObject!!.getString("AccountNo"),false)
                     //   loanData = LoanListingActivity()
                        lstChk.remove(jsonObject!!.getString("AccountNo"))
                        val gson = Gson()
                        val json = gson.toJson(lstChk)
                        val editor = sharedPreferences!!.edit()
                        editor.putString("Set",json );
                        editor.commit();
                        Log.e(TAG,"lstChk_size  "+lstChk.size)

                    }

                    /*if(lstChk.size!=0) {
                            holder.tvReminder.visibility = View.VISIBLE
                    }*/
                }


/*                holder.lnLayout.setTag(position)
                holder.lnLayout.setOnClickListener(View.OnClickListener {
                    try {
                        jsonObject = jsonArray.getJSONObject(position)
                        val i = Intent(context, LoanDetailsActivity::class.java)
                        i.putExtra("SubModule",jsonObject!!.getString("SubModule") )
                        i.putExtra("FK_Account",jsonObject!!.getString("Fk_AccountNo") )
                        i.putExtra("ID_Customer",jsonObject!!.getString("ID_Customer") )
                        context.startActivity(i)
                        //(context as Activity).finish()
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }
                })

                holder.llNeedsitevisit.setTag(position)
                holder.llNeedsitevisit.setOnClickListener(View.OnClickListener {
                    try {
                        jsonObject = jsonArray.getJSONObject(position)
                        val i = Intent(context, SitevisitRemarkActivity::class.java)
                        i.putExtra("SubModule",jsonObject!!.getString("SubModule") )
                        i.putExtra("FK_Account",jsonObject!!.getString("Fk_AccountNo") )
                        context.startActivity(i)
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }
                })*/

                holder.lnLayout.setTag(position)
                holder.lnLayout.setOnClickListener(View.OnClickListener {
                    try {
                        jsonObject = jsonArray.getJSONObject(position)
//                        val i = Intent(context, LoanDetailsActivity::class.java)
//                        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                        i.putExtra("SubModule",jsonObject!!.getString("SubModule") )
//                        i.putExtra("FK_Account",jsonObject!!.getString("Fk_AccountNo") )
//                        i.putExtra("ID_Customer",jsonObject!!.getString("ID_Customer") )
//                        i.putExtra("AccountNo",jsonObject!!.getString("AccountNo") )
//                        i.putExtra("Custname",jsonObject!!.getString("Custname") )
//                        context.startActivity(i)

//                        val i = Intent(context, HomeActivity::class.java)
//                        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                        context.startActivity(i)
                        //(context as Activity).finish()
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }
                })

                holder.lnLayout!!.setOnClickListener(View.OnClickListener {
                    clickListener!!.onClick(
                        position,
                        "LoanListClick"
                    )
                })

                holder.imgNotification.setOnClickListener(View.OnClickListener {


                 //   LoanNotificaationPopup(""+jsonArray.getJSONObject(position).getString("AccountNo"))

                })

                holder.llNeedsitevisit.setTag(position)
                holder.llNeedsitevisit.setOnClickListener(View.OnClickListener


                {

//                    when(ConnectivityUtils.isConnected(context)) {
//                        false -> {
//                            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context, R.style.MyDialogTheme)
//                            dialogBuilder.setMessage("No Internet Connection!! Go to offline mode for Further Purpose.")
//                                .setCancelable(false)
//                                .setPositiveButton(
//                                    "OK",
//                                    DialogInterface.OnClickListener { dialog, id ->
//                                        dialog.dismiss()
//                                        val fromSP = context.getSharedPreferences(Config.SHARED_PREF14,0)
//                                        val fromEditer = fromSP.edit()
//                                        fromEditer.putString("From", "MPIN")
//                                        fromEditer.commit()
//                                        var intent = Intent(context, OfflineModeActivity::class.java)
//                                        context.startActivity(intent)
//                                        (context as Activity).finish()
//
//
//                                    })
//                                .setNegativeButton(
//                                    "cancel",
//                                    DialogInterface.OnClickListener { dialog, id ->
//                                        dialog.dismiss()
//                                    })
//                            val alert= dialogBuilder.create()
//                            alert.show()
//                            val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
//                            pbutton.setTextColor(Color.BLUE)
//                            val nbutton = alert.getButton(DialogInterface.BUTTON_NEGATIVE)
//                            nbutton.setTextColor(Color.BLUE)
//
//                        }
//                        true -> {
//                            try {
//                                jsonObject = jsonArray.getJSONObject(position)
//                                val i = Intent(context, SitevisitRemarkActivity::class.java)
//                                i.putExtra("SubModule",jsonObject!!.getString("SubModule") )
//                                i.putExtra("FK_Account",jsonObject!!.getString("Fk_AccountNo") )
//                                i.putExtra("AccountNo",jsonObject!!.getString("AccountNo") )
//                                i.putExtra("Custname",jsonObject!!.getString("Custname") )
//                                i.putExtra("ID_Customer",jsonObject!!.getString("ID_Customer") )
//                                i.putExtra("ReqTypeMode", "1")
//                                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                                context.startActivity(i)
////                                (context as Activity).finish()
////
//                            } catch (e: JSONException) {
//                                e.printStackTrace()
//                                Log.e(TAG,"JSONException   "+e.toString())
//                            }
//                        }
//                    }

                }







                    /*
                      {

                          try {
                              jsonObject = jsonArray.getJSONObject(position)
                              val i = Intent(context, SitevisitRemarkActivity::class.java)
                              i.putExtra("SubModule",jsonObject!!.getString("SubModule") )
                              i.putExtra("FK_Account",jsonObject!!.getString("Fk_AccountNo") )
                              i.putExtra("AccountNo",jsonObject!!.getString("AccountNo") )
                              i.putExtra("Custname",jsonObject!!.getString("Custname") )
                              context.startActivity(i)
                              (context as Activity).finish()
                          } catch (e: JSONException) {
                              e.printStackTrace()
                          }
                      }*/

                )

                holder.llNeedsitevisit!!.setOnClickListener(View.OnClickListener {
                    clickListener!!.onClick(
                        position,
                        "LoanSiteVisitClick"
                    )
                })

            }




        } catch (e: Exception  ) {
            e.printStackTrace()
            Log.e(TAG,"001122444  "+e.toString())
        }

    }

    private fun LoanNotificaationPopup(AccountNo: String) {

        try {

            val builder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context)
            val inflater1 = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.notification_popup, null)

            var btnSubmit = layout.findViewById<Button>(R.id.btnSubmit)
            var rv_recycler_view = layout.findViewById<RecyclerView>(R.id.rv_recycler_view)
            var tv_agentnote = layout.findViewById<EditText>(R.id.tv_agentnote)

            builder.setView(layout)
            val alertDialog = builder.create()


            getTabData(layout,rv_recycler_view)
            tv_agentnote.setText("Loan Account : "+AccountNo)
            btnSubmit.setOnClickListener(View.OnClickListener {
                //Toast.makeText(context,"Click   ",Toast.LENGTH_LONG).show()
                CheckValidation(tv_agentnote,alertDialog)
               // alertDialog.dismiss()
            })

            alertDialog.show()

        }catch (e:Exception){

        }

    }

    private fun CheckValidation(
        tv_agentnote: EditText,
        alertDialog: AlertDialog
    ) {
        val jsUserList  = context.getSharedPreferences(Config.SHARED_PREF22,0)
        val jsData = jsUserList.getString("jsData",null)
        if(tv_agentnote.text.toString().isEmpty()){
            tv_agentnote.setError("Please Enter notification note")
        }else if(jsData==null){
            val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context, R.style.MyDialogTheme)
            dialogBuilder.setMessage("Please select recipient.")
                .setCancelable(false)
                .setPositiveButton("OK", DialogInterface.OnClickListener {
                        dialog, id -> dialog.dismiss()
                })
            val alert = dialogBuilder.create()
            alert.show()
            val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
            pbutton.setTextColor(Color.RED)
        }else{
            getNotificationResult(jsData,tv_agentnote,alertDialog)

        }
    }

    private fun getNotificationResult(
        jsData: String?,
        tv_agentnote: EditText,
        alertDialog: AlertDialog
    ) {
        val userListData = context!!.getSharedPreferences(Config.SHARED_PREF22, 0)
        userListData.edit().clear().apply()
        when(ConnectivityUtils.isConnected(context)) {
            true -> {
                val CommonAPIpref: SharedPreferences = context!!.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                val CommonAPIURLpref: SharedPreferences = context!!.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                val CommonCodepref: SharedPreferences = context!!.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)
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

                        jsArray = JSONArray()
                        val TokenSP     = context.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        val sharedPref  =  context.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val strDate = Calendar.getInstance().time
                        val df = SimpleDateFormat("yyyy-MM-dd")
                        val formattedDate = df.format(strDate)
                        jsArray = JSONArray(jsData)
                        /* val sdf1 = SimpleDateFormat("dd-MM-yyyy")
                         val DtDate = sdf1.parse(strDate)
                         val sdf2 = SimpleDateFormat("yyyy-MM-dd")
                         strDate = sdf2.format(DtDate)*/

                        requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("TransDate", formattedDate )
                        requestObject1.put("List",jsArray)
                        requestObject1.put("NotificationMessage", tv_agentnote.text.toString())
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)

                        Log.e(TAG,"requestObject1   "+requestObject1)

                    }catch (e:java.lang.Exception){
                        e.printStackTrace()
                    }

                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call  = apiService.getNotificationData("perfect_url",token1,body)
                    call.enqueue(object:retrofit2.Callback<String>{

                        override fun onResponse(call: Call<String>?, response: Response<String>?) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response!!.body())
                                if (jObject.getString("StatusCode") == "0") {
                                    val jsonObj = jObject.getJSONObject("notificationDetailsUpdateInfo")
                                    //Toast.makeText(this@NotificationActivity,jsonObj.getString("Message"),Toast.LENGTH_LONG).show()

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context, R.style.MyDialogTheme)
                                    dialogBuilder.setIcon(R.drawable.applogo)
                                    dialogBuilder.setTitle(R.string.app_name)
                                    dialogBuilder.setMessage(jsonObj.getString("Message"))
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                // finish()
                                                dialog.dismiss()
                                                alertDialog.dismiss()

                                            })
                                    val alert= dialogBuilder.create()
                                    alert.show()


                                }else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage("Token Mismatch.")
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            dologoutchanges()
                                            alertDialog.dismiss()

                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                                else {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage("Data Synchronization Failed.")
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                                alertDialog.dismiss()
                                            })
                                    val alert= dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.BLUE)
                                }



                            }catch (e:java.lang.Exception){
                                progressDialog!!.dismiss()
                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: Call<String>?, t: Throwable?) {
                            progressDialog!!.dismiss()
                            //TODO("Not yet implemented")
                        }

                    })

                }catch (e:Exception){
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                }
            }
            false -> {
                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context, R.style.MyDialogTheme)
                dialogBuilder.setMessage("No Internet Connection, Please try later.")
                    .setCancelable(false)
                    .setPositiveButton("OK", DialogInterface.OnClickListener {
                            dialog, id -> dialog.dismiss()
                    })
                val alert = dialogBuilder.create()
                alert.show()
                val nbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                nbutton.setTextColor(Color.MAGENTA)
            }
        }


    }

    private fun getTabData(view: View,rv_recycler_view: RecyclerView) {

        when(ConnectivityUtils.isConnected(context!!)) {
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
                        val TokenSP     = context!!.getSharedPreferences(Config.SHARED_PREF3, 0)
                        token1=TokenSP.getString("Token", null)!!
                        val sharedPref  =  context!!.getSharedPreferences(Config.SHARED_PREF1, 0)
                        val BranchCodesp: SharedPreferences = context!!.getSharedPreferences(Config.SHARED_PREF17, 0)
                        requestObject1.put("Reqmode", "14")
                        requestObject1.put("FK_OdMonUsers", sharedPref.getString("FK_OdMonUsers", null))
                        requestObject1.put("Token", TokenSP.getString("Token", null))
                        requestObject1.put("BranchCode", BranchCodesp.getString("BranchCode", null))
                        requestObject1.put("BankKey",  context.resources.getString(R.string.BankKey))
                    }catch (e:java.lang.Exception){
                        e.printStackTrace()
                    }
                    val body = RequestBody.create(okhttp3.MediaType.parse("application/json; charset=utf-8"), requestObject1.toString())
                    val call  = apiService.getHigerAutList("perfect_url",token1,body)
                    call.enqueue(object :retrofit2.Callback<String>{
                        override fun onResponse(call: Call<String>?, response: Response<String>?) {
                            try {
                                progressDialog!!.dismiss()
                                val jObject = JSONObject(response!!.body())
                                val jobj = jObject.getJSONObject("UserDetailsInfo")
                                if (jObject.getString("StatusCode") == "0") {
                                    val  jArray = jobj.getJSONArray("UserDetailsList")
                                    if (jobj.getString("UserDetailsList") == "null") {
                                    } else {
                                        val jarray = jobj.getJSONArray("UserDetailsList")
                                        array_sort1 = java.util.ArrayList<UserDetailsListItem>()
                                        for (k in 0 until jarray.length()) {
                                            val jsonObject = jarray.getJSONObject(k)
                                            array_sort1.add(
                                                UserDetailsListItem(
                                                    jsonObject.getString("User_ID"),
                                                    jsonObject.getString("UserName")
                                                )
                                            )
                                        }

                                        rv_recycler_view.layoutManager =  LinearLayoutManager(context!!, RecyclerView.VERTICAL, false)
                                        Useradapter  = UserListViewAdapter(context!!,jArray,
                                                UserList { ListData ->
                                                    val jsonData = JSONObject()
                                                    val userListData = context!!.getSharedPreferences(Config.SHARED_PREF22, 0)
                                                    if (ListData.size == 0) {
                                                        userListData.edit().clear().apply()
                                                    } else {
                                                        var mStringArray =
                                                                arrayOfNulls<String>(ListData!!.size)
                                                        mStringArray = ListData.toArray(mStringArray)
                                                        for (i in 0 until mStringArray.size) {
                                                            jsonData.put("User_ID", mStringArray[i])
                                                        }
                                                        jsArray.put(jsonData)
                                                        userListData.edit()
                                                                .putString("jsData", jsArray.toString())
                                                                .apply()
                                                    }

                                                })
                                        rv_recycler_view.adapter = Useradapter

                                    }


                                }else if(jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context!!, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage("Token Mismatch.")
                                        .setCancelable(false)
                                        .setPositiveButton("OK", DialogInterface.OnClickListener {
                                                dialog, id -> dialog.dismiss()
                                            dologoutchanges()

                                        })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                }
                                else {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context!!, R.style.MyDialogTheme)
                                    dialogBuilder.setMessage("Data Synchronization Failed.")
                                        .setCancelable(false)
                                        .setPositiveButton(
                                            "OK",
                                            DialogInterface.OnClickListener { dialog, id ->
                                                dialog.dismiss()
                                            })
                                    val alert= dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.BLUE)
                                }

                            }catch (e:java.lang.Exception){
                                progressDialog!!.dismiss()
                                e.printStackTrace()
                            }

                        }
                        override fun onFailure(call: Call<String>?, t: Throwable?) {
                            progressDialog!!.dismiss()
                        }

                    });

                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                }
            }
            false -> {
                val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(context!!, R.style.MyDialogTheme)
                dialogBuilder.setMessage("No Internet Connection, Please try later.")
                    .setCancelable(false)
                    .setPositiveButton("OK", DialogInterface.OnClickListener {
                            dialog, id -> dialog.dismiss()
                    })
                val alert = dialogBuilder.create()
                alert.show()
                val nbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                nbutton.setTextColor(Color.MAGENTA)
            }
        }

    }

    private fun dologoutchanges() {


        val loginSP = context.getSharedPreferences(Config.SHARED_PREF,0)
        val loginEditer = loginSP.edit()
        loginEditer.putString("loginsession", "No")
        loginEditer.commit()

        val FK_OdMonUsersSP = context.getSharedPreferences(Config.SHARED_PREF1,0)
        val FK_OdMonUsersEditer = FK_OdMonUsersSP.edit()
        FK_OdMonUsersEditer.putString("FK_OdMonUsersEditer", "")
        FK_OdMonUsersEditer.commit()

        val FK_CustomerSP = context.getSharedPreferences(Config.SHARED_PREF2,0)
        val FK_CustomerEditer = FK_CustomerSP.edit()
        FK_CustomerEditer.putString("FK_Customer", "")
        FK_CustomerEditer.commit()

        val TokenSP = context.getSharedPreferences(Config.SHARED_PREF3,0)
        val TokenEditer = TokenSP.edit()
        TokenEditer.putString("Token", "")
        TokenEditer.commit()

        val CustomerNameSP = context.getSharedPreferences(Config.SHARED_PREF4,0)
        val CustomerNameEditer = CustomerNameSP.edit()
        CustomerNameEditer.putString("CustomerName", "")
        CustomerNameEditer.commit()

        val ID_AreaSP = context.getSharedPreferences(Config.SHARED_PREF5,0)
        val ID_AreaEditer = ID_AreaSP.edit()
        ID_AreaEditer.putString("ID_Area", "")
        ID_AreaEditer.commit()

        val AreaNameSP = context.getSharedPreferences(Config.SHARED_PREF6,0)
        val AreaNameEditer = AreaNameSP.edit()
        AreaNameEditer.putString("AreaName", "")
        AreaNameEditer.commit()

        val TypeCodeSP = context.getSharedPreferences(Config.SHARED_PREF7,0)
        val TypeCodeEditer = TypeCodeSP.edit()
        TypeCodeEditer.putString("TypeCode", "")
        TypeCodeEditer.commit()

        val TypeNameSP = context.getSharedPreferences(Config.SHARED_PREF8,0)
        val TypeNameEditer = TypeNameSP.edit()
        TypeNameEditer.putString("TypeName", "")
        TypeNameEditer.commit()

        val SubModuleSP = context.getSharedPreferences(Config.SHARED_PREF9,0)
        val SubModuleEditer = SubModuleSP.edit()
        SubModuleEditer.putString("SubModule", "")
        SubModuleEditer.commit()

        val BranchSP = context.getSharedPreferences(Config.SHARED_PREF10,0)
        val BranchEditer = BranchSP.edit()
        BranchEditer.putString("Branch", "")
        BranchEditer.commit()

        val DesignationEditerSP = context.getSharedPreferences(Config.SHARED_PREF11,0)
        val DesignationEditer = DesignationEditerSP.edit()
        DesignationEditer.putString("Designation", "")
        DesignationEditer.commit()


        val CusImageSP = context.getSharedPreferences(Config.SHARED_PREF,0)
        val CusImageEditer = CusImageSP.edit()
        CusImageEditer.putString("CusImage", "")
        CusImageEditer.commit()

        val MpinSP = context.getSharedPreferences(Config.SHARED_PREF13,0)
        val MpinEditer = MpinSP.edit()
        MpinEditer.putString("Mpin", "")
        MpinEditer.commit()

        val FromSP = context.getSharedPreferences(Config.SHARED_PREF14,0)
        val FromEditer = FromSP.edit()
        FromEditer.putString("From", "")
        FromEditer.commit()

        val LastSyncSP = context.getSharedPreferences(Config.SHARED_PREF15,0)
        val LastSyncEditer = LastSyncSP.edit()
        LastSyncEditer.putString("LastSync", "")
        LastSyncEditer.commit()

        dbHelper = DBHandler(context)
        dbHelper.deleteOfflineData()
        dbHelper.deleteSiteVisitData()
        dbHelper.deleteArchSiteVisitData()
    }

    private fun getHostnameVerifier(): HostnameVerifier {
        return HostnameVerifier { hostname, session -> true }
    }

    private fun getSSLSocketFactory(): SSLSocketFactory? {
        val cf = CertificateFactory.getInstance("X.509")
        //  InputStream caInput = getResources().openRawResource(Common.getCertificateAssetName());
        // File path: app\src\main\res\raw\your_cert.cer
        val caInput =
            context!!.assets.open(Config.CERT_NAME)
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



    override fun getItemCount(): Int {
        return jsonArray.length()
    }

    override fun getItemId(position: Int): Long {
        return super.getItemId(position)
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    private inner class MainViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        internal var tvLoanid: TextView
        internal var tvName: TextView
        internal var tvMemberNo: TextView
        internal var tvAmount: TextView
        internal var tvLastcall: TextView
        internal var tvLastvisit: TextView
        internal var tvStatus: TextView
        internal var tvPending: TextView
        internal var tvAssignee: TextView
        internal var llValues: LinearLayout
        internal var lnLayout: LinearLayout
        internal var llNeedsitevisit: LinearLayout
        internal var imgNotification: ImageView
        internal var imNew: ImageView
        internal var checkbox: CheckBox
        internal var rl_main: CardView

        init {
            rl_main = v.findViewById<View>(R.id.rl_main) as CardView
            tvLoanid = v.findViewById<View>(R.id.tvLoanid) as TextView
            tvName = v.findViewById<View>(R.id.tvName) as TextView
            tvMemberNo = v.findViewById<View>(R.id.tvMemberNo) as TextView
            tvAmount = v.findViewById<View>(R.id.tvAmount) as TextView
            tvLastcall = v.findViewById<View>(R.id.tvLastcall) as TextView
            tvLastvisit = v.findViewById<View>(R.id.tvLastvisit) as TextView
            tvStatus = v.findViewById<View>(R.id.tvStatus) as TextView
            tvPending = v.findViewById<View>(R.id.tvPending) as TextView
            tvAssignee = v.findViewById<View>(R.id.tvAssignee) as TextView
            llValues = v.findViewById<View>(R.id.llValues) as LinearLayout
            lnLayout = v.findViewById<View>(R.id.lnLayout) as LinearLayout
            llNeedsitevisit = v.findViewById<View>(R.id.llNeedsitevisit) as LinearLayout
            imgNotification = v.findViewById<View>(R.id.imgNotification) as ImageView
            imNew = v.findViewById<View>(R.id.imNew) as ImageView
            checkbox = v.findViewById<View>(R.id.checkbox) as CheckBox

            dbHelper = DBHandler(context)
        }
    }

    /*Add comma to a amount string ex: 10024 converted to 10,024*/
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
    fun setClickListener(itemClickListener: ItemClickListener?) {
        clickListener = itemClickListener
    }
    fun updateData(newJsonArray: JSONArray, pos : Int) {
        this.jsonArray = newJsonArray
        notifyItemChanged(pos)

        Log.e(TAG,"001112222  "+newJsonArray.getString(pos))
    }


}
