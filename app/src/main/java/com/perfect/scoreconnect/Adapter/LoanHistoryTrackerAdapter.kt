package com.perfect.scoreconnect.Adapter


import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.graphics.Color
import androidx.recyclerview.widget.RecyclerView
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.*
import com.perfect.scoreconnect.Activity.LoanDetailsActivity
import com.perfect.scoreconnect.Activity.OfflineModeActivity
import com.perfect.scoreconnect.Activity.SitevisitRemarkActivity
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.text.DecimalFormat
import java.text.NumberFormat
import java.time.Period
import java.util.*


class LoanHistoryTrackerAdapter(internal var context: Context, internal var jsonArray: JSONArray) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    internal var jsonObject: JSONObject? = null
    val TAG : String = "LoanHistoryTra";

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val vh: RecyclerView.ViewHolder
        val v = LayoutInflater.from(parent.context).inflate(
            R.layout.history_list1, parent, false
        )
        vh = MainViewHolder(v)
        return vh
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            jsonObject = jsonArray.getJSONObject(position)
            if (holder is MainViewHolder) {
                Log.e(TAG,"onBindViewHolder   5211")
                if(jsonObject!!.getString("DirectLiability").equals("True")) {
                    holder.tvBrachName.text  = jsonObject!!.getString("Branch")
                    holder.tvLoanType.text   = "Loan Type : " + jsonObject!!.getString("LoanType")
                    holder.tvLoanNo.text     = "Loan Account : " + jsonObject!!.getString("LoanNumber")
                    holder.tvLoanAmount.text = "Loan Amount : ₹" + jsonObject!!.getString("LoanAmount")
                    holder.tvLoanName.text   = "Name : " + jsonObject!!.getString("Loanee")
            /*        if (jsonObject!!.getString("CourtExpense").isNotEmpty()) {
                        //holder.lnLayout.setBackgroundColor(Color.parseColor("#FFDCDC"))
                        if (jsonObject!!.getString("ClosedDate").isNotEmpty()) {
                            holder.imgAction.setBackgroundResource(R.drawable.action_court)
                        }
                    } else if (jsonObject!!.getString("ClosedDate").isNotEmpty()) {
                        holder.imgAction.setBackgroundResource(R.drawable.action_closed)
                    } else {
                        holder.imgAction.setBackgroundResource(R.drawable.action_active)
                    }*/

//                    if (jsonObject!!.getString("CourtExpense").isNotEmpty()){
//                        //holder.lnLayout.setBackgroundColor(Color.parseColor("#FFDCDC"))
//                        if (jsonObject!!.getString("ClosedDate").isNotEmpty()){
//                            //  holder.imgAction.setBackgroundResource(R.drawable.action_court)
//                            holder.imgAction.setBackgroundResource(R.drawable.action_court_closed)
//                        }
//                        else{
////                        holder.imgAction.setBackgroundResource(R.drawable.action_active)
//                            holder.imgAction.setBackgroundResource(R.drawable.action_court_active)
//                        }
//                    }else if(jsonObject!!.getString("ClosedDate").isNotEmpty()){
////                    holder.imgAction.setBackgroundResource(R.drawable.action_closed)
//                        holder.imgAction.setBackgroundResource(R.drawable.action_active)
//                    }else{
//                        holder.imgAction.setBackgroundResource(R.drawable.action_closed)
//                    }


                    if (jsonObject!!.getString("CourtExpense").isNotEmpty()){
                        if (jsonObject!!.getString("ClosedDate").isNotEmpty()){
                            holder.imgAction.setBackgroundResource(R.drawable.action_red_closed)
                        }
                        else{
                            holder.imgAction.setBackgroundResource(R.drawable.action_orange_active)
                        }
                    }
                    else{
                        if (jsonObject!!.getString("ClosedDate").isNotEmpty()){
                            holder.imgAction.setBackgroundResource(R.drawable.action_red_closed)
                        }
                        else{
                            holder.imgAction.setBackgroundResource(R.drawable.action_green_active)
                        }
                    }


                    holder.lnLayout.setOnClickListener(View.OnClickListener {
                        Log.e("HHHHH", "ADAPETR_HISTORY  " + jsonArray.getJSONObject(position)!!.getString("LoanAmount"))
                        historypop(jsonArray.getJSONObject(position)!!.getString("LoanType"), jsonArray.getJSONObject(position)!!.getString("LoanNumber"),
                                jsonArray.getJSONObject(position)!!.getString("Branch"), jsonArray.getJSONObject(position)!!.getString("Date"),
                                jsonArray.getJSONObject(position)!!.getString("period"), jsonArray.getJSONObject(position)!!.getString("DueDate"),
                                jsonArray.getJSONObject(position)!!.getString("LoanAmount"), jsonArray.getJSONObject(position)!!.getString("ClosedDate"),
                                jsonArray.getJSONObject(position)!!.getString("CourtExpense"), jsonArray.getJSONObject(position)!!.getString("LoanPurpose"),
                                jsonArray.getJSONObject(position)!!.getString("OneTimeSettlement"))
                    })
                }else{
                    holder.lnLayout.visibility=View.GONE
                }

            }
        } catch (e: JSONException) {
            e.printStackTrace()
        }

    }

    private fun historypop(LoanType:String,LoanNumber:String,Branch:String,Date:String,
                           period:String,DueDate:String,LoanAmount:String,ClosedDate:String,
                           CourtExpense:String,LoanPurpose:String,OneTimeSettlement:String) {
        Log.e("HHHHH","ADAPETR_HISTORY  "+Branch);
        try {

            val builder = AlertDialog.Builder(context)
            val inflater1 = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.history_list_popup, null)


            val tvPopBranchName = layout .findViewById(R.id.tvPopBranchName) as TextView
            val tvPopLoanType = layout .findViewById(R.id.tvPopLoanType) as TextView
            val tvPopLoanNo = layout .findViewById(R.id.tvPopLoanNo) as TextView
            val tvPopLoanAmnt = layout .findViewById(R.id.tvPopLoanAmnt) as TextView
            val tvPopLoanPurpose = layout .findViewById(R.id.tvPopLoanPurpose) as TextView
            val tvPopDate = layout .findViewById(R.id.tvPopDate) as TextView
            val tvPopPeriod = layout .findViewById(R.id.tvPopPeriod) as TextView
            val tvPopDueDate = layout .findViewById(R.id.tvPopDueDate) as TextView
            val tvPopClosedDate = layout .findViewById(R.id.tvPopClosedDate) as TextView
            val tvCourtExpense = layout .findViewById(R.id.tvCourtExpense) as TextView
            val tvPopCourtExpense = layout .findViewById(R.id.tvPopCourtExpense) as TextView
            val  tvPopclose = layout .findViewById(R.id.tvPopclose) as Button
            val tvPopOneTimeSettlement = layout .findViewById(R.id.tvPopOneTimeSettlement) as TextView
            val llCourtExpense = layout .findViewById(R.id.llCourtExpense) as LinearLayout

            val tvclosedate = layout .findViewById(R.id.tvclosedate) as TextView


            builder.setView(layout)
            val alertDialog = builder.create()

            tvPopBranchName.setText(""+Branch)
            tvPopLoanType.setText(""+LoanType)

            tvPopLoanNo.setText(""+LoanNumber)
            tvPopLoanAmnt.setText("₹ "+LoanAmount)
            tvPopLoanPurpose.setText(""+LoanPurpose)
            tvPopDate.setText(""+Date)
            tvPopPeriod.setText(""+period)
            tvPopDueDate.setText(""+DueDate)

            tvPopClosedDate.setText(""+ClosedDate)
            tvPopCourtExpense.setText(""+CourtExpense)

            if (ClosedDate.isNotEmpty()){
                tvclosedate.setTextColor(Color.parseColor("#A71500"))
                tvPopClosedDate.setTextColor(Color.parseColor("#A71500"))
            }

            if (CourtExpense.isNotEmpty()){
                tvPopCourtExpense.setTextColor(Color.parseColor("#A71500"))
                tvCourtExpense.setTextColor(Color.parseColor("#A71500"))
            }

            if (OneTimeSettlement == "True"){
                tvPopOneTimeSettlement.setText("Yes")
            }else{
                tvPopOneTimeSettlement.setText("No")
            }

            tvPopclose.setOnClickListener(View.OnClickListener {
                alertDialog.dismiss()
            })

            alertDialog.show()


//            val dialog = Dialog(context)
//            dialog .requestWindowFeature(Window.FEATURE_NO_TITLE)
//            dialog .setCancelable(true)
//            dialog .setContentView(R.layout.history_list_popup)
//
//            val tvPopLoanType = dialog .findViewById(R.id.tvPopLoanType) as TextView
//            val tvPopLoanNo = dialog .findViewById(R.id.tvPopLoanNo) as TextView
//            val tvPopLoanAmnt = dialog .findViewById(R.id.tvPopLoanAmnt) as TextView
//            val tvPopLoanPurpose = dialog .findViewById(R.id.tvPopLoanPurpose) as TextView
//            val tvPopDate = dialog .findViewById(R.id.tvPopDate) as TextView
//            val tvPopPeriod = dialog .findViewById(R.id.tvPopPeriod) as TextView
//            val tvPopDueDate = dialog .findViewById(R.id.tvPopDueDate) as TextView
//            val tvPopClosedDate = dialog .findViewById(R.id.tvPopClosedDate) as TextView
//            val tvPopCourtExpense = dialog .findViewById(R.id.tvPopCourtExpense) as TextView
//            val tvPopOneTimeSettlement = dialog .findViewById(R.id.tvPopOneTimeSettlement) as TextView
//
//            tvPopLoanType.setText(""+LoanType)
//
////            send.setOnClickListener(View.OnClickListener {
////                Config.Utils.hideSoftKeyBoard(context, it)
////                var msg = etxtmsg.text.toString()
////                openWhatsApp(msg,Mobile,ID_Customer)
////                dialog.dismiss()
////            })
//            dialog.show()
        }
        catch (e: Exception) {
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
        return position
    }

    private inner class MainViewHolder(v: View) : RecyclerView.ViewHolder(v) {

        internal var tvBrachName: TextView
        internal var tvLoanType: TextView
        internal var tvLoanNo: TextView
        internal var tvLoanAmount: TextView
        internal var lnLayout: LinearLayout
        internal var imgAction:  ImageView
        internal var tvLoanName:  TextView


//        internal var tvLoanid: TextView
//        internal var tvName: TextView
//        internal var tvAmount: TextView
//        internal var tvOneTimeSettlement: TextView
//        internal var tvCourtExpense: TextView
//        internal var tvClosedDate: TextView
//        internal var tvLastcall: TextView
//        internal var tvLastvisit: TextView
//        internal var tvPending: TextView
//        internal var tvLoanAmount: TextView
//        internal var tvclosedate: TextView
//        internal var tvLoanPurpose: TextView
//        internal var llClosedDate: LinearLayout
//        internal var llCourtExpense: LinearLayout
//        internal var lnLayout: LinearLayout

        init {
            tvBrachName = v.findViewById<View>(R.id.tvBrachName) as TextView
            tvLoanType = v.findViewById<View>(R.id.tvLoanType) as TextView
            tvLoanNo = v.findViewById<View>(R.id.tvLoanNo) as TextView
            tvLoanName = v.findViewById<View>(R.id.tvLoanName) as TextView
            tvLoanAmount = v.findViewById<View>(R.id.tvLoanAmount) as TextView
            lnLayout = v.findViewById<View>(R.id.lnLayout) as LinearLayout

            imgAction = v.findViewById<View>(R.id.imgAction) as ImageView

//
//            tvClosedDate = v.findViewById<View>(R.id.tvClosedDate) as TextView
//            tvCourtExpense = v.findViewById<View>(R.id.tvCourtExpense) as TextView
//            tvOneTimeSettlement = v.findViewById<View>(R.id.tvOneTimeSettlement) as TextView
//            tvLoanid = v.findViewById<View>(R.id.tvLoanid) as TextView
//            tvName = v.findViewById<View>(R.id.tvName) as TextView
//            tvAmount = v.findViewById<View>(R.id.tvAmount) as TextView
//            tvLastcall = v.findViewById<View>(R.id.tvLastcall) as TextView
//            tvLastvisit = v.findViewById<View>(R.id.tvLastvisit) as TextView
//            //   tvStatus = v.findViewById<View>(R.id.tvStatus) as TextView
//            tvPending = v.findViewById<View>(R.id.tvPending) as TextView
//            tvLoanAmount = v.findViewById<View>(R.id.tvLoanAmount) as TextView
//            tvclosedate = v.findViewById<View>(R.id.tvclosedate) as TextView
//            tvLoanPurpose = v.findViewById<View>(R.id.tvLoanPurpose) as TextView
//            llClosedDate = v.findViewById<View>(R.id.llClosedDate) as LinearLayout
//            lnLayout = v.findViewById<View>(R.id.lnLayout) as LinearLayout
//            llCourtExpense = v.findViewById<View>(R.id.llCourtExpense) as LinearLayout
        }
    }

    /*Add comma to a amount string ex: 10024 converted to 10,024*/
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

