package com.perfect.scoreconnect.Adapter

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.Animation
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.perfect.scoreconnect.Activity.LoanDetailsActivity
import com.perfect.scoreconnect.Model.DemandListModel
import com.perfect.scoreconnect.R
import org.json.JSONException
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.*

class DemandListAdapter(
    var mContext: Context,
    var DataList: ArrayList<DemandListModel>
) : RecyclerView.Adapter<DemandListAdapter.ViewHolder>() {
    private val animBlink: Animation? = null
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.demandlist, parent, false)
        return ViewHolder(view)
    }

    @SuppressLint("WrongConstant")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val listModel = DataList[position]

        var subModule = listModel.subModule
        var fk_AccountNo=listModel.fk_AccountNo
        var iD_Customer=listModel.iD_Customer
        var accountNo=listModel.accountNo
        var custmrname=listModel.custmrname

        holder.tvLoanid.text = "Loan Account : " + listModel.accountNo
        holder.tvName.text = listModel.custmrname
        holder.tvMemberno.text = "[ "+listModel.memberNo+" ]"
        holder.tvPending.text = "Pending Installments: "+(listModel.pending.toFloat()).toInt()
        holder.tvdemanddate.text="Demand Date:"+listModel.demandDate
        //  holder.tvAmount.setText("Due Amount:"+listModel.getDueamt());
      //  holder.tvAmount.text= listModel.dueamt
        //  val s = jsonObject!!.getString("TotalDueAmount")
        val p = listModel.dueamt.indexOf('.')
        if (p >= 0) {
            val left = listModel.dueamt.substring(0, p)
            val right = listModel.dueamt.substring(p + 1)
            right
            if (right == "0") {
                holder.tvAmount.text = "Due Amt : ₹ " + commSeperator(left)
            } else {
                holder.tvAmount.text = "Due Amt : ₹ " + commSeperator(left) + "." + right
            }
        } else {
            // s does not contain '-'
        }
        val q = listModel.demandAmount.indexOf('.')
        if (q >= 0) {
            val left = listModel.demandAmount.substring(0, q)
            val right = listModel.demandAmount.substring(q + 1)
            right
            if (right == "0") {
                holder.tvdemandamt.text = "Demand Amt : ₹ " + commSeperator(left)
            } else {
                holder.tvdemandamt.text = "Demand Amt : ₹ " + commSeperator(left) + "." + right
            }
        } else {
            // s does not contain '-'
        }
        if (listModel.lastcall != "-1") {
            if (listModel.lastcall == "0") {
                holder.tvLastcall.visibility = View.GONE

            } else if (listModel.lastcall == "-5") {
                holder.tvLastcall.text = "Last call: Today"
            }else {
                holder.tvLastcall.text = "Last call:" + listModel.lastcall + "Days ago"
            }
        }

        //  holder.tvLastcall.setText("Last call:"+listModel.getLastcall()+"Days ago");
        if(listModel.getLastsitevisit().equals("")){}else {
            holder.tvLastvisit.setText("Last Site visited On" + listModel.getLastsitevisit());
        }
        if(listModel.status.equals("2")){
            holder.tvStatus.text = "SiteVisited"
            holder.tvStatus.setBackgroundResource(R.drawable.bg2)
        }else if(listModel.status.equals("1")){

            Log.e("TAG","call value   "+listModel.callstatus)
             if(listModel.callstatus.equals("0"))
            {

                holder.tvStatus.visibility=View.GONE
            }
            else if(listModel.callstatus.equals("2")){
                holder.tvStatus.text = "Not Connected"
                holder.tvStatus.setBackgroundResource(R.drawable.bg1)
                 holder.tvStatus.visibility=View.VISIBLE
            }else if(listModel.callstatus.equals("1")){
                holder.tvStatus.text = "Attended"
                 holder.tvStatus.visibility=View.VISIBLE
                holder.tvStatus.setBackgroundResource(R.drawable.bg3)
            }else if(listModel.callstatus.equals("3")){
                holder.tvStatus.text = "Not Attended"
                holder.tvStatus.setBackgroundResource(R.drawable.bg4)
                 holder.tvStatus.visibility=View.VISIBLE
            }

            //please don't comment this condition its mandatory

        }

        if (listModel.sitevisitreqst == "2") {
            holder.llNeedsitevisit.visibility = View.VISIBLE
        }
      //  holder.tvStatus.text = listModel.status


        holder.lnLayout.setTag(position)
        holder.lnLayout.setOnClickListener(View.OnClickListener {
            try {
                val listModel = DataList[position]

                listModel.subModule
                val i = Intent(mContext, LoanDetailsActivity::class.java)


                i.putExtra("SubModule",subModule )
                i.putExtra("FK_Account",fk_AccountNo)
                i.putExtra("ID_Customer",iD_Customer)
                i.putExtra("AccountNo",accountNo)
                i.putExtra("Custname",custmrname)
                i.putExtra("ActionType","2")
                mContext.startActivity(i)
                //(context as Activity).finish()
            } catch (e: JSONException) {
                e.printStackTrace()
            }
        })

    }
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

   /* private fun commSeperator(left: String): String {
        val originalString
        var originalString: String? = originalString
        if (originalString == null || originalString.isEmpty()) return ""
        val longval: Long
        if (originalString.contains(",")) {
            originalString = originalString.replace(",".toRegex(), "")
        }
        longval = originalString.toLong()
        val formatter: String = NumberFormat.getInstance(Locale.US)
        var DecimalFormat: `as`
        formatter.applyPattern("#,##,##,##,###")
        return String.format(longval)
    }*/

    override fun getItemCount(): Int {
        return DataList.size
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvLoanid: TextView
        val tvName: TextView
        val tvMemberno: TextView
        val tvPending: TextView
        val tvAmount: TextView
        val tvLastcall: TextView
        val tvLastvisit: TextView
        val tvStatus: TextView
        val tvdemandamt: TextView
        val tvdemanddate: TextView
        private val tvReminder: TextView
        var llNeedsitevisit: LinearLayout
        var llValues: LinearLayout
        var lnLayout: LinearLayout
        var checkbox: CheckBox? = null

        init {
            tvLoanid = itemView.findViewById(R.id.tvLoanid)
            tvName = itemView.findViewById(R.id.tvName)
            tvMemberno = itemView.findViewById(R.id.tvMemberno)
            tvAmount = itemView.findViewById(R.id.tvAmount)
            tvLastcall = itemView.findViewById(R.id.tvLastcall)
            tvdemandamt = itemView.findViewById(R.id.tvdemandamt)
            tvdemanddate = itemView.findViewById(R.id.tvdemanddate)
            tvStatus = itemView.findViewById(R.id.tvStatus)
            tvPending = itemView.findViewById(R.id.tvPending)
            tvLastvisit = itemView.findViewById(R.id.tvLastvisit)
            tvReminder = itemView.findViewById(R.id.tvReminder)
            llNeedsitevisit = itemView.findViewById(R.id.llNeedsitevisit)
            llValues = itemView.findViewById(R.id.llValues)
            lnLayout = itemView.findViewById(R.id.lnLayout)
        }
    }

    private fun blink() {}

}