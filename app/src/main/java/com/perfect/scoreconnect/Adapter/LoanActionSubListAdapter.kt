package com.perfect.scoreconnect.Adapter


import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import android.os.Handler
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.perfect.scoreconnect.Helper.Config
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException


class LoanActionSubListAdapter(internal var context: Context, internal var jsonArray: JSONArray) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    internal var jsonObject: JSONObject? = null
    internal var mediaplayer:MediaPlayer?=null
    internal var audioByte:String?=null
    private lateinit var runnable: Runnable
    private var handler:Handler= Handler()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val vh: RecyclerView.ViewHolder
        val v = LayoutInflater.from(parent.context).inflate(
            R.layout.actionsub_list, parent, false
        )
        vh = MainViewHolder(v)
        return vh
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            jsonObject = jsonArray.getJSONObject(position)
            if (holder is MainViewHolder) {
                val face = ResourcesCompat.getFont(context, R.font.meera_regular)
                holder.resetActionSections()
                if(jsonObject!!.getString("Status").equals("1")){
                    holder.llcall.visibility=View.VISIBLE
                    holder.tvcalldate.text = jsonObject!!.getString("SiteVisitedCusName")+" / "+jsonObject!!.getString("SendTime")
                    holder.callduration.text = jsonObject!!.getString("ActDuration")+" Seconds"
                    holder.callAgentnote.typeface = face
                    holder.callCustnote.typeface = face
//                    holder.callAgentnote.text = jsonObject!!.getString("RemarksByParty")
//                    holder.callCustnote.text = jsonObject!!.getString("RemarksByUser")
                    holder.callAgentnote.text = jsonObject!!.getString("RemarksByUser")
                    holder.callCustnote.text = jsonObject!!.getString("RemarksByParty")
                    holder.callCustMentnDate.text = jsonObject!!.getString("NextActDate")

                    if(jsonObject!!.getString("VoiceNote") == "0"){
                        holder.llAudio.visibility=View.GONE
                    }else{
                        holder.llAudio.visibility=View.GONE
                    }
                    if(jsonObject!!.getString("ActionReqSitevisit").equals("2")) {
                        holder.needSitevisite.visibility =View.VISIBLE
                    }else{holder.needSitevisite.visibility =View.GONE}
                    if(jsonObject!!.getString("ActionReqNotice").equals("1")) {
                        holder.sendnotice.visibility =View.VISIBLE
                    }else{holder.sendnotice.visibility =View.GONE}

                    /////////////////////////////////////////////////////////
                    /////////////////////////////////////////////////////////
                    var adminReviewMode=jsonObject!!.getString("ReviewMode")
//                    var adminReviewMode="1"
                    if(adminReviewMode.equals("1")) {
                        holder.lin_admin_review.visibility = View.VISIBLE
                        holder.adminReview.setTextColor(ContextCompat.getColor(context,R.color.red))
                        holder.adminReview.text="Admin Review Requested"
                        holder.adminReviewContent.setText(jsonObject!!.getString("ReasonByAdmin"))
                    }
                    else if(adminReviewMode.equals("2"))
                    {
                        holder.lin_admin_review.visibility = View.VISIBLE
                        holder.adminReview.setTextColor(ContextCompat.getColor(context,R.color.green))
                        holder.adminReview.text="Admin Reviewed"
                        holder.adminReviewContent.setText(jsonObject!!.getString("ReasonByAdmin"))
                    }else{
                        holder.lin_admin_review.visibility =View.GONE
                    }


                    if(jsonObject!!.getString("AcknowledgementMethod").equals("1")) {
                        holder.sendAck.visibility =View.VISIBLE
                    }else{holder.sendAck.visibility =View.GONE}

                    if(jsonObject!!.getString("CallStatusId").equals("1")){
                        holder.callStatus.visibility =View.VISIBLE
                        holder.callStatus.text ="Attended"
                    }
                    else if(jsonObject!!.getString("CallStatusId").equals("3")){
                        holder.callStatus.visibility =View.VISIBLE
                        holder.callStatus.text ="Not Attended"
                    }
                    else if(jsonObject!!.getString("CallStatusId").equals("2")){
                        holder.callStatus.visibility =View.VISIBLE
                        holder.callStatus.text ="Not Connected"
                    }
                    else {
                        holder.callStatus.visibility =View.GONE
                    }
                }
                if(jsonObject!!.getString("Status").equals("2")){
                    holder.llsite.visibility=View.VISIBLE
                    if(jsonObject!!.getString("ActionReqSitevisit").equals("2")) {
                        holder.sitevisitStatus.visibility =View.VISIBLE
                        holder.sitevisitStatus.text ="Need Site Visit"
                    }
                    else if(jsonObject!!.getString("ActionReqSitevisit").equals("3")) {
                        holder.sitevisitStatus.visibility =View.VISIBLE
                        holder.sitevisitStatus.text = "Site Visited"
                    }
                    else if(jsonObject!!.getString("ActionReqSitevisit").equals("0")) {
                        holder.sitevisitStatus.visibility =View.GONE

                    }
                   /* else  {
                        holder.sitevisitStatus.visibility =View.GONE
                    }*/
                    holder.sitevisitedby.text = jsonObject!!.getString("SiteVisitedCusName")
                    holder.siteAgentnote.typeface = face
                    holder.callAgentnote.typeface = face
//                    holder.siteCustnote.text = jsonObject!!.getString("RemarksByParty")
//                    holder.siteCustnote.text = jsonObject!!.getString("RemarksByUser")
                    holder.siteAgentnote.text = jsonObject!!.getString("RemarksByUser")
                    holder.siteCustnote.text = jsonObject!!.getString("RemarksByParty")
                    holder.siteNextActionDate.text = jsonObject!!.getString("NextActDate")
                    var amt = Config.getDecimelFormate(jsonObject!!.getDouble("OdmdtlCollectionAmount"))
                    holder.siteAmountcollected!!.setText("₹"+ amt)
//                    holder.siteAmountcollected.text = "₹ " +jsonObject!!.getString("OdmdtlCollectionAmount")
                    holder.siteLoc.text = "Location : "+jsonObject!!.getString("CuslocLocName")+"\n[ Latitude : "+jsonObject!!.getString("CuslocLatitude")+", Longitude : "+jsonObject!!.getString("CuslocLongitude")+" ]"
                    holder.tvsitevisitdate.text =jsonObject!!.getString("SiteVisitedCusName")+"/"+jsonObject!!.getString("SendTime")

//                    holder.ll_actiondate.visibility = View.GONE
//                    holder.ll_collamount.visibility = View.GONE
//                    holder.ll_custnote.visibility = View.GONE

                }
                if(jsonObject!!.getString("Status").equals("3")){
                    holder.llmsg.visibility=View.VISIBLE
                    holder.tvmsgdate.text = jsonObject!!.getString("SiteVisitedCusName")+"/"+jsonObject!!.getString("SendTime")
                }
                if(jsonObject!!.getString("Status").equals("4")){
                    holder.llemail.visibility=View.VISIBLE
                    holder.tvemaildate.text = jsonObject!!.getString("SiteVisitedCusName")+"/"+jsonObject!!.getString("SendTime")
                }
                if(jsonObject!!.getString("Status").equals("5")){
                    holder.llwhtsup.visibility=View.VISIBLE
                    holder.tvwhtsappdate.text = jsonObject!!.getString("SiteVisitedCusName")+"/"+jsonObject!!.getString("SendTime")
                }

             //   holder.tvagentnote.text = jsonObject!!.getString("RemarksByParty")
                holder.playButton.setOnClickListener{

                    try {
                        audioByte =  jsonArray.getJSONObject(position).getString("VoiceNote")
                        val mytemp = File.createTempFile("TCL","mp3",context.cacheDir)
                        mytemp.deleteOnExit()
                        val os = FileOutputStream(mytemp,true)
                        val decoded = android.util.Base64.decode(audioByte, 0)
                        os.write(decoded)
                        os.close()
                        mediaplayer =  MediaPlayer.create(context, Uri.fromFile(mytemp))
                        mediaplayer!!.start()
                        holder.txtDuration.text="${mediaplayer?.seconds}sec"
                        initializerSeekBar(holder.progressBar,holder.txtCurrentDuration,holder.txtDue)
                        it.isEnabled = false
                        holder.StopButton.isEnabled=true
                        mediaplayer!!.setOnCompletionListener {
                            holder.StopButton.isEnabled=false
                            holder.playButton.isEnabled =true
                        }
                    }catch (e:java.lang.Exception){
                        e.printStackTrace()
                    }
                }
                holder.StopButton.setOnClickListener{
                    if(mediaplayer!!.isPlaying){
                        mediaplayer!!.stop()
                        mediaplayer!!.reset()
                        mediaplayer!!.release()
                        handler.removeCallbacks(runnable)
                        it.isEnabled =false
                        holder.playButton.isEnabled=true
                    }
                }

                holder.progressBar.setOnSeekBarChangeListener(object :SeekBar.OnSeekBarChangeListener{
                    override fun onProgressChanged(
                        seekBar: SeekBar?,
                        progress: Int,
                        fromUser: Boolean
                    ) {
                        if(fromUser){
                            mediaplayer!!.seekTo(progress*1000)
                        }
                    }

                    override fun onStartTrackingTouch(seekBar: SeekBar?) {
                        holder.txtCurrentDuration.visibility=View.VISIBLE

                    }

                    override fun onStopTrackingTouch(seekBar: SeekBar?) {
                        if(mediaplayer!!.isPlaying){
                            mediaplayer!!.seekTo(seekBar!!.progress)
                        }
                    }

                })

            }
        } catch (e: JSONException) {
            e.printStackTrace()
        }



    }

    val MediaPlayer.seconds:Int
        get(){
            return this.duration/1000
        }
    val MediaPlayer.currentSeconds:Int
        get(){
            return this.currentPosition/1000
        }

    private fun initializerSeekBar(
        progressBar: SeekBar,
        txtCurrentDuration: TextView,
        txtDue: TextView
    ) {
        progressBar.max = mediaplayer!!.seconds
        runnable = Runnable {
            progressBar.progress = mediaplayer!!.currentSeconds
            txtCurrentDuration.text = "${mediaplayer!!.currentSeconds}sec"
            val diff = mediaplayer!!.seconds - mediaplayer!!.currentSeconds
            txtDue.text = "$diff sec"
            handler.postDelayed(runnable,1000)
        }
        handler.postDelayed(runnable,1000)
    }


    private fun readBytesFromFile(filePath: String): ByteArray? {
        var fileInputStream: FileInputStream? = null
        var bytesArray: ByteArray? = null
        try {
            val file = File(filePath)
            bytesArray = ByteArray(file.length().toInt())

            //read file into bytes[]
            fileInputStream = FileInputStream(file)
            fileInputStream.read(bytesArray)
        } catch (e: IOException) {
            e.printStackTrace()
        } finally {
            if (fileInputStream != null) {
                try {
                    fileInputStream.close()
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
        }
        return bytesArray
    }

    override fun getItemCount(): Int {
        return jsonArray.length()
    }

    override fun getItemViewType(position: Int): Int {
        return position % 2
    }

    private inner class MainViewHolder(v: View) : RecyclerView.ViewHolder(v) {
      //  internal var tvagentnote: TextView
        internal var llcall: LinearLayout
        internal var llsite: LinearLayout
        internal var llmsg: LinearLayout
        internal var llemail: LinearLayout
        internal var llwhtsup: LinearLayout
        internal var llAudio:LinearLayout
        internal var tvcalldate: TextView
        internal var tvsitevisitdate: TextView
        internal var tvmsgdate: TextView
        internal var tvemaildate: TextView
        internal var tvwhtsappdate: TextView
        internal var callStatus: TextView
        internal var sitevisitStatus: TextView
        internal var callduration: TextView
        internal var callAgentnote: TextView
        internal var callCustnote: TextView
        internal var callCustMentnDate: TextView
        internal var needSitevisite: TextView
        internal var sendAck: TextView
        internal var sendnotice: TextView
        internal var sitevisitedby: TextView
        internal var siteAgentnote: TextView
        internal var siteCustnote: TextView
        internal var siteNextActionDate: TextView
        internal var siteAmountcollected: TextView
        internal var siteLocation: TextView
        internal var siteLoc: TextView
        internal var playButton:ImageButton
        internal var StopButton:ImageButton
        internal var progressBar:SeekBar
        internal var txtDuration:TextView
        internal var txtDue:TextView
        internal var adminReview:TextView
        internal var adminReviewContent:TextView
        internal val txtCurrentDuration:TextView
        internal val ll_actiondate:LinearLayout
        internal val ll_collamount:LinearLayout
        internal val ll_custnote:LinearLayout
        internal var lin_admin_review:LinearLayout

        init {
            lin_admin_review = v.findViewById<View>(R.id.lin_admin_review) as LinearLayout
            adminReview = v.findViewById<View>(R.id.adminReview) as TextView
            adminReviewContent = v.findViewById<View>(R.id.adminReviewContent) as TextView
            llcall = v.findViewById<View>(R.id.llcall) as LinearLayout
            llsite = v.findViewById<View>(R.id.llsite) as LinearLayout
            llmsg = v.findViewById<View>(R.id.llmsg) as LinearLayout
            llemail = v.findViewById<View>(R.id.llemail) as LinearLayout
            llwhtsup = v.findViewById<View>(R.id.llwhtsup) as LinearLayout
            llAudio = v.findViewById<View>(R.id.llAudio) as LinearLayout
            tvcalldate = v.findViewById<View>(R.id.tvcalldate) as TextView
            tvsitevisitdate = v.findViewById<View>(R.id.tvsitevisitdate) as TextView
            tvmsgdate = v.findViewById<View>(R.id.tvmsgdate) as TextView
            tvemaildate = v.findViewById<View>(R.id.tvemaildate) as TextView
            tvwhtsappdate = v.findViewById<View>(R.id.tvwhtsappdate) as TextView
            callStatus = v.findViewById<View>(R.id.callStatus) as TextView
            sitevisitStatus = v.findViewById<View>(R.id.sitevisitStatus) as TextView
            callduration = v.findViewById<View>(R.id.callduration) as TextView
            callAgentnote = v.findViewById<View>(R.id.callAgentnote) as TextView
            callCustnote = v.findViewById<View>(R.id.callCustnote) as TextView
            callCustMentnDate = v.findViewById<View>(R.id.callCustMentnDate) as TextView
            needSitevisite = v.findViewById<View>(R.id.needSitevisite) as TextView
            sendAck = v.findViewById<View>(R.id.sendAck) as TextView
            sendnotice = v.findViewById<View>(R.id.sendnotice) as TextView
            sitevisitedby = v.findViewById<View>(R.id.sitevisitedby) as TextView
            siteAgentnote = v.findViewById<View>(R.id.siteAgentnote) as TextView
            siteCustnote = v.findViewById<View>(R.id.siteCustnote) as TextView
            siteNextActionDate = v.findViewById<View>(R.id.siteNextActionDate) as TextView
            siteAmountcollected = v.findViewById<View>(R.id.siteAmountcollected) as TextView
            siteLocation = v.findViewById<View>(R.id.siteLocation) as TextView
            siteLoc = v.findViewById<View>(R.id.siteLoc) as TextView
            progressBar = v.findViewById(R.id.seek_bar)as SeekBar
            txtDue = v.findViewById(R.id.tv_due)as TextView
            txtDuration = v.findViewById(R.id.tv_duration)as TextView
            txtCurrentDuration = v.findViewById(R.id.tv_pass)as TextView
            playButton = v.findViewById(R.id.button_play)as ImageButton
            StopButton = v.findViewById(R.id.button_Stop)as ImageButton

            ll_actiondate = v.findViewById(R.id.ll_actiondate)as LinearLayout
            ll_collamount = v.findViewById(R.id.ll_collamount)as LinearLayout
            ll_custnote = v.findViewById(R.id.ll_custnote)as LinearLayout
        }

        fun resetActionSections() {
            llcall.visibility = View.GONE
            llsite.visibility = View.GONE
            llmsg.visibility = View.GONE
            llemail.visibility = View.GONE
            llwhtsup.visibility = View.GONE
            llAudio.visibility = View.GONE
            needSitevisite.visibility = View.GONE
            sendnotice.visibility = View.GONE
            sendAck.visibility = View.GONE
            callStatus.visibility = View.GONE
            sitevisitStatus.visibility = View.GONE
            lin_admin_review.visibility = View.GONE
        }
    }




}


/*
package com.perfect.scoreconnect.Adapter


import android.content.Context
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.*
import android.app.Activity
import android.content.Intent
import android.support.v7.widget.GridLayoutManager
import com.perfect.scoreconnect.Activity.LoanDetailsActivity
import kotlinx.android.synthetic.main.activity_loan_action_summary.*


class LoanActionSubListAdapter(internal var context: Context, internal var jsonArray: JSONArray) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    internal var jsonObject: JSONObject? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val vh: RecyclerView.ViewHolder
        val v = LayoutInflater.from(parent.context).inflate(
            R.layout.actionsub_list, parent, false
        )
        vh = MainViewHolder(v)
        return vh
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            jsonObject = jsonArray.getJSONObject(position)
            if (holder is MainViewHolder) {

                if(jsonObject!!.getString("Status").equals("1")){
                    holder.llcall.visibility=View.VISIBLE
                    holder.tvcalldate.text = jsonObject!!.getString("SiteVisitedCusName")+"/"+jsonObject!!.getString("SendTime")
                    holder.callduration.text = jsonObject!!.getString("ActDuration")+" Seconds"
                    holder.callAgentnote.text = jsonObject!!.getString("RemarksByParty")
                    holder.callCustnote.text = jsonObject!!.getString("RemarksByUser")
                    holder.callCustMentnDate.text = jsonObject!!.getString("NextActDate")

                    if(jsonObject!!.getString("ActionReqSitevisit").equals("2")) {
                        holder.needSitevisite.visibility =View.VISIBLE
                    }else{holder.needSitevisite.visibility =View.GONE}
                    if(jsonObject!!.getString("ActionReqNotice").equals("1")) {
                        holder.sendnotice.visibility =View.VISIBLE
                    }else{holder.sendnotice.visibility =View.GONE}
                    if(jsonObject!!.getString("AcknowledgementMethod").equals("1")) {
                        holder.sendAck.visibility =View.VISIBLE
                    }else{holder.sendAck.visibility =View.GONE}

                    if(jsonObject!!.getString("CallStatusId").equals("1")){
                        holder.callStatus.visibility =View.VISIBLE
                        holder.callStatus.text ="Attended"
                    }
                    else if(jsonObject!!.getString("CallStatusId").equals("2")){
                        holder.callStatus.visibility =View.VISIBLE
                        holder.callStatus.text ="Not Attended"
                    }
                    else if(jsonObject!!.getString("CallStatusId").equals("3")){
                        holder.callStatus.visibility =View.VISIBLE
                        holder.callStatus.text ="Not Connected"
                    }
                    else {
                        holder.callStatus.visibility =View.GONE
                    }
                }
                if(jsonObject!!.getString("Status").equals("2")){
                    holder.llsite.visibility=View.VISIBLE
                    if(jsonObject!!.getString("ActionReqSitevisit").equals("2")) {
                        holder.sitevisitStatus.visibility =View.VISIBLE
                        holder.sitevisitStatus.text ="Need Site Visit"
                    }
                    else if(jsonObject!!.getString("ActionReqSitevisit").equals("3")) {
                        holder.sitevisitStatus.visibility =View.VISIBLE
                        holder.sitevisitStatus.text = "Site Visited"
                    }
                    else  {
                        holder.sitevisitStatus.visibility =View.GONE
                    }
                    holder.sitevisitedby.text = jsonObject!!.getString("SiteVisitedCusName")
                    holder.siteAgentnote.text = jsonObject!!.getString("RemarksByParty")
                    holder.siteCustnote.text = jsonObject!!.getString("RemarksByUser")
                    holder.siteNextActionDate.text = jsonObject!!.getString("NextActDate")
                    holder.siteAmountcollected.text = "₹ " +jsonObject!!.getString("OdmdtlCollectionAmount")
                    holder.siteLoc.text = "Location : "+jsonObject!!.getString("CuslocLocName")+"\n[ Latitude : "+jsonObject!!.getString("CuslocLatitude")+", Longitude : "+jsonObject!!.getString("CuslocLongitude")+" ]"
                    holder.tvsitevisitdate.text =jsonObject!!.getString("SiteVisitedCusName")+"/"+jsonObject!!.getString("SendTime")

                }
                if(jsonObject!!.getString("Status").equals("3")){
                    holder.llmsg.visibility=View.VISIBLE
                    holder.tvmsgdate.text = jsonObject!!.getString("SiteVisitedCusName")+"/"+jsonObject!!.getString("SendTime")
                }
                if(jsonObject!!.getString("Status").equals("4")){
                    holder.llemail.visibility=View.VISIBLE
                    holder.tvemaildate.text = jsonObject!!.getString("SiteVisitedCusName")+"/"+jsonObject!!.getString("SendTime")
                }
                if(jsonObject!!.getString("Status").equals("5")){
                    holder.llwhtsup.visibility=View.VISIBLE
                    holder.tvwhtsappdate.text = jsonObject!!.getString("SiteVisitedCusName")+"/"+jsonObject!!.getString("SendTime")
                }

               // holder.tvagentnote.text = jsonObject!!.getString("RemarksByParty")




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
        internal var tvagentnote: TextView
        internal var llcall: LinearLayout
        internal var llsite: LinearLayout
        internal var llmsg: LinearLayout
        internal var llemail: LinearLayout
        internal var llwhtsup: LinearLayout
        internal var tvcalldate: TextView
        internal var tvsitevisitdate: TextView
        internal var tvmsgdate: TextView
        internal var tvemaildate: TextView
        internal var tvwhtsappdate: TextView
        internal var callStatus: TextView
        internal var sitevisitStatus: TextView
        internal var callduration: TextView
        internal var callAgentnote: TextView
        internal var callCustnote: TextView
        internal var callCustMentnDate: TextView
        internal var needSitevisite: TextView
        internal var sendAck: TextView
        internal var sendnotice: TextView
        internal var sitevisitedby: TextView
        internal var siteAgentnote: TextView
        internal var siteCustnote: TextView
        internal var siteNextActionDate: TextView
        internal var siteAmountcollected: TextView
        internal var siteLocation: TextView
        internal var siteLoc: TextView

        init {
            tvagentnote = v.findViewById<View>(R.id.tvagentnote) as TextView
            llcall = v.findViewById<View>(R.id.llcall) as LinearLayout
            llsite = v.findViewById<View>(R.id.llsite) as LinearLayout
            llmsg = v.findViewById<View>(R.id.llmsg) as LinearLayout
            llemail = v.findViewById<View>(R.id.llemail) as LinearLayout
            llwhtsup = v.findViewById<View>(R.id.llwhtsup) as LinearLayout
            tvcalldate = v.findViewById<View>(R.id.tvcalldate) as TextView
            tvsitevisitdate = v.findViewById<View>(R.id.tvsitevisitdate) as TextView
            tvmsgdate = v.findViewById<View>(R.id.tvmsgdate) as TextView
            tvemaildate = v.findViewById<View>(R.id.tvemaildate) as TextView
            tvwhtsappdate = v.findViewById<View>(R.id.tvwhtsappdate) as TextView
            callStatus = v.findViewById<View>(R.id.callStatus) as TextView
            sitevisitStatus = v.findViewById<View>(R.id.sitevisitStatus) as TextView
            callduration = v.findViewById<View>(R.id.callduration) as TextView
            callAgentnote = v.findViewById<View>(R.id.callAgentnote) as TextView
            callCustnote = v.findViewById<View>(R.id.callCustnote) as TextView
            callCustMentnDate = v.findViewById<View>(R.id.callCustMentnDate) as TextView
            needSitevisite = v.findViewById<View>(R.id.needSitevisite) as TextView
            sendAck = v.findViewById<View>(R.id.sendAck) as TextView
            sendnotice = v.findViewById<View>(R.id.sendnotice) as TextView
            sitevisitedby = v.findViewById<View>(R.id.sitevisitedby) as TextView
            siteAgentnote = v.findViewById<View>(R.id.siteAgentnote) as TextView
            siteCustnote = v.findViewById<View>(R.id.siteCustnote) as TextView
            siteNextActionDate = v.findViewById<View>(R.id.siteNextActionDate) as TextView
            siteAmountcollected = v.findViewById<View>(R.id.siteAmountcollected) as TextView
            siteLocation = v.findViewById<View>(R.id.siteLocation) as TextView
            siteLoc = v.findViewById<View>(R.id.siteLoc) as TextView

        }
    }




}
*/
