package com.example.lab9_1_hw_1211

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.lab9_1_hw_1211.databinding.ActivityMainBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    // 建立 View Binding 實例
    private lateinit var binding: ActivityMainBinding

    // 建立兩個數值，用於計算兔子與烏龜的進度
    private var progressRabbit = 0
    private var progressTurtle = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 初始化 View Binding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 對開始按鈕設定監聽器
        binding.btnStart.setOnClickListener {
            startRace()
        }
    }

    // 顯示 Toast 訊息
    private fun showToast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    private fun startRace() {
        // 進行賽跑後按鈕不可被操作
        binding.btnStart.isEnabled = false
        // 初始化賽跑進度與 SeekBar
        progressRabbit = 0
        progressTurtle = 0
        binding.sbRabbit.progress = 0
        binding.sbTurtle.progress = 0

        // 使用 Coroutine 執行賽跑邏輯
        lifecycleScope.launch {
            val rabbitJob = launch { runRabbit() }
            val turtleJob = launch { runTurtle() }

            // 等待兩個任務完成
            rabbitJob.join()
            turtleJob.join()

            // 判斷勝負
            when {
                progressRabbit >= 100 && progressTurtle < 100 -> showToast("兔子勝利")
                progressTurtle >= 100 && progressRabbit < 100 -> showToast("烏龜勝利")
                else -> showToast("平手")
            }
            // 賽跑結束，按鈕恢復操作
            binding.btnStart.isEnabled = true
        }
    }

    // Coroutine 版本的兔子賽跑
    private suspend fun runRabbit() {
        // 兔子有三分之二的機率會偷懶
        val sleepProbability = arrayOf(true, true, false)
        while (progressRabbit < 100 && progressTurtle < 100) {
            delay(100) // 延遲0.1秒更新賽況
            // 隨機決定是否偷懶
            if (sleepProbability.random()) {
                delay(300) // 兔子偷懶0.3秒
            }
            progressRabbit += 3 // 每次跑三步
            binding.sbRabbit.progress = progressRabbit.coerceAtMost(100)
        }
    }

    // Coroutine 版本的烏龜賽跑
    private suspend fun runTurtle() {
        while (progressTurtle < 100 && progressRabbit < 100) {
            delay(100) // 延遲0.1秒更新賽況
            progressTurtle += 1 // 每次跑一步
            binding.sbTurtle.progress = progressTurtle.coerceAtMost(100)
        }
    }
}
