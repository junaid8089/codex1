package com.perfect.scoreconnect.Adapter


import android.content.Context
import android.content.Intent
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import com.perfect.scoreconnect.Activity.OfflineLoanDetailsActivity
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.util.*


class OfflineLoanListAdapter(internal var context: Context, internal var jsonArray: JSONArray) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    internal var jsonObject: JSONObject? = null
    var isDropDownOpenList = ArrayList<Boolean>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val vh: RecyclerView.ViewHolder
        val v = LayoutInflater.from(parent.context).inflate(
            R.layout.offline_loan_list, parent, false
        )
        vh = MainViewHolder(v)

        for (i in 0 until jsonArray.length()) {
            isDropDownOpenList.add(i, false)
        }
        return vh
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            jsonObject = jsonArray.getJSONObject(position)

            if (holder is MainViewHolder) {
                holder.tvName.text          = jsonObject!!.getString("cusname")
                holder.tvLoanid.text        = "Loan Account      : "+jsonObject!!.getString("loannumber")

                holder.lnLayout.setTag(position)
                holder.lnLayout.setOnClickListener(View.OnClickListener {
                    try {
                        jsonObject = jsonArray.getJSONObject(position)
                        val i = Intent(context, OfflineLoanDetailsActivity::class.java)
                        i.putExtra("jsonObject",jsonObject.toString() )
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
        internal var tvLoanid: TextView
        internal var tvName: TextView
        internal var lnLayout: LinearLayout
        init {
            tvName   = v.findViewById<View>(R.id.tvName) as TextView
            tvLoanid = v.findViewById<View>(R.id.tvLoanid) as TextView
            lnLayout = v.findViewById<View>(R.id.lnLayout) as LinearLayout
        }
    }

}
