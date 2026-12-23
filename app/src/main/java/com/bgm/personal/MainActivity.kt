package com.bgm.personal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.bgm.personal.data.BgmDatabase
import com.bgm.personal.ui.BgmApp

class MainActivity : ComponentActivity() {
    private val database by lazy { BgmDatabase.getInstance(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BgmApp(database) }
    }
}
