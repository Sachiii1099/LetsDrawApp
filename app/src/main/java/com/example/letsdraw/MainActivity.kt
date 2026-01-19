package com.example.letsdraw


import android.app.AlertDialog
import android.app.Dialog
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.registerForActivityResult
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import yuku.ambilwarna.AmbilWarnaDialog
import android.Manifest
import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Environment
import android.provider.MediaStore
import android.widget.ImageView
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.util.*

class MainActivity : AppCompatActivity(), View.OnClickListener {

    private lateinit var drawingView: DrawingView
    private lateinit var brushButton: ImageButton
    private lateinit var purpleButton: ImageButton
    private lateinit var greenButton: ImageButton
    private lateinit var redButton: ImageButton
    private lateinit var orangeButton: ImageButton
    private lateinit var blueButton: ImageButton
    private lateinit var blackButton: ImageButton
    private lateinit var whiteButton: ImageButton
    private lateinit var undoButton: ImageButton
    private lateinit var colorPickerButton: ImageButton
    private lateinit var galleryButton: ImageButton
    private lateinit var saveButton: ImageButton
    private val openGalleryLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()){
            result ->
            findViewById<ImageView>(R.id.gallery_image).setImageURI(result.data?.data)
        }


    val requestPermission: ActivityResultLauncher<Array<String>> =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()){permissions->
            permissions.entries.forEach {
                val permissionName = it.key
                val isGranted = it.value

                if(isGranted && permissionName== android.Manifest.permission.READ_MEDIA_IMAGES|| permissionName== Manifest.permission.READ_EXTERNAL_STORAGE){
                    Toast.makeText(this, "Permission Granted", Toast.LENGTH_SHORT).show()
                    val pickIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
                    openGalleryLauncher.launch(pickIntent)
                }else{
                    if(permissionName== android.Manifest.permission.READ_MEDIA_IMAGES){
                        Toast.makeText(this, "Permission Denied", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        brushButton = findViewById(R.id.brush_button)
        purpleButton=findViewById(R.id.purple_button)
        greenButton=findViewById(R.id.green_button)
        redButton=findViewById(R.id.red_button)
        orangeButton=findViewById(R.id.orange_button)
        blueButton=findViewById(R.id.blue_button)
        blackButton=findViewById(R.id.black_button)
        whiteButton=findViewById(R.id.white_button)
        undoButton=findViewById(R.id.undo_button)
        colorPickerButton=findViewById(R.id.colorPicker_button)
        galleryButton=findViewById(R.id.gallery_button)
        saveButton=findViewById(R.id.save_button)

        drawingView = findViewById(R.id.drawing_view)
        drawingView.changeBrushSize(23.toFloat())

        brushButton.setOnClickListener {
            showBrushChooserDialog()
        }
        purpleButton.setOnClickListener (this)
        greenButton.setOnClickListener (this)
        redButton.setOnClickListener (this)
        blueButton.setOnClickListener (this)
        orangeButton.setOnClickListener (this)
        blackButton.setOnClickListener(this)
        whiteButton.setOnClickListener(this)
        undoButton.setOnClickListener(this)
        colorPickerButton.setOnClickListener(this)
        galleryButton.setOnClickListener(this)
        saveButton.setOnClickListener(this)


    }

    private fun showBrushChooserDialog() {
        val brushDialog = Dialog(this@MainActivity)
        brushDialog.setContentView(R.layout.dialog_brush)
        val seekBarProgress = brushDialog.findViewById<SeekBar>(R.id.dialog_seek_bar)
        val showProgressTv = brushDialog.findViewById<TextView>(R.id.dialog_textview_progress)

        seekBarProgress.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, p1: Int, p2: Boolean) {
                drawingView.changeBrushSize(seekBar.progress.toFloat())

                showProgressTv.text = seekBar.progress.toString()
            }

            override fun onStartTrackingTouch(p0: SeekBar?) {
            }

            override fun onStopTrackingTouch(p0: SeekBar?) {
            }

        })
        brushDialog.show()
    }

    override fun onClick(view: View?) {
        when (view?.id) {
            R.id.purple_button -> {
                drawingView.setColor("#AE5ED5")
            }

            R.id.red_button -> {
                drawingView.setColor("#EF3838")
            }

            R.id.orange_button -> {
                drawingView.setColor("#F8B633")
            }

            R.id.green_button -> {
                drawingView.setColor("#92BD0F")
            }

            R.id.blue_button -> {
                drawingView.setColor("#33B0DE")
            }
            R.id.black_button->{
                drawingView.setColor("#000000")
            }
            R.id.white_button->{
                drawingView.setColor("#FFFFFFFF")
            }
            R.id.undo_button->{
                drawingView.undoPath()
            }
            R.id.colorPicker_button->{
                showColorPickerDialog()
            }
            R.id.gallery_button->{
                if(ActivityCompat.checkSelfPermission(this, android.Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED){
                    requestStoragePermission()
                }else{
                    // get the image
                    val pickIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
                    openGalleryLauncher.launch(pickIntent)
                }
            }
            R.id.save_button -> {
                val bitmap = getBitmapFromView(findViewById(R.id.linear_l1))
                saveImage(bitmap)
            }

        }
    }
    private fun showColorPickerDialog(){
        val dialog= AmbilWarnaDialog(this, Color.GREEN,object : AmbilWarnaDialog.OnAmbilWarnaListener{
            override fun onCancel(dialog: AmbilWarnaDialog?) {


            }

            override fun onOk(dialog: AmbilWarnaDialog?, color: Int) {
                drawingView.setColor(color)
            }

        })
        dialog.show()
    }
    private fun requestStoragePermission(){
        if(ActivityCompat.shouldShowRequestPermissionRationale(this,
                android.Manifest.permission.READ_MEDIA_IMAGES))
        {
            showRationaleDialog()
        }else{
            requestPermission.launch(
                arrayOf(android.Manifest.permission.READ_MEDIA_IMAGES))
        }
    }

    private fun showRationaleDialog(){
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Storage Permission")
            .setMessage("We need this permission in order to access the internal Storage")
            .setPositiveButton(R.string.dialog_yes){dialog, _ ->

                dialog.dismiss()
            }

        builder.create().show()
    }
    private fun getBitmapFromView(view: View): Bitmap{
        val bitmap = Bitmap.createBitmap(view.width,view.height,
            Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)
        view.draw(canvas)
        return bitmap
    }
    private fun saveImage(bitmap: Bitmap) {
        val filename = "LetsDraw_${System.currentTimeMillis()}.jpg"

        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/LetsDraw")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        val uri = contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values
        )

        if (uri != null) {
            try {
                val outputStream: OutputStream? = contentResolver.openOutputStream(uri)
                outputStream?.use {
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it)
                }

                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                contentResolver.update(uri, values, null, null)

                Toast.makeText(this, "Image saved to Gallery", Toast.LENGTH_SHORT).show()

            } catch (e: Exception) {
                Toast.makeText(this, "Error saving image", Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            }
        }
    }

}