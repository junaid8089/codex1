package com.perfect.scoreconnect.Adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.graphics.drawable.GradientDrawable
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.perfect.scoreconnect.Model.FilterOptionModel
import com.perfect.scoreconnect.R

class FilterOptionAdapter(
    private val context: Context,
    val displayList: ArrayList<FilterOptionModel>,
    var isDark: Boolean = false
) : BaseAdapter() {

    private val inflater: LayoutInflater = LayoutInflater.from(context)
    var selectedId: String? = null

    inner class ViewHolder {
        var card: LinearLayout? = null
        var tvName: TextView? = null
        var ivTick: ImageView? = null
    }

    override fun getCount(): Int = displayList.size
    override fun getItem(position: Int): FilterOptionModel = displayList[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, view: View?, parent: ViewGroup): View {
        var view = view
        val holder: ViewHolder
        if (view == null) {
            holder = ViewHolder()
            view = inflater.inflate(R.layout.userlist, null)
            holder.card   = view!!.findViewById(R.id.card_user_item)
            holder.tvName = view!!.findViewById(R.id.tvAreaName)
            holder.ivTick = view!!.findViewById(R.id.iv_assignee_tick)
            // subtitle not used for filter options
            view!!.findViewById<TextView>(R.id.tvRoleBranch).visibility = View.GONE
            view.tag = holder
        } else {
            holder = view.tag as ViewHolder
        }

        val item = displayList[position]
        val isSelected = !selectedId.isNullOrEmpty() && item.id == selectedId

        val cardBg     = if (isDark) "#1A2C3D" else "#FFFFFF"
        val cardStroke = if (isDark) "#2E3A4E" else "#D0D7E2"
        val textColor  = if (isDark) "#D9EAF5" else "#17212B"
        val dp = context.resources.displayMetrics.density

        holder.card?.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 6f * dp
            setColor(Color.parseColor(cardBg))
            setStroke((1f * dp).toInt(), Color.parseColor(cardStroke))
        }

        holder.tvName?.text = item.label
        holder.tvName?.setTextColor(Color.parseColor(textColor))

        holder.ivTick?.visibility = if (isSelected) View.VISIBLE else View.GONE

        return view!!
    }
}
