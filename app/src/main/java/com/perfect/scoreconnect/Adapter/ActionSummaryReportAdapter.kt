package com.perfect.scoreconnect.Adapter


import android.content.Context
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.*
import android.app.Activity
import android.content.Intent
import android.support.v7.widget.GridLayoutManager
import com.perfect.scoreconnect.Helper.Config
import kotlinx.android.synthetic.main.activity_loan_action_summary.*


class ActionSummaryReportAdapter(internal var context: Context, internal var jsonArray: JSONArray) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    internal var jsonObject: JSONObject? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val vh: RecyclerView.ViewHolder
        val v = LayoutInflater.from(parent.context).inflate(
            R.layout.actionsummaryreport_list, parent, false
        )
        vh = MainViewHolder(v)
        return vh
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            jsonObject = jsonArray.getJSONObject(position)
            if (holder is MainViewHolder) {

                if(jsonObject!!.getString("ActionMode").equals("1")){
                    holder.llcall.visibility=View.VISIBLE
                    holder.calltvusernameacc.text = jsonObject!!.getString("CustomerName")+"\n"+jsonObject!!.getString("Address")+"\n["+jsonObject!!.getString("AccountNo")+"]"
                    holder.tvcalldate.text = jsonObject!!.getString("VisiteDate")+" "+jsonObject!!.getString("OdmdtlActTime")
                    holder.callduration.text = jsonObject!!.getString("OdmdtlActDur")+" Seconds"
//                    holder.callAgentnote.text = jsonObject!!.getString("OdmdtlRemarksByParty")
//                    holder.callCustnote.text = jsonObject!!.getString("OdmdtlRemarksByUser")
                    holder.callAgentnote.text = jsonObject!!.getString("OdmdtlRemarksByUser")
                    holder.callCustnote.text = jsonObject!!.getString("OdmdtlRemarksByParty")
                    holder.callCustMentnDate.text = jsonObject!!.getString("OdmdtlNextActDate")
                    if(jsonObject!!.getString("OdmdtlActionReqSitevisit").equals("2")) {
                        holder.llneedSitevisite.visibility =View.VISIBLE
                    }else{holder.llneedSitevisite.visibility =View.GONE}
                    if(jsonObject!!.getString("OdmdtlActionReqNotice").equals("1")) {
                        holder.llsendnotice.visibility =View.VISIBLE
                    }else{holder.llsendnotice.visibility =View.GONE}
                    if(jsonObject!!.getString("OdmdtlAckMenthod").equals("1")) {
                        holder.llsendAck.visibility =View.VISIBLE
                    }else{holder.llsendAck.visibility =View.GONE}
                    if(jsonObject!!.getString("OdmdtlCallStatus").equals("1")){
                        holder.callStatus.visibility =View.VISIBLE
                        holder.callStatus.text ="Attended"
                    }
                    else if(jsonObject!!.getString("OdmdtlCallStatus").equals("2")){
                        holder.callStatus.visibility =View.VISIBLE
                        holder.callStatus.text ="Not Attended"
                    }
                    else if(jsonObject!!.getString("OdmdtlCallStatus").equals("3")){
                        holder.callStatus.visibility =View.VISIBLE
                        holder.callStatus.text ="Not Connected"
                    }
                    else if(jsonObject!!.getString("OdmdtlCallStatus").equals("0")){
                        holder.callStatus.visibility =View.GONE
                    }

                   /* else {
                        holder.callStatus.visibility =View.GONE
                    }*/
                }
                if(jsonObject!!.getString("ActionMode").equals("2")){
                    holder.llsite.visibility=View.VISIBLE
                    if(jsonObject!!.getString("OdmdtlActionReqSitevisit").equals("2")) {
                        holder.sitevisitStatus.visibility =View.VISIBLE
                        holder.sitevisitStatus.text ="Need Site Visit"
                    }
                    else if(jsonObject!!.getString("OdmdtlActionReqSitevisit").equals("3")) {
                        holder.sitevisitStatus.visibility =View.VISIBLE
                        holder.sitevisitStatus.text = "Site Visited"
                    }
                    else  {
                        holder.sitevisitStatus.visibility =View.GONE
                    }
                    holder.sitecusname.text = jsonObject!!.getString("CustomerName")+"\n"+jsonObject!!.getString("Address")+"\n["+jsonObject!!.getString("AccountNo")+"]"
//                    holder.siteAgentnote.text = jsonObject!!.getString("OdmdtlRemarksByParty")
//                    holder.siteCustnote.text = jsonObject!!.getString("OdmdtlRemarksByUser")
                    holder.siteAgentnote.text = jsonObject!!.getString("OdmdtlRemarksByUser")
                    holder.siteCustnote.text = jsonObject!!.getString("OdmdtlRemarksByParty")
                    holder.siteNextActionDate.text = jsonObject!!.getString("OdmdtlNextActDate")
                    var amt = Config.getDecimelFormate(jsonObject!!.getDouble("OdmdtlCollectionAmount"))
                    holder.siteAmountcollected!!.setText("₹"+ amt)
//                    holder.siteAmountcollected.text = "₹ " +jsonObject!!.getString("OdmdtlCollectionAmount")
                    holder.tvsitevisitdate.text =jsonObject!!.getString("VisiteDate")+" "+jsonObject!!.getString("OdmdtlActTime")

                }
                if(jsonObject!!.getString("ActionMode").equals("3")){
                    holder.llmsg.visibility=View.VISIBLE
                    holder.msgcusname.text = jsonObject!!.getString("CustomerName")+"\n"+jsonObject!!.getString("Address")+"\n["+jsonObject!!.getString("AccountNo")+"]"
                    holder.textmsg.text = "Message : "+jsonObject!!.getString("OdmdtlRemarksByUser")
                    holder.tvmsgdate.text = jsonObject!!.getString("VisiteDate")+" "+jsonObject!!.getString("OdmdtlActTime")
                }
                if(jsonObject!!.getString("ActionMode").equals("4")){
                    holder.llemail.visibility=View.VISIBLE
                    holder.emailcusname.text = jsonObject!!.getString("CustomerName")+"\n"+jsonObject!!.getString("Address")+"\n["+jsonObject!!.getString("AccountNo")+"]"
                    holder.emailmsg.text = "Message : "+jsonObject!!.getString("OdmdtlRemarksByUser")
                    holder.tvemaildate.text = jsonObject!!.getString("VisiteDate")+" "+jsonObject!!.getString("OdmdtlActTime")
                }
                if(jsonObject!!.getString("ActionMode").equals("5")){
                    holder.llwhtsup.visibility=View.VISIBLE
                    holder.whtzappcusname.text = jsonObject!!.getString("CustomerName")+"\n"+jsonObject!!.getString("Address")+"\n["+jsonObject!!.getString("AccountNo")+"]"
                    holder.whtzapptmsg.text = "Message : "+jsonObject!!.getString("OdmdtlRemarksByUser")
                    holder.tvwhtsappdate.text = jsonObject!!.getString("VisiteDate")+" "+jsonObject!!.getString("OdmdtlActTime")
                }
                if(jsonObject!!.getString("ActionMode").equals("7")){
                    holder.llmonitoring.visibility=View.VISIBLE
                    holder.monitoringtvusernameacc.text = jsonObject!!.getString("CustomerName")+"\n"+jsonObject!!.getString("Address")+"\n["+jsonObject!!.getString("AccountNo")+"]"
                    holder.tvLastRemark.text =jsonObject!!.getString("LastRemark")
                    holder.tvLastCallStatus.text =jsonObject!!.getString("LastCallStatus")
                    holder.tvLastInteractedaccount.text =jsonObject!!.getString("LastInteractedaccount")
                    holder.tvLastSiteVisitedAc.text =jsonObject!!.getString("LastSiteVisitedAc")
                    holder.tvLastSiteVisitedDate.text =jsonObject!!.getString("LastSiteVisitedDate")
                    holder.tvLastLoginTime.text =jsonObject!!.getString("LastLoginTime")
                }
            }
        } catch (e: JSONException) {
            e.printStackTrace()
        }

    }

    override fun getItemCount(): Int {
        return jsonArray.length()
    }

    override fun getItemId(position: Int): Long {
        return super.getItemId(position)
    }

    override fun getItemViewType(position: Int): Int {
        return position % 2
    }

    private inner class MainViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        internal var tvagentnote: TextView
        internal var llcall: LinearLayout
        internal var llsite: LinearLayout
        internal var llmsg: LinearLayout
        internal var llemail: LinearLayout
        internal var llwhtsup: LinearLayout
        internal var tvcalldate: TextView
        internal var tvsitevisitdate: TextView
        internal var tvmsgdate: TextView
        internal var tvemaildate: TextView
        internal var tvwhtsappdate: TextView
        internal var callStatus: TextView
        internal var sitevisitStatus: TextView
        internal var callduration: TextView
        internal var callAgentnote: TextView
        internal var callCustnote: TextView
        internal var callCustMentnDate: TextView
        internal var llneedSitevisite: LinearLayout
        internal var llsendAck: LinearLayout
        internal var llsendnotice: LinearLayout
        internal var sitevisitedby: TextView
        internal var siteAgentnote: TextView
        internal var siteCustnote: TextView
        internal var siteNextActionDate: TextView
        internal var siteAmountcollected: TextView
        internal var siteLocation: TextView
        internal var siteLoc: TextView
        internal var calltvusernameacc: TextView
        internal var sitecusname: TextView
        internal var msgcusname: TextView
        internal var emailcusname: TextView
        internal var whtzappcusname: TextView
        internal var textmsg: TextView
        internal var emailmsg: TextView
        internal var whtzapptmsg: TextView
        internal var llmonitoring: LinearLayout
        internal var monitoringtvusernameacc: TextView
        internal var tvLastInteractedaccount: TextView
        internal var tvLastCallStatus: TextView
        internal var tvLastRemark: TextView
        internal var tvLastSiteVisitedAc: TextView
        internal var tvLastSiteVisitedDate: TextView
        internal var tvLastLoginTime: TextView

        init {
            tvagentnote = v.findViewById<View>(R.id.tvagentnote) as TextView
            llcall = v.findViewById<View>(R.id.llcall) as LinearLayout
            llsite = v.findViewById<View>(R.id.llsite) as LinearLayout
            llmsg = v.findViewById<View>(R.id.llmsg) as LinearLayout
            llmonitoring = v.findViewById<View>(R.id.llmonitoring) as LinearLayout
            llemail = v.findViewById<View>(R.id.llemail) as LinearLayout
            llwhtsup = v.findViewById<View>(R.id.llwhtsup) as LinearLayout
            tvcalldate = v.findViewById<View>(R.id.tvcalldate) as TextView
            tvsitevisitdate = v.findViewById<View>(R.id.tvsitevisitdate) as TextView
            tvmsgdate = v.findViewById<View>(R.id.tvmsgdate) as TextView
            tvemaildate = v.findViewById<View>(R.id.tvemaildate) as TextView
            tvwhtsappdate = v.findViewById<View>(R.id.tvwhtsappdate) as TextView
            callStatus = v.findViewById<View>(R.id.callStatus) as TextView
            sitevisitStatus = v.findViewById<View>(R.id.sitevisitStatus) as TextView
            callduration = v.findViewById<View>(R.id.callduration) as TextView
            callAgentnote = v.findViewById<View>(R.id.callAgentnote) as TextView
            callCustnote = v.findViewById<View>(R.id.callCustnote) as TextView
            callCustMentnDate = v.findViewById<View>(R.id.callCustMentnDate) as TextView
            llneedSitevisite = v.findViewById<View>(R.id.llneedSitevisite) as LinearLayout
            llsendAck = v.findViewById<View>(R.id.llsendAck) as LinearLayout
            llsendnotice = v.findViewById<View>(R.id.llsendnotice) as LinearLayout
            sitevisitedby = v.findViewById<View>(R.id.sitevisitedby) as TextView
            siteAgentnote = v.findViewById<View>(R.id.siteAgentnote) as TextView
            siteCustnote = v.findViewById<View>(R.id.siteCustnote) as TextView
            siteNextActionDate = v.findViewById<View>(R.id.siteNextActionDate) as TextView
            siteAmountcollected = v.findViewById<View>(R.id.siteAmountcollected) as TextView
            siteLocation = v.findViewById<View>(R.id.siteLocation) as TextView
            siteLoc = v.findViewById<View>(R.id.siteLoc) as TextView
            calltvusernameacc = v.findViewById<View>(R.id.calltvusernameacc) as TextView
            sitecusname = v.findViewById<View>(R.id.sitecusname) as TextView
            msgcusname = v.findViewById<View>(R.id.msgcusname) as TextView
            emailcusname = v.findViewById<View>(R.id.emailcusname) as TextView
            whtzappcusname = v.findViewById<View>(R.id.whtzappcusname) as TextView
            textmsg = v.findViewById<View>(R.id.textmsg) as TextView
            emailmsg = v.findViewById<View>(R.id.emailmsg) as TextView
            whtzapptmsg = v.findViewById<View>(R.id.whtzapptmsg) as TextView
            llmonitoring = v.findViewById<View>(R.id.llmonitoring) as LinearLayout
            monitoringtvusernameacc = v.findViewById<View>(R.id.monitoringtvusernameacc) as TextView
            tvLastInteractedaccount = v.findViewById<View>(R.id.tvLastInteractedaccount) as TextView
            tvLastCallStatus = v.findViewById<View>(R.id.tvLastCallStatus) as TextView
            tvLastRemark = v.findViewById<View>(R.id.tvLastRemark) as TextView
            tvLastSiteVisitedAc = v.findViewById<View>(R.id.tvLastSiteVisitedAc) as TextView
            tvLastSiteVisitedDate = v.findViewById<View>(R.id.tvLastSiteVisitedDate) as TextView
            tvLastLoginTime = v.findViewById<View>(R.id.tvLastLoginTime) as TextView

        }
    }




}
