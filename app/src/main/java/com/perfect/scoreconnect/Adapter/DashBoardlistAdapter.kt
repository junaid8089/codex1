package com.perfect.scoreconnect.Adapter

import android.content.Context
import androidx.recyclerview.widget.RecyclerView
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.perfect.scoreconnect.R
import java.util.ArrayList

class DashBoardlistAdapter (internal var context: Context, internal var jsonArray: ArrayList<String>) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>(){
    val TAG: String="DashBoardlistAdapter"
    val colorss = intArrayOf(R.color.color_dash1, R.color.color_dash2, R.color.color_dash3, R.color.color_dash4,R.color.color_dash5)


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val vh: RecyclerView.ViewHolder
        val v = LayoutInflater.from(parent.context).inflate(
            R.layout.adapter_dashboard_list, parent, false
        )
        vh = MainViewHolder(v)
        return vh
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
       // Log.e(TAG,"HHHHh   "+jsonArray.get(0))

        if (holder is DashBoardlistAdapter.MainViewHolder) {

            holder.tvName.setText(jsonArray.get(position).toString())
            holder.tvBox.setBackgroundResource(colorss.get(position))
           // Log.e(TAG,"HHHHh   "+jsonArray.size)
        }

    }

    override fun getItemCount(): Int {
        return jsonArray.size
    }

    override fun getItemId(position: Int): Long {
        return super.getItemId(position)
    }

    override fun getItemViewType(position: Int): Int {
        return position % 2
    }

    private inner class MainViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        internal var tvBox: TextView
        internal var tvName: TextView

        init {
            tvBox = v.findViewById<View>(R.id.tvBox) as TextView
            tvName = v.findViewById<View>(R.id.tvName) as TextView

        }
    }
}