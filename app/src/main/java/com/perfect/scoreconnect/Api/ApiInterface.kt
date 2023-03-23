package com.perfect.bizcorelite.Api

import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiInterface {

    @POST("User/LoginVarification")
    fun getLogin(@Body body: RequestBody):Call<String>

    @POST("User/LoanHistoryDetails")
    fun getLoanHistoryDetails(@Body body: RequestBody):Call<String>

    @POST("User/PerformanceList")
    fun getPerformanceList(@Body body: RequestBody):Call<String>

    @POST("User/BannerPerformanceListdetails")
    fun getBannerPerformanceList(@Body body: RequestBody): Call<String>

    @POST("User/OdMonitoringProcessData")
    fun getList(@Body body: RequestBody):Call<String>

    @POST("User/OTPVarification")
    fun getOTPVerification(@Body body: RequestBody):Call<String>

    @POST("User/SetMPIN")
    fun getSetMPIN(@Body body: RequestBody):Call<String>

    @POST("User/VerifyMPIN")
    fun getVerifyMPIN(@Body body: RequestBody):Call<String>

    @POST("User/ChangeMPIN")
    fun getChangeMPIN(@Body body: RequestBody):Call<String>

    @POST("User/OdMonLoanIndividualDetails")
    fun getOdMonLoanIndividualDetails(@Body body: RequestBody):Call<String>

    @POST("User/ModuleTypeDetails")
    fun getAccountType(@Body body: RequestBody):Call<String>

    @POST("User/BranchDetails")
    fun getBranchDetails(@Body body: RequestBody):Call<String>

    @POST("User/CustomerSendMessage")
    fun getCustomerSendMessage(@Body body: RequestBody):Call<String>

    @POST("User/Notification")
    fun getNotification(@Body body: RequestBody):Call<String>

    @POST("User/AreaDetails")
    fun getAreaDetails(@Body body: RequestBody):Call<String>

    @POST("User/TodueListDetails")
    fun getTodueList(@Body body: RequestBody):Call<String>

    @POST("User/OdMonActionDetailsList")
    fun getOdMonActionDetails(@Body body: RequestBody):Call<String>

    @POST("User/OffLineProcessDataDetails")
    fun getOffLineProcessDataDetails(@Body body: RequestBody):Call<String>

    @POST("User/AccountSearchDetails")
    fun getAccountSearchDetails(@Body body: RequestBody):Call<String>

    @POST("User/UpdateOffLineDataInfo")
    fun getUpdateOffLineDataInfo(@Body body: RequestBody):Call<String>

    @POST("User/CustomerLocationImages")
    fun getCustomerLocationImages(@Body body: RequestBody):Call<String>

    @POST("Report/FromTodateConsolidatedRpt")
    fun getFromTodateConsolidatedRpt(@Body body: RequestBody):Call<String>


    @POST("Report/UserWiseConsolidatedRpt")
    fun getUserWiseConsolidatedRpt(@Body body: RequestBody):Call<String>

    @POST("Report/UserWiseConsolidatedDetailedRpt")
    fun getUserWiseConsolidatedDetailedRpt(@Body body: RequestBody):Call<String>

    @POST("Report/FromTodateConsolidatedDetailsRpt")
    fun getFromTodateConsolidatedDetailsRpt(@Body body: RequestBody):Call<String>

    @POST("Report/UserWiseActionDetailsRpt")
    fun getUserWiseActionDetailsRpt(@Body body: RequestBody):Call<String>

    @POST("User/BankDetails")
    fun getBankDetails(@Body body: RequestBody):Call<String>

    @POST("User/ModuleDetails")
    fun getModuleDetails(@Body body: RequestBody):Call<String>

    @POST("User/ModuleTypeAreaAndPendingInst")
    fun getModuleTypeAreaAndPendingInst(@Body body: RequestBody):Call<String>

    @POST("User/UserDetails")
    fun getUserDetailst(@Body body: RequestBody):Call<String>

    @POST("User/NotificationDetailsList")
    fun getNotificationList(@Body body: RequestBody):Call<String>

    @POST("User/UpdateNotificationDetailsList")
    fun getNotificationStatus(@Body body: RequestBody):Call<String>

    @POST("User/NotificationDetailsUpdateInfo")
    fun getNotificationData(@Body body: RequestBody):Call<String>

    @POST("User/UserDetails")
    fun getUserList(@Body body: RequestBody):Call<String>

    @POST("User/AdminSendNotificationList")
    fun getNotificationInbox(@Body body: RequestBody):Call<String>

    @POST("User/BannerPerformanceListdetails")
    fun getHomeStarBanner(@Body body: RequestBody):Call<String>

    @POST("User/UserDetails")
    fun getHigerAutList(@Body body: RequestBody):Call<String>

    @POST("User/DemandListDetails")
    fun getDemandList(@Body body: RequestBody):Call<String>


    @POST("User/LoanApplicationList")
    fun getloanapplist(@Body body: RequestBody):Call<String>

    @POST("User/DashBoardDetails")
    fun getDashboard1(@Body body: RequestBody):Call<String>

    @POST("User/DashBoardCallDetailsList")
    fun getCallStatus(@Body body: RequestBody):Call<String>

    @POST("User/DashBoardDetailsView")
    fun getDetailsView(@Body body: RequestBody):Call<String>

    @POST("User/DashBoardMainData")
    fun getDashboard(@Body body: RequestBody):Call<String>


    @POST("User/DashBoardCountDetailsView")
    fun getDashBoardCountDetailsView(@Body body: RequestBody):Call<String>

    @POST("User/CustomerLoactionDets")
    fun getDashBoardlocationdets(@Body body: RequestBody):Call<String>

    @POST("User/GetCustomerLoactionDets")
    fun getDashBoardcustlocationdets(@Body body: RequestBody):Call<String>

    @POST("Report/StatementOfAccount")
    fun getStatementOfAccount(@Body body: RequestBody):Call<String>

    @POST("User/GetDueListOfAccounts")
    fun getduelistAccnts(@Body body: RequestBody):Call<String>


    @POST("Report/StatementOfAccountReport")
    fun getStatementOfAccountReport(@Body body: RequestBody):Call<String>

    @POST("User/CustomerLoanAndDepositDetails")
    fun getAccntshare(@Body body: RequestBody):Call<String>

    @POST("User/AgentNoteHistoryDetails")
    fun getAgentNoteHistoryDetails(@Body body: RequestBody):Call<String>

    @POST("User/AgentNoteHistoryDetailedList")
    fun getAgentNoteHistoryDetailedList(@Body body: RequestBody):Call<String>

    @POST("User/CommonAppChecking")
    fun getCommomappchecking(@Body body: RequestBody):Call<String>

    @POST("User/CommoncodeChecking")
    fun getCommoncode(@Body body: RequestBody):Call<String>

}

