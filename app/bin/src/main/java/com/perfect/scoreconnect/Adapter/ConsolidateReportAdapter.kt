package com.perfect.scoreconnect.Adapter

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.perfect.scoreconnect.Helper.ItemClickListener
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONObject

class ConsolidateReportAdapter(internal var context: Context, internal var jsonArray: JSONArray):
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    internal val TAG : String = "ConsolidateReportAdapter"
    internal var jsonObject: JSONObject? = null
    private var clickListener: ItemClickListener? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val vh: RecyclerView.ViewHolder
        val v = LayoutInflater.from(parent.context).inflate(
            R.layout.adapter_consolidate_report, parent, false
        )
        vh = MainViewHolder(v)
        return vh
    }

    @SuppressLint("LongLogTag")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            jsonObject = jsonArray.getJSONObject(position)
            if (holder is MainViewHolder) {
                Log.e(TAG,"onBindViewHolder   1051   ")

//                holder.tv_name.text        = jsonObject!!.getString("Name")
                holder.tv_name.text        = jsonObject!!.getString("ModuleName")
                holder.tv_count.text        = jsonObject!!.getString("TotalCount")

                holder.ll_Consolidate!!.setTag(position)
                holder.ll_Consolidate!!.setOnClickListener(View.OnClickListener {
                    clickListener!!.onClick(position, "ConsolidateReport")
                })
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e(TAG,"Exception   105   "+e.toString())
        }
    }

    override fun getItemCount(): Int {
        return jsonArray.length()
    }

    override fun getItemId(position: Int): Long {
        return super.getItemId(position)
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    private inner class MainViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        internal var tv_name          : TextView
        internal var tv_count          : TextView
        internal var ll_Consolidate    : LinearLayout
        init {
            tv_name        = v.findViewById<View>(R.id.tv_name) as TextView
            tv_count        = v.findViewById<View>(R.id.tv_count) as TextView
            ll_Consolidate  = v.findViewById<View>(R.id.ll_Consolidate) as LinearLayout
        }
    }

    fun setClickListener(itemClickListener: ItemClickListener?) {
        clickListener = itemClickListener
    }
}