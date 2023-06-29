package com.perfect.scoreconnect.Adapter


import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.support.v7.widget.RecyclerView
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import com.bumptech.glide.Glide
import com.perfect.scoreconnect.Helper.HexagonMaskView
import com.perfect.scoreconnect.R
import de.hdodenhof.circleimageview.CircleImageView
import kotlinx.android.synthetic.main.activity_landmark_image.*
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.*


class LoanStarPerformerlistAdapter(internal var context: Context, internal var jsonArray: JSONArray) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    val TAG: String="LoanStarPerformerlistAdapter"
    internal var jsonObject: JSONObject? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val vh: RecyclerView.ViewHolder
        val v = LayoutInflater.from(parent.context).inflate(
            R.layout.starperformer_list, parent, false
        )
        vh = MainViewHolder(v)
        return vh
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            jsonObject = jsonArray.getJSONObject(position)
            if (holder is MainViewHolder) {

                holder.tvLoanid.text = "Point : "+jsonObject!!.getString("Point")
                holder.tvName.text = jsonObject!!.getString("PerformanceName")
                print("Image check"+jsonObject!!.getString("Image"))




                try {
                    val CusImage = jsonObject!!.getString("Image")
                    val secondString = Base64.decode(CusImage, Base64.DEFAULT)
                    ByteArrayToBitmap(secondString)
                    val decodedsecondByte = BitmapFactory.decodeByteArray(secondString,0, secondString.size)
                    val secondStream = ByteArrayOutputStream()
                    decodedsecondByte.compress(Bitmap.CompressFormat.PNG, 100, secondStream)
                    Glide.with(context).load(secondStream.toByteArray())
                        .placeholder(R.drawable.person).error(R.drawable.person)
                        .into(holder.profile_image)
                }
                catch (e: Exception) {
                    e.printStackTrace()
                }
                val point = jsonObject!!.getInt("Point")
                if(point==1){
                    holder.imgStar1.setImageDrawable(context.resources.getDrawable(R.drawable.ic_baseline_star_24))
                }
                else if(point==2){
                    holder.imgStar1.setImageDrawable(context.resources.getDrawable(R.drawable.ic_baseline_star_24))
                    holder.imgStar2.setImageDrawable(context.resources.getDrawable(R.drawable.ic_baseline_star_24))
                }
                else if(point==3){
                    holder.imgStar1.setImageDrawable(context.resources.getDrawable(R.drawable.ic_baseline_star_24))
                    holder.imgStar2.setImageDrawable(context.resources.getDrawable(R.drawable.ic_baseline_star_24))
                    holder.imgStar3.setImageDrawable(context.resources.getDrawable(R.drawable.ic_baseline_star_24))

                }
                else if(point==4){
                    holder.imgStar1.setImageDrawable(context.resources.getDrawable(R.drawable.ic_baseline_star_24))
                    holder.imgStar2.setImageDrawable(context.resources.getDrawable(R.drawable.ic_baseline_star_24))
                    holder.imgStar3.setImageDrawable(context.resources.getDrawable(R.drawable.ic_baseline_star_24))
                    holder.imgStar4.setImageDrawable(context.resources.getDrawable(R.drawable.ic_baseline_star_24))

                }
                else if(point==5){
                    holder.imgStar1.setImageDrawable(context.resources.getDrawable(R.drawable.ic_baseline_star_24))
                    holder.imgStar2.setImageDrawable(context.resources.getDrawable(R.drawable.ic_baseline_star_24))
                    holder.imgStar3.setImageDrawable(context.resources.getDrawable(R.drawable.ic_baseline_star_24))
                    holder.imgStar4.setImageDrawable(context.resources.getDrawable(R.drawable.ic_baseline_star_24))
                    holder.imgStar5.setImageDrawable(context.resources.getDrawable(R.drawable.ic_baseline_star_24))
                }
                else{
                    holder.imgStar1.setImageDrawable(context.resources.getDrawable(R.drawable.ic_baseline_star_golden_boder))
                    holder.imgStar2.setImageDrawable(context.resources.getDrawable(R.drawable.ic_baseline_star_golden_boder))
                    holder.imgStar3.setImageDrawable(context.resources.getDrawable(R.drawable.ic_baseline_star_golden_boder))
                    holder.imgStar4.setImageDrawable(context.resources.getDrawable(R.drawable.ic_baseline_star_golden_boder))
                    holder.imgStar5.setImageDrawable(context.resources.getDrawable(R.drawable.ic_baseline_star_golden_boder))
                }

                holder.lnLayout.setOnClickListener(View.OnClickListener {

                   // Toast.makeText(context,"Selecy  "+position,Toast.LENGTH_LONG).show()
                    DetailsPerfomer(
                        jsonArray.getJSONObject(position)!!.getString("PerformanceName"),
                        jsonArray.getJSONObject(position)!!.getString("Image"),
                        jsonArray.getJSONObject(position)!!.getString("Point").toInt(),
                        jsonArray.getJSONObject(position)!!.getString("Address"),
                        jsonArray.getJSONObject(position)!!.getString("Branch"),
                        jsonArray.getJSONObject(position)!!.getString("Designation"),
                        jsonArray.getJSONObject(position)!!.getString("PreviousMonthPoint").toInt())
                })

            }
        } catch (e: JSONException) {
            e.printStackTrace()
        }

    }

    private fun ByteArrayToBitmap(secondString: ByteArray):Bitmap {

        val arrayInputStream = ByteArrayInputStream(secondString)
        return BitmapFactory.decodeStream(arrayInputStream)



    }

    private fun DetailsPerfomer(
        name: String,
        Image: String,
        Point: Int,
        Address: String,
        Branch: String,
        Designation: String,
        PreviousMonthPoint: Int
    ) {

//        ID_OdMonPerformance: String, FK_OdMonUsers: String, Point: String,
//        PerformanceName: String, Image: String
       // Log.e(TAG  ,"ADAPTER   "+name +"  "+ Point)
        try {

            val builder = AlertDialog.Builder(context)
            val inflater1 = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.performer_detail_pop, null)

            val tv_performer_name = layout .findViewById(R.id.tv_performer_name) as TextView
            val tv_performer_img = layout .findViewById(R.id.tv_performer_img) as ImageView
            val tv_performer_branch = layout .findViewById(R.id.tv_performer_branch) as TextView
            val tv_performer_desig = layout .findViewById(R.id.tv_performer_desig) as TextView
            val tv_performer_address = layout .findViewById(R.id.tv_performer_address) as TextView
            val imgPerformerpop = layout .findViewById(R.id.imgPerformerpop) as HexagonMaskView
            val imgStar1 = layout .findViewById(R.id.imgStar1) as ImageView
            val imgStar2 = layout .findViewById(R.id.imgStar2) as ImageView
            val imgStar3 = layout .findViewById(R.id.imgStar3) as ImageView
            val imgStar4 = layout .findViewById(R.id.imgStar4) as ImageView
            val imgStar5 = layout .findViewById(R.id.imgStar5) as ImageView
            val tv_performer_close = layout .findViewById(R.id.tv_performer_close) as Button

            val imgStarPrev1 = layout .findViewById(R.id.imgStarPrev1) as ImageView
            val imgStarPrev2 = layout .findViewById(R.id.imgStarPrev2) as ImageView
            val imgStarPrev3 = layout .findViewById(R.id.imgStarPrev3) as ImageView
            val imgStarPrev4 = layout .findViewById(R.id.imgStarPrev4) as ImageView
            val imgStarPrev5 = layout .findViewById(R.id.imgStarPrev5) as ImageView

            val profile_image = layout .findViewById(R.id.profile_image) as CircleImageView

            builder.setView(layout)
            val alertDialog = builder.create()

            tv_performer_name.setText(""+name)
            tv_performer_branch.setText(""+Branch)
            tv_performer_desig.setText(""+Designation)
            tv_performer_address.setText(""+Address)

            val fourthString = Base64.decode(Image, Base64.DEFAULT)
            val decodeFourthdByte =
                BitmapFactory.decodeByteArray(fourthString, 0, fourthString.size)
            val fourthStream =
                ByteArrayOutputStream()
            decodeFourthdByte.compress(Bitmap.CompressFormat.PNG, 100, fourthStream)
            Glide.with(context)
                .load(fourthStream.toByteArray())
                .placeholder(R.drawable.person)
                .error(R.drawable.person)
                .into(profile_image)

            if (Point==1){
                Log.e("HomeActivity  ","ADAPTER  Point1 "  + Point)
                imgStar1.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )

            }else if (Point==2){
                Log.e("HomeActivity  ","ADAPTER  Point2 "  + Point)
                imgStar1.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStar2.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )

            }
            else if (Point==3){
                Log.e("HomeActivity  ","ADAPTER  Point3 "  + Point)
                imgStar1.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStar2.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStar3.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )

            }
            else if (Point==4){
                Log.e("HomeActivity  ","ADAPTER  Point4 "  + Point)
                imgStar1.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStar2.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStar3.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStar4.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
            }
            else if (Point==5){
                Log.e("HomeActivity  ","ADAPTER  Point5 "  + Point)
                Log.e("HomeActivity  ","ADAPTER  Point4 "  + Point)
                imgStar1.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStar2.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStar3.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStar4.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStar5.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
            }else{
                imgStar1.setImageDrawable(context.resources.getDrawable(R.drawable.ic_baseline_star_golden_boder))
                imgStar2.setImageDrawable(context.resources.getDrawable(R.drawable.ic_baseline_star_golden_boder))
                imgStar3.setImageDrawable(context.resources.getDrawable(R.drawable.ic_baseline_star_golden_boder))
                imgStar4.setImageDrawable(context.resources.getDrawable(R.drawable.ic_baseline_star_golden_boder))
                imgStar5.setImageDrawable(context.resources.getDrawable(R.drawable.ic_baseline_star_golden_boder))
            }

            tv_performer_close.setOnClickListener(View.OnClickListener {
                alertDialog.dismiss()
            })

            if (PreviousMonthPoint==1){
                Log.e("HomeActivity  ","ADAPTER  Point1 "  + Point)
                imgStarPrev1.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )

            }else if (PreviousMonthPoint==2){
                Log.e("HomeActivity  ","ADAPTER  Point2 "  + Point)
                imgStarPrev1.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStarPrev2.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )

            }
            else if (PreviousMonthPoint==3){
                Log.e("HomeActivity  ","ADAPTER  Point3 "  + Point)
                imgStarPrev1.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStarPrev2.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStarPrev3.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )

            }
            else if (PreviousMonthPoint==4){
                Log.e("HomeActivity  ","ADAPTER  Point4 "  + Point)
                imgStarPrev1.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStarPrev2.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStarPrev3.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStarPrev4.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
            }
            else if (PreviousMonthPoint==5){
                Log.e("HomeActivity  ","ADAPTER  Point5 "  + Point)
                Log.e("HomeActivity  ","ADAPTER  Point4 "  + Point)
                imgStarPrev1.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStarPrev2.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStarPrev3.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStarPrev4.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStarPrev5.setImageDrawable(
                    context.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
            }

            alertDialog.show()

        }catch (e: Exception) {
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

    inner class MainViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        internal var tvLoanid: TextView
        internal var tvName: TextView
        internal var imgStar1: ImageView
        internal var imgStar2: ImageView
        internal var imgStar3: ImageView
        internal var imgStar4: ImageView
        internal var imgStar5: ImageView
        internal var lnLayout: LinearLayout

        internal var profile_image: CircleImageView



        init {
            tvLoanid = v.findViewById<View>(R.id.tvLoanid) as TextView
            tvName = v.findViewById<View>(R.id.tvName) as TextView
            imgStar1 = v.findViewById<View>(R.id.imgStar1) as ImageView
            imgStar2 = v.findViewById<View>(R.id.imgStar2) as ImageView
            imgStar3 = v.findViewById<View>(R.id.imgStar3) as ImageView
            imgStar4 = v.findViewById<View>(R.id.imgStar4) as ImageView
            imgStar5 = v.findViewById<View>(R.id.imgStar5) as ImageView

            lnLayout = v.findViewById<View>(R.id.lnLayout) as LinearLayout
            profile_image = v.findViewById<View>(R.id.profile_image) as CircleImageView
        }
    }

    /*Add comma to a amount string ex: 10024 converted to 10,024*/
    fun commSeperator(originalString: String?): String {
        var originalString = originalString
        if (originalString == null || originalString.isEmpty())
            return ""
        val longval: Long?
        if (originalString.contains(",")) {
            originalString = originalString.replace(",".toRegex(), "")
        }
        longval = java.lang.Long.parseLong(originalString)

        val formatter = NumberFormat.getInstance(Locale.US) as DecimalFormat
        formatter.applyPattern("#,##,##,##,###")
        return formatter.format(longval)
    }


}
