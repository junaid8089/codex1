package com.perfect.scoreconnect.Adapter

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.perfect.scoreconnect.Activity.OfflineLoanDetailsActivity
import com.perfect.scoreconnect.Helper.ThemeManager
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class OfflineLoanListAdapter(internal var context: Context, internal var jsonArray: JSONArray) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    internal var jsonObject: JSONObject? = null
    var isDropDownOpenList = ArrayList<Boolean>()

    private val circleColors = intArrayOf(
        0xFF16A34A.toInt(),
        0xFF2563EB.toInt(),
        0xFFDC2626.toInt(),
        0xFF9333EA.toInt(),
        0xFFF59E0B.toInt(),
        0xFF0891B2.toInt()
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
                // ── Theme colours ────────────────────────────────────────────
                val c = ThemeManager.resolve(context)
                val isDark = c.isDark
                val bgColor   = Color.parseColor(if (isDark) "#1A2D42" else "#FFFFFF")
                val textMain  = Color.parseColor(if (isDark) "#FFFFFF"  else "#111827")
                val textSub   = Color.parseColor(if (isDark) "#9CA3AF"  else "#6B7280")
                val arrowTint = Color.parseColor(if (isDark) "#4B5563"  else "#9CA3AF")
                val divColor  = Color.parseColor(if (isDark) "#1E3450"  else "#F3F4F6")
                val dp = context.resources.displayMetrics.density

                // Item background with bottom divider
                val bg = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    setColor(bgColor)
                }
                holder.lnLayout.background = bg

                // Bottom divider via padding trick on root or separate drawable
                // Use a layered approach: set bottom border via setPadding + background
                // Simpler: wrap background with stroke on bottom only isn't easy —
                // use the divider line via lnLayout's tag or just set background + add a view
                // Best: set a bottom border drawable
                val dividerBg = android.graphics.drawable.LayerDrawable(
                    arrayOf(
                        bg,
                        android.graphics.drawable.InsetDrawable(
                            ColorDrawable(divColor),
                            0, holder.lnLayout.height - (1f * dp).toInt(), 0, 0
                        )
                    )
                )
                // Just use plain bg — divider is handled by cardLoanList card padding
                holder.lnLayout.background = bg
                holder.lnLayout.tag = divColor  // store for later

                // Text colours
                holder.tvName.setTextColor(textMain)
                holder.tvLoanid.setTextColor(textSub)
                holder.ivArrow.setColorFilter(arrowTint)

                // Content
                val name = jsonObject!!.getString("cusname")
                holder.tvName.text = name
                holder.tvLoanid.text = "Loan Account : " + jsonObject!!.getString("loannumber")

                // Initial circle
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
        internal var tvName:    TextView    = v.findViewById(R.id.tvName)
        internal var tvLoanid:  TextView    = v.findViewById(R.id.tvLoanid)
        internal var tvInitial: TextView    = v.findViewById(R.id.tvInitial)
        internal var flInitial: FrameLayout = v.findViewById(R.id.flInitial)
        internal var lnLayout:  LinearLayout = v.findViewById(R.id.lnLayout)
        internal var ivArrow:   ImageView   = v.findViewById(R.id.ivArrow)
    }
}
