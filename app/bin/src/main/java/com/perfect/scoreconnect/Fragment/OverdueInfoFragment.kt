package com.perfect.scoreconnect.Activity

import android.app.ProgressDialog
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.google.gson.GsonBuilder
import com.perfect.bizcorelite.Api.ApiInterface
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_loan_details.tvIntrest
import kotlinx.android.synthetic.main.activity_loan_details.tvPenal
import kotlinx.android.synthetic.main.activity_loan_details.tvSanction
import kotlinx.android.synthetic.main.activity_loan_details.tv_balance_amount
import kotlinx.android.synthetic.main.activity_loan_details.tv_court_action
import kotlinx.android.synthetic.main.activity_loan_details.tv_due_amount
import kotlinx.android.synthetic.main.activity_loan_details.tv_intrest
import kotlinx.android.synthetic.main.activity_loan_details.tv_penal_intrest
import kotlinx.android.synthetic.main.activity_loan_details.tv_pending_instalment
import kotlinx.android.synthetic.main.activity_loan_details.tv_sanc_amount
import kotlinx.android.synthetic.main.activity_loan_details.tv_tax_amount
import kotlinx.android.synthetic.main.activity_loan_details.tv_total_due
import kotlinx.android.synthetic.main.activity_loan_details.tv_total_expa
import kotlinx.android.synthetic.main.activity_loan_details.tv_total_overdue
import kotlinx.android.synthetic.main.activity_loan_details.tvbalance
import kotlinx.android.synthetic.main.activity_loan_details.tvdueamt
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.io.ByteArrayInputStream
import java.io.IOException
import java.security.KeyManagementException
import java.security.KeyStore
import java.security.KeyStoreException
import java.security.NoSuchAlgorithmException
import java.security.cert.CertificateException
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.text.DecimalFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.StringTokenizer
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

class OverdueInfoFragment : Fragment(), View.OnClickListener {

    val TAG : String ="OverdueInfoFragment";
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.fragment_overdueinfo, container, false)
        val activity: GDSDetailsActivity? = activity as GDSDetailsActivity?
        val submod: String = activity!!.sendSubmod()
        Log.e(TAG,"submod  132   "+submod)
        val st = StringTokenizer(submod, ",")
        val s1 = st.nextToken()
        val s2 = st.nextToken()
        val s3 = st.nextToken()





        /*if(s1!=""&& s1!="0" && s2!="0"  && s2!="" && s3!=""&& s3!="0")
        {*/
            Log.i("Values", s1+"\n"+s2+"\n"+s3)
            getPersonalDetail(s1,s2,s3)
        // }
     /*  else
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
                val CommonAPIpref: SharedPreferences = context!!.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF32, 0)
                val CommonAPI = CommonAPIpref.getString("CommonAPI", null)
                val CommonAPIURLpref: SharedPreferences = context!!.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF33, 0)
                val CommonAPIURL = CommonAPIURLpref.getString("CommonAPIURL", null)
                val CommonCodepref: SharedPreferences = context!!.getApplicationContext()
                    .getSharedPreferences(Config.SHARED_PREF30, 0)
                val commonCode = CommonCodepref.getString("commonappcode", null)
                progressDialog = ProgressDialog(activity, R.style.Progress)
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
                        val TokenSP = context!!.getSharedPreferences(
                                Config.SHARED_PREF3,
                                0
                        )
                        token1 = TokenSP.getString("Token", null)!!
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
                        requestObject1.put("CommonAPIURL", CommonAPIURL)
                        requestObject1.put("CommonAPI", CommonAPI)
                        requestObject1.put("ReqTypeMode", "1")
                        //  requestObject1.put("LoanNumber", LoanNumber)

                        Log.e(TAG, "requestObject1  230  " + requestObject1)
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
                                Log.e(TAG, "NEWW   " + response.body())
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

/*
                                    Custname =
                                            personalJobjArrayList.getJSONObject(0).getString("CusName")
                                    CusNumber = personalJobjArrayList.getJSONObject(0)
                                            .getString("CusNumber")

                                    address = personalJobjArrayList.getJSONObject(0)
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
                                            .getString("ShaNumber")

                                    txtv_custno!!.text = CusNumber



                                    tv_name.text = personalJobjArrayList.getJSONObject(0).getString(
                                            "CusName"
                                    )*/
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
                                    tv_balance_amount.text =
                                        "₹ " + loanDueJobjArrayList.getJSONObject(
                                            0
                                        ).getString("Balance")

                                    tv_pending_instalment.text =
                                        "" + loanDueJobjArrayList.getJSONObject(
                                            0
                                        ).getInt("PendingInstalments")

                                    tv_due_amount.text =
                                        "₹ " + loanDueJobjArrayList.getJSONObject(0).getString(
                                            "DueAmount"
                                        )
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

                                    tv_total_overdue.text =
                                        "₹ " + loanDueJobjArrayList.getJSONObject(
                                            0
                                        ).getString("TotalOverdue")

                                    tv_total_due.text =
                                        "₹ " + loanDueJobjArrayList.getJSONObject(0).getString(
                                            "TotalDue"
                                        )


                                    if (s1.equals("ODGD")) {
                                         tvSanction.setText("Sala Amount")
                                        tvbalance.setText("Installment Amount")
                                          tvIntrest.setText("Fine")
                                         tvdueamt.setText("Bonus Amount")
                                         tvPenal.setText("Forfeit")
                                       //   llIntPeriod.visibility = View.GONE
                                        //  llROI.visibility = View.GONE
                                    } else {
                                        tvSanction.setText("Sanction Amount")
                                        tvbalance.setText("Principal Balance")
                                        tvIntrest.setText("Interest")
                                        tvdueamt.setText("Principal Due")
                                        tvPenal.setText("Penal Interest")
                                      //  llIntPeriod.visibility = View.VISIBLE
                                     //   llROI.visibility = View.VISIBLE
                                    }

                                 /*   tv_branch.text =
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
                                    tv_due_date.text =
                                            loanDueJobjArrayList.getJSONObject(0).getString(
                                                    "DueDate"
                                            )
                                    tv_Period.text =
                                            "" + loanDueJobjArrayList.getJSONObject(0).getInt(
                                                    "Period"
                                            )*/
                                        tv_sanc_amount.text = "₹ "+loanDueJobjArrayList.getJSONObject(0).getString("SanctionAmount")

                                  /*  val SanctionAmount =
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
                                    txtv_noofinst!!.text =
                                            loanDueJobjArrayList.getJSONObject(0).getString(
                                                    "Noofinst"
                                            )

*/

                                    suretyJobjArrayList = jobjt.getJSONArray("securityDetailsList")
                                    actionSummaryJobjArrayList =
                                            jobjt.getJSONArray("CallSummaryDetailsinfo")
                                    CourtActionJobjArrayList =
                                            jobjt.getJSONArray("CourtActionDetails")

                                } else if (jObject.getString("StatusCode") == "1") {
                                    progressDialog!!.dismiss()

                                    val dialogBuilder = com.perfect.scoreconnect.session.SessionAlertDialogBuilder(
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
                                Log.e(TAG,"Exception  571   "+e.toString())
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

    override fun onClick(v: View?) {

        when (v?.id) {


        }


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



















}