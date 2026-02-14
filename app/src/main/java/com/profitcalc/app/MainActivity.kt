package com.profitcalc.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.profitcalc.app.ui.DepositScreen
import com.profitcalc.app.ui.theme.ProfitCalcTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProfitCalcTheme {
                DepositScreen()
            }
        }
    }
}
