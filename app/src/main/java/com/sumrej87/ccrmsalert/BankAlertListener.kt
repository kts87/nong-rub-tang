package com.sumrej87.ccrmsalert

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.speech.tts.TextToSpeech
import java.util.Locale

class BankAlertListener:NotificationListenerService(),TextToSpeech.OnInitListener{
 private var tts:TextToSpeech?=null
 override fun onCreate(){super.onCreate();tts=TextToSpeech(this,this)}
 override fun onInit(code:Int){if(code==TextToSpeech.SUCCESS){tts?.setLanguage(Locale("th","TH"))}}
 override fun onNotificationPosted(sbn:StatusBarNotification){
  val prefs=getSharedPreferences("prefs",0);if(!prefs.getBoolean("enabled",true))return
  val extras=sbn.notification.extras
  val msg=listOf(extras.getCharSequence("android.title"),extras.getCharSequence("android.text"),extras.getCharSequence("android.bigText"),extras.getCharSequence("android.subText")) .filterNotNull().joinToString(" ").trim()
  if(msg.isBlank())return
  val low=msg.lowercase(Locale.ROOT)
  val keys=listOf("รับเงิน","ได้รับเงิน","เงินเข้า","โอนเข้า","transfer received","credited","deposit","credit")
  if(keys.none{low.contains(it.lowercase(Locale.ROOT))})return
  val amount=Regex("(?:\\d{1,3}(?:,\\d{3})*|\\d+)(?:\\.\\d{1,2})?\\s*(?:บาท|thb)?",RegexOption.IGNORE_CASE).find(msg)?.value
  if(prefs.getBoolean("amountOnly",false)&&amount==null)return
  val spoken=if(amount!=null)"ได้รับเงิน $amount" else "แจ้งเตือนเงินเข้า"
  // Avoid repeated alerts for the same notification key/text in a short window by storing last processed signature.
  val signature=sbn.key+msg; if(prefs.getString("lastSignature","")==signature)return
  prefs.edit().putString("lastSignature",signature).apply()
  tts?.speak(spoken,TextToSpeech.QUEUE_ADD,null,"incoming-${sbn.key}")
  val history=prefs.getString("history","")?:"";val item="${java.text.SimpleDateFormat("HH:mm dd/MM",Locale("th","TH")).format(java.util.Date())} • $spoken"
  prefs.edit().putString("history",(item+"\n"+history).take(4000)).apply()
 }
 override fun onDestroy(){tts?.shutdown();tts=null;super.onDestroy()}
}
