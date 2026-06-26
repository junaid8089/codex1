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
import com.perfect.scoreconnect.Model.BranchtypeModel
import com.perfect.scoreconnect.R

import java.util.ArrayList

class BranchtypeListAdapter(
    internal var mContext: Context,
    private val arraylist: ArrayList<BranchtypeModel>,
    private val isDark: Boolean = false
) : BaseAdapter() {

    internal var inflater: LayoutInflater

    init {
        inflater = LayoutInflater.from(mContext)
    }

    inner class ViewHolder {
        internal var tvAreaName: TextView? = null
        internal var card: LinearLayout? = null
        internal var iconWrapper: LinearLayout? = null
        internal var ivBranch: ImageView? = null
        internal var ivArrow: ImageView? = null
    }

    override fun getCount(): Int = arraylist.size
    override fun getItem(position: Int): BranchtypeModel = arraylist[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, view: View?, parent: ViewGroup): View {
        var view = view
        val holder: ViewHolder
        if (view == null) {
            holder = ViewHolder()
            view = inflater.inflate(R.layout.branchlist_item, null)
            holder.card        = view!!.findViewById(R.id.card_branch_item)
            holder.tvAreaName  = view.findViewById(R.id.tvAreaName)
            holder.iconWrapper = view.findViewById(R.id.branch_icon_wrapper)
            holder.ivBranch    = view.findViewById(R.id.iv_branch_icon)
            holder.ivArrow     = view.findViewById(R.id.iv_branch_arrow)
            view.tag = holder
        } else {
            holder = view.tag as ViewHolder
        }

        holder.tvAreaName!!.text = arraylist[position].BranchName

        val dp = mContext.resources.displayMetrics.density

        if (isDark) {
            holder.card?.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 10f * dp
                setColor(Color.parseColor("#1A2535"))
                setStroke((1f * dp).toInt(), Color.parseColor("#2A3650"))
            }
            holder.tvAreaName?.setTextColor(Color.parseColor("#E8EDF5"))
            holder.iconWrapper?.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#0E2233"))
            }
            holder.ivBranch?.setColorFilter(Color.parseColor("#5B9BD5"))
            holder.ivArrow?.setColorFilter(Color.parseColor("#4A5A6A"))
        } else {
            holder.card?.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 10f * dp
                setColor(Color.parseColor("#F8FAFC"))
                setStroke((1f * dp).toInt(), Color.parseColor("#E8EDF5"))
            }
            holder.tvAreaName?.setTextColor(Color.parseColor("#17212B"))
            holder.iconWrapper?.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#E8F1FF"))
            }
            holder.ivBranch?.setColorFilter(Color.parseColor("#1565C0"))
            holder.ivArrow?.setColorFilter(Color.parseColor("#9AA3AE"))
        }

        return view
    }
}
