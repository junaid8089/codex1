package com.perfect.scoreconnect.Helper

import android.content.Context
import android.view.View
import android.view.inputmethod.InputMethodManager
import java.text.DecimalFormat

object Config {
//

//DEVELOPMENT
  /*  val CERT_NAME = "static-vm.pem"
    val BASE_URL = "https://202.164.150.65:14262/ScoreConnectAPI/api/"
    val STATEMENT_URL = "https://202.164.150.65:14262/ScoreConnectAPI"
    val IMAGE_URL = "https://202.164.150.65:14262/ScoreConnectAPI"*/
//QA

    val CERT_NAME = "qa.pem"
    val BASE_URL = "https://112.133.227.123:14013/ScoreConnect/api/"
    val STATEMENT_URL = "https://112.133.227.123:14013/ScoreConnect"
    val IMAGE_URL = "https://112.133.227.123:14013/ScoreConnect"

//PUDUPADI
   /* val CERT_NAME = "scoreconnectserver.pem"
    val BASE_URL = "https://202.65.137.115:14090/scoreconnect/api/"
    val STATEMENT_URL = "https://202.65.137.115:14090/scoreconnect"
    val IMAGE_URL = "https://202.65.137.115:14090/scoreconnect"*/

//live test mannur scb
/*    val CERT_NAME = "scoreconnectserver.pem"
    val BASE_URL = "https://103.199.161.144:14090/ScoreConnect/api/"
    val STATEMENT_URL = "https://103.199.161.144:14090/ScoreConnect"
    val IMAGE_URL = "https://103.199.161.144:14090/ScoreConnect"*/

    //thalassery

  /*  val CERT_NAME = "thalassery.pem"
    val BASE_URL = "https://117.241.72.188:14090/SCORECONNECT/api/"`1
    val STATEMENT_URL = "https://117.241.72.188:14090/SCORECONNECT"
    val IMAGE_URL = "https://117.241.72.188:14090/SCORECONNECT"
*/

//    val CERT_NAME = "perfectios.pem"
//    val BASE_URL = "http1s://202.164.150.65:14262/SCIOSAPI/api/"
//    val STATEMENT_URL = "https://202.164.150.65:14262/SCIOSAPI/"
//    val IMAGE_URL = "https://202.164.150.65:14262/SCIOSAPI/"

    //QA


  /* val CERT_NAME     = "scoreqa.pem"  //QA
     val BASE_URL      = "https://112.133.227.123:14013/scoreconnect/api/"
    val STATEMENT_URL = "https://112.133.227.123:14013/scoreconnect/"
    val IMAGE_URL     = "https://112.133.227.123:14013/scoreconnect/"
*/


   /* val CERT_NAME = "perfectdemo.pem"  //qa IOS
    val BASE_URL = "https://202.164.150.65:14262/SCIOSAPI/api/"
    val STATEMENT_URL = "https://202.164.150.65:14262/SCIOSAPI/"
    val IMAGE_URL = "https://202.164.150.65:14262/SCIOSAPI/"
*/

//    val CERT_NAME = "manuurscore.pem"  //MANNUR
//    val BASE_URL = "https://103.199.161.144:14090/ScoreConnect/api/"
//    val STATEMENT_URL = "https://103.199.161.144:14090/ScoreConnect/"
//    val IMAGE_URL = "https://103.199.161.144:14090/ScoreConnect/"

/*    val CERT_NAME = "demo.pem"
    val BASE_URL = "https://40.81.77.56:14024/PERFECTSCORECONNECT/api/"
    val STATEMENT_URL = "https://40.81.77.56:14024/PERFECTSCORECONNECT"
    val IMAGE_URL = "https://40.81.77.56:14024/PERFECTSCORECONNECT"*/



//    val CERT_NAME = "kotturscore.pem"  //Kottur scb
//    val BASE_URL = "https://13.71.91.134:14003/ScoreConnectAPI/api/"
//    val STATEMENT_URL = "https://13.71.91.134:14003/ScoreConnectAPI/"
//    val IMAGE_URL = "https://13.71.91.134:14003/ScoreConnectAPI/"

