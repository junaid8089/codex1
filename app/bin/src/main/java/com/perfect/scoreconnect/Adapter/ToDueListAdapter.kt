package com.perfect.scoreconnect.Adapter


import android.content.Context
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
import androidx.recyclerview.widget.RecyclerView
import com.perfect.scoreconnect.Activity.LoanDetailsActivity


class ToDueListAdapter(internal var context: Context, internal var jsonArray: JSONArray) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    internal var jsonObject: JSONObject? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val vh: RecyclerView.ViewHolder
        val v = LayoutInflater.from(parent.context).inflate(
            R.layout.overdue_list, parent, false
        )
        vh = MainViewHolder(v)
        return vh
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            jsonObject = jsonArray.getJSONObject(position)
            if (holder is MainViewHolder) {
                if(!jsonObject!!.getString("LastCallDays").equals("-1")) {
                    holder.tvLastcall.text =
                        "Last call: " + jsonObject!!.getString("LastCallDays") + " Days ago."
                }
                if(!jsonObject!!.getString("LastSiteVisitDate").isEmpty()) {
                    holder.tvLastvisit.text =
                        "Last Site visited On: " + jsonObject!!.getString("LastSiteVisitDate")
                }
                holder.tvLoanid.text = "Loan Account : "+jsonObject!!.getString("AccountNo")
                holder.tvName.text = jsonObject!!.getString("Custname")

                if(jsonObject!!.getString("Status").equals("2")){
                    holder.tvStatus.text = "SiteVisited"
                    holder.tvStatus.setBackgroundResource(R.drawable.bg2)
                    holder.tvStatus.visibility=View.VISIBLE
                }else if(jsonObject!!.getString("Status").equals("1")){
                     if(jsonObject!!.getString("CallStatus").equals("3")){
                        holder.tvStatus.text = "Not Connected"
                        holder.tvStatus.setBackgroundResource(R.drawable.bg1)
                         holder.tvStatus.visibility=View.VISIBLE
                    }else if(jsonObject!!.getString("CallStatus").equals("1")){
                        holder.tvStatus.text = "Attended"
                        holder.tvStatus.setBackgroundResource(R.drawable.bg3)
                         holder.tvStatus.visibility=View.VISIBLE
                    }else if(jsonObject!!.getString("CallStatus").equals("2")){
                        holder.tvStatus.text = "Not Attended"
                        holder.tvStatus.setBackgroundResource(R.drawable.bg4)
                         holder.tvStatus.visibility=View.VISIBLE
                    }
                     else if(jsonObject!!.getString("CallStatus").equals("0")){
                         holder.tvStatus.visibility=View.GONE

                     }

                }
                holder.tvAmount.visibility = View.INVISIBLE
    /*            val s = jsonObject!!.getString("TotalDueAmount")
                val p = s.indexOf('.')
                if (p >= 0) {
                    val left = s.substring(0, p)
                    val right = s.substring(p + 1)
                    if (right.equals("0")) {
                        holder.tvAmount.text = "Due Amount : ₹ " + commSeperator(left)
                        holder.tvAmount.visibility = View.INVISIBLE
                    } else{
                        holder.tvAmount.text = "Due Amount : ₹ " + commSeperator(left) + "." + right
                        holder.tvAmount.visibility = View.INVISIBLE
                        }
                } else {
                    // s does not contain '-'
                }*/

                holder.lnLayout.setTag(position)
                holder.lnLayout.setOnClickListener(View.OnClickListener {
                    try {
                        jsonObject = jsonArray.getJSONObject(position)
                        val i = Intent(context, LoanDetailsActivity::class.java)
                        i.putExtra("SubModule",jsonObject!!.getString("SubModule") )
                        i.putExtra("FK_Account",jsonObject!!.getString("FK_AccountNo") )
                        i.putExtra("ID_Customer",jsonObject!!.getString("ID_Customer") )
                        i.putExtra("AccountNo",jsonObject!!.getString("AccountNo"))
                        i.putExtra("Custname",jsonObject!!.getString("Custname"))
                        i.putExtra("ActionType","1")
                        context.startActivity(i)
                     //    (context as Activity).finish()
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }
                })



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
        internal var tvLastcall: TextView
        internal var tvLastvisit: TextView
        internal var tvStatus: TextView
        internal var llValues: LinearLayout
        internal var lnLayout: LinearLayout

        init {
            tvLoanid = v.findViewById<View>(R.id.tvLoanid) as TextView
            tvName = v.findViewById<View>(R.id.tvName) as TextView
            tvAmount = v.findViewById<View>(R.id.tvAmount) as TextView
            tvLastcall = v.findViewById<View>(R.id.tvLastcall) as TextView
            tvLastvisit = v.findViewById<View>(R.id.tvLastvisit) as TextView
            tvStatus = v.findViewById<View>(R.id.tvStatus) as TextView
            llValues = v.findViewById<View>(R.id.llValues) as LinearLayout
            lnLayout = v.findViewById<View>(R.id.lnLayout) as LinearLayout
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
