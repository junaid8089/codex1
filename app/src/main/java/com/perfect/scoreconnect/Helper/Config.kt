package com.perfect.scoreconnect.Helper

import android.app.ActivityManager
import android.content.Context
import android.view.View
import android.view.inputmethod.InputMethodManager
import com.perfect.scoreconnect.Database.DBHandler
import java.text.DecimalFormat

object Config {


    // DEVELOPMENTS 23-01-2025
//    val CERT_NAME = "static-vm.pem"
//    val BASE_URL = "http://202.164.150.65:14262/ScoreConnectAPI/api/"
//    val STATEMENT_URL = "http://202.164.150.65:14262/ScoreConnectAPI"
//    val IMAGE_URL = "http://202.164.150.65:14262/ScoreConnectAPI"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"


    val CERT_NAME = "static-vm.pem"
    val BASE_URL = "https://testpg.perfectlimited.com:14279/Scoreconnect/api/"
    val STATEMENT_URL = "https://testpg.perfectlimited.com:14279/Scoreconnect"
    val IMAGE_URL = "https://testpg.perfectlimited.com:14279/Scoreconnect"
    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"

//    val CERT_NAME = "bankingdev.pem"
//    val BASE_URL = "https://bankingdev.perfectlimited.com:16012/scoreconnect/api/"
//    val STATEMENT_URL = "https://bankingdev.perfectlimited.com:16012/scoreconnect"
//    val IMAGE_URL = "https://bankingdev.perfectlimited.com:16012/scoreconnect"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"


//    val CERT_NAME = "scorevas.pem"
//    val BASE_URL = "https://202.164.150.222:14103/2026ScoreConnect/api/"
//    val STATEMENT_URL = "https://202.164.150.222:14103/2026ScoreConnect"
//    val IMAGE_URL = "https://202.164.150.222:14103/2026ScoreConnect"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"

//    val CERT_NAME = "scorekannurscb.pem"
//    val BASE_URL = "https://13.71.91.134:14003/ScoreConnectKannurSCB/api/"
//    val STATEMENT_URL = "https://13.71.91.134:14003/ScoreConnectKannurSCB"
//    val IMAGE_URL = "https://13.71.91.134:14003/ScoreConnectKannurSCB"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"


//    val CERT_NAME = "bankingqa.pem"
//    val BASE_URL = "https://bankingqa.perfectlimited.com:16006/SCORECONNECT/api/"
//    val STATEMENT_URL = "https://bankingqa.perfectlimited.com:16006/SCORECONNECT"
//    val IMAGE_URL = "https://bankingqa.perfectlimited.com:16006/SCORECONNECT"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"

//    val CERT_NAME = "scoredemo.pem"
//    val BASE_URL = "https://202.164.150.222:14103/VasScoreConnect/api/"
//    val STATEMENT_URL = "https://202.164.150.222:14103/VasScoreConnect"
//    val IMAGE_URL = "https://202.164.150.222:14103/VasScoreConnect"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"

//    val CERT_NAME = "scoredemo.pem"
//    val BASE_URL = "https://202.65.137.115:14090/ScoreConnectPuduppadi/api/"
//    val STATEMENT_URL = "https://202.65.137.115:14090/ScoreConnectPuduppadi"
//    val IMAGE_URL = "https://202.65.137.115:14090/ScoreConnectPuduppadi"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"


//    val CERT_NAME = "mscoreserver.pem"
//    val BASE_URL = "https://112.133.227.123:14013/scoreconnect/api/"
//    val STATEMENT_URL = "https://112.133.227.123:14013/scoreconnect/"
//    val IMAGE_URL = "https://112.133.227.123:14013/scoreconnect/"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"