  /*  val CERT_NAME = "calicutcitybank.pem"  //calicutcitybank
    val BASE_URL = "https://mscore.calicutcitybank.com:14002/ScoreConnectAPI/api/"
    val STATEMENT_URL = "https://mscore.calicutcitybank.com:14002/ScoreConnectAPI/"
    val IMAGE_URL = "https://mscore.calicutcitybank.com:14002/ScoreConnectAPI/"*/

//    val CERT_NAME = "kakkurscore.pem"  //KakkurScb
//    val BASE_URL = "https://112.133.192.173:14090/ScoreConnect/api/"
//    val STATEMENT_URL = "https://112.133.192.173:14090/ScoreConnect/"
//    val IMAGE_URL = "https://112.133.192.173:14090/ScoreConnect/"

//    val CERT_NAME = "parappanagadiscore.pem"  //PARAPPANGADI
//    val BASE_URL = "https://117.240.174.170:14090/ScoreConnectAPI/api/"
//    val STATEMENT_URL = "https://117.240.174.170:14090/ScoreConnectAPI/"
//    val IMAGE_URL = "https://117.240.174.170:14090/ScoreConnectAPI/"

//    val CERT_NAME = "calicuttownscore.pem"  //CALICUT TOWN
//    val BASE_URL = "https://202.164.150.136:14080/ScoreConnectAPI/api/"
//    val STATEMENT_URL = "https://202.164.150.136:14080/ScoreConnectAPI/"
//    val IMAGE_URL = "https://202.164.150.136:14080/ScoreConnectAPI/"

//    val CERT_NAME = "meppayyurscore.pem"  //Meppayyur
//    val BASE_URL = "https://117.196.15.6:14090/scoreconnect/api/"
//    val STATEMENT_URL = "https://117.196.15.6:14090/scoreconnect/"
//    val IMAGE_URL = "https://117.196.15.6:14090/scoreconnect/"

//    val CERT_NAME = "meppayyurtownscore.pem"  //MEPPAYYUR TOWN
//    val BASE_URL = "https://13.71.91.134:14003/ScoreConnectAPI/api/"
//    val STATEMENT_URL = "https://13.71.91.134:14003/ScoreConnectAPI/"
//    val IMAGE_URL = "https://13.71.91.134:14003/ScoreConnectAPI/"

//    val CERT_NAME = "mannarkkadscore.pem"  //MANNARKKAD SCB
//    val BASE_URL = "https://52.172.13.11:14090/ScoreConnectAPI/api/"
//    val STATEMENT_URL = "https://52.172.13.11:14090/ScoreConnectAPI/"
//    val IMAGE_URL = "https://52.172.13.11:14090/ScoreConnectAPI/"

//    val CERT_NAME = "kayannascore.pem"  //KAYANNA SCB
//    val BASE_URL = "https://13.71.91.134:14003/ScoreConnectAPI/api/"
//    val STATEMENT_URL = "https://13.71.91.134:14003/ScoreConnectAPI/"
//    val IMAGE_URL = "https://13.71.91.134:14003/ScoreConnectAPI/"

//    val CERT_NAME = "thekkumbhagamscore.pem"  //THEKKUMBHAGAM SCB
//    val BASE_URL = "https://13.71.91.134:14003/ScoreConnectAPI/api/"
//    val STATEMENT_URL = "https://13.71.91.134:14003/ScoreConnectAPI/"
//    val IMAGE_URL = "https://13.71.91.134:14003/ScoreConnectAPI/"

//    val CERT_NAME = "kothamangalam.pem"  //Kothamangalam SCB
//    val BASE_URL = "https://13.71.91.134:14003/ScoreConnectAPI/api/"
//    val STATEMENT_URL = "https://13.71.91.134:14003/ScoreConnectAPI/"
//    val IMAGE_URL = "https://13.71.91.134:14003/ScoreConnectAPI/"

//    val CERT_NAME = "mananthavadicus.pem"  //Mananthavadi CUS
//    val BASE_URL = "https://13.71.91.134:14003/ScoreConnectAPI/api/"
//    val STATEMENT_URL = "https://13.71.91.134:14003/ScoreConnectAPI/"
//    val IMAGE_URL = "https://13.71.91.134:14003/ScoreConnectAPI/"

    /*KURUVATTOOR*/
//    val CERT_NAME     = "scoreconnectserver.pem"
//    val BASE_URL      = "https://103.78.221.136:14090/ScoreConnectAPI/api/"
//    val STATEMENT_URL = "https://103.78.221.136:14090/ScoreConnectAPI/"
//    val IMAGE_URL     = "https://103.78.221.136:14090/ScoreConnectAPI/"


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
    const val SHARED_PREF28 ="appcheck"
    const val SHARED_PREF29 ="appcheckstatus"
    const val SHARED_PREF30 ="commonappcode"
    const val SHARED_PREF31 ="lastupdatedate"
    const val SHARED_PREF32 ="CommonAPIURL"
    const val SHARED_PREF33 ="CommonAPI"
    const val SHARED_PREF34 ="lastupdatedatempin"

    object Utils {
        fun hideSoftKeyBoard(context: Context, view: View) {
            try {
                val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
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

    fun disableClick(v : View) {
        v.isEnabled = false
        v.postDelayed({
            v.isEnabled = true
        },3000)
    }

}
