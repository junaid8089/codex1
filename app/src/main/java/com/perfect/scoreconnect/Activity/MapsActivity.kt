package com.perfect.scoreconnect.Activity

import android.content.DialogInterface
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_maps.imHome
import kotlinx.android.synthetic.main.activity_maps.imback
import kotlinx.android.synthetic.main.activity_maps.tv_loc

class MapsActivity : AppCompatActivity(), OnMapReadyCallback, View.OnClickListener  {

    private lateinit var mMap: GoogleMap
    internal var mCurrLocationMarker: Marker? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_maps)
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
        setRegViews()
        tv_loc.text = "Latitude : " + intent.getStringExtra("lat") +"\nLongitude : " + intent.getStringExtra("long")
    }

    /**
     * Manipulates the map once available.
     * This callback is triggered when the map is ready to be used.
     * This is where we can add markers or lines, add listeners or move the camera. In this case,
     * we just add a marker near Sydney, Australia.
     * If Google Play services is not installed on the device, the user will be prompted to install
     * it inside the SupportMapFragment. This method will only be triggered once the user has
     * installed Google Play services and returned to the app.
     */
    override fun onMapReady(googleMap: GoogleMap) {
        try {
            val lati=intent.getStringExtra("lat")
            val longi=intent.getStringExtra("long")

            if(lati!!.isEmpty()&&longi!!.isEmpty()){
                val dialogBuilder = android.app.AlertDialog.Builder(
                    this@MapsActivity,
                    R.style.MyDialogTheme
                )
                dialogBuilder.setMessage("No data found.")
                    .setCancelable(false)
                    .setPositiveButton(
                        "OK",
                        DialogInterface.OnClickListener { dialog, id ->
                           dialog.dismiss()
                            finish()
                        })
                val alert = dialogBuilder.create()
                alert.show()
                val pbutton =
                    alert.getButton(DialogInterface.BUTTON_POSITIVE)
                pbutton.setTextColor(Color.RED)
            }else {
                var lat = lati.toString()
                var long = longi.toString()
                mMap = googleMap
                val latLng = LatLng(lat.toDouble(), longi!!.toDouble())
                val markerOptions = MarkerOptions()
                markerOptions.position(latLng)
                markerOptions.title("Current Location")
                markerOptions.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE))
                mCurrLocationMarker = mMap!!.addMarker(markerOptions)

                mMap!!.moveCamera(CameraUpdateFactory.newLatLng(latLng))
                mMap!!.animateCamera(CameraUpdateFactory.zoomTo(11f))
            }
        }catch (e:Exception){
            e.printStackTrace()
        }

    }

    private fun setRegViews() {
        imback.setOnClickListener(this)
        imHome.setOnClickListener(this)
    }
    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.imback -> {
                super.onBackPressed()
            }

            R.id.imHome->{
                intent = Intent(applicationContext, HomeActivity::class.java)
                startActivity(intent)
            }
        }
    }
}
