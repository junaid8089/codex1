package com.perfect.scoreconnect.Adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import com.perfect.scoreconnect.Model.DocumentModel
import com.perfect.scoreconnect.Model.ModuleModel
import com.perfect.scoreconnect.R
import java.util.ArrayList

class DocumentListAdapter (internal var mContext: Context, private val arraylist: ArrayList<DocumentModel>) :
    BaseAdapter() {
    internal var inflater: LayoutInflater

    init {
        inflater = LayoutInflater.from(mContext)
    }

    inner class ViewHolder {
        internal var tvAreaName: TextView? = null
        internal var tvCount: TextView? = null
    }

    override fun getCount(): Int {
        return arraylist.size
    }

    override fun getItem(position: Int): DocumentModel {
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
            holder.tvCount = view!!.findViewById<View>(R.id.tvCount) as TextView
            holder.tvCount!!.visibility = View.GONE
            view.tag = holder
        } else {
            holder = view.tag as ViewHolder
        }
        holder.tvAreaName!!.text = arraylist[position].SecNumber
        return view
    }

}