/*
package com.perfect.scoreconnect.Adapter


import android.app.Activity
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.graphics.Color
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import com.perfect.scoreconnect.Activity.LoanDetailsActivity
import com.perfect.scoreconnect.Activity.OfflineModeActivity
import com.perfect.scoreconnect.Activity.SitevisitRemarkActivity
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.Helper.ConnectivityUtils
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.*


class LoanHistoryTrackerAdapter(internal var context: Context, internal var jsonArray: JSONArray) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    internal var jsonObject: JSONObject? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val vh: RecyclerView.ViewHolder
        val v = LayoutInflater.from(parent.context).inflate(
            R.layout.history_list, parent, false
        )
        vh = MainViewHolder(v)
        return vh
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            jsonObject = jsonArray.getJSONObject(position)
            if (holder is MainViewHolder) {
                holder.tvLoanid.text = jsonObject!!.getString("LoanType")
                holder.tvName.text = jsonObject!!.getString("LoanNumber")
                holder.tvAmount.text = jsonObject!!.getString("Branch")
                holder.tvPending.text = jsonObject!!.getString("Date")
                holder.tvLastcall.text = jsonObject!!.getString("period")
                holder.tvLastvisit.text = jsonObject!!.getString("DueDate")
                holder.tvClosedDate.text = jsonObject!!.getString("ClosedDate")
                holder.tvCourtExpense.text = jsonObject!!.getString("CourtExpense")
                holder.tvOneTimeSettlement.text = jsonObject!!.getString("OneTimeSettlement")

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
        internal var tvLoanid: TextView
        internal var tvName: TextView
        internal var tvAmount: TextView
        internal var tvOneTimeSettlement: TextView
        internal var tvCourtExpense: TextView
        internal var tvClosedDate: TextView
        internal var tvLastcall: TextView
        internal var tvLastvisit: TextView
        internal var tvPending: TextView

        init {
            tvClosedDate = v.findViewById<View>(R.id.tvClosedDate) as TextView
            tvCourtExpense = v.findViewById<View>(R.id.tvCourtExpense) as TextView
            tvOneTimeSettlement = v.findViewById<View>(R.id.tvOneTimeSettlement) as TextView
            tvLoanid = v.findViewById<View>(R.id.tvLoanid) as TextView
            tvName = v.findViewById<View>(R.id.tvName) as TextView
            tvAmount = v.findViewById<View>(R.id.tvAmount) as TextView
            tvLastcall = v.findViewById<View>(R.id.tvLastcall) as TextView
            tvLastvisit = v.findViewById<View>(R.id.tvLastvisit) as TextView
         //   tvStatus = v.findViewById<View>(R.id.tvStatus) as TextView
            tvPending = v.findViewById<View>(R.id.tvPending) as TextView
        }
    }

    */
/*Add comma to a amount string ex: 10024 converted to 10,024*//*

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
*/
