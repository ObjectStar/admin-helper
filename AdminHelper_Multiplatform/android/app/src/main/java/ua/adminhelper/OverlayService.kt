package ua.adminhelper
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
class OverlayService:Service(){
 private var manager:WindowManager?=null;private var view:LinearLayout?=null
 override fun onBind(i:Intent?):IBinder?=null
 override fun onStartCommand(i:Intent?,flags:Int,id:Int):Int{
  if(!android.provider.Settings.canDrawOverlays(this))return START_NOT_STICKY
  if(view!=null)return START_STICKY
  manager=getSystemService(WINDOW_SERVICE) as WindowManager
  val v=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setBackgroundColor(0xEE17212B.toInt());addView(Button(context).apply{text="Відкрити Admin Helper";setOnClickListener{startActivity(Intent(context,MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))}});addView(Button(context).apply{text="Закрити";setOnClickListener{stopSelf()}})}
  val type=if(android.os.Build.VERSION.SDK_INT>=26)WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
  manager?.addView(v,WindowManager.LayoutParams(-2,-2,type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT).apply{gravity=Gravity.TOP or Gravity.END;x=20;y=120});view=v;return START_STICKY
 }
 override fun onDestroy(){view?.let{runCatching{manager?.removeView(it)}};view=null;super.onDestroy()}
}
