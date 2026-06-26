package com.perfect.scoreconnect.Adapter

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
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

class SearchListAdapter(
    internal var context: Context,
    internal var jsonArray: JSONArray,
    private val isDark: Boolean = false
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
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

                // Dark / light theming
                val dp = context.resources.displayMetrics.density
                if (isDark) {
                    holder.cardRoot.setCardBackgroundColor(Color.parseColor("#142233"))
                    holder.tvName.setTextColor(Color.parseColor("#E8EDF5"))
                    holder.tvAddress.setTextColor(Color.parseColor("#6B84A0"))
                    holder.tvLoanNum.setTextColor(Color.parseColor("#6EC6F5"))
                    val iconBg = GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        cornerRadius = 8f * dp
                        setColor(Color.parseColor("#1A2E45"))
                        setStroke((1f * dp).toInt(), Color.parseColor("#2A4060"))
                    }
                    holder.imaddremark.background = iconBg
                    holder.imsitevisit.background = GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        cornerRadius = 8f * dp
                        setColor(Color.parseColor("#1A2E45"))
                        setStroke((1f * dp).toInt(), Color.parseColor("#2A4060"))
                    }
                    holder.imaddremark.setColorFilter(Color.parseColor("#7EB3E0"))
                    holder.imsitevisit.setColorFilter(Color.parseColor("#7EB3E0"))
                } else {
                    holder.cardRoot.setCardBackgroundColor(Color.parseColor("#FFFFFF"))
                    holder.tvName.setTextColor(Color.parseColor("#1F2933"))
                    holder.tvAddress.setTextColor(Color.parseColor("#7B8794"))
                    holder.tvLoanNum.setTextColor(Color.parseColor("#075FE4"))
                    holder.imaddremark.setBackgroundResource(R.drawable.defaulter_icon_button_bg)
                    holder.imsitevisit.setBackgroundResource(R.drawable.defaulter_icon_button_bg)
                    holder.imaddremark.setColorFilter(Color.parseColor("#1565C0"))
                    holder.imsitevisit.setColorFilter(Color.parseColor("#1565C0"))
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
        internal var tvLoanNum: TextView
        internal var tvName: TextView
        internal var tvAddress: TextView
        internal var lnLayout: LinearLayout
        internal var imsitevisit: ImageView
        internal var imaddremark: ImageView
        internal var cardRoot: CardView
        init {
            tvAddress  = v.findViewById<View>(R.id.tvAddress) as TextView
            tvLoanNum  = v.findViewById<View>(R.id.tvLoanNum) as TextView
            tvName     = v.findViewById<View>(R.id.tvName) as TextView
            lnLayout   = v.findViewById<View>(R.id.lnLayout) as LinearLayout
            imsitevisit= v.findViewById<View>(R.id.imsitevisit) as ImageView
            imaddremark= v.findViewById<View>(R.id.imaddremark) as ImageView
            cardRoot   = v as CardView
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
