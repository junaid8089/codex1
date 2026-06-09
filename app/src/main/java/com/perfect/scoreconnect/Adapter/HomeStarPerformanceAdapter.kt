package com.perfect.scoreconnect.Adapter

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.perfect.scoreconnect.R
import de.hdodenhof.circleimageview.CircleImageView
import org.json.JSONArray
import java.io.ByteArrayOutputStream

class HomeStarPerformanceAdapter(
    private val context: Context,
    private val array: JSONArray
) : RecyclerView.Adapter<HomeStarPerformanceAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.adapter_home_star_performance, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val jsonObject = array.getJSONObject(position)
        val rank = position + 1

        holder.rank.text = rank.toString()
        holder.rank.setBackgroundResource(
            when (rank) {
                1 -> R.drawable.home_star_rank_gold
                2 -> R.drawable.home_star_rank_silver
                3 -> R.drawable.home_star_rank_bronze
                else -> R.drawable.home_star_rank_default
            }
        )
        holder.name.text = jsonObject.optString("PerformanceName")

        try {
            val decodedString = Base64.decode(jsonObject.optString("Image"), Base64.DEFAULT)
            val decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.size)
            val stream = ByteArrayOutputStream()
            decodedByte.compress(Bitmap.CompressFormat.PNG, 100, stream)
            Glide.with(context)
                .load(stream.toByteArray())
                .placeholder(R.drawable.person)
                .error(R.drawable.person)
                .into(holder.image)
        } catch (e: Exception) {
            holder.image.setImageResource(R.drawable.person)
        }
    }

    override fun getItemCount(): Int {
        return array.length()
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val rank: TextView = itemView.findViewById(R.id.tvHomeStarRank)
        val image: CircleImageView = itemView.findViewById(R.id.imgHomeStarPerformer)
        val name: TextView = itemView.findViewById(R.id.tvHomeStarName)
    }
}
