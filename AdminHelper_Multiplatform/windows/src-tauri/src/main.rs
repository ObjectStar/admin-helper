#![cfg_attr(not(debug_assertions), windows_subsystem = "windows")]
use std::fs;
use tauri::Manager;

#[tauri::command]
fn load_config(app: tauri::AppHandle) -> Result<String,String> {
 let dir=app.path().app_data_dir().map_err(|e|e.to_string())?;
 fs::create_dir_all(&dir).map_err(|e|e.to_string())?;
 let p=dir.join("admin-helper.json");
 if !p.exists() { fs::write(&p, include_str!("../../../shared/default-config.json")).map_err(|e|e.to_string())?; }
 fs::read_to_string(p).map_err(|e|e.to_string())
}
#[tauri::command]
fn save_config(app:tauri::AppHandle,json:String)->Result<(),String>{
 let v:serde_json::Value=serde_json::from_str(&json).map_err(|e|e.to_string())?;
 if v["schemaVersion"].as_i64()!=Some(1)||v["app"]!="AdminHelper"{return Err("Unsupported Admin Helper schema".into())}
 let dir=app.path().app_data_dir().map_err(|e|e.to_string())?;fs::create_dir_all(&dir).map_err(|e|e.to_string())?;
 let tmp=dir.join("admin-helper.json.tmp");let dst=dir.join("admin-helper.json");
 fs::write(&tmp,serde_json::to_vec_pretty(&v).map_err(|e|e.to_string())?).map_err(|e|e.to_string())?;
 fs::rename(tmp,dst).map_err(|e|e.to_string())
}
#[tauri::command]
fn import_json(path:String)->Result<String,String>{let s=fs::read_to_string(path).map_err(|e|e.to_string())?;let v:serde_json::Value=serde_json::from_str(&s).map_err(|e|e.to_string())?;if v["schemaVersion"].as_i64()!=Some(1){return Err("Unsupported schemaVersion".into())}Ok(v.to_string())}
#[tauri::command]
fn export_json(path:String,json:String)->Result<(),String>{let v:serde_json::Value=serde_json::from_str(&json).map_err(|e|e.to_string())?;fs::write(path,serde_json::to_vec_pretty(&v).map_err(|e|e.to_string())?).map_err(|e|e.to_string())}
fn main(){tauri::Builder::default().plugin(tauri_plugin_dialog::init()).invoke_handler(tauri::generate_handler![load_config,save_config,import_json,export_json]).run(tauri::generate_context!()).expect("Admin Helper failed");}
