package com.perfect.scoreconnect.Adapter

import android.content.Context
import android.content.Intent
import android.support.v7.widget.CardView
import android.support.v7.widget.RecyclerView
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import com.perfect.scoreconnect.Activity.GDSDetailsActivity
import com.perfect.scoreconnect.Activity.LoanDetailsActivity
import com.perfect.scoreconnect.Model.AccounttypeModel
import com.perfect.scoreconnect.Model.Share
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.util.ArrayList

class PledgelistAdapter(internal var context: Context, internal var jsonArray: JSONArray) :
        RecyclerView.Adapter<RecyclerView.ViewHolder>()  {
    var jsonObject: JSONObject? = null
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int):  RecyclerView.ViewHolder {
        /*val view = LayoutInflater.from(parent.context).inflate(R.layout.recyclerview_share, parent, false)
        return MyViewHolder(view)*/

        val vh: RecyclerView.ViewHolder
        val v = LayoutInflater.from(parent.context).inflate(
                R.layout.pledge_list, parent, false
        )
        vh = MainViewHolder(v)
        return vh

    }



    override fun getItemCount(): Int {
        return jsonArray.length()
    }

    private inner class MainViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        internal val txtv_Submodule1: TextView
        internal val txtv_acccod1: TextView
        internal var txtv_pldgd1: TextView? = null
        internal  val lnLayout: LinearLayout


        init {

            txtv_Submodule1 = view.findViewById<View>(R.id.txtv_Submodule1) as TextView
            txtv_acccod1 = view.findViewById<View>(R.id.txtv_acccod1) as TextView
            txtv_pldgd1 = view.findViewById<View>(R.id.txtv_pldgd1) as TextView

            lnLayout = view.findViewById<View>(R.id.lnLayout) as LinearLayout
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
            Log.i("Array",jsonObject.toString())
            if (holder is PledgelistAdapter.MainViewHolder) {
                //   if (jsonObject!!.getString("IsShareAc") == "1") {

                holder.txtv_Submodule1.text =jsonObject!!.getString("secSubmodule")
                holder.txtv_acccod1.text = "Account code : "+jsonObject!!.getString("AccountCodeSec")
                holder.txtv_pldgd1!!.text = "Pledged :  "+jsonObject!!.getString("Pledged")

                var submod = holder.txtv_Submodule1.text.toString()
                var accod = holder.txtv_acccod1.text.toString()
                var pldg = holder.txtv_pldgd1!!.text.toString()


                holder.lnLayout.setTag(position)
                holder.lnLayout.setOnClickListener(View.OnClickListener {
                    try {
                        jsonObject = jsonArray.getJSONObject(position)
                        val i = Intent(context, GDSDetailsActivity::class.java)
                        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        if(submod.equals(""))
                        {
                            i.putExtra("SubModule","0")
                            i.putExtra("Accod",accod)
                            i.putExtra("Pledge",pldg )

                        }
                        else if(accod.equals(""))
                        {
                            i.putExtra("SubModule",submod)
                            i.putExtra("Accod","0")
                            i.putExtra("Pledge",pldg )

                        }
                        else if(pldg.equals(""))
                        {
                            i.putExtra("SubModule",submod)
                            i.putExtra("Accod",accod)
                            i.putExtra("Pledge","0" )
                        }
                        else
                        {
                            i.putExtra("SubModule",submod)
                            i.putExtra("Accod",accod)
                            i.putExtra("Pledge",pldg )
                        }



                        context.startActivity(i)

//                        val i = Intent(context, HomeActivity::class.java)
//                        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                        context.startActivity(i)
                        //(context as Activity).finish()
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }
                })

            }

        } catch (e: JSONException) {
            e.printStackTrace()
        }
    }
}