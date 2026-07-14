package com.perfect.scoreconnect.Adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import androidx.cardview.widget.CardView
import com.perfect.scoreconnect.Model.CustomerNoteModel
import com.perfect.scoreconnect.R

import java.util.ArrayList

class CustomerNoteListAdapter(
    internal var mContext: Context,
    private val arraylist: ArrayList<CustomerNoteModel>,
    private val isDark: Boolean = false
) :
    BaseAdapter() {
    internal var inflater: LayoutInflater

    init {
        inflater = LayoutInflater.from(mContext)
    }

    inner class ViewHolder {
        internal var tvAreaName: TextView? = null
    }

    override fun getCount(): Int {
        return arraylist.size
    }

    override fun getItem(position: Int): CustomerNoteModel {
        return arraylist[position]
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    override fun getView(position: Int, view: View?, parent: ViewGroup): View {
        var view = view
        val holder: ViewHolder
        if (view == null) {
            holder = ViewHolder()
            view = inflater.inflate(R.layout.arealist, null)
            holder.tvAreaName = view!!.findViewById<View>(R.id.tvAreaName) as TextView
            view.tag = holder
        } else {
            holder = view.tag as ViewHolder
        }
        holder.tvAreaName!!.text = arraylist[position].CustomerNote
        holder.tvAreaName!!.setTextColor(Color.parseColor(if (isDark) "#E8EDF5" else "#1F2933"))
        (view as? ViewGroup)?.getChildAt(0)?.let { card ->
            (card as? CardView)?.setCardBackgroundColor(Color.parseColor(if (isDark) "#111D2E" else "#FFFFFF"))
        }
        return view
    }

}
