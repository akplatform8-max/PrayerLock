package bd.nextgendev.prayerlock

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.google.firebase.database.*

class MainActivity : Activity() {

    private lateinit var messageView: TextView
    private lateinit var statusView: TextView
    private var databaseListener: ValueEventListener? = null
    private var messageReference: DatabaseReference? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createScreen()
        connectFirebase()
    }

    private fun createScreen() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 28, 28, 28)
            setBackgroundColor(Color.WHITE)
        }

        val title = TextView(this).apply {
            text = "Prayer Lock"
            textSize = 27f
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
        }

        messageView = TextView(this).apply {
            text = "এখন তোমার নামাজের সময় হয়েছে।\nতুমি নামাজ পড়ে আসো।"
            textSize = 21f
            setTextColor(Color.DKGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 35, 0, 25)
        }

        statusView = TextView(this).apply {
            text = "সংযোগ করা হচ্ছে..."
            textSize = 14f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
        }

        val contact = TextView(this).apply {
            text = "অভিভাবকের যোগাযোগ: 01861901643"
            textSize = 15f
            setTextColor(Color.DKGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 35, 0, 0)
        }

        layout.addView(title)
        layout.addView(messageView)
        layout.addView(statusView)
        layout.addView(contact)

        setContentView(layout)
    }

    private fun connectFirebase() {
        try {
            val database = FirebaseDatabase.getInstance(
                "https://njspen2026-27-default-rtdb.firebaseio.com"
            )

            messageReference = database.reference
                .child("prayerLock")

            databaseListener = object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {
                    val enabled = snapshot.child("enabled")
                        .getValue(Boolean::class.java) ?: true

                    val message = snapshot.child("message")
                        .getValue(String::class.java)

                    if (enabled) {
                        messageView.text = message
                            ?: "এখন তোমার নামাজের সময় হয়েছে।\nতুমি নামাজ পড়ে আসো।"
                    } else {
                        messageView.text = "Prayer Lock আপাতত বন্ধ আছে।"
                    }

                    statusView.text = "Firebase সংযুক্ত"
                    statusView.setTextColor(Color.rgb(30, 130, 60))
                }

                override fun onCancelled(error: DatabaseError) {
                    statusView.text = "Firebase সংযোগ করা যায়নি"
                    statusView.setTextColor(Color.RED)
                }
            }

            messageReference?.addValueEventListener(databaseListener!!)

        } catch (e: Exception) {
            statusView.text = "সংযোগে সমস্যা হয়েছে"
        }
    }

    override fun onDestroy() {
        super.onDestroy()

        if (databaseListener != null) {
            messageReference?.removeEventListener(databaseListener!!)
        }
    }
}
