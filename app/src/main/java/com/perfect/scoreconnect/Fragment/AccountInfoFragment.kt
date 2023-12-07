package com.perfect.scoreconnect.Activity

import android.Manifest
import android.annotation.SuppressLint
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.Bundle
import android.provider.CalendarContract
import com.google.android.material.snackbar.Snackbar
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.text.Editable
import android.text.TextWatcher
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Adapter.BranchtypeListAdapter
import com.perfect.scoreconnect.Adapter.ToDueListNextAdapter
import com.perfect.scoreconnect.Adapter.UserListAdapter
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.Model.AreaModel
import com.perfect.scoreconnect.Model.BranchtypeModel
import com.perfect.scoreconnect.Model.UserModel
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_loan_details.*
import kotlinx.android.synthetic.main.activity_loan_details.llSanction
import kotlinx.android.synthetic.main.activity_loan_details.lllasttransamt
import kotlinx.android.synthetic.main.activity_loan_details.lllasttransdate
import kotlinx.android.synthetic.main.activity_loan_details.llnofinst
import kotlinx.android.synthetic.main.activity_loan_details.tv_Period
import kotlinx.android.synthetic.main.activity_loan_details.tv_acc_no
import kotlinx.android.synthetic.main.activity_loan_details.tv_acc_type
import kotlinx.android.synthetic.main.activity_loan_details.tv_branch
import kotlinx.android.synthetic.main.activity_loan_details.tv_due_date
import kotlinx.android.synthetic.main.activity_loan_details.tv_insta_amount
import kotlinx.android.synthetic.main.activity_loan_details.tv_insta_period
import kotlinx.android.synthetic.main.activity_loan_details.tv_lasttransamt
import kotlinx.android.synthetic.main.activity_loan_details.tv_lasttransdate
import kotlinx.android.synthetic.main.activity_loan_details.tv_loan_roi
import kotlinx.android.synthetic.main.activity_loan_details.tv_paid_amount
import kotlinx.android.synthetic.main.activity_loan_details.tv_sanc_amount
import kotlinx.android.synthetic.main.activity_loan_details.tv_start_date
import kotlinx.android.synthetic.main.activity_loan_details.txtv_custno
import kotlinx.android.synthetic.main.activity_loan_details.txtv_noofinst
import kotlinx.android.synthetic.main.activity_loan_listing.*
import kotlinx.android.synthetic.main.activity_loan_listing.tvheading
import kotlinx.android.synthetic.main.fragment_accntinfo.*
import kotlinx.android.synthetic.main.sitevisitstatus_popup.*
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.lang.reflect.Type
import java.security.KeyManagementException
import java.security.KeyStore
import java.security.KeyStoreException
import java.security.NoSuchAlgorithmException
import java.security.cert.CertificateException
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.text.DecimalFormat
import java.text.NumberFormat
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*
import javax.net.ssl.*

class AccountInfoFragment : Fragment(), View.OnClickListener {

    val TAG : String ="AccountInfoFragment";
    lateinit var dbHelper : DBHandler
    private var progressDialog: ProgressDialog? = null
    internal var rvOverduelist: RecyclerView? = null
    lateinit var suretyJobjArrayList : JSONArray
    lateinit var actionSummaryJobjArrayList : JSONArray
    lateinit var personalJobjArrayList : JSONArray
    lateinit var securitypledgeArrayList : JSONArray
    lateinit var CourtActionJobjArrayList : JSONArray
    private var strAdminMode:String?=""
    protected var tvAdminMode: TextView? = null
    protected var tvReminder: TextView? = null
    var sharedPreferences: SharedPreferences? =null

    var Custname : String = ""
    var CusNumber : String = ""
    var address : String = ""
    var cusAddress1 : String = ""
    var Place : String = ""
    var Post : String = ""
    var District : String = ""
    var CusMobile : String = ""
    var Email : String = ""
    var ShaNumber : String = ""

