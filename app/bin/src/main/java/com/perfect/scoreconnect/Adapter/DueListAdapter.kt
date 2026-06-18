package com.perfect.scoreconnect.Adapter


import android.app.ProgressDialog
import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.text.DateFormat
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date


class DueListAdapter(internal var context: Context, internal var jsonArray: JSONArray, internal var dat: String) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>()
{
    internal var jsonObject: JSONObject? = null
    internal var dates: String? = null
    private var progressDialog: ProgressDialog? = null
    var subjectStr : String ="Intimation"

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val vh: RecyclerView.ViewHolder
        val v = LayoutInflater.from(parent.context).inflate(
                R.layout.activity_duelist, parent, false
        )
        vh = MainViewHolder(v)
        return vh
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            jsonObject = jsonArray.getJSONObject(position)
            dates=dat
            if (holder is MainViewHolder) {
                if(jsonObject!!.getString("Key").equals("NetAmount")) {
                    val date1 = dates
                    try {

                        val df = SimpleDateFormat("yyyy-MM-dd")
                        val date: Date = df.parse(date1)

                        val outputFormatter: DateFormat = SimpleDateFormat("dd-MM-yyyy")
                        val output = outputFormatter.format(date)

                        System.out.println(date)
                        holder.tvkey!!.text = "Due As On $output"
                    } catch (e: ParseException) {
                        e.printStackTrace()
                    }

                    holder.tvvalue!!.setText("₹"+jsonObject!!.getString("Value"))
                    holder.v_sep!!.setVisibility(View.VISIBLE)
                    holder.tvkey!!.setTextColor(Color.parseColor("#B22222"))
                    holder.tv_sep!!.setTextColor(Color.parseColor("#B22222"))
                    holder.tvvalue!!.setTextColor(Color.parseColor("#B22222"))
                }
                else
                {
                    holder.tvkey!!.setText(jsonObject!!.getString("Key"))
                    holder.tvvalue!!.setText("₹"+jsonObject!!.getString("Value"))
                    holder.v_sep!!.setVisibility(View.GONE)
                }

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

        var tvkey: TextView? = null
        var tvvalue:TextView? = null
        var tv_sl_no:TextView? = null
        var tv_sep:TextView? = null
        var llDetails: LinearLayout? = null
        var imSeperator: ImageView? = null
        var v_sep: View? = null
        init {
            tv_sl_no = v.findViewById(R.id.tv_sl_no)
            v_sep = v.findViewById(R.id.v_sep)
            tvvalue = v.findViewById(R.id.tvvalue)
            tv_sep = v.findViewById(R.id.tv_sep)
            tvkey = v.findViewById(R.id.tvkey)
            llDetails = v.findViewById(R.id.llDetails)
        }
    }

}
