package com.perfect.scoreconnect.Adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ImageView
import android.widget.TextView
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.*
import android.content.Intent
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.perfect.scoreconnect.Activity.AddRemarkAdminActivity
import com.perfect.scoreconnect.Activity.LoanDetailsActivity
import com.perfect.scoreconnect.Activity.SitevisitRemarkActivity

class SearchListAdapter(internal var context: Context, internal var jsonArray: JSONArray) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    internal var jsonObject: JSONObject? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val vh: RecyclerView.ViewHolder
        val v = LayoutInflater.from(parent.context).inflate(
            R.layout.search_list_account, parent, false
        )
        vh = MainViewHolder(v)
        return vh
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            jsonObject = jsonArray.getJSONObject(position)
            if (holder is MainViewHolder) {
                holder.tvName.text = jsonObject!!.getString("CustomerName")
                holder.tvAddress.text = jsonObject!!.getString("Address")
                if(jsonObject!!.getString("SubModule").equals("PDDD"))
                {
                    holder.tvLoanNum.text = "A/C No : "+jsonObject!!.getString("AccountNumber")
                    holder.imsitevisit.visibility = View.INVISIBLE
                    holder.imaddremark.visibility = View.INVISIBLE
                }
                else if (jsonObject!!.getString("SubModule").equals("ODGD")){
                    holder.tvLoanNum.text = "A/C No : "+jsonObject!!.getString("AccountNumber")
                }
                else
                {
                    holder.tvLoanNum.text = "Loan Account : "+jsonObject!!.getString("AccountNumber")
                }



                holder.lnLayout.setTag(position)
                holder.lnLayout.setOnClickListener(View.OnClickListener {
                    try {
                        jsonObject = jsonArray.getJSONObject(position)
                        val i = Intent(context, LoanDetailsActivity::class.java)
                            i.putExtra("SubModule",jsonObject!!.getString("SubModule") )
                            i.putExtra("FK_Account",jsonObject!!.getString("Fk_AccountCode") )
                            i.putExtra("ID_Customer",jsonObject!!.getString("ID_Customer") )
                        i.putExtra("AccountNo",jsonObject!!.getString("AccountNumber"))
                        i.putExtra("Custname",jsonObject!!.getString("CustomerName"))
                        i.putExtra("ActionType","")
                        context.startActivity(i)
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }
                })
                holder.imsitevisit.setTag(position)
                holder.imsitevisit.setOnClickListener(View.OnClickListener {

                   // Toast.makeText(context,"Testing sitevisit",Toast.LENGTH_LONG).show()
                    jsonObject = jsonArray.getJSONObject(position)
                    val i = Intent(context, SitevisitRemarkActivity::class.java)
                    i.putExtra("SubModule",jsonObject!!.getString("SubModule") )
                    i.putExtra("FK_Account",jsonObject!!.getString("Fk_AccountCode") )
                   // i.putExtra("ID_Customer",jsonObject!!.getString("ID_Customer") )
                    i.putExtra("AccountNo",jsonObject!!.getString("AccountNumber"))
                    i.putExtra("Custname",jsonObject!!.getString("CustomerName"))
                    i.putExtra("ID_Customer",jsonObject!!.getString("ID_Customer") )
                    i.putExtra("ReqTypeMode", "1")
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(i)
                })

                holder.imaddremark.setTag(position)
                holder.imaddremark.setOnClickListener(View.OnClickListener {

                    // Toast.makeText(context,"Testing sitevisit",Toast.LENGTH_LONG).show()
                    jsonObject = jsonArray.getJSONObject(position)
                    val i = Intent(context, AddRemarkAdminActivity::class.java)
                    i.putExtra("SubModule",jsonObject!!.getString("SubModule") )
                    i.putExtra("FK_Account",jsonObject!!.getString("Fk_AccountCode") )
                    // i.putExtra("ID_Customer",jsonObject!!.getString("ID_Customer") )
                    i.putExtra("AccountNo",jsonObject!!.getString("AccountNumber"))
                    i.putExtra("Custname",jsonObject!!.getString("CustomerName"))
                    i.putExtra("ReqTypeMode", "1")
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(i)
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
        internal var tvLoanNum: TextView
        internal var tvName: TextView
        internal var tvAddress: TextView
        internal var lnLayout: LinearLayout
        internal  var imsitevisit: ImageView
        internal  var imaddremark: ImageView
        init {
            tvAddress = v.findViewById<View>(R.id.tvAddress) as TextView
            tvLoanNum = v.findViewById<View>(R.id.tvLoanNum) as TextView
            tvName = v.findViewById<View>(R.id.tvName) as TextView
            lnLayout = v.findViewById<View>(R.id.lnLayout) as LinearLayout
            imsitevisit = v.findViewById<View>(R.id.imsitevisit) as ImageView
            imaddremark = v.findViewById<View>(R.id.imaddremark) as ImageView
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
