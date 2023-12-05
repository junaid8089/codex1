package com.perfect.scoreconnect.Activity

import android.os.Bundle
import androidx.core.widget.NestedScrollView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.VolleyError
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import com.perfect.scoreconnect.Adapter.CourseRVAdapter
import com.perfect.scoreconnect.Model.ImageModel
import com.perfect.scoreconnect.R
import org.json.JSONArray
import org.json.JSONException


class Imagelistload : AppCompatActivity() {
    var count = 0
    var url = "https://jsonkeeper.com/b/WO6S"
    private var courseArrayList: ArrayList<ImageModel>? = null
    private var courseRV: RecyclerView? = null
    private var courseRVAdapter: CourseRVAdapter? = null
    private var loadingPB: ProgressBar? = null
    private var nestedSV: NestedScrollView? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_imagelist)

        // initializing our variables.
        courseRV = findViewById(R.id.idRVCourses)
        loadingPB = findViewById(R.id.idPBLoading)
        nestedSV = findViewById(R.id.idNestedSV)

        // initializing our array list.
        courseArrayList = ArrayList()

        // calling a method to add data to our array list.
        // getData();

        // on below line we are setting layout manager to our recycler view.
        val manager = LinearLayoutManager(this)
        courseRV?.setLayoutManager(manager)
        // adding on scroll change listener method for our nested scroll view.
        nestedSV?.setOnScrollChangeListener(NestedScrollView.OnScrollChangeListener { v, scrollX, scrollY, oldScrollX, oldScrollY ->
            // on scroll change we are checking when users scroll as bottom.
            if (scrollY == v.getChildAt(0).measuredHeight - v.measuredHeight) {
                // in this method we are incrementing page number,
                // making progress bar visible and calling get data method.
                count++
                // on below line we are making our progress bar visible.
                loadingPB?.setVisibility(View.VISIBLE)
                if (count < 20) {
                    // on below line we are again calling
                    // a method to load data in our array list.
                    //  getData();
                }
            }
        })
    }

/*   private fun getData() {

       val queue = Volley.newRequestQueue(this@Imagelistload)
       // in this case the data we are getting is in the form
       // of array so we are making a json array request.
       // below is the line where we are making an json array
       // request and then extracting data from each json object.
       // in this case the data we are getting is in the form
       // of array so we are making a json array request.
       // below is the line where we are making an json array
       // request and then extracting data from each json object.
       val jsonArrayRequest = object : JsonArrayRequest(
           Request.Method.GET,
           url,
           null,
           Response.Listener { JSONArray ->


               fun onResponse(response: JSONArray) {
                   courseRV!!.visibility = View.VISIBLE
                   for (i in 0 until response.length()) {
                       // creating a new json object and
                       // getting each object from our json array.
                       try {
                           // we are getting each json object.
                           val responseObj = response.getJSONObject(i)

                           // now we get our response from API in json object format.
                           // in below line we are extracting a string with
                           // its key value from our json object.
                           // similarly we are extracting all the strings from our json object.
                           val courseName = responseObj.getString("courseName")
                           val courseTracks = responseObj.getString("courseTracks")
                           val courseMode = responseObj.getString("courseMode")
                           val courseImageURL = responseObj.getString("courseimg")
                           courseArrayList!!.add(
                               ImageModel(
                                   courseName,
                                   courseMode,
                                   courseTracks,
                                   courseImageURL
                               )
                           )

                           // on below line we are adding our array list to our adapter class.
                           courseRVAdapter = CourseRVAdapter(this@Imagelistload, courseArrayList!!)

                           // on below line we are setting
                           // adapter to our recycler view.
                           courseRV!!.adapter = courseRVAdapter
                       } catch (e: JSONException) {
                           e.printStackTrace()
                       }
                   }
               }
           },


           Response.ErrorListener() {
               fun onErrorResponse(error: VolleyError?) {
                   Toast.makeText(this@Imagelistload, "Fail to get the data..", Toast.LENGTH_SHORT)
                       .show()
               }
           })
       queue.add(jsonArrayRequest)


   }*/


}
