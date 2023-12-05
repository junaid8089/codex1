package com.perfect.scoreconnect.Adapter

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.recyclerview.widget.RecyclerView
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import com.bumptech.glide.Glide
import com.perfect.scoreconnect.Helper.HexagonMaskView
import com.perfect.scoreconnect.Helper.RcyPerformClick
import com.perfect.scoreconnect.R
import de.hdodenhof.circleimageview.CircleImageView
import org.json.JSONArray
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class BannerAdapter(var mContext: Context, private val array: JSONArray,var onClicker: RcyPerformClick) :
    RecyclerView.Adapter<BannerAdapter.ViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.customlayout, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        try {
            val jsonObject = array.getJSONObject(position)
            val value = jsonObject.getString("id").toInt()
         //   Log.e("HomeActivity  ","ADAPTER  VALUE "+jsonObject+"\n"+value +"  "+ array.getJSONObject(position).getString("Image"))
            when (value) {
                1 -> {
                    holder.txtName.text = jsonObject.getString("PerformanceName")
                    holder.imgBanner.setImageResource(R.drawable.banner_first)
                    holder.imgStar1.setImageDrawable(
                        mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                    )
                  /*  val decodedString = Base64.decode(
                        jsonObject.getString("Image"),
                        Base64.DEFAULT
                    )
                    val decodedByte =
                        BitmapFactory.decodeByteArray(decodedString, 0, decodedString.size)
                    val stream = ByteArrayOutputStream()
                    decodedByte.compress(Bitmap.CompressFormat.PNG, 100, stream)*/


                    val secondString = Base64.decode(  array.getJSONObject(position).getString("Image"), Base64.DEFAULT)
                    //ByteArrayToBitmap(secondString)
                    val decodedByte = BitmapFactory.decodeByteArray(secondString,0, secondString.size)
                    val secondStream = ByteArrayOutputStream()
                    decodedByte.compress(Bitmap.CompressFormat.PNG, 100, secondStream)
                   // val imgBytes: ByteArray = secondStream.toByteArray()


                  //  val bmp = BitmapFactory.decodeByteArray(imgBytes, 0, imgBytes.size)
                  //  Log.e("TAG","aa  "+bmp)

                    Glide.with(mContext)
                        .load(secondStream.toByteArray())
                        .placeholder(R.drawable.person)
                        .error(R.drawable.person)
                        .into(holder.circle_image)

                   /* Glide.with(mContext)
                        .load(stream.toByteArray())
                        .placeholder(R.drawable.person)
                        .error(R.drawable.person)
                        .into(holder.circle_image)*/
                }
                2 -> {
                    holder.txtName.text = jsonObject.getString("PerformanceName")
                    holder.imgBanner.setImageResource(R.drawable.banner_second)
                    holder.imgStar1.setImageDrawable(
                        mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                    )
                    holder.imgStar2.setImageDrawable(
                        mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                    )
                 /*   val secondString = Base64.decode(
                        jsonObject.getString("Image"),
                        Base64.DEFAULT
                    )
                    val decodedsecondByte =
                        BitmapFactory.decodeByteArray(secondString, 0, secondString.size)
                    val secondStream =
                        ByteArrayOutputStream()
                    decodedsecondByte.compress(Bitmap.CompressFormat.PNG, 100, secondStream)
                    Glide.with(mContext)
                        .load(secondStream.toByteArray())
                        .placeholder(R.drawable.person)
                        .error(R.drawable.person)
                        .into(holder.circle_image)
*/

                    val secondString = Base64.decode( array.getJSONObject(position).getString("Image"), Base64.DEFAULT)
                   // ByteArrayToBitmap(secondString)
                    val decodedsecondByte = BitmapFactory.decodeByteArray(secondString,0, secondString.size)
                    val secondStream = ByteArrayOutputStream()
                    decodedsecondByte.compress(Bitmap.CompressFormat.PNG, 100, secondStream)
                 //   val imgBytes: ByteArray = secondStream.toByteArray()


                        //   val bmp = BitmapFactory.decodeByteArray(imgBytes, 0, imgBytes.size)


                    Glide.with(mContext)
                        .load(secondStream)
                        .placeholder(R.drawable.person)
                        .error(R.drawable.person)
                        .into(holder.circle_image)


                }
                3 -> {

                    Log.e("ADAPTER  ","3 Image"+ array.getJSONObject(position).getString("Image"))

                    holder.txtName.text = jsonObject.getString("PerformanceName")
                    holder.imgBanner.setImageResource(R.drawable.banner_third)
                    holder.imgStar1.setImageDrawable(
                        mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                    )
                    holder.imgStar2.setImageDrawable(
                        mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                    )
                    holder.imgStar3.setImageDrawable(
                        mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                    )
                  /*  val thirdString = Base64.decode(
                        jsonObject.getString("Image"),
                        Base64.DEFAULT
                    )*/

                  /*  val decodedString = Base64.decode(thirdString, Base64.DEFAULT)
                    ByteArrayToBitmap(decodedString)
                    val decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.size)
                    val stream = ByteArrayOutputStream()
                    decodedByte.compress(Bitmap.CompressFormat.PNG, 100, stream)*/

                  /*  val decodeThirddByte =
                        BitmapFactory.decodeByteArray(thirdString, 0, thirdString.size)
                    val thirdStream = ByteArrayOutputStream()
                    decodeThirddByte.compress(Bitmap.CompressFormat.PNG, 100, thirdStream)
                    Glide.with(mContext)
                        .load(thirdStream.toByteArray())
                        .placeholder(R.drawable.person)
                        .error(R.drawable.person)
                        .into(holder.circle_image)*/

/*
                    Glide.with(mContext)
                        .load(stream.toByteArray())
                        .placeholder(R.drawable.person)
                        .error(R.drawable.person)
                        .into(holder.circle_image)*/


                    val decodedString = Base64.decode( array.getJSONObject(position).getString("Image"), Base64.DEFAULT)
                  //  ByteArrayToBitmap(decodedString)
                    val decodeThirddByte = BitmapFactory.decodeByteArray(decodedString,0, decodedString.size)
                    val secondStream = ByteArrayOutputStream()
                    decodeThirddByte.compress(Bitmap.CompressFormat.PNG, 100, secondStream)
               /*     val imgBytes: ByteArray = secondStream.toByteArray()


                    val bmp = BitmapFactory.decodeByteArray(imgBytes, 0, imgBytes.size)
*/

                    Glide.with(mContext)
                        .load(secondStream.toByteArray())
                        .placeholder(R.drawable.person)
                        .error(R.drawable.person)
                        .into(holder.circle_image)
                }
                4 -> {
                    holder.txtName.text = jsonObject.getString("PerformanceName")
                    holder.imgBanner.setImageResource(R.drawable.banner_fourth)
                    holder.imgStar1.setImageDrawable(
                        mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                    )
                    holder.imgStar2.setImageDrawable(
                        mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                    )
                    holder.imgStar3.setImageDrawable(
                        mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                    )
                    holder.imgStar4.setImageDrawable(
                        mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                    )
                 /*   val fourthString = Base64.decode(
                        array.getJSONObject(position).getString("PerformanceName"),
                        Base64.DEFAULT
                    )*/
                  /*  val decodeFourthdByte =
                        BitmapFactory.decodeByteArray(fourthString, 0, fourthString.size)
                    val fourthStream =
                        ByteArrayOutputStream()
                    decodeFourthdByte.compress(Bitmap.CompressFormat.PNG, 100, fourthStream)
                    Glide.with(mContext)
                        .load(fourthStream.toByteArray())
                        .placeholder(R.drawable.person)
                        .error(R.drawable.person)
                        .into(holder.circle_image)*/


                    val fourthString = Base64.decode( array.getJSONObject(position).getString("Image"), Base64.DEFAULT)
                    //ByteArrayToBitmap(fourthString)
                    val decodeFourthdByte = BitmapFactory.decodeByteArray(fourthString,0, fourthString.size)
                    val secondStream = ByteArrayOutputStream()
                    decodeFourthdByte.compress(Bitmap.CompressFormat.PNG, 100, secondStream)
                    val imgBytes: ByteArray = secondStream.toByteArray()


                    val bmp = BitmapFactory.decodeByteArray(imgBytes, 0, imgBytes.size)


                    Glide.with(mContext)
                        .load(bmp)
                        .placeholder(R.drawable.person)
                        .error(R.drawable.person)
                        .into(holder.circle_image)
                }
                5 ->{
                    holder.txtName.text = jsonObject.getString("PerformanceName")
                    holder.imgBanner.setImageResource(R.drawable.banner_fifth)
                    holder.imgStar1.setImageDrawable(
                        mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                    )
                    holder.imgStar2.setImageDrawable(
                        mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                    )
                    holder.imgStar3.setImageDrawable(
                        mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                    )
                    holder.imgStar4.setImageDrawable(
                        mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                    )
                    holder.imgStar5.setImageDrawable(
                        mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                    )
                 /*   val fourthString = Base64.decode(
                        jsonObject.getString("Image"),
                        Base64.DEFAULT
                    )
                    val decodeFourthdByte =
                        BitmapFactory.decodeByteArray(fourthString, 0, fourthString.size)
                    val fourthStream =
                        ByteArrayOutputStream()
                    decodeFourthdByte.compress(Bitmap.CompressFormat.PNG, 100, fourthStream)
                    Glide.with(mContext)
                        .load(fourthStream.toByteArray())
                        .placeholder(R.drawable.person)
                        .error(R.drawable.person)
                        .into(holder.circle_image)*/

                    val fifthString = Base64.decode( array.getJSONObject(position).getString("Image"), Base64.DEFAULT)
                    //ByteArrayToBitmap(fifthString)
                    val decodefifthdByte = BitmapFactory.decodeByteArray(fifthString,0, fifthString.size)
                    val secondStream = ByteArrayOutputStream()
                    decodefifthdByte.compress(Bitmap.CompressFormat.PNG, 100, secondStream)
                   // val imgBytes: ByteArray = secondStream.toByteArray()


                  //  val bmp = BitmapFactory.decodeByteArray(imgBytes, 0, imgBytes.size)


                    Glide.with(mContext)
                        .load(secondStream.toByteArray())
                        .placeholder(R.drawable.person)
                        .error(R.drawable.person)
                        .into(holder.circle_image)
                }
                else -> {
                }
            }
            holder.rltMainLayout.setOnClickListener {
                onClicker.onClick()
//
                Log.e("HomeActivity  ","ADAPTER   "+position +"  "+ array.getJSONObject(position).getString("PerformanceName"))
//                val i = Intent(mContext, PerformanceDetialActivity::class.java)
//                i.putExtra("ID_OdMonPerformance",array.getJSONObject(position).getString("ID_OdMonPerformance") )
//                i.putExtra("FK_OdMonUsers",array.getJSONObject(position).getString("FK_OdMonUsers"))
//                i.putExtra("Point",array.getJSONObject(position).getString("Point"))
//                i.putExtra("PerformanceName",array.getJSONObject(position).getString("PerformanceName"))
//                i.putExtra("Image",array.getJSONObject(position).getString("Image"))
//                mContext.startActivity(i)
                DetailsPerfomer(array.getJSONObject(position).getString("PerformanceName"),
                    array.getJSONObject(position).getString("Image"),
                    array.getJSONObject(position).getString("id").toInt(),
                    array.getJSONObject(position).getString("Address"),
                    array.getJSONObject(position).getString("Branch"),
                    array.getJSONObject(position).getString("Designation"),
                    array.getJSONObject(position).getString("PreviousMonthPoint").toInt())

//                val jsonObject = array.getJSONObject(position)
//                val value = jsonObject.getString("id").toInt()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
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
        Log.e("HomeActivity  ","ADAPTER   "+name +"  "+ Point)
        try {

            val builder = AlertDialog.Builder(mContext)
            val inflater1 = mContext.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val layout = inflater1.inflate(R.layout.performer_detail_pop, null)

            val tv_performer_name = layout .findViewById(R.id.tv_performer_name) as TextView
            val tv_performer_branch = layout .findViewById(R.id.tv_performer_branch) as TextView
            val tv_performer_desig = layout .findViewById(R.id.tv_performer_desig) as TextView
            val tv_performer_address = layout .findViewById(R.id.tv_performer_address) as TextView
            val tv_performer_img = layout .findViewById(R.id.tv_performer_img) as ImageView
            val imgPerformerpop = layout .findViewById(R.id.imgPerformerpop) as HexagonMaskView
            val imgStar1 = layout .findViewById(R.id.imgStar1) as ImageView
            val imgStar2 = layout .findViewById(R.id.imgStar2) as ImageView
            val imgStar3 = layout .findViewById(R.id.imgStar3) as ImageView
            val imgStar4 = layout .findViewById(R.id.imgStar4) as ImageView
            val imgStar5 = layout .findViewById(R.id.imgStar5) as ImageView
            val tv_performer_close = layout .findViewById(R.id.tv_performer_close) as Button
            val profile_image = layout .findViewById(R.id.profile_image) as CircleImageView

            val imgStarPrev1 = layout .findViewById(R.id.imgStarPrev1) as ImageView
            val imgStarPrev2 = layout .findViewById(R.id.imgStarPrev2) as ImageView
            val imgStarPrev3 = layout .findViewById(R.id.imgStarPrev3) as ImageView
            val imgStarPrev4 = layout .findViewById(R.id.imgStarPrev4) as ImageView
            val imgStarPrev5 = layout .findViewById(R.id.imgStarPrev5) as ImageView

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
            Glide.with(mContext)
                .load(fourthStream.toByteArray())
                .placeholder(R.drawable.person)
                .error(R.drawable.person)
                .into(profile_image)

            if (Point==1){
                Log.e("HomeActivity  ","ADAPTER  Point1 "  + Point)
                imgStar1.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )

            }else if (Point==2){
                Log.e("HomeActivity  ","ADAPTER  Point2 "  + Point)
                imgStar1.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStar2.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )

            }
            else if (Point==3){
                Log.e("HomeActivity  ","ADAPTER  Point3 "  + Point)
                imgStar1.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStar2.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStar3.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )

            }
            else if (Point==4){
                Log.e("HomeActivity  ","ADAPTER  Point4 "  + Point)
                imgStar1.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStar2.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStar3.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStar4.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
            }
            else if (Point==5){
                Log.e("HomeActivity  ","ADAPTER  Point5 "  + Point)
                Log.e("HomeActivity  ","ADAPTER  Point4 "  + Point)
                imgStar1.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStar2.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStar3.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStar4.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStar5.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
            }

            tv_performer_close.setOnClickListener(View.OnClickListener {
                alertDialog.dismiss()
            })

            if (PreviousMonthPoint==1){
                Log.e("HomeActivity  ","ADAPTER  Point1 "  + Point)
                imgStarPrev1.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )

            }else if (PreviousMonthPoint==2){
                Log.e("HomeActivity  ","ADAPTER  Point2 "  + Point)
                imgStarPrev1.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStarPrev2.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )

            }
            else if (PreviousMonthPoint==3){
                Log.e("HomeActivity  ","ADAPTER  Point3 "  + Point)
                imgStarPrev1.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStarPrev2.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStarPrev3.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )

            }
            else if (PreviousMonthPoint==4){
                Log.e("HomeActivity  ","ADAPTER  Point4 "  + Point)
                imgStarPrev1.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStarPrev2.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStarPrev3.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStarPrev4.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
            }
            else if (PreviousMonthPoint==5){
                Log.e("HomeActivity  ","ADAPTER  Point5 "  + Point)
                Log.e("HomeActivity  ","ADAPTER  Point4 "  + Point)
                imgStarPrev1.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStarPrev2.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStarPrev3.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStarPrev4.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
                imgStarPrev5.setImageDrawable(
                    mContext.resources.getDrawable(R.drawable.ic_baseline_star_24)
                )
            }


            alertDialog.show()

        }catch (e: Exception) {
            e.printStackTrace()
        }

    }

    override fun getItemCount(): Int {
        return array.length()
    }

    inner class ViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        var imgStar1: ImageView
        var imgStar2: ImageView
        var imgStar3: ImageView
        var imgStar4: ImageView
        var imgStar5: ImageView
        var imgBanner: ImageView
        var mStarImage: HexagonMaskView
        var lnrStars: LinearLayout
        var rltMainLayout: RelativeLayout
        var txtName: TextView
        var circle_image: CircleImageView

        init {
            imgStar1 = itemView.findViewById(R.id.imgStar1)
            imgStar2 = itemView.findViewById(R.id.imgStar2)
            imgStar3 = itemView.findViewById(R.id.imgStar3)
            imgStar4 = itemView.findViewById(R.id.imgStar4)
            imgStar5 = itemView.findViewById(R.id.imgStar5)
            imgBanner = itemView.findViewById(R.id.imgBanner)
            mStarImage = itemView.findViewById(R.id.imgPerformer)
            txtName = itemView.findViewById(R.id.txtStrName1)
            lnrStars = itemView.findViewById(R.id.lnrStr1)
            rltMainLayout = itemView.findViewById(R.id.rltyMain)
            circle_image = itemView.findViewById(R.id.circle_image)
        }
    }
   /* fun ByteArrayToBitmap(byteArray: ByteArray): Bitmap {
        val arrayInputStream = ByteArrayInputStream(byteArray)
        return BitmapFactory.decodeStream(arrayInputStream)
    }*/

}