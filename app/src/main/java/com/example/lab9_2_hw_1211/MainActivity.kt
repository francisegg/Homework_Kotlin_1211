package com.example.lab9_2_hw_1211

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.lab9_2_hw_1211.databinding.ActivityMainBinding
import java.util.Locale
import kotlin.math.pow

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 對計算按鈕設定監聽器
        binding.btnCalculate.setOnClickListener {
            when {
                binding.edHeight.text.isEmpty() -> showToast("請輸入身高")
                binding.edWeight.text.isEmpty() -> showToast("請輸入體重")
                binding.edAge.text.isEmpty() -> showToast("請輸入年齡")
                else -> runThread() // 執行 runThread 方法
            }
        }
    }

    // 建立 showToast 方法顯示 Toast 訊息
    private fun showToast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    // 用 Thread 模擬檢測過程
    private fun runThread() {
        binding.tvWeightResult.text = "標準體重\n無"
        binding.tvFatResult.text = "體脂肪\n無"
        binding.tvBmiResult.text = "BMI\n無"
        // 初始化進度條
        binding.progressBar.progress = 0
        binding.tvProgress.text = "0%"
        // 顯示進度條
        binding.llProgress.visibility = View.VISIBLE

        Thread {
            var progress = 0
            // 建立迴圈執行一百次共延長五秒
            while (progress < 100) {
                // 執行緒延遲 50ms 後執行
                try {
                    Thread.sleep(50)
                } catch (ignored: InterruptedException) {
                }
                // 計數加一
                progress++
                // 切換到 Main Thread 執行進度更新
                runOnUiThread {
                    binding.progressBar.progress = progress
                    binding.tvProgress.text = "$progress%"
                }
            }

            val height = binding.edHeight.text.toString().toDouble() // 身高
            val weight = binding.edWeight.text.toString().toDouble() // 體重
            val age = binding.edAge.text.toString().toDouble() // 年齡
            val bmi = weight / ((height / 100).pow(2)) // BMI
            // 計算男女的體脂率並使用 Pair 類別進行解構宣告
            val (standWeight, bodyFat) = if (binding.btnBoy.isChecked) {
                Pair((height - 80) * 0.7, 1.39 * bmi + 0.16 * age - 19.34)
            } else {
                Pair((height - 70) * 0.6, 1.39 * bmi + 0.16 * age - 9)
            }
            // 切換到 Main Thread 更新畫面
            runOnUiThread {
                binding.llProgress.visibility = View.GONE
                binding.tvWeightResult.text = "標準體重 \n${String.format(Locale.getDefault(), "%.2f", standWeight)}"
                binding.tvFatResult.text = "體脂肪 \n${String.format(Locale.getDefault(), "%.2f", bodyFat)}"
                binding.tvBmiResult.text = "BMI \n${String.format(Locale.getDefault(), "%.2f", bmi)}"
            }
        }.start()
    }
}
