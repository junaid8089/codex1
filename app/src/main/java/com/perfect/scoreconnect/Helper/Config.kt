package com.perfect.scoreconnect.Helper

import android.content.Context
import android.view.View
import android.view.inputmethod.InputMethodManager
import com.perfect.scoreconnect.Adapter.SuretyListAdapter
import java.text.DecimalFormat

object Config {
//
//

    // DEVELOPMENTS 23-01-2025
    val CERT_NAME = "static-vm.pem"
    val BASE_URL = "https://202.164.150.65:14262/ScoreConnectAPI/api/"
    val STATEMENT_URL = "https://202.164.150.65:14262/ScoreConnectAPI"
    val IMAGE_URL = "https://202.164.150.65:14262/ScoreConnectAPI"
    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"

//    val CERT_NAME = "scoreqa.pem"
//    val BASE_URL = "https://112.133.227.123:14013/scoreconnect/api/"
//    val STATEMENT_URL = "https://112.133.227.123:14013/scoreconnect/"
//    val IMAGE_URL = "https://112.133.227.123:14013/scoreconnect/"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"

    // QA 23-01-2025
//    val CERT_NAME = "scoreco_qa.pem"
//    val BASE_URL = "https://112.133.227.123:14422/SCORECONNECT/api/"
//    val STATEMENT_URL = "https://112.133.227.123:14422/SCORECONNECT/"
//    val IMAGE_URL = "https://112.133.227.123:14422/SCORECONNECT/"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"

//    val CERT_NAME = "scoreconnectserver.pem"
//    val BASE_URL = "https://40.81.77.56:14024/SCORECONNECT2024/api/"
//    val STATEMENT_URL = "https://40.81.77.56:14024/SCORECONNECT2024/"
//    val IMAGE_URL = "https://40.81.77.56:14024/SCORECONNECT2024/"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"

//    val CERT_NAME = "calicutcitybank-com.pem"
//    val BASE_URL = "https://mscorecloud.calicutcitybank.com:14090/SCORECONNECT2025/api/"
//    val STATEMENT_URL = "https://mscorecloud.calicutcitybank.com:14090/SCORECONNECT2025/"
//    val IMAGE_URL = "https://mscorecloud.calicutcitybank.com:14090/SCORECONNECT2025/"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"


    // VAS DEMO 23-01-2025
//    val CERT_NAME = "vasdemo.pem"
//    val BASE_URL = "https://202.164.150.222:14103/SCORECONNECT2025/api/"
//    val STATEMENT_URL = "https://202.164.150.222:14103/SCORECONNECT2025/"
//    val IMAGE_URL = "https://202.164.150.222:14103/SCORECONNECT2025/"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"


//    val CERT_NAME = "scoreconnectkuttiyadi.pem"
//    val BASE_URL = "https://20.204.216.111:14090/SCORECONNECT/api/"
//    val STATEMENT_URL = "https://20.204.216.111:14090/SCORECONNECT"
//    val IMAGE_URL = "https://20.204.216.111:14090/SCORECONNECT"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"


    const val SHARED_PREF25 = "personalDet"
    const val SHARED_PREF = "loginsession"
    const val SHARED_PREF1 = "FK_OdMonUsers"
    const val SHARED_PREF2 = "FK_Customer"
    const val SHARED_PREF3 = "Token"
    const val SHARED_PREF4 = "CustomerName"
    const val SHARED_PREF5 = "ID_Area"
    const val SHARED_PREF6 = "AreaName"
    const val SHARED_PREF7 = "TypeCode"
    const val SHARED_PREF8 = "TypeName"
    const val SHARED_PREF9 = "SubModule"
    const val SHARED_PREF10 = "Branch"
    const val SHARED_PREF11 = "Designation"
    const val SHARED_PREF12 = "CusImage"
    const val SHARED_PREF13 = "Mpin"
    const val SHARED_PREF14 = "From"
    const val SHARED_PREF15 = "LastSync"
    const val SHARED_PREF16 = "UserType"
    const val SHARED_PREF17 = "BranchCode"
    const val SHARED_PREF18 = "strUserName"
    const val SHARED_PREF19 = "strUserId"
    const val SHARED_PREF20 = "FK_OdMonUsersAdmin"
    const val SHARED_PREF21 = "FK_OdMonAssignmentUsers"
    const val SHARED_PREF22 = "jsData"
    const val SHARED_PREF23 = "callRecord"
    const val SHARED_PREF24 = "callInfo"
    const val SHARED_PREF26 = "sslcertificate"
    const val SHARED_PREF27 = "AccountSearch"
    const val SHARED_PREF28 = "appcheck"
    const val SHARED_PREF29 = "appcheckstatus"
    const val SHARED_PREF30 = "commonappcode"
    const val SHARED_PREF31 = "lastupdatedate"
    const val SHARED_PREF32 = "CommonAPIURL"
    const val SHARED_PREF33 = "CommonAPI"
    const val SHARED_PREF34 = "lastupdatedatempin"


    object Utils {
        fun hideSoftKeyBoard(context: Context, view: View) {
            try {
                val imm =
                    context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm?.hideSoftInputFromWindow(view.windowToken, InputMethodManager.HIDE_NOT_ALWAYS)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun getDecimelFormate(amount: Double): String? {
        val fmt = DecimalFormat("#,##,##,##,###.00")
        var amt = fmt.format(amount)
        if (amt.substring(0, 1) == ".") {
            amt = "0$amt"
        }
        return amt
    }

    fun disableClick(v: View) {
        v.isEnabled = false
        v.postDelayed({
            v.isEnabled = true
        }, 3000)
    }

}
