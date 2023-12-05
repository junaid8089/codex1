package com.perfect.scoreconnect.Adapter

import android.content.Context
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.perfect.scoreconnect.Model.ImageModel
import com.perfect.scoreconnect.R
import com.squareup.picasso.Picasso

class CourseRVAdapter     // creating a constructor class.
    (private val context: Context, private val courseModalArrayList: ArrayList<ImageModel>) :
    RecyclerView.Adapter<CourseRVAdapter.ViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // passing our layout file for displaying our card item
        return ViewHolder(
            LayoutInflater.from(context).inflate(R.layout.activity_imageitem, parent, false)
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        // setting data to our text views from our modal class.
        val courses = courseModalArrayList[position]
        holder.courseNameTV.text = courses.courseName
        holder.courseTracksTV.text = courses.getcourseTracks()
        holder.courseModesTV.text = courses.getcourseModes()
        Picasso.with(context).load(courses.courseImg).into(holder.courseIV)
    }

    override fun getItemCount(): Int {
        return courseModalArrayList.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // creating variables for our text views.
        val courseNameTV: TextView
        val courseTracksTV: TextView
        val courseModesTV: TextView
        val courseIV: ImageView

        init {
            // initializing our text views.
            courseIV = itemView.findViewById(R.id.idIVCourse)
            courseNameTV = itemView.findViewById(R.id.idTVCourseName)
            courseTracksTV = itemView.findViewById(R.id.idTVCourseDuration)
            courseModesTV = itemView.findViewById(R.id.idTVCourseDescription)
        }
    }
}