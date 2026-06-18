package com.perfect.scoreconnect.Model

public class Share(private val AccountNumber: String,
                   private val IFSCCode: String,
                   private val FundTransferAccount: String,
                   private val Branch: String,
                   private val loantype: String,
                   private val blnce: String,
                   private val name: String,
                   private val isShare: String) {
    /*    public JSONObject getJSONObject() {
        JSONObject obj = new JSONObject();
        try {
            // obj.put("Id", _masterId);
            obj.put("AccountNumber", AccountNumber);
            obj.put("IFSCCode", IFSCCode);


        } catch (JSONException e) {
            // ("DefaultListItem.toString JSONException: "+e.getMessage());
        }
        return obj;
    }*/
    public var isSelected = false
    fun getAccountNumber(): String {
        return AccountNumber
    }

    fun setAccountNumber(AccountNumber: String?) {
        var AccountNumber = AccountNumber
        AccountNumber = AccountNumber
    }

    fun getIFSCCode(): String {
        return IFSCCode
    }

    fun setIFSCCode(IFSCCode: String?) {
        var IFSCCode = IFSCCode
        IFSCCode = IFSCCode
    }

    fun getFundTransferAccount(): String {
        return FundTransferAccount
    }

    fun setFundTransferAccount(FundTransferAccount: String?) {
        var FundTransferAccount = FundTransferAccount
        FundTransferAccount = FundTransferAccount
    }

    fun getBranch(): String {
        return Branch
    }

    fun setBranch(Branch: String?) {
        var Branch = Branch
        Branch = Branch
    }

    fun getLoantype(): String {
        return loantype
    }

    fun setLoantype(loantype: String?) {
        var loantype = loantype
        loantype = loantype
    }

    fun getName(): String {
        return name
    }

    fun setName(name: String?) {
        var name = name
        name = name
    }
    fun getBal(): String {
        return blnce
    }

    fun setBal(blnce: String?) {
        var blnce = blnce
        blnce = blnce
    }

    fun getisShare(): String {
        return isShare
    }

    fun setisShare(isShare: String?) {
        var isShare = isShare
        isShare = isShare
    }

    @JvmName("setSelected1")
    fun setSelected(isChecked: Boolean) {
        isSelected = isChecked
    }


    @JvmName("isSelected1")
    fun isSelected(): Boolean {
        return isSelected
    }

}