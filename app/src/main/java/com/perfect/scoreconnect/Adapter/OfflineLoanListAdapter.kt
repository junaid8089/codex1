package com.perfect.scoreconnect.Adapter

import android.content.Context
import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.perfect.scoreconnect.Activity.OfflineLoanDetailsActivity
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class OfflineLoanListAdapter(internal var context: Context, internal var jsonArray: JSONArray) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    internal var jsonObject: JSONObject? = null
    var isDropDownOpenList = ArrayList<Boolean>()

    private val circleColors = intArrayOf(
        0xFF16A34A.toInt(), // green
        0xFF2563EB.toInt(), // blue
        0xFFDC2626.toInt(), // red
        0xFF9333EA.toInt(), // purple
        0xFFF59E0B.toInt(), // amber
        0xFF0891B2.toInt()  // cyan
    )

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.offline_loan_list, parent, false)
        for (i in 0 until jsonArray.length()) {
            isDropDownOpenList.add(i, false)
        }
        return MainViewHolder(v)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            jsonObject = jsonArray.getJSONObject(position)
            if (holder is MainViewHolder) {
                val name = jsonObject!!.getString("cusname")
                holder.tvName.text = name
                holder.tvLoanid.text = "Loan Account : " + jsonObject!!.getString("loannumber")

                // Initial circle — always OVAL, color by position
                val initial = if (name.isNotEmpty()) name[0].toString().uppercase() else "?"
                holder.tvInitial.text = initial
                val oval = GradientDrawable()
                oval.shape = GradientDrawable.OVAL
                oval.setColor(circleColors[position % circleColors.size])
                holder.flInitial.background = oval

                holder.lnLayout.setOnClickListener {
                    try {
                        val obj = jsonArray.getJSONObject(position)
                        val i = Intent(context, OfflineLoanDetailsActivity::class.java)
                        i.putExtra("jsonObject", obj.toString())
                        context.startActivity(i)
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }
                }
            }
        } catch (e: JSONException) {
            e.printStackTrace()
        }
    }

    override fun getItemCount(): Int = jsonArray.length()
    override fun getItemId(position: Int): Long = super.getItemId(position)
    override fun getItemViewType(position: Int): Int = position % 2

    private inner class MainViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        internal var tvName: TextView    = v.findViewById(R.id.tvName)
        internal var tvLoanid: TextView  = v.findViewById(R.id.tvLoanid)
        internal var tvInitial: TextView = v.findViewById(R.id.tvInitial)
        internal var flInitial: FrameLayout = v.findViewById(R.id.flInitial)
        internal var lnLayout: LinearLayout = v.findViewById(R.id.lnLayout)
    }
}
