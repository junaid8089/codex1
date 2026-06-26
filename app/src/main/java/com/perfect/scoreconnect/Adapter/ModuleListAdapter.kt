package com.perfect.scoreconnect.Adapter

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

import com.perfect.scoreconnect.Model.ModuleModel
import com.perfect.scoreconnect.R

import java.util.ArrayList

class ModuleListAdapter(
    internal var mContext: Context,
    private val arraylist: ArrayList<ModuleModel>,
    private val isDark: Boolean = false
) : BaseAdapter() {

    internal var inflater: LayoutInflater = LayoutInflater.from(mContext)

    inner class ViewHolder {
        internal var tvAreaName: TextView? = null
        internal var tvCount: TextView? = null
        internal var card: LinearLayout? = null
        internal var iconWrapper: LinearLayout? = null
        internal var ivIcon: ImageView? = null
    }

    override fun getCount(): Int = arraylist.size
    override fun getItem(position: Int): ModuleModel = arraylist[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, view: View?, parent: ViewGroup): View {
        var view = view
        val holder: ViewHolder
        if (view == null) {
            holder = ViewHolder()
            view = inflater.inflate(R.layout.modulelist_item, null)
            holder.card        = view.findViewById(R.id.card_module_item)
            holder.iconWrapper = view.findViewById(R.id.module_icon_wrapper)
            holder.ivIcon      = view.findViewById(R.id.iv_module_icon)
            holder.tvAreaName  = view.findViewById(R.id.tvAreaName)
            holder.tvCount     = view.findViewById(R.id.tvCount)
            view.tag = holder
        } else {
            holder = view.tag as ViewHolder
        }

        val dp = mContext.resources.displayMetrics.density

        // Bind data
        holder.tvAreaName!!.text = arraylist[position].Name
        val count = arraylist[position].ModuleWiseItemCount
        if (!count.isNullOrEmpty() && count != "0") {
            holder.tvCount!!.text = count
            holder.tvCount!!.visibility = View.VISIBLE
        } else {
            holder.tvCount!!.visibility = View.GONE
        }

        // Theme
        if (isDark) {
            holder.card!!.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 10f * dp
                setColor(Color.parseColor("#1A2535"))
                setStroke((1f * dp).toInt(), Color.parseColor("#2A3650"))
            }
            holder.iconWrapper!!.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#0E2233"))
            }
            holder.ivIcon!!.setColorFilter(Color.parseColor("#6EC6F5"))
            holder.tvAreaName!!.setTextColor(Color.parseColor("#E8EDF5"))
            holder.tvCount!!.setTextColor(Color.parseColor("#6EC6F5"))
        } else {
            holder.card!!.background = null
            holder.card!!.setBackgroundResource(R.drawable.bg_user_item_normal)
            holder.iconWrapper!!.background = null
            holder.iconWrapper!!.setBackgroundResource(R.drawable.bg_user_avatar)
            holder.ivIcon!!.setColorFilter(Color.parseColor("#1565C0"))
            holder.tvAreaName!!.setTextColor(Color.parseColor("#17212B"))
            holder.tvCount!!.setTextColor(Color.parseColor("#1565C0"))
        }

        return view!!
    }
}