 //    QA 23-01-2025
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

//    val CERT_NAME = "easrernad.pem"
//    val BASE_URL = "https://13.71.91.134:14003/ScoreConnectEastEarnadSCB/api/"
//    val STATEMENT_URL = "https://13.71.91.134:14003/ScoreConnectEastEarnadSCB"
//    val IMAGE_URL = "https://13.71.91.134:14003/ScoreConnectEastEarnadSCB"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"

//    val CERT_NAME = "mannurscb.pem"
//    val BASE_URL = "https://103.199.161.144:14090/ScoreconnectMannurRCB/api/"
//    val STATEMENT_URL = "https://103.199.161.144:14090/ScoreconnectMannurRCB"
//    val IMAGE_URL = "https://103.199.161.144:14090/ScoreconnectMannurRCB"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"

//    val CERT_NAME = "calicuttown.pem"
//    val BASE_URL = "https://4.213.177.36:14090/ScoreConnectCalicutTownBank/api/"
//    val STATEMENT_URL = "https://4.213.177.36:14090/ScoreConnectCalicutTownBank"
//    val IMAGE_URL = "https://4.213.177.36:14090/ScoreConnectCalicutTownBank"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"


//    val CERT_NAME = "scoreurban.pem"
//    val BASE_URL = "https://scoreaidemo.perfectlimited.com:14012/UrbanScoreConnect/api/"
//    val STATEMENT_URL = "https://scoreaidemo.perfectlimited.com:14012/UrbanScoreConnect"
//    val IMAGE_URL = "https://scoreaidemo.perfectlimited.com:14012/UrbanScoreConnect"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"

//    val CERT_NAME = "scoreai.pem"
//    val BASE_URL = "https://scoreaidemo.perfectlimited.com:14012/Ai-ScoreConnect/api/"
//    val STATEMENT_URL = "https://scoreaidemo.perfectlimited.com:14012/Ai-ScoreConnect"
//    val IMAGE_URL = "https://scoreaidemo.perfectlimited.com:14012/Ai-ScoreConnect"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"

//    val CERT_NAME = "chathamangalam.pem"
//    val BASE_URL = "https://13.71.91.134:14003/ScoreConnectChathamangalamSCB/api/"
//    val STATEMENT_URL = "https://13.71.91.134:14003/ScoreConnectChathamangalamSCB"
//    val IMAGE_URL = "https://13.71.91.134:14003/ScoreConnectChathamangalamSCB"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"

//    val CERT_NAME = "scoreclappana.pem"
//    val BASE_URL = "https://13.71.91.134:14003/ScoreConnectClappanaSCB/api/"
//    val STATEMENT_URL = "https://13.71.91.134:14003/ScoreConnectClappanaSCB"
//    val IMAGE_URL = "https://13.71.91.134:14003/ScoreConnectClappanaSCB"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"

//    val CERT_NAME = "mannarkadscb.pem"
//    val BASE_URL = "https://52.172.13.11:14090/ScoreConnectMannarkkad/api/"
//    val STATEMENT_URL = "https://52.172.13.11:14090/ScoreConnectMannarkkad"
//    val IMAGE_URL = "https://52.172.13.11:14090/ScoreConnectMannarkkad"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"

//    val CERT_NAME = "kuruvatturscb.pem"
//    val BASE_URL = "https://20.207.204.0:14090/ScoreConnectKuruvatturSCB/api/"
//    val STATEMENT_URL = "https://20.207.204.0:14090/ScoreConnectKuruvatturSCB"
//    val IMAGE_URL = "https://20.207.204.0:14090/ScoreConnectKuruvatturSCB"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"

//    val CERT_NAME = "azhikodescb.pem"
//    val BASE_URL = "https://4.224.58.243:14090/SCORECONNECTAZHIKODE/api/"
//    val STATEMENT_URL = "https://4.224.58.243:14090/SCORECONNECTAZHIKODE"
//    val IMAGE_URL = "https://4.224.58.243:14090/SCORECONNECTAZHIKODE"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"

//    val CERT_NAME = "ramanattukarascb.pem"
//    val BASE_URL = "https://13.71.91.134:14003/ScoreConnectRamanattukaraSCB/api/"
//    val STATEMENT_URL = "https://13.71.91.134:14003/ScoreConnectRamanattukaraSCB"
//    val IMAGE_URL = "https://13.71.91.134:14003/ScoreConnectRamanattukaraSCB"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"

//    val CERT_NAME = "omasseryscore.pem"
//    val BASE_URL = "https://103.56.38.162:14090/ScoreConnectOmasserySCB/api/"
//    val STATEMENT_URL = "https://103.56.38.162:14090/ScoreConnectOmasserySCB"
//    val IMAGE_URL = "https://103.56.38.162:14090/ScoreConnectOmasserySCB"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"

//    val CERT_NAME = "kadalundiscore.pem"
//    val BASE_URL = "https://4.213.168.33:14090/ScoreconnectKadalundiSCB/api/"
//    val STATEMENT_URL = "https://4.213.168.33:14090/ScoreconnectKadalundiSCB"
//    val IMAGE_URL = "https://4.213.168.33:14090/ScoreconnectKadalundiSCB"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"

//    val CERT_NAME = "scorenaduvil.pem"
//    val BASE_URL = "https://13.71.91.134:14003/ScoreConnectNaduvilSCB/api/"
//    val STATEMENT_URL = "https://13.71.91.134:14003/ScoreConnectNaduvilSCB"
//    val IMAGE_URL = "https://13.71.91.134:14003/ScoreConnectNaduvilSCB"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"

//    val CERT_NAME = "scoreconnectkodiyathur.pem"
//    val BASE_URL = "https://98.70.81.41:14070/ScoreConnectKodiyathoorSCB/api/"
//    val STATEMENT_URL = "https://98.70.81.41:14070/ScoreConnectKodiyathoorSCB"
//    val IMAGE_URL = "https://98.70.81.41:14070/ScoreConnectKodiyathoorSCB"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"

//    val CERT_NAME = "kayannascb.pem"
//    val BASE_URL = "https://13.71.91.134:14003/ScoreConnectKayannaSCB/api/"
//    val STATEMENT_URL = "https://13.71.91.134:14003/ScoreConnectKayannaSCB"
//    val IMAGE_URL = "https://13.71.91.134:14003/ScoreConnectKayannaSCB"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"

//    val CERT_NAME = "bankingqa.pem"
//    val BASE_URL = "https://bankingqa.perfectlimited.com:16006/SCORECONNECT/api/"
//    val STATEMENT_URL = "https://bankingqa.perfectlimited.com:16006/SCORECONNECT"
//    val IMAGE_URL = "https://bankingqa.perfectlimited.com:16006/SCORECONNECT"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"

//    val CERT_NAME = "scorenattika.pem"
//    val BASE_URL = "https://137.59.84.102:14090/ScoreConnectNattika/api/"
//    val STATEMENT_URL = "https://137.59.84.102:14090/ScoreConnectNattika"
//    val IMAGE_URL = "https://137.59.84.102:14090/ScoreConnectNattika"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"


//    val CERT_NAME = "scoreconnecteasternad.pem"
//    val BASE_URL = "https://13.71.91.134:14003/ScoreConnectEastEarnadSCB/api/"
//    val STATEMENT_URL = "https://13.71.91.134:14003/ScoreConnectEastEarnadSCB"
//    val IMAGE_URL = "https://13.71.91.134:14003/ScoreConnectEastEarnadSCB"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"

//    val CERT_NAME = "score_kuttikattor.pem"
//    val BASE_URL = "https://13.71.91.134:14003/ScoreConnectKuttikkattoorCUS/api/"
//    val STATEMENT_URL = "https://13.71.91.134:14003/ScoreConnectKuttikkattoorCUS"
//    val IMAGE_URL = "https://13.71.91.134:14003/ScoreConnectKuttikkattoorCUS"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"

//    val CERT_NAME = "score_mitco.pem"
//    val BASE_URL = "https://202.164.150.222:14103/MitcoScoreConnect/api/"
//    val STATEMENT_URL = "https://202.164.150.222:14103/MitcoScoreConnect"
//    val IMAGE_URL = "https://202.164.150.222:14103/MitcoScoreConnect"
//    val PRIVACY_POLICY_URL = "https://perfectlimited.com/Privacy-policy/ScoreConnect/privacy-policy.html"


