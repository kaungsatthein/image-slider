package com.example.imageslider

import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import android.view.animation.AlphaAnimation
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {

    private lateinit var imageView: ImageView
    private lateinit var prevButton: Button
    private lateinit var nextButton: Button
    private lateinit var counterText: TextView

    private val imageUrls = arrayOf(
        "https://images.unsplash.com/photo-1503023345310-bd7c1de61c7d?w=800",
        "https://images.unsplash.com/photo-1495567720989-cebdbdd97913?w=800",
        "https://images.unsplash.com/photo-1518837695005-2083093ee35b?w=800",
        "https://images.unsplash.com/photo-1506744038136-46273834b3fb?w=800"
    )

    private var currentIndex = 0
    private val autoSlideInterval = 6000L // 6 seconds

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        imageView = findViewById(R.id.imageView)
        prevButton = findViewById(R.id.prevButton)
        nextButton = findViewById(R.id.nextButton)
        counterText = findViewById(R.id.imageCounter)

        loadImage(currentIndex)

        prevButton.setOnClickListener {
            currentIndex = (currentIndex - 1 + imageUrls.size) % imageUrls.size
            loadImage(currentIndex)
        }

        nextButton.setOnClickListener {
            currentIndex = (currentIndex + 1) % imageUrls.size
            loadImage(currentIndex)
        }

        // Start auto-slide
        startAutoSlide()
    }

    private fun startAutoSlide() {
        imageView.postDelayed(object : Runnable {
            override fun run() {
                currentIndex = (currentIndex + 1) % imageUrls.size
                loadImage(currentIndex)
                imageView.postDelayed(this, autoSlideInterval)
            }
        }, autoSlideInterval)
    }

    private fun loadImage(index: Int) {
        Thread {
            try {
                val url = URL(imageUrls[index])
                val connection = url.openConnection() as HttpURLConnection
                connection.connect()
                val inputStream = connection.inputStream
                val bitmap = BitmapFactory.decodeStream(inputStream)

                val fade = AlphaAnimation(0f, 1f).apply {
                    duration = 500
                    fillAfter = true
                }

                runOnUiThread {
                    imageView.startAnimation(fade)
                    imageView.setImageBitmap(bitmap)
                    counterText.text = "${index + 1} / ${imageUrls.size}"
                }

                inputStream.close()
                connection.disconnect()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }.start()
    }
}
