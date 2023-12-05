package com.perfect.scoreconnect.Adapter

import android.content.Context
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import com.perfect.scoreconnect.Model.AccounttypeModel
import com.perfect.scoreconnect.Model.Share
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.util.ArrayList

class ShareListInfoAdapter(internal var context: Context, private val modelList: List<Share>, internal var jsonArray: JSONArray) :
        RecyclerView.Adapter<RecyclerView.ViewHolder>()  {
    var jsonObject: JSONObject? = null
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int):  RecyclerView.ViewHolder {
        /*val view = LayoutInflater.from(parent.context).inflate(R.layout.recyclerview_share, parent, false)
        return MyViewHolder(view)*/

        val vh: RecyclerView.ViewHolder
        val v = LayoutInflater.from(parent.context).inflate(
                R.layout.recyclerview_share, parent, false
        )
        vh = MainViewHolder(v)
        return vh

    }



    override fun getItemCount(): Int {
        return modelList?.size ?: 0
    }

    private inner class MainViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        internal val txtvaccno: TextView
        internal val txtv_name: TextView
        internal val txtv_branchname: TextView
        internal var txtv_fund: TextView? = null
        internal val txtv_ifsc: TextView
        internal val txtvacctno: TextView
        val chkbx1: CheckBox
        internal  val l1: LinearLayout
        internal val cv_share: CardView

        init {
            cv_share = view.findViewById(R.id.cv_share)
            txtvaccno = view.findViewById<View>(R.id.txtv_accno) as TextView
            txtv_name = view.findViewById<View>(R.id.txtv_name) as TextView
            txtvacctno = view.findViewById<View>(R.id.txtvacctno) as TextView
            txtv_branchname = view.findViewById<View>(R.id.txtv_branchname) as TextView
           // txtv_fund = view.findViewById<View>(R.id.txtv_fund) as TextView
            txtv_ifsc = view.findViewById<View>(R.id.txtv_ifsc) as TextView
            chkbx1 = view.findViewById<View>(R.id.chkbx) as CheckBox
            l1 = view.findViewById<View>(R.id.l2) as LinearLayout
        }
    }

  /*  init {
        var context = context
        modelList = modelList
        context = context
        this.Jarray = Jarray
    }*/

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            jsonObject = jsonArray.getJSONObject(position)
            if (holder is ShareListInfoAdapter.MainViewHolder) {
                //   if (jsonObject!!.getString("IsShareAc") == "1") {
                val model = modelList!![position]
                holder.txtvacctno.text = "A/C NUMBER : " + model.getAccountNumber()
                holder.txtvaccno.text = "FUND TRANSFER A/C : " + model.getFundTransferAccount()
                holder.txtv_branchname.text = "BRANCH NAME : " + model.getBranch()
                holder.txtv_name.text = model.getName()
              //   holder.txtv_fund.setText(model.getFundTransferAccount());
                 holder.txtv_ifsc.text = "IFSC CODE : " + model.getIFSCCode()
                 // holder.view.setBackgroundColor(model.isSelected() ? Color.CYAN : Color.WHITE);
                holder.chkbx1.setOnClickListener {
                    model.isSelected = !model.isSelected
                                  //  holder.view.setBackgroundColor(model.isSelected() ? Color.LTGRAY : Color.WHITE);
                }
                /* else {
                     holder.cv_share.visibility = View.GONE

                 }*/
            }
       // }
        } catch (e: JSONException) {
            e.printStackTrace()
        }
    }
}