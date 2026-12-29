package ua.adminhelper
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import org.json.JSONObject

class MainActivity:ComponentActivity(){
 private val picker=registerForActivityResult(ActivityResultContracts.OpenDocument()){u->u?.let{contentResolver.openInputStream(it)?.bufferedReader()?.use{r->getSharedPreferences("ah",0).edit().putString("json",r.readText()).apply()}}}
 private val exporter=registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")){u->u?.let{uri->contentResolver.openOutputStream(uri)?.bufferedWriter()?.use{w->w.write(getSharedPreferences("ah",0).getString("json",defaultJson)?:defaultJson)}}}
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{
  var raw by remember{mutableStateOf(getSharedPreferences("ah",0).getString("json",defaultJson)?:defaultJson)}
  var q by remember{mutableStateOf("")};val clip= LocalClipboardManager.current
  val hits=remember(raw,q){runCatching{val out=mutableListOf<Pair<String,String>>();val ps=JSONObject(raw).getJSONArray("profiles");for(i in 0 until ps.length()){val fs=ps.getJSONObject(i).getJSONArray("folders");for(j in 0 until fs.length()){val f=fs.getJSONObject(j);val ss=f.getJSONArray("sections");for(k in 0 until ss.length()){val s=ss.getJSONObject(k);val cs=s.getJSONArray("categories");for(a in 0 until cs.length()){val c=cs.getJSONObject(a);val es=c.getJSONArray("entries");for(b in 0 until es.length()){val e=es.getJSONObject(b);val t=e.optString("text");val n=e.optString("title");if((n+" "+t).contains(q,true))out.add("${f.optString("name")} → ${s.optString("name")} → ${c.optString("name")} · $n" to t)}}}}};out}.getOrDefault(emptyList())}
  MaterialTheme{Column(Modifier.fillMaxSize().padding(16.dp)){Text("ADMIN HELPER",style=MaterialTheme.typography.headlineMedium);OutlinedTextField(q,{q=it},Modifier.fillMaxWidth(),label={Text("Пошук по всій базі")});Row{Button(onClick={picker.launch(arrayOf("application/json"))}){Text("Імпорт JSON")};Button(onClick={exporter.launch("admin-helper.json")}){Text("Експорт JSON")};Button(onClick={startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:$packageName")))}){Text("Плаваюча панель")}};LazyColumn{items(hits){(path,text)->Card(Modifier.fillMaxWidth().padding(4.dp)){Column(Modifier.padding(12.dp)){Text(path);Text(text.take(220));Button(onClick={clip.setText(AnnotatedString(text))}){Text("Копіювати")}}}}}}}
 }}
}
private const val defaultJson="""{"schemaVersion":1,"app":"AdminHelper","activeProfileId":"default","profiles":[{"id":"default","name":"Основний","folders":[{"id":"f","name":"Відповіді","sections":[{"id":"s","name":"Загальні","categories":[{"id":"c","name":"Основні","entries":[]}]}]}]}],"settings":{"alwaysOnTop":true,"autoSave":true,"autoTrimSpaces":true,"fontScale":1.0,"uiScale":1.0,"theme":"dark","characterLimit":2000},"hotkeys":[],"trash":[]}"""
