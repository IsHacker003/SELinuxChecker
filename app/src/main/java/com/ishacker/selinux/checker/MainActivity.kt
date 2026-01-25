package com.ishacker.selinux.checker

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import java.io.File
import java.io.IOException

class MainActivity : Activity(), View.OnClickListener {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.layout)
        updateSelinuxStatus()
    }

    override fun onResume() {
        super.onResume()
        updateSelinuxStatus()
    }

    override fun onClick(v: View?) {
        val statustxt: TextView = findViewById(R.id.statustxt)
        if (statustxt.text == "Status: Enforcing") {
            Runtime.getRuntime().exec("su -c setenforce 0")
            val statustxt: TextView = findViewById(R.id.statustxt)
            statustxt.text = "Status: Permissive"
            val mButton: Button = findViewById(R.id.changestat)
            mButton.text = "Change to Enforcing (root needed)"
            statustxt.setTextColor(Color.parseColor("#0edb0b"))
            isSelinuxPermissive()
        }
        else {
            Runtime.getRuntime().exec("su -c setenforce 1")
            statustxt.text = "Status: Enforcing"
            val mButton: Button = findViewById(R.id.changestat)
            mButton.text = "Change to Permissive (root needed)"
            statustxt.setTextColor(Color.parseColor("#c70808"))
            isSelinuxPermissive()
        }
    }

    private fun isSelinuxPermissive(): Boolean {
        return try {
            val seStatus = File("/sys/fs/selinux/enforce")
            val content = seStatus.readText().trim()
            content == "0"
        } catch (e: IOException) {
            e.printStackTrace()
            false
        }
    }
    private fun updateSelinuxStatus() {
        if (!isSelinuxPermissive()) {
            val statustxt: TextView = findViewById(R.id.statustxt)
            statustxt.text = "Status: Enforcing"
            val mButton: Button = findViewById(R.id.changestat)
            mButton.text = "Change to Permissive (root needed)"
            statustxt.setTextColor(Color.parseColor("#c70808"))
        }
        else {
            val statustxt: TextView = findViewById(R.id.statustxt)
            statustxt.text = "Status: Permissive"
            val mButton: Button = findViewById(R.id.changestat)
            mButton.text = "Change to Enforcing (root needed)"
            statustxt.setTextColor(Color.parseColor("#0edb0b"))
        }
    }

}
