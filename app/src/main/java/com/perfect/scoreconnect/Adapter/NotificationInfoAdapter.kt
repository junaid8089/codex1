package com.perfect.scoreconnect.Adapter

import android.app.ProgressDialog
import android.content.Context
import android.content.DialogInterface
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import com.perfect.scoreconnect.Database.DBHandler
import com.perfect.scoreconnect.Helper.onItemClickListener
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class NotificationInfoAdapter(internal val mContext:Context, internal val jsInfo: JSONArray, internal val clickItem: onItemClickListener):
    RecyclerView.Adapter<RecyclerView.ViewHolder>(){
    lateinit var dbHelper : DBHandler
    private var progressDialog: ProgressDialog? = null
    internal var jsonObject: JSONObject? = null
    override fun onCreateViewHolder(parent: ViewGroup, position: Int): RecyclerView.ViewHolder {
        val vh: RecyclerView.ViewHolder
        val v = LayoutInflater.from(parent.context).inflate(
            R.layout.single_info_notification, parent, false
        )
        vh = MainViewHolder(v)
        return vh
    }

    override fun getItemCount(): Int {
        return jsInfo.length()
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            jsonObject = jsInfo.getJSONObject(position)
            if (holder is MainViewHolder) {
                val isRead = jsonObject!!.getString("readStatus")
                val message = jsonObject!!.getString("NotificationMessage")
                val date = jsonObject!!.getString("NoticeDate")
                val od_mon_user = jsonObject!!.getString("ID_OdMonNotificationDetails")
                if(isRead.equals("0")){

                    holder.lnLayout!!.setBackgroundColor(mContext.getResources().getColor(R.color.colorWhite))
                    holder.tvnew!!.setVisibility(View.VISIBLE)

                }else{

                    holder.lnLayout!!.setBackgroundColor(
                        mContext.getResources().getColor(R.color.greylight)
                    )
                    holder.tvnew!!.setVisibility(
                        View.INVISIBLE
                    )

                }
                holder.tvHeader!!.setText(message)
                holder.tvDate!!.setText(date)
                holder.lnLayout!!.setOnClickListener(){
                    if(isRead.equals("1")){
                        val dialogBuilder = android.app.AlertDialog.Builder(mContext, R.style.MyDialogTheme)
                        dialogBuilder.setMessage("Message alredy verifyed")
                            .setCancelable(false)
                            .setPositiveButton("OK", DialogInterface.OnClickListener {
                                    dialog, id -> dialog.dismiss()
                            })
                        val alert = dialogBuilder.create()
                        alert.show()
                    }else{
                        clickItem.onItemClick(od_mon_user)
                    }


                }

            }


        } catch (e: JSONException) {
            e.printStackTrace()
        }
    }


    private inner class MainViewHolder(v: View) : RecyclerView.ViewHolder(v) {

        var lnLayout: LinearLayout? = null
        var tvHeader: TextView? = null
        var tvnew:TextView? = null
        var tvDate:TextView? = null
        init  {
            lnLayout = v.findViewById<View>(R.id.lnLayout) as LinearLayout
            tvHeader = v.findViewById<View>(R.id.tvHeader) as TextView
            tvnew = v.findViewById<View>(R.id.tvnew) as TextView
            tvDate = v.findViewById<View>(R.id.tvDate) as TextView
        }
    }





}