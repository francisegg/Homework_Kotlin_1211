package com.example.lab7_hw_1211

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.GridView
import android.widget.ListView
import android.widget.Spinner
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 宣告元件
        val spinner = findViewById<Spinner>(R.id.spinner)
        val listView = findViewById<ListView>(R.id.listView)
        val gridView = findViewById<GridView>(R.id.gridView)

        // 從 R 類別讀取圖檔
        val array = resources.obtainTypedArray(R.array.image_list)
        val items = (0 until array.length()).map {
            val photo = array.getResourceId(it, 0)
            val name = "水果${it + 1}"
            val price = (10..100).random()
            Item(photo, name, price)
        }
        array.recycle()

        // 建立 ArrayAdapter 物件，並傳入字串與 simple_list_item_1.xml
        spinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            (1..items.size).map { "$it 個" }
        )
        // 設定橫向顯示列數
        gridView.numColumns = 3
        // 建立 MyAdapter 物件，並傳入 adapter_vertical 作為畫面
        gridView.adapter = MyAdapter(this, items, R.layout.adapter_vertical)
        // 建立 MyAdapter 物件，並傳入 adapter_horizontal 作為畫面
        listView.adapter = MyAdapter(this, items, R.layout.adapter_horizontal)
    }
}
