package com.sumrej87.ccrmsalert

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.*
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var tts: TextToSpeech
    private lateinit var status: TextView
    private lateinit var master: Switch
    private lateinit var speaker: Switch
    private lateinit var amountOnly: Switch
    private lateinit var historyBox: LinearLayout
    private val purple=Color.rgb(35,14,55); private val panel=Color.rgb(53,31,77)
    private val gold=Color.rgb(255,207,79); private val pink=Color.rgb(244,119,174)
    private val white=Color.WHITE; private val muted=0xFFDCCCEB.toInt()
    private fun bg(c:Int,r:Float=26f,stroke:Int=0)=GradientDrawable().apply{setColor(c);cornerRadius=r;if(stroke!=0)setStroke(2,stroke)}
    private fun text(s:String,size:Float,c:Int,b:Boolean=false)=TextView(this).apply{ text=s;textSize=size;setTextColor(c);gravity=Gravity.CENTER;setPadding(10,8,10,8);typeface=Typeface.create("sans-serif-rounded",if(b)Typeface.BOLD else Typeface.NORMAL) }
    private fun btn(s:String,c:Int)=Button(this).apply{text=s;textSize=15f;setTextColor(purple);background=bg(c,32f);typeface=Typeface.create("sans-serif-rounded",Typeface.BOLD);setPadding(12,6,12,6)}
    private fun card()=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;padding(16);background=bg(panel)}
    private fun LinearLayout.padding(v:Int){setPadding(v,v,v,v)}
    private fun addGap(p:LinearLayout, h:Int=12){p.addView(TextView(this),LinearLayout.LayoutParams(1,h))}
    override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);tts=TextToSpeech(this,this)
        val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;padding(20);background=bg(purple,0f)}
        root.addView(text("🐰",52f,gold));root.addView(text("น้องรับตังค์",32f,gold,true));root.addView(text("เงินเข้าปุ๊บ • บอกปั๊บ!",19f,white,true));root.addView(text("ผู้ช่วยตัวน้อย คอยบอกยอดให้ฟัง 💰",14f,muted))
        addGap(root,18)
        val statusCard=card();status=text("🔔 ตรวจสอบสิทธิ์การแจ้งเตือน",16f,gold,true);statusCard.addView(status);root.addView(statusCard)
        addGap(root)
        root.addView(btn("🔓  เปิดสิทธิ์อ่านแจ้งเตือน",gold).apply{setOnClickListener{startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))}})
        addGap(root)
        val control=card();master=Switch(this).apply{text="เปิดระบบน้องรับตังค์";textSize=18f;setTextColor(white);isChecked=prefs().getBoolean("enabled",true);setOnCheckedChangeListener{_,v->prefs().edit().putBoolean("enabled",v).apply();refreshStatus()}};control.addView(master);control.addView(text("เปิดไว้เพื่อให้น้องอ่านแจ้งเตือนเงินเข้า",13f,muted));root.addView(control)
        addGap(root)
        val settings=card();settings.addView(text("ตั้งค่าการอ่าน",18f,gold,true))
        speaker=Switch(this).apply{text="อ่านเสียงผ่านระบบเสียงโทรศัพท์";setTextColor(white);isChecked=prefs().getBoolean("speaker",true);setOnCheckedChangeListener{_,v->prefs().edit().putBoolean("speaker",v).apply()}};settings.addView(speaker)
        amountOnly=Switch(this).apply{text="อ่านเฉพาะข้อความที่มีตัวเลขยอดเงิน";setTextColor(white);isChecked=prefs().getBoolean("amountOnly",false);setOnCheckedChangeListener{_,v->prefs().edit().putBoolean("amountOnly",v).apply()}};settings.addView(amountOnly)
        root.addView(settings);addGap(root)
        val test=card();test.addView(text("ลองฟังเสียงน้อง 🥰",19f,white,true));test.addView(text("ได้รับเงิน 1,258 บาท 99 สตางค์",16f,gold,true));test.addView(btn("▶  ทดสอบเสียง",pink).apply{setOnClickListener{tts.speak("ได้รับเงิน 1,258 บาท 99 สตางค์",TextToSpeech.QUEUE_FLUSH,null,"test")}});root.addView(test)
        addGap(root)
        val history=card();history.addView(text("📜 ประวัติการแจ้งเตือน",18f,gold,true));historyBox=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL};history.addView(historyBox);history.addView(btn("ล้างประวัติ",pink).apply{setOnClickListener{prefs().edit().remove("history").apply();renderHistory()}});root.addView(history)
        addGap(root);root.addView(text("🎧 ใช้กับลำโพงและหูฟัง Bluetooth ได้",14f,white));root.addView(text("อ่านข้อความแจ้งเตือนเท่านั้น ไม่ได้ยืนยันธุรกรรมเงินจริง โปรดตรวจสอบในแอปธนาคาร",12f,0xFFFFB8C9.toInt()))
        val scroll=ScrollView(this);scroll.addView(root);setContentView(scroll);refreshStatus();renderHistory()
    }
    private fun prefs()=getSharedPreferences("prefs",0)
    private fun refreshStatus(){if(::status.isInitialized){val allowed=(Settings.Secure.getString(contentResolver,"enabled_notification_listeners")?:"").contains(BankAlertListener::class.java.name);status.text=if(allowed)"🟢 สิทธิ์อ่านแจ้งเตือนพร้อมใช้งาน" else "🟡 ยังไม่ได้เปิดสิทธิ์อ่านแจ้งเตือน";status.setTextColor(if(allowed)0xFF9BFFB0.toInt() else gold)}}
    private fun renderHistory(){if(!::historyBox.isInitialized)return;historyBox.removeAllViews();val items=prefs().getString("history","")?.split("\n")?.filter{it.isNotBlank()}?.take(20)?:emptyList();if(items.isEmpty())historyBox.addView(text("ยังไม่มีรายการ",13f,muted));items.forEach{historyBox.addView(text("• $it",13f,white))}}
    override fun onResume(){super.onResume();refreshStatus();renderHistory()}
    override fun onInit(code:Int){if(code==TextToSpeech.SUCCESS){val result=tts.setLanguage(Locale("th","TH"));if(result==TextToSpeech.LANG_MISSING_DATA||result==TextToSpeech.LANG_NOT_SUPPORTED)tts.setLanguage(Locale("th"))}}
    override fun onDestroy(){if(::tts.isInitialized)tts.shutdown();super.onDestroy()}
}
