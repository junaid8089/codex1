package com.perfect.scoreconnect.Activity
import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.zxing.BarcodeFormat
import com.google.zxing.ResultPoint
import com.journeyapps.barcodescanner.BarcodeCallback
import com.journeyapps.barcodescanner.BarcodeResult
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import com.journeyapps.barcodescanner.DefaultDecoderFactory
import com.perfect.scoreconnect.R

class QRScannerActivity : AppCompatActivity() {

    private lateinit var barcodeView: DecoratedBarcodeView
    private lateinit var flashButton: ImageButton
    private lateinit var closeButton: ImageButton
    private lateinit var instructionText: TextView
    private var isFlashOn = false

    companion object {
        private const val CAMERA_PERMISSION_REQUEST_CODE = 100
        const val EXTRA_SCAN_RESULT = "SCAN_RESULT"
        const val EXTRA_SCAN_FORMAT = "SCAN_FORMAT"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dialog_qr_result)

        window.statusBarColor = ContextCompat.getColor(this, android.R.color.black)
        window.decorView.systemUiVisibility = 0

        initViews()
        setupScanner()
        setupButtons()
        checkCameraPermission()
    }

    private fun initViews() {
        barcodeView = findViewById(R.id.barcode_scanner)
        flashButton = findViewById(R.id.flash_button)
        closeButton = findViewById(R.id.close_button)
        instructionText = findViewById(R.id.instruction_text)
    }

    private fun setupScanner() {
        val formats = listOf(
            BarcodeFormat.QR_CODE,
            BarcodeFormat.CODE_128,
            BarcodeFormat.CODE_39,
            BarcodeFormat.EAN_13
        )
        barcodeView.barcodeView.decoderFactory = DefaultDecoderFactory(formats)
        barcodeView.initializeFromIntent(intent)

        barcodeView.decodeContinuous(object : BarcodeCallback {
            override fun barcodeResult(result: BarcodeResult?) {
                result?.let {
                    handleScanResult(it)
                }
            }

            override fun possibleResultPoints(resultPoints: List<ResultPoint>?) {}
        })
    }

    private fun setupButtons() {
        flashButton.setOnClickListener {
            toggleFlash()
        }

        closeButton.setOnClickListener {
            setResult(Activity.RESULT_CANCELED)
            finish()
        }
    }

    private fun toggleFlash() {
        if (isFlashOn) {
            barcodeView.setTorchOff()
            flashButton.setImageResource(R.drawable.light_off)
            isFlashOn = false
        } else {
            barcodeView.setTorchOn()
            flashButton.setImageResource(R.drawable.light_on)
            isFlashOn = true
        }
    }

    private fun handleScanResult(result: BarcodeResult) {
        barcodeView.pause()

        val intent = Intent().apply {
            putExtra(EXTRA_SCAN_RESULT, result.text)
            putExtra(EXTRA_SCAN_FORMAT, result.barcodeFormat.name)
        }

        setResult(Activity.RESULT_OK, intent)
        finish()
    }

    private fun checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED) {
            barcodeView.resume()
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                CAMERA_PERMISSION_REQUEST_CODE
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                barcodeView.resume()
            } else {
                Toast.makeText(this, "Camera permission required", Toast.LENGTH_SHORT).show()
                setResult(Activity.RESULT_CANCELED)
                finish()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        barcodeView.resume()
    }

    override fun onPause() {
        super.onPause()
        barcodeView.pause()
    }
}