    internal var etdate: EditText? = null
    internal var ettime: EditText? = null
    private var mYear: Int =0
    private var mMonth:Int = 0
    private var mDay:Int = 0
    private var mHour:Int = 0
    private var mMinute:Int = 0
    internal var yr: Int =0
    internal var month:Int = 0
    internal var day:Int = 0
    internal var hr:Int = 0
    internal var min:Int = 0
    var SubModule : String = ""
    var FK_Account : String = ""
    var ID_Customer : String = ""
    var mobileno : String =""
    var emailid : String =""
    var lat =""
    var long = ""
    var date:String=""
    var subjectStr : String ="Intimation"
    protected var edt_txt_name: EditText? = null
    protected var edt_txt_branch: EditText? = null
    protected var edt_txt_assignedto: EditText? = null
    protected var ll_cancel: LinearLayout? = null
    protected var ll_ok: LinearLayout? = null

    private var textlength = 0
    private var strBranchTypecode:String?=""
    private var strBranchtype:String?=""

    private var list_view3: ListView?=null
    private var strUserName:String?=""
    private var strUserId:String?=""
    private var searchNamesArrayList = ArrayList<AreaModel>()

    private var list_view4: ListView?=null
    private var array_sort4 = java.util.ArrayList<UserModel>()
    private var searchNamesArrayList4 = java.util.ArrayList<UserModel>()
    private var sadapter4: UserListAdapter? = null

    private var etxtsearch:EditText? =null
    private var llsearchs:LinearLayout? =null

    private var array_sort3 = java.util.ArrayList<BranchtypeModel>()
    private var searchNamesArrayList3 = java.util.ArrayList<BranchtypeModel>()
    private var sadapter3: BranchtypeListAdapter? = null

    private var llIntPeriod: LinearLayout?=null
    private var llROI: LinearLayout?=null

