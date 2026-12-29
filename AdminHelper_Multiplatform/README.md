# Admin Helper Multiplatform — стартовий комплект

Windows: Tauri 2 + React + TypeScript + Rust. Android: Kotlin + Jetpack Compose. Обмін даними — переносний `admin-helper.json`, схема v2.

## Дані та міграція

- Порожній стартовий файл: `shared/admin-helper.json`.
- JSON Schema: `shared/schema.json`.
- Імпортер: `python tools/import_ahk_data.py <Data-folder> <output.json>`.
- Імпортер читає відомі legacy-файли (`1_Шпаргалки/cheatsheets.txt`, `2_Відповіді/replies.txt`, `3_Мануал/manual.txt`, `4_Документація/docs_sections.txt`), створює звіт `<output.json>.import-report.json`, а невідомі текстові файли лише перелічує. Перед використанням звірити звіт із реальною структурою Data.

## Локальна збірка Windows

Потрібні Node.js 20+, Rust stable, Microsoft C++ Build Tools та WebView2.

```powershell
cd windows
npm install
npm run tauri -- build --bundles nsis,msi
```

Артефакти: `windows/src-tauri/target/release/bundle/`.

## CI / GitHub Releases

Workflow `.github/workflows/release.yml` запускається вручну або на push тегу `v*`. Публікація GitHub Release виконується для тегів; для ручного запуску артефакти будуть у вкладці Actions → Artifacts.

Необхідні GitHub Actions secrets для Android підпису: `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`, `ANDROID_STORE_PASSWORD`. Keystore створюється і зберігається власником застосунку; приватний ключ не комітити в репозиторій. Для Tauri updater (якщо буде ввімкнено) окремо потрібні `TAURI_SIGNING_PRIVATE_KEY` і `TAURI_SIGNING_PRIVATE_KEY_PASSWORD`, а також публічний ключ у конфігурації клієнта. Цей workflow поки що не налаштовує автоматичне оновлення застосунку.

## Android локально

Відкрийте `android/` в Android Studio (JDK 17, Android SDK 35). CI збирає підписані `APK` та `AAB` після налаштування Android signing secrets. Без власного keystore не можна гарантувати підпис, придатний для подальших оновлень у користувачів.

## Чеклист приймання

### Windows
- Перевірити цифровий підпис інсталятора (без Authenticode сертифіката SmartScreen може показувати попередження; CI сам по собі не підписує EXE/MSI).
- Перевірити ярлики меню Пуск/робочого столу та запуск після встановлення.
- Зробити резервну копію `admin-helper.json`, перевстановити застосунок і перевірити збереження даних. Не видаляти user-data під час uninstall.
- Перевірити імпорт/експорт JSON, пошук, гарячі клавіші та автозбереження.

### Android
- Встановити `AdminHelper-release.apk` на тестовий пристрій.
- Імпортувати `admin-helper.json` через системний Storage Access Framework (SAF).
- Надати дозвіл `SYSTEM_ALERT_WINDOW` і перевірити плаваючу панель поверх іншої програми.
- Перевірити копіювання, повторний запуск і оновлення APK тією самою signing key.

## Важливо

Це стартова основа/CI-конфігурація, а не підтвердження готового релізу. Фактичні `.exe`, `.msi`, `.apk`, `.aab` з'являться лише після успішного запуску workflow. У цьому комплекті ще не підтверджено повну реалізацію всіх функцій старого AHK, захищене збереження користувацького JSON, Authenticode та updater. `Data.zip` у вхідних файлах відсутній, тому реальні тексти не імпортовані.
