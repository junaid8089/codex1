package com.perfect.scoreconnect.Adapter


import android.app.ProgressDialog
import android.content.Context
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject


class NoticeListAdapter(internal var context: Context, internal var jsonArray: JSONArray) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>()
{
    internal var jsonObject: JSONObject? = null
    private var progressDialog: ProgressDialog? = null
    var subjectStr : String ="Intimation"

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val vh: RecyclerView.ViewHolder
        val v = LayoutInflater.from(parent.context).inflate(
            R.layout.notice_list, parent, false
        )
        vh = MainViewHolder(v)
        return vh
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            jsonObject = jsonArray.getJSONObject(position)
            if (holder is MainViewHolder) {
                if(jsonObject!!.getString("Mode").equals("1")) {
                    holder.tvTitle.text = "Notice Posting"
                    holder.llsite.setBackgroundResource(R.color.bluelight
                    )
                }else if(jsonObject!!.getString("Mode").equals("2")) {
                    holder.tvTitle.text = "Court Expense details"
                    holder.llsite.setBackgroundResource(R.color.colorRedlight)
                }else if(jsonObject!!.getString("Mode").equals("3")) {
                    holder.tvTitle.text = "CourtAction details"
                    holder.llsite.setBackgroundResource(R.color.yellowlight)
                }

                holder.tv_sl.text        = ((position+1).toString())+"."
                holder.tvTypename.text        = jsonObject!!.getString("Typename")
                holder.tvDate.text     = jsonObject!!.getString("TransDate")
                holder.tvAmount.text      = "₹"+jsonObject!!.getString("Amount")
                holder.tvStatus.text             =  jsonObject!!.getString("Status")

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

        internal var tvTypename          : TextView
        internal var tvDate           : TextView
        internal var tvAmount            : TextView
        internal var tvStatus            : TextView
        internal var tvTitle            : TextView
        internal var llsite            : LinearLayout
        internal var tv_sl            : TextView

        init {
            tvTypename        = v.findViewById<View>(R.id.tvTypename) as TextView
            tvDate     = v.findViewById<View>(R.id.tvDate) as TextView
            tvAmount = v.findViewById<View>(R.id.tvAmount) as TextView
            tvStatus       = v.findViewById<View>(R.id.tvStatus) as TextView
            tvTitle         = v.findViewById<View>(R.id.tvTitle) as TextView
            llsite         = v.findViewById<View>(R.id.llsite) as LinearLayout
            tv_sl         = v.findViewById<View>(R.id.tv_sl) as TextView
        }
    }

}
