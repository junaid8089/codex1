package com.perfect.bizcorelite.Api

import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface ApiInterface {

    @POST("User/LoginVarification")
    fun getLogin(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/LoanHistoryDetails")
    fun getLoanHistoryDetails(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/PerformanceList")
    fun getPerformanceList(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/BannerPerformanceListdetails")
    fun getBannerPerformanceList(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody): Call<String>

    @POST("User/OdMonitoringProcessData")
    fun getList(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/OTPVarification")
    fun getOTPVerification(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/SetMPIN")
    fun getSetMPIN(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/VerifyMPIN")
    fun getVerifyMPIN(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/ChangeMPIN")
    fun getChangeMPIN(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

        @POST("User/OdMonLoanIndividualDetails")
    fun getOdMonLoanIndividualDetails(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/ModuleTypeDetails")
    fun getAccountType(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/BranchDetails")
    fun getBranchDetails(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/CustomerSendMessage")
    fun getCustomerSendMessage(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/Notification")
    fun getNotification(@Body body: RequestBody):Call<String>

    @POST("User/AreaDetails")
    fun getAreaDetails(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/TodueListDetails")
    fun getTodueList(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/OdMonActionDetailsList")
    fun getOdMonActionDetails(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/OffLineProcessDataDetails")
    fun getOffLineProcessDataDetails(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/AccountSearchDetails")
    fun getAccountSearchDetails(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/UpdateOffLineDataInfo")
    fun getUpdateOffLineDataInfo(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/CustomerLocationImages")
    fun getCustomerLocationImages(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("Report/FromTodateConsolidatedRpt")
    fun getFromTodateConsolidatedRpt(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>


    @POST("Report/UserWiseConsolidatedRpt")
    fun getUserWiseConsolidatedRpt(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("Report/UserWiseConsolidatedDetailedRpt")
    fun getUserWiseConsolidatedDetailedRpt(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("Report/FromTodateConsolidatedDetailsRpt")
    fun getFromTodateConsolidatedDetailsRpt(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("Report/UserWiseActionDetailsRpt")
    fun getUserWiseActionDetailsRpt(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/BankDetails")
    fun getBankDetails(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/ModuleDetails")
    fun getModuleDetails(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/ModuleTypeAreaAndPendingInst")
    fun getModuleTypeAreaAndPendingInst(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/UserDetails")
    fun getUserDetailst(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/NotificationDetailsList")
    fun getNotificationList(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/UpdateNotificationDetailsList")
    fun getNotificationStatus(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/NotificationDetailsUpdateInfo")
    fun getNotificationData(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/UserDetails")
    fun getUserList(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/AdminSendNotificationList")
    fun getNotificationInbox(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/BannerPerformanceListdetails")
    fun getHomeStarBanner(@Body body: RequestBody):Call<String>

    @POST("User/UserDetails")
    fun getHigerAutList(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/DemandListDetails")
    fun getDemandList(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>


    @POST("User/LoanApplicationList")
    fun getloanapplist(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/DashBoardDetails")
    fun getDashboard1(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/DashBoardCallDetailsList")
    fun getCallStatus(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/DashBoardDetailsView")
    fun getDetailsView(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/DashBoardMainData")
    fun getDashboard(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>


    @POST("User/DashBoardCountDetailsView")
    fun getDashBoardCountDetailsView(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/CustomerLoactionDets")
    fun getDashBoardlocationdets(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/GetCustomerLoactionDets")
    fun getDashBoardcustlocationdets(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("Report/StatementOfAccount")
    fun getStatementOfAccount(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/GetDueListOfAccounts")
    fun getduelistAccnts(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>


    @POST("Report/StatementOfAccountReport")
    fun getStatementOfAccountReport(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/CustomerLoanAndDepositDetails")
    fun getAccntshare(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

   @POST("User/GetAccountQR")
    fun getAccntqrshare(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/AgentNoteHistoryDetails")
    fun getAgentNoteHistoryDetails(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/AgentNoteHistoryDetailedList")
    fun getAgentNoteHistoryDetailedList(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/CommonAppChecking")
    fun getCommomappchecking(@Body body: RequestBody):Call<String>

    @POST("User/OdMonPropertyDetails")
    fun getOdMonPropertyDetails(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/OdMonPropertyLocation")
    fun getOdMonPropertyLocation(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/OdMonPropertyLocationImages")
    fun getOdMonPropertyLocationImages(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/OdMonPropertyLocationLongitudeAndLatitude")
    fun getOdMonPropertyLocationLongitudeAndLatitude(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/OdMonSmsContentTemplate")
    fun getOdMonSmsContentTemplate(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/CommoncodeChecking")
    fun getCommoncode(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/OdMonActivityHistory")
    fun getOdMonActivityHistory(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/OdMonDeviceRegister")
    fun getOdMonDeviceRegister(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/OdMonLocationDelete")
    fun ApiLocationDelete(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

    @POST("User/MaintenanceMessage")
    fun getMaintenanceMessage(@Header("auth_key") auth_key:String, @Header("token") token:String, @Body body: RequestBody):Call<String>

}

