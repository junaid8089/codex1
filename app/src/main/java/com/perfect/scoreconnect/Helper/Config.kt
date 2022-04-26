package com.perfect.scoreconnect.Helper

import android.content.Context
import android.view.View
import android.view.inputmethod.InputMethodManager
import java.text.DecimalFormat


object Config {



//    // DEVELOPMENT

    val CERT_NAME = "perfectdemo.pem"  //DEVELOPMENT
    val BASE_URL = "https://202.164.150.65:14262/ScoreConnectAPI/api/"
    val STATEMENT_URL = "https://202.164.150.65:14262/ScoreConnectAPI/"
    val IMAGE_URL = "https://202.164.150.65:14262/ScoreConnectAPI/"


   /* val CERT_NAME = "perfectdemo.pem"  //QA
    val BASE_URL = "https://202.164.150.65:14262/ScoreconnectQA/api/"
    val STATEMENT_URL = "https://202.164.150.65:14262/ScoreconnectQA/"
    val IMAGE_URL = "https://202.164.150.65:14262/ScoreconnectQA/"*/

   /* val CERT_NAME = "perfectdemo.pem"  //qa IOS
    val BASE_URL = "https://202.164.150.65:14262/SCIOSAPI/api/"
    val STATEMENT_URL = "https://202.164.150.65:14262/SCIOSAPI/"
    val IMAGE_URL = "https://202.164.150.65:14262/SCIOSAPI/"*/

//DEMO


/*
val CERT_NAME = "scoreconnectserver.pem"  //DEMO

    val BASE_URL = "https://40.81.77.56:14024/ScoreConnect/api/"
    val STATEMENT_URL = "https://40.81.77.56:14024/ScoreConnect/"
    val IMAGE_URL = "https://40.81.77.56:14024/ScoreConnect/"

*/


//kothamangalam

   /* val CERT_NAME = "scoreconnectserver.pem"  //DEVELOPMENT
    val BASE_URL = "https://13.71.91.134:14003/ScoreConnectAPI/api/"
    val STATEMENT_URL = "https://13.71.91.134:14003/ScoreConnectAPI/"
    val IMAGE_URL = "https://13.71.91.134:14003/ScoreConnectAPI/"*/



    // DEMO NEW
//    val CERT_NAME = "perfectdemo.pem"  //QA
//    val BASE_URL = "https://202.164.150.65:14262/ScoreconnectAPIQA/api/"


//    // CAlicut City Bank
//    val CERT_NAME = "calicutcitybank.pem"  //QA
//    val BASE_URL = "https://mscore.calicutcitybank.com:14001/ScoreConnectAPI/api/"


    // Chekkiad , Mananthavady, Meppayyur
 /*   val CERT_NAME = "meppayurnew.pem"
    val BASE_URL = "https://13.71.91.134:14003/ScoreConnectAPI/api/"
*/


    //Kuruvattoor
//    val CERT_NAME = "kuruvattoo.pem"  //live
//    val BASE_URL = "https://103.78.221.136:14090/ScoreConnectAPI/api/"  //live
//    val STATEMENT_URL = "https://202.164.150.65:14262/ScoreConnectAPI/"
//    val IMAGE_URL = "https://202.164.150.65:14262/ScoreConnectAPI/"

    //Meppayur Co-operative Town Bank Ltd

    // 07.12.2020 L
//    val CERT_NAME = "meppayurnew.pem"
////    val CERT_NAME = "meppayur.pem"
//    val BASE_URL = " https://13.71.91.134:14003/ScoreConnectAPI/api/"




//    val CERT_NAME = "mannarkkad.pem" //Mannarkkad  Rural bank
//    val BASE_URL = "https://52.172.13.11:14090/ScoreConnectAPI/api/"


//    // 07.12.2020 L
//    val CERT_NAME = "calicutcitybank.pem" //Calicut towm bank
//    val BASE_URL = "https://117.218.68.31:14080/ScoreConnectAPI/api/"  //Calicut towm bank

    //Chathamangalam
    /*val CERT_NAME = "scoreconnectserver.pem"  //QA
    val BASE_URL = "https://13.71.91.134:14003/ScoreConnectAPI/api/"
*/

    //parappanangadi
   /* val CERT_NAME = "scoreconnectserver.pem"  //QA
    val BASE_URL = "https://117.240.174.170:14090/ScoreConnectAPI/api/"*/

    //KAYANNA
  /*  val CERT_NAME = "scoreconnectserver.pem"
    val BASE_URL = "https://13.71.91.134:14003/ScoreConnectAPI/api/"*/

    //Kunnamangalam
//     val CERT_NAME = "scoreconnectserver.pem"
//      val BASE_URL = "https://59.96.23.239:14090/ScoreConnect/api/"

//parappanangadi
  /*  val CERT_NAME = "scoreconnectserver.pem"
    val BASE_URL = "https://117.240.174.170:14090/ScoreConnectAPI/api/"
    val STATEMENT_URL = "https://117.240.174.170:14090/ScoreConnectAPI/"
    val IMAGE_URL = "https://117.240.174.170:14090/ScoreConnectAPI/"*/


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




    object Utils {
        fun hideSoftKeyBoard(context: Context, view: View) {
            try {
                val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm?.hideSoftInputFromWindow(view.windowToken, InputMethodManager.HIDE_NOT_ALWAYS)
            } catch (e: Exception) {
                // TODO: handle exception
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
}