    lateinit var dbHelper : DBHandler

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
    const val SHARED_PREF35 = "fireBaseToken"  //FireBase User Token
    const val SHARED_PREF36 = "deviceID"  //FireBase User Token
    const val SHARED_PREF37 = "QR_VALUE"  //FireBase User Token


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
    fun disableClick1(v: View) {
        v.isEnabled = false
        v.postDelayed({
            v.isEnabled = true
        }, 1000)
    }

    fun isServiceRunning(context: Context, serviceClass: Class<*>): Boolean {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager

        for (serviceInfo in activityManager.getRunningServices(Int.MAX_VALUE)) {
            if (serviceClass.name == serviceInfo.service.className) {
                // Service is running
                return true
            }
        }
        // Service is not running
        return false
    }

    fun dologoutchanges(applicationContext: Context) {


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

        val fireBaseTokenSP = applicationContext.getSharedPreferences(Config.SHARED_PREF35, 0)
        val fireBaseTokenEditer = fireBaseTokenSP.edit()
        fireBaseTokenEditer.putString("fireBaseToken", "")
        fireBaseTokenEditer.commit()

        val deviceIDSP = applicationContext.getSharedPreferences(Config.SHARED_PREF36, 0)
        val deviceIDEditer = deviceIDSP.edit()
        deviceIDEditer.putString("deviceID", "")
        deviceIDEditer.commit()

        dbHelper = DBHandler(applicationContext)
        dbHelper.deleteOfflineData()
        dbHelper.deleteSiteVisitData()
        dbHelper.deleteArchSiteVisitData()


    }

}
