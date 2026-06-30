package com.perfect.scoreconnect.Adapter

import android.content.Context
import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.perfect.scoreconnect.Activity.LoanApplicationDetailsActivity
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.*

class LoanAppAdapter(internal var context: Context, internal var jsonArray: JSONArray, var isDark: Boolean = false) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    internal var jsonObject: JSONObject? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val vh: RecyclerView.ViewHolder
        val v = LayoutInflater.from(parent.context).inflate(
            R.layout.loanapplicationlist, parent, false
        )
        vh = MainViewHolder(v)
        return vh
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            jsonObject = jsonArray.getJSONObject(position)
            if (holder is MainViewHolder) {
                val name = jsonObject!!.getString("CustomerNmae")
                holder.tvName.text = name
                holder.tvLoanid.text = jsonObject!!.getString("ApplicationNumber")

                // Avatar initial circle
                val initial = if (name.isNotEmpty()) name[0].toString().uppercase() else "?"
                holder.tvAvatar.text = initial
                val avatarColors = intArrayOf(
                    0xFF16A34A.toInt(), 0xFF2563EB.toInt(), 0xFFDC2626.toInt(),
                    0xFF9333EA.toInt(), 0xFFF59E0B.toInt(), 0xFF0891B2.toInt()
                )
                val oval = GradientDrawable()
                oval.shape = GradientDrawable.OVAL
                oval.setColor(avatarColors[position % avatarColors.size])
                holder.tvAvatar.background = oval
                holder.tvAvatar.setTextColor(android.graphics.Color.WHITE)

                // Always show info grid
                holder.llValues.visibility = View.VISIBLE

                // Dark / light colours
                val cardBg    = if (isDark) "#142233" else "#FFFFFF"
                val cardBdr   = if (isDark) "#1E3450" else "#DDE4EE"
                val textMain  = android.graphics.Color.parseColor(if (isDark) "#FFFFFF" else "#1F2933")
                val textMuted = android.graphics.Color.parseColor(if (isDark) "#6B84A0" else "#7B8794")
                val divColor  = android.graphics.Color.parseColor(if (isDark) "#1E3450" else "#DDE4EE")
                val amtColor  = android.graphics.Color.parseColor(if (isDark) "#4CAF82" else "#16A34A")
                val dp = context.resources.displayMetrics.density

                // Card background
                val cardShape = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = 12f * dp
                    setColor(android.graphics.Color.parseColor(cardBg))
                    setStroke((1f * dp).toInt(), android.graphics.Color.parseColor(cardBdr))
                }
                holder.lnLayout.background = cardShape

                // Text colours
                holder.tvName.setTextColor(textMain)
                holder.tvLoanid.setTextColor(textMain)
                holder.tvApplieddate.setTextColor(textMain)
                holder.tvTpye.setTextColor(textMain)
                holder.tvBranch.setTextColor(textMain)
                holder.tvPurpose.setTextColor(textMain)
                holder.tvAmount.setTextColor(amtColor)

                var amnt = jsonObject!!.getString("AppliedAmount")
                val q = amnt.indexOf('.')
                if (q >= 0) {
                    val left = amnt.substring(0, q)
                    val right = amnt.substring(q + 1)
                    if (right == "0") {
                        holder.tvAmount.text = commSeperator(left)
                    } else {
                        holder.tvAmount.text = commSeperator(left) + "." + right
                    }
                } else {
                    holder.tvAmount.text = commSeperator(amnt)
                }



                holder.tvTpye.text = jsonObject!!.getString("LoanType")
                holder.tvPurpose.text = jsonObject!!.getString("LoanPurpose")
                holder.tvBranch.text = jsonObject!!.getString("BranchName")
                holder.tvApplieddate.text = jsonObject!!.getString("AppliedDate")

                holder.lnLayout.setTag(position)
                holder.lnLayout.setOnClickListener(View.OnClickListener {
                    try {
                        jsonObject = jsonArray.getJSONObject(position)
                        Log.v("sfsdfsddd","ID_Customer3 "+jsonObject!!.getString("FK_customer"))
                        val i = Intent(context, LoanApplicationDetailsActivity::class.java)
                        i.putExtra("SubModule",jsonObject!!.getString("SubMobule") )
                        i.putExtra("FK_Account",jsonObject!!.getString("FK_AccountCode") )
                        i.putExtra("ID_Customer",jsonObject!!.getString("FK_customer"))
                        i.putExtra("AccountNo",jsonObject!!.getString("ApplicationNumber") )
                        i.putExtra("Custname",jsonObject!!.getString("CustomerNmae") )
                        i.putExtra("AppliedDate",jsonObject!!.getString("AppliedDate") )
                        i.putExtra("AppliedAmount",jsonObject!!.getString("AppliedAmount") )
                        i.putExtra("LoanPurpose",jsonObject!!.getString("LoanPurpose") )
                        i.putExtra("LoanType",jsonObject!!.getString("LoanType") )
                        i.putExtra("BranchName",jsonObject!!.getString("BranchName") )

                        context.startActivity(i)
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
        internal var tvAvatar: TextView
        internal var tvLoanid: TextView
        internal var tvName: TextView
        internal var tvAmount: TextView
        internal var tvPurpose: TextView
        internal var tvBranch: TextView
        internal var tvTpye: TextView
        internal var tvApplieddate: TextView
        internal var llValues: LinearLayout
        internal var lnLayout: LinearLayout
        internal var llNeedsitevisit: LinearLayout

        init {

            tvAvatar = v.findViewById<View>(R.id.tvAvatar) as TextView
            tvLoanid = v.findViewById<View>(R.id.tvLoanid) as TextView
            tvName = v.findViewById<View>(R.id.tvName) as TextView
            tvAmount = v.findViewById<View>(R.id.tvAmount) as TextView
            tvPurpose = v.findViewById<View>(R.id.tvPurpose) as TextView
            tvBranch = v.findViewById<View>(R.id.tvBranch) as TextView
            tvTpye = v.findViewById<View>(R.id.tvTpye) as TextView
            tvApplieddate = v.findViewById<View>(R.id.tvApplieddate) as TextView
            llValues = v.findViewById<View>(R.id.llValues) as LinearLayout
            lnLayout = v.findViewById<View>(R.id.lnLayout) as LinearLayout
            llNeedsitevisit = v.findViewById<View>(R.id.llNeedsitevisit) as LinearLayout
        }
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
        formatter.applyPattern("₹ #,##,##,##,###")
        return formatter.format(longval)
    }
}