    private var ll_totalperiod: LinearLayout?=null
    private var llnofinst: LinearLayout?=null
    private var ll_instalmentamnt: LinearLayout?=null
    private var ll_duedate: LinearLayout?=null
    private var llSanction: LinearLayout?=null
    private var ll_paidamnt: LinearLayout?=null
    private var lllasttransdate: LinearLayout?=null
    private var lllasttransamt: LinearLayout?=null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.fragment_accntinfo, container, false)
        val activity: GDSDetailsActivity? = activity as GDSDetailsActivity?
        val submod: String = activity!!.sendSubmod()
       val st = StringTokenizer(submod, ",")
        val s1 = st.nextToken()
        val s2 = st.nextToken()
        val s3 = st.nextToken()
        Log.i("Values", s1+"\n"+s2+"\n"+s3)

        llIntPeriod = rootView.findViewById(R.id.llIntPeriod)
        llROI = rootView.findViewById(R.id.llROI)

        ll_totalperiod = rootView.findViewById(R.id.ll_totalperiod)
        llnofinst = rootView.findViewById(R.id.llnofinst)
        ll_instalmentamnt = rootView.findViewById(R.id.ll_instalmentamnt)
        ll_duedate = rootView.findViewById(R.id.ll_duedate)
        llSanction = rootView.findViewById(R.id.llSanction)
        ll_paidamnt = rootView.findViewById(R.id.ll_paidamnt)
        lllasttransdate = rootView.findViewById(R.id.lllasttransdate)
        lllasttransamt = rootView.findViewById(R.id.lllasttransamt)

        if (s1.equals("ODGD")) {
            llIntPeriod!!.visibility = View.GONE
            llROI!!.visibility = View.GONE
        }
        else if (s1.equals("PDDD")){
            ll_totalperiod!!.visibility = View.GONE
            llnofinst!!.visibility = View.GONE
            ll_instalmentamnt!!.visibility = View.GONE
            ll_duedate!!.visibility = View.GONE
            llSanction!!.visibility = View.GONE
            ll_paidamnt!!.visibility = View.GONE
            lllasttransdate!!.visibility = View.GONE
            lllasttransamt!!.visibility = View.GONE
        }

       /* if(s1!=""&& s1!="0" && s2!="0"  && s2!="" && s3!=""&& s3!="0")
        {
            Log.i("Values", s1+"\n"+s2+"\n"+s3)*/
            getPersonalDetail(s1,s2,s3)
      /*  }
        else
        {
            val mySnackbar = Snackbar.make(activity!!.
            findViewById(R.id.rl_main),
                    "Some technical issues.", Snackbar.LENGTH_SHORT
            )
            mySnackbar.show()

        }*/
        return rootView
    }

    private fun getPersonalDetail(s1: String?, s2: String?, s3: String?) {

        when (ConnectivityUtils.isConnected(context!!)) {
            true -> {

                val CommonAPIpref: SharedPreferences = activity!!.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                val CommonAPIURLpref: SharedPreferences = activity!!.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                val CommonCodepref: SharedPreferences = activity!!.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)

                progressDialog = ProgressDialog(activity, R.style.Progress)
                progressDialog!!.setProgressStyle(android.R.style.Widget_ProgressBar)
                progressDialog!!.setCancelable(false)
                progressDialog!!.setIndeterminate(true)
                progressDialog!!.setIndeterminateDrawable(this.resources.getDrawable(R.drawable.progress))
                progressDialog!!.show()
                var token1:String=""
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
                    try {
                        val todayDate = Calendar.getInstance().getTime()
                        val formatter = SimpleDateFormat("yyyy-MM-dd")
                        val TokenSP = context!!.getSharedPreferences(
                                Config.SHARED_PREF3,
                                0
                        )
                        token1=TokenSP.getString("Token", null)!!
                        val sharedPref: SharedPreferences = context!!.getSharedPreferences(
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
                        requestObject1.put("SubModule", s1)
                        requestObject1.put("FK_Account", s2)
                        requestObject1.put("Todate", formatter.format(todayDate))
                        requestObject1.put("BankKey", commonCode)
                        requestObject1.put("ReqTypeMode", "1")
                        //  requestObject1.put("LoanNumber", LoanNumber)
                        requestObject1.put("CommonAPIURL",CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        Log.e(TAG, "requestObject1 230   " + requestObject1)
                        Log.e(TAG, "s2  230  " + s2)
                    } catch (e: Exception) {
                        progressDialog!!.dismiss()
                        e.printStackTrace()
                        val mySnackbar = Snackbar.make(activity!!.findViewById(R.id.rl_main),
                                " Some technical issues.",
                                Snackbar.LENGTH_SHORT
                        )
                        mySnackbar.show()
                    }
                    val body = RequestBody.create(
                            okhttp3.MediaType.parse("application/json; charset=utf-8"),
                            requestObject1.toString()
                    )
                    val call = apiService.getOdMonLoanIndividualDetails("perfect_url",token1,body)
                    call.enqueue(object : retrofit2.Callback<String> {
                        override fun onResponse(
                                call: retrofit2.Call<String>,
                                response: Response<String>
                        ) {
                            try {
                                progressDialog!!.dismiss()
                                Log.e(TAG, "NEWW 253  " + response.body())
                                val jObject = JSONObject(response.body())
                                val jobjt = jObject.getJSONObject("OdMonLoanDetailsinfo")
                                if (jObject.getString("StatusCode") == "0") {

                                  //  tvheading.visibility = View.VISIBLE
                                   /* val dateFormat = SimpleDateFormat("dd MMM yyyy")
                                    tvheading.text = "* Data showing as on " + dateFormat.format(
                                            Date()
                                    )*/

                                    personalJobjArrayList =
                                            jobjt.getJSONArray("personalDetailsList")

                                    lat = personalJobjArrayList.getJSONObject(0)
                                            .getString("LocationLatitude")
                                    long = personalJobjArrayList.getJSONObject(0)
                                            .getString("LocationLongitude")

                                    /*   if(!lat.equals("") && !long.equals(""))
                                    {
                                        tvLoc.visibility = View.VISIBLE
                                    }else{
                                        tvLoc.visibility = View.GONE
                                    }*/


                                 //  Custname = personalJobjArrayList.getJSONObject(0).getString("CusName")
                                    CusNumber = personalJobjArrayList.getJSONObject(0)
                                            .getString("CusNumber")

                                    /*   address = personalJobjArrayList.getJSONObject(0)
                                              .getString("ParentName")
                                      cusAddress1 = personalJobjArrayList.getJSONObject(0)
                                              .getString("CusAddress1")
                                      Place =
                                              personalJobjArrayList.getJSONObject(0).getString("Place")
                                      Post = personalJobjArrayList.getJSONObject(0).getString("Post")
                                      District =
                                              personalJobjArrayList.getJSONObject(0).getString("District")
                                      CusMobile = personalJobjArrayList.getJSONObject(0)
                                              .getString("CusMobile")
                                      Email =
                                              personalJobjArrayList.getJSONObject(0).getString("Email")
                                      ShaNumber = personalJobjArrayList.getJSONObject(0)
                                              .getString("ShaNumber")*/

                                    txtv_custno!!.text = CusNumber



                                  //  tv_name.text = personalJobjArrayList.getJSONObject(0).getString( "CusName" )
                                 /*   tv_number.text =
                                            personalJobjArrayList.getJSONObject(0).getString(
                                                    "ShaNumber"
                                            )*/
                                   /* tv_address.text =
                                            personalJobjArrayList.getJSONObject(0).getString(
                                                    "ParentName"
                                            )*/
                              /*      tv_CusAddress1.text =
                                            personalJobjArrayList.getJSONObject(0).getString(
                                                    "CusAddress1"
                                            ) + ", " + personalJobjArrayList.getJSONObject(0)
                                                    .getString("Place")
                                    tv_Post.text = personalJobjArrayList.getJSONObject(0).getString(
                                            "Post"
                                    ) + ", " + personalJobjArrayList.getJSONObject(0)
                                            .getString("District")
                                    if (!personalJobjArrayList.getJSONObject(0)
                                                    .getString("CusMobile").isEmpty()
                                    ) {
                                        tv_mob_no.text =
                                                "Mobile No : " + personalJobjArrayList.getJSONObject(
                                                        0
                                                ).getString("CusMobile")
                                        mobileno = personalJobjArrayList.getJSONObject(0).getString(
                                                "CusMobile"
                                        )
                                    }*/
                                   /* if (!personalJobjArrayList.getJSONObject(0).getString("Email")
                                                    .isEmpty()
                                    ) {
                                        tv_Email.text =
                                                "Email Id : " + personalJobjArrayList.getJSONObject(
                                                        0
                                                ).getString("Email")
                                        emailid = personalJobjArrayList.getJSONObject(0)
                                                .getString("Email")
                                    }
*/
                                 /*   val CusImage = personalJobjArrayList.getJSONObject(0).getString(
                                            "CusImage"
                                    )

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
                                            Glide.with(activity!!)
                                                    .load(stream.toByteArray()).placeholder(
                                                            R.drawable.person
                                                    ).error(R.drawable.person).into(personal_img)
                                        } catch (e: Exception) {
                                            e.printStackTrace()
                                        }
                                    }*/

                                    val loanDueJobjArrayList = jobjt.getJSONArray("LoanDetailsList")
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
                                    tv_start_date.text =
                                            loanDueJobjArrayList.getJSONObject(0).getString(
                                                    "StartDate"
                                            )
                                    tv_Period.text =
                                            "" + loanDueJobjArrayList.getJSONObject(0).getInt(
                                                    "Period"
                                            )
                                    tv_insta_period.text =
                                            "" + loanDueJobjArrayList.getJSONObject(0).getInt(
                                                    "InstallmentPeriod"
                                            )
                                    txtv_noofinst!!.text =
                                            loanDueJobjArrayList.getJSONObject(0).getString(
                                                    "Noofinst"
                                            )
                                    tv_insta_amount.text =
                                            "₹ " + loanDueJobjArrayList.getJSONObject(
                                                    0
                                            ).getString("InstallmentAmount")

                                    tv_due_date.text =
                                            loanDueJobjArrayList.getJSONObject(0).getString(
                                                    "DueDate"
                                            )

                                    tv_sanc_amount.text = "₹ "+loanDueJobjArrayList.getJSONObject(0).getString("SanctionAmount")
                                    tv_paid_amount.text = "₹ "+loanDueJobjArrayList.getJSONObject(0).getString("PaidAmount")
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
                                    /*   if (s1.equals("ODGD")) {
                                          // tvSanction.setText("Sala Amount")
                                           tvbalance.setText("Installment Amount")
                                         //  tvIntrest.setText("Fine")
                                          // tvdueamt.setText("Bonus Amount")
                                          // tvPenal.setText("Forfeit")
                                         //  llIntPeriod.visibility = View.GONE
                                         //  llROI.visibility = View.GONE
                                       } else {
                                           tvSanction.setText("Sanction Amount")
                                           tvbalance.setText("Principal Balance")
                                           tvIntrest.setText("Interest")
                                           tvdueamt.setText("Principal Due")
                                           tvPenal.setText("Penal Interest")
                                           llIntPeriod.visibility = View.VISIBLE
                                           llROI.visibility = View.VISIBLE
                                       }






                                   */
                                    //

                                   /* val SanctionAmount =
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
                                    }*/
                                    //  tv_paid_amount.text = "₹ "+loanDueJobjArrayList.getJSONObject(0).getString("PaidAmount")
                                   /* val PaidAmounts =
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
                                    }*/

                                 /*




*/


                                    suretyJobjArrayList = jobjt.getJSONArray("securityDetailsList")
                                    actionSummaryJobjArrayList =
                                            jobjt.getJSONArray("CallSummaryDetailsinfo")
                                    CourtActionJobjArrayList =
                                            jobjt.getJSONArray("CourtActionDetails")

                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()

                                    val dialogBuilder = android.app.AlertDialog.Builder(
                                            activity,
                                            R.style.MyDialogTheme
                                    )
                                    dialogBuilder.setMessage(jobjt.getString("ResponseMessage"))
                                            .setCancelable(false)
                                            .setPositiveButton(
                                                    "OK",
                                                    DialogInterface.OnClickListener { dialog, id ->
                                                        dialog.dismiss()
                                                       // dologoutchanges()
                                                        startActivity(
                                                                Intent(
                                                                        activity,
                                                                        LoginActivity::class.java
                                                                )
                                                        )

                                                    })
                                    val alert = dialogBuilder.create()
                                    alert.show()
                                    val pbutton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
                                    pbutton.setTextColor(Color.RED)
                                } else {
                                    progressDialog!!.dismiss()
                                    val dialogBuilder = android.app.AlertDialog.Builder(
                                            activity,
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
                                val mySnackbar = Snackbar.make(activity!!.
                                        findViewById(R.id.rl_main),
                                        "Some technical issues.", Snackbar.LENGTH_SHORT
                                )
                                mySnackbar.show()
                                e.printStackTrace()
                            }
                        }

                        override fun onFailure(call: retrofit2.Call<String>, t: Throwable) {
                            progressDialog!!.dismiss()
                            val mySnackbar = Snackbar.make(activity!!.
                                    findViewById(R.id.rl_main),
                                    " Some technical issues.", Snackbar.LENGTH_SHORT
                            )
                            mySnackbar.show()
                        }
                    })
                } catch (e: Exception) {
                    progressDialog!!.dismiss()
                    e.printStackTrace()
                    val mySnackbar = Snackbar.make(activity!!.
                            findViewById(R.id.rl_main),
                            " Some technical issues.", Snackbar.LENGTH_SHORT
                    )
                    mySnackbar.show()
                }
            }
            false -> {
                val mySnackbar = Snackbar.make(activity!!.
                        findViewById(R.id.rl_main),
                        "No Internet Connection!!",
                        Snackbar.LENGTH_SHORT
                )
                mySnackbar.show()
            }
        }

    }

    private fun setRegViews(rootView: View?) {


     /*   tvReminder = rootView!!.findViewById(R.id.tvReminder) as TextView
        tvAdminMode = rootView!!.findViewById(R.id.tvAdminMode) as TextView
        tvReminder!!.setOnClickListener(this)
        tvAdminMode!!.setOnClickListener(this)*/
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
            CertificateException::class,
            KeyStoreException::class,
            IOException::class,
            NoSuchAlgorithmException::class,
            KeyManagementException::class
    )
    private fun getSSLSocketFactory(): SSLSocketFactory {
        val cf = CertificateFactory.getInstance("X.509")
        //  InputStream caInput = getResources().openRawResource(Common.getCertificateAssetName());
        // File path: app\src\main\res\raw\your_cert.cer
        val caInput = activity!!.applicationContext.assets.open(Config.CERT_NAME)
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

    fun ByteArrayToBitmap(byteArray: ByteArray): Bitmap {
        val arrayInputStream = ByteArrayInputStream(byteArray)
        return BitmapFactory.decodeStream(arrayInputStream)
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

    override fun onClick(v: View?) {
        TODO("Not yet implemented")
    }


}