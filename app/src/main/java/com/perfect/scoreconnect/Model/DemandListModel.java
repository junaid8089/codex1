package com.perfect.scoreconnect.Model;

public class DemandListModel {

    private String  SubModule;
    private String  Fk_AccountNo;
    private String  ID_Customer;
    private String  AccountNo;
    private String  Custmrname;
    private String  Status;
    private String  Dueamt;
    private String  Callstatus;
    private String  Lastcall;
    private String  Lastsitevisit;
    private String  Pending;
    private String  Sitevisitreqst;
    private String  DemandDate;
    private String  DemandAmount;
    private String  MemberNo;


    public DemandListModel(String subModule,String fk_AccountNo,String iD_Customer,String accountNo, String custmrname, String dueamt, String status, String callstatus
                           , String lastcall, String lastsitevisit, String pending, String sitevisitreqst,
                           String Demanddate, String Demandamount,String memberNo
                                ) {
        SubModule = subModule;
        Fk_AccountNo = fk_AccountNo;
        ID_Customer = iD_Customer;
        AccountNo = accountNo;
        Custmrname = custmrname;
        Status = status;
        Dueamt = dueamt;
        Callstatus = callstatus;
        Lastcall = lastcall;
        Lastsitevisit = lastsitevisit;
        Pending = pending;
        Sitevisitreqst = sitevisitreqst;
        DemandDate = Demanddate;
        DemandAmount = Demandamount;
        MemberNo = memberNo;


    }

    public String getSubModule() {
        return SubModule;
    }

    public void setSubModule(String subModule) {
        SubModule = subModule;
    }

    public String getFk_AccountNo() {
        return Fk_AccountNo;
    }

    public void setFk_AccountNo(String fk_AccountNo) {
        Fk_AccountNo = fk_AccountNo;
    }

    public String getID_Customer() {
        return ID_Customer;
    }

    public void setID_Customer(String ID_Customer) {
        this.ID_Customer = ID_Customer;
    }

    public String getAccountNo() {
        return AccountNo;
    }

    public void setAccountNo(String accountNo) {
        AccountNo = accountNo;
    }

    public String getCustmrname() {
        return Custmrname;
    }

    public void setCustmrname(String custmrname) {
        Custmrname = custmrname;
    }

    public String getStatus() {
        return Status;
    }

    public void setStatus(String status) {
        Status = status;
    }

    public String getDueamt() {
        return Dueamt;
    }

    public void setDueamt(String dueamt) {
        Dueamt = dueamt;
    }

    public String getCallstatus() {
        return Callstatus;
    }

    public void setCallstatus(String callstatus) {
        Callstatus = callstatus;
    }


    public String getLastcall() {
        return Lastcall;
    }

    public void setLastcall(String lastcall) {
        Lastcall = lastcall;
    }


    public String getLastsitevisit() {
        return Lastsitevisit;
    }

    public void setLastsitevisit(String lastsitevisit) {
        Lastsitevisit = lastsitevisit;
    }

    public String getPending() {
        return Pending;
    }

    public void setPending(String pending) {
        Pending = pending;
    }

    public String getSitevisitreqst() {
        return Sitevisitreqst;
    }

    public void setSitevisitreqst(String sitevisitreqst) {
        Sitevisitreqst = sitevisitreqst;
    }

    public String getDemandDate() {
        return DemandDate;
    }

    public void setDemandDate(String demandDate) {
        DemandDate = demandDate;
    }

    public String getDemandAmount() {
        return DemandAmount;
    }

    public void setDemandAmount(String demandAmount) {
        DemandAmount = demandAmount;
    }

    public String getMemberNo() {
        return MemberNo;
    }

    public void setMemberNo(String memberNo) {
        MemberNo = memberNo;
    }
}
