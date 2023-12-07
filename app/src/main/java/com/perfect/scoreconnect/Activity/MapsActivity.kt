package com.perfect.scoreconnect.Activity

import android.app.AlertDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.TextView

import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.perfect.scoreconnect.R
import kotlinx.android.synthetic.main.activity_maps.*

class MapsActivity : AppCompatActivity(), OnMapReadyCallback, View.OnClickListener  {

    private lateinit var mMap: GoogleMap
    internal var mCurrLocationMarker: Marker? = null
    var submodule: String? = null
    var fkaccount: String? = null
    var strImage: String? = null
    var cusname: String? = null
    var froms: String? = null
    var accountno: String? = null
    var ReqTypeMode: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(R.layout.activity_maps)
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
        setRegViews()
        if (getIntent().hasExtra("froms")) {
            froms = intent.getStringExtra("froms")
        }
        if (getIntent().hasExtra("SubModule")) {
            submodule = intent.getStringExtra("SubModule")
        }
        if (getIntent().hasExtra("FK_Account")) {
            fkaccount = intent.getStringExtra("FK_Account")
        }
        if (getIntent().hasExtra("ReqTypeMode")) {
            ReqTypeMode = intent.getStringExtra("ReqTypeMode")
        }
        if (getIntent().hasExtra("Custname")) {
            cusname = intent.getStringExtra("Custname")

        }

        if (getIntent().hasExtra("AccountNo")) {
            accountno = intent.getStringExtra("AccountNo")


        }





        tv_loc.text = "Latitude : " + intent.getStringExtra("lat") +"\nLongitude : " + intent.getStringExtra("long")

        Log.i("TAG", "MAPZ  " + submodule + "\n" + fkaccount + "  " + cusname+"\n"+accountno)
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

            if(lati!!.isEmpty()&& longi!!.isEmpty()){
                val builder = AlertDialog.Builder(this@MapsActivity)
                val inflater1 = this@MapsActivity.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
                val layout = inflater1.inflate(R.layout.location_notfound, null)
                val btn_Yes  = layout.findViewById<Button>(R.id.btn_Yes)
                val txtv_landmrkerr  = layout.findViewById<TextView>(R.id.txtv_landmrkerr)
                txtv_landmrkerr.text = "Location Is Not Mapped Against This Customer Do You Want To Map It?"
                val btn_No  = layout.findViewById<Button>(R.id.btn_No)
                builder.setView(layout)
                val alertDialog = builder.create()
                btn_Yes.setOnClickListener(object : View.OnClickListener{
                    override fun onClick(v: View?) {
                        alertDialog.dismiss()
                        var from ="1"
                        intent = Intent(applicationContext, SitevisitRemarkActivity::class.java)
                        intent.putExtra("froms","maps")
                        intent.putExtra("SubModule",submodule)
                        intent.putExtra("FK_Account",fkaccount )
                        intent.putExtra("AccountNo",accountno )
                        intent.putExtra("Custname",cusname)
                        intent.putExtra("ReqTypeMode", ReqTypeMode)



                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent)
                        finish()

                        /*  val i = Intent(this, LocationDetailsSurety::class.java)
                           this@LandmarkImageActivity.startActivity(i)*/
                    }})
                btn_No.setOnClickListener(object : View.OnClickListener{
                    override fun onClick(v: View?) {
                        alertDialog.dismiss()
                        /*  var from ="2"
                            val i = Intent(context, LocationDetailsSurety::class.java)
                            i.putExtra("cusid", jsonObject!!.getString("Sec_CustomerId"))
                            context.startActivity(i)*/

                    }})

                alertDialog.show()
             /*   val dialogBuilder = android.app.AlertDialog.Builder(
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
                pbutton.setTextColor(Color.RED)*/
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
