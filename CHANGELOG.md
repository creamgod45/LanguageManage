# Language Manager Changelog

## 1.9.4

### English

- Fix the IDE freezing for about 12 seconds when opening **Settings → Tools → LanguageManager** (RustRover reported "Freeze in EDT"). The AI provider token was read from the system keychain on the UI thread, and a slow macOS Keychain blocked the whole IDE. The token is now loaded on a background thread (the field stays disabled until it arrives), `isModified` uses the in-memory copy, saving writes to the keychain in the background, and **AI Translate** loads the token off the UI thread before it runs. An unloaded token is never overwritten when you press Apply.

---

### 繁體中文

- 修正開啟「**Settings → Tools → LanguageManager**」時 IDE 凍結約 12 秒的問題（RustRover 偵測到「Freeze in EDT」）。AI 供應商 token 原本在 UI 執行緒從系統 Keychain 讀取，macOS Keychain 回應緩慢時會卡住整個 IDE。現在 token 改在背景執行緒載入（載入完成前欄位會停用），`isModified` 使用記憶體中的副本，儲存時在背景寫入 Keychain，「**AI 翻譯**」也會先在背景載入 token 再執行。尚未載入完成時按下套用，不會覆寫原有 token。

## 1.9.3

### English

- Fix **Add Translation** and other edits failing with "The target file is not in this scheme" when a scheme file was selected through a symbolic link, for example a project opened from `~/PhpstormProjects` that links to an external drive under `/Volumes/...`. Files are read through their real path, but the edit target was still compared using the symlinked path, so the two never matched. Both sides are now resolved to the real path before comparing.

---

### 繁體中文

- 修正方案檔案經由符號連結選取時，「**新增翻譯**」等編輯操作出現「目標檔案不在此方案」的問題。例如專案從 `~/PhpstormProjects` 開啟，而該目錄實際連結到 `/Volumes/...` 外接硬碟。讀檔時會使用真實路徑，但比對編輯目標時仍使用符號連結路徑，兩者永遠對不上。現在比對前會把兩邊都解析成真實路徑。

## 1.9.2

### English

- Add **German (Deutsch)** as an interface language. The UI, backend diagnostics, and Marketplace plugin description are now available in German, and **Plugin display language** in **Settings → Tools → LanguageManager** offers **German**. With **Automatic (follow IDE)**, German is used when the IDE runs in a German locale. Backend diagnostics follow the IDE locale, as for the other languages.
- Fix **Add Language Version** failing with "No files were found for source locale en" after upgrading to 1.8.2 or later ([#44](https://github.com/creamgod45/LanguageManage/issues/44)). 1.8.2 moved Properties base bundles such as `messages.properties` from the `en` column to `fallback`, but the disk cache was not invalidated, so a scheme loaded from an old cache kept showing those rows as `en`. The source dropdown then offered `en` while the backend, which re-reads the files, only found `fallback`. The same stale column also affected other actions that look files up by locale. The cache format is now bumped, and a cache is also discarded whenever a cached row's locale or namespace no longer matches what its file name maps to, so future locale rule changes reload automatically.

---

### 繁體中文

- 新增介面語言「**德文（Deutsch）**」。介面、backend 診斷訊息與 Marketplace 插件說明都提供德文版本，「Settings → Tools → LanguageManager」的「**插件顯示語言**」也可選擇「**德文**」；設為「**自動（跟隨 IDE）**」時，IDE 使用德文 locale 就會顯示德文。backend 診斷訊息與其他語言相同，跟隨 IDE locale。
- 修正升級到 1.8.2 之後「**新增語言版本**」選擇 `en` 作為範本時出現「找不到來源語言 en 的檔案」（[#44](https://github.com/creamgod45/LanguageManage/issues/44)）。1.8.2 將 `messages.properties` 這類 Properties base bundle 從 `en` 欄位改為 `fallback`，但沒有讓磁碟快取失效，從舊快取載入的方案仍把這些列顯示為 `en`；來源語言下拉選單因此提供 `en`，而重新讀檔的 backend 只找得到 `fallback`。依 locale 尋找檔案的其他操作也受同一個過期欄位影響。現在已遞增快取格式版本，並在快取列的 locale 或 namespace 與檔名推導結果不一致時捨棄快取，之後若再調整 locale 規則也會自動重新讀取。

## 1.9.1

### English

- Restore **Language notes** in **Scheme Settings** ([#36](https://github.com/creamgod45/LanguageManage/issues/36)), which were missing from 1.9.0 because the change had been merged into a side branch instead of main. Each loaded language (including `fallback`) has an optional note that AI translation receives as a hidden hint, for example "English (default fallback)"; notes can be edited at any time and cleared to remove them.
- Build with Gradle 9.8.1.

---

### 繁體中文

- 恢復「**方案設定**」的「**語言備註**」（[#36](https://github.com/creamgod45/LanguageManage/issues/36)）。1.9.0 缺少這項功能，原因是當時的修改被合併到其他分支，沒有進入 main。每個已載入的語言（包含 `fallback`）都可填寫選填備註，AI 翻譯時會作為隱藏提示傳入，例如「English（預設 fallback）」；備註可隨時編輯，清空即可移除。
- 改用 Gradle 9.8.1 建置。

## 1.9.0

### English

- Add an **Experimental** section to the **Settings → Tools → LanguageManager** page for features that may still change ([#38](https://github.com/creamgod45/LanguageManage/issues/38)). Experimental features are off until turned on there.
- Add the experimental **editor translation key hover** ([#38](https://github.com/creamgod45/LanguageManage/issues/38)). In writable editors, a translation key matched by the active scheme's usage Regex is underlined like a link when the mouse is over it. The file must be inside the scheme base path, not excluded, and not a language file; read-only (locked) editors, viewers, Diff, and console editors are skipped. After the hover delay (default 0.7 seconds, adjustable from 0.2 to 5 seconds) a menu lists every language's translation in a scrollable popup that stays within the screen, with **Open in Translation Table** (filters the table and selects the row) and **Edit Translation**. A key without translations offers **Create Translation** with the key prefilled. Edit and create use the same dialog and save flow as the translation table. Matching runs in the backend through a new `scanEditorKeys` RPC with a time budget and match cap, and is requested only when the mouse moves over an editor whose result is out of date, so there is no polling.

---

### 繁體中文

- 在「Settings → Tools → LanguageManager」新增「**實驗功能**」區段（[#38](https://github.com/creamgod45/LanguageManage/issues/38)），收納之後仍可能調整的功能；實驗功能預設關閉，需在此區段開啟。
- 新增實驗功能「**編輯器翻譯 key 快捷選單**」（[#38](https://github.com/creamgod45/LanguageManage/issues/38)）。在可編輯的編輯器中，滑鼠移到作用中方案使用率 Regex 匹配的翻譯 key 時，會顯示類似超連結的底線。檔案必須位於方案 base path 內、未被排除且不是語言檔；唯讀（顯示鎖頭）、viewer、Diff 與 Console 編輯器不會顯示。停留超過設定時間（預設 0.7 秒，可調整 0.2–5 秒）後顯示快捷選單，以可捲動且不超出螢幕的 popup 列出所有語言的翻譯，並提供「**在翻譯表中開啟**」（篩選翻譯表並選取該列）與「**編輯翻譯**」。尚未建立翻譯的 key 改為「**建立翻譯**」並預填 key。編輯與建立沿用翻譯表相同的對話框與儲存流程。匹配由 backend 透過新的 `scanEditorKeys` RPC 執行，設有時間預算與匹配數上限，只在滑鼠移到結果過期的編輯器時才請求，不輪詢。

## 1.8.2

### English

- Fix English translations being shown twice for Java ResourceBundle Properties ([#34](https://github.com/creamgod45/LanguageManage/issues/34)). A base bundle without a locale suffix (for example `messages.properties`) was treated as English, so when the scheme also tracked `messages_en.properties` both files were joined into the same `en` column and an edit made the duplicate visible. The base bundle is now its own **`fallback`** column, separate from `en`, and each column writes only to its own file. Adding namespace files now creates both `errors.properties` and `errors_en.properties` for such families instead of skipping the `_en` file.
- `fallback` is reserved and cannot be used as the name of a new language version. AI translation and Create Translation from Editor Selection still default to `en` as the source and use `fallback` when a scheme has no `en` column.
- Note for Properties-only schemes: the base bundle column is now named `fallback` instead of `en`. A hidden-column choice or language note saved for `en` in such a scheme needs to be set again for `fallback`.
- Add **Language notes** to **Scheme Settings** ([#36](https://github.com/creamgod45/LanguageManage/issues/36)). Each loaded language (including `fallback`) has an optional note that AI translation receives as a hidden hint, for example "English (default fallback)". Notes could previously only be set when adding a language version; they can now be edited, and cleared to remove them, at any time.

---

### 繁體中文

- 修正 Java ResourceBundle Properties 的英文翻譯顯示兩次（[#34](https://github.com/creamgod45/LanguageManage/issues/34)）。沒有 locale 後綴的 base bundle（例如 `messages.properties`）原本被視為英文，方案同時列管 `messages_en.properties` 時，兩個檔案會被合併到同一個 `en` 欄位，編輯後重複就會顯現。現在 base bundle 獨立顯示為 **`fallback`** 欄位，與 `en` 分開，各欄位只寫入自己的檔案。對這類檔案家族「新增 Namespace 檔」時，也會同時建立 `errors.properties` 與 `errors_en.properties`，不再略過 `_en` 檔。
- `fallback` 為保留名稱，不能作為新增語言版本的名稱。AI 翻譯與「以編輯器選取範圍建立翻譯」仍預設以 `en` 為來源語系，方案沒有 `en` 欄位時改用 `fallback`。
- 只有 Properties 的方案請注意：base bundle 欄位名稱由 `en` 改為 `fallback`。這類方案先前對 `en` 設定的隱藏欄位或語言備註，需要對 `fallback` 重新設定。
- 「**方案設定**」新增「**語言備註**」（[#36](https://github.com/creamgod45/LanguageManage/issues/36)）。每個已載入的語言（包含 `fallback`）都可填寫選填備註，AI 翻譯時會作為隱藏提示傳入，例如「English（預設 fallback）」。備註原本只能在新增語言版本時設定，現在可隨時編輯，清空即可移除。

## 1.8.1

### English

- Add **Rust → Rust i18n** to the recommended usage Regex formats ([#28](https://github.com/creamgod45/LanguageManage/issues/28)). Capture literal keys from `t!` and `rust_i18n::t!`, including locale/interpolation arguments and raw strings.
- Keep the original file text when saving translation values ([#26](https://github.com/creamgod45/LanguageManage/issues/26)). Quick in-place edits, Edit Selected, and pasting now replace only the edited value inside the file, so comments, blank lines, quoting, indentation, key order, Unicode escapes, `declare(strict_types=1)`, and every untouched entry stay byte-for-byte identical; saving an unchanged value no longer rewrites the file. Adding or removing keys still renders the whole file, and every in-place patch is re-parsed and verified before it is written.
- Add **Open in Editor Tab** to the tool window options (⋮) menu ([#29](https://github.com/creamgod45/LanguageManage/issues/29)). The current view (Language Schemes or Analysis) opens as a full-size editor tab and the tool window is hidden; choosing it again focuses the existing tab instead of opening a duplicate. The editor tab is a separate view of the same scheme state, so the tool window keeps working and closing the tab changes nothing on disk.
- Add a **Namespaces (n/m) ▾** filter to the translation table toolbar ([#27](https://github.com/creamgod45/LanguageManage/issues/27)). It appears only when the active scheme has more than one namespace (for example several files such as `auth.php` and `validation.php`) and uses the same keep-open checkbox popup as Visible Columns, so several namespaces can be switched in one go; **Show All Namespaces** restores them. It combines with search, language and translation-status filters, resets when switching schemes, and only affects the table view.

---

### 繁體中文

- 使用率掃描的推薦 Regex 格式新增 **Rust → Rust i18n**（[#28](https://github.com/creamgod45/LanguageManage/issues/28)），可擷取 `t!` 與 `rust_i18n::t!` 的字串 key，支援 locale／插值參數及 raw string。
- 儲存翻譯值時保留原檔內容（[#26](https://github.com/creamgod45/LanguageManage/issues/26)）。快速直接編輯、「編輯所選」與貼上現在只會替換檔案中被修改的那個值，註解、空行、引號、縮排、key 順序、Unicode 跳脫、`declare(strict_types=1)` 與其他未修改的項目都維持原樣；值未變更時不再重寫檔案。新增或刪除 key 仍會重新輸出整個檔案，且每次局部替換在寫入前都會重新 parse 驗證。
- 工具視窗選項（⋮）選單新增「**在編輯器頁籤中開啟**」（[#29](https://github.com/creamgod45/LanguageManage/issues/29)）。會將目前的檢視（語言方案或分析）以完整大小的編輯器頁籤開啟並隱藏工具視窗；再次選擇時會切換到已開啟的頁籤，不會重複開啟。編輯器頁籤與工具視窗共用同一份方案狀態，工具視窗仍可照常使用，關閉頁籤不會修改任何檔案。
- 翻譯表工具列新增「**Namespace（n/m）▾**」過濾（[#27](https://github.com/creamgod45/LanguageManage/issues/27)）。只有目前方案包含多個 Namespace 時才會顯示（例如 `auth.php`、`validation.php` 等多個檔案），並使用與「顯示欄位」相同的不關閉勾選選單，可一次切換多個 Namespace；「全部顯示」可還原。可與搜尋、語言及翻譯狀態過濾同時使用，切換方案時會重設，只影響表格顯示。

## 1.8.0

### English

- Add quick in-place editing to the translation table ([#17](https://github.com/creamgod45/LanguageManage/issues/17)). Double-click a language value cell (or press F2) to edit it directly in the table without opening a dialog. The editor wraps long text and temporarily grows the row (up to eight lines) so long and multi-line values can be edited in place; press Enter or move focus away to save, Shift+Enter to insert a line break, or Esc to cancel. F2 is registered on the table itself because the default keymap binds it to Next Highlighted Error. Only that cell's locale file is written through the existing save RPC; unchanged values are skipped, and a missing locale value is created in the matching namespace file of that locale. Only a cell that joins several same-locale values is not edited in place (it would be ambiguous which value to overwrite); double-clicking it shows a status hint pointing to **Actions ▾ → Edit Selected** and never opens a dialog. The feature can be turned off in **Settings → Tools → LanguageManager → Translation table → Quick in-place editing** (enabled by default; it takes effect in open tool windows immediately). An edit in progress survives background table refreshes. While quick editing is on, the IDE expanded-cell preview is turned off for the translation table because its overlay covered long values and swallowed the double-click; hovering a truncated value shows its full text in a tooltip below the row instead, wrapped only when it would be wider than half of the IDE window or screen. A double-click is recognized from two presses on the same cell within the system double-click interval, because AWT counts clicks per window and a second press redispatched from an IDE popup above the cell arrived as a single click.
- Add **Visible Columns (n/m) ▾** to the translation table toolbar ([#21](https://github.com/creamgod45/LanguageManage/issues/21)). Each language column can be switched on or off, and the popup stays open so several languages can be toggled in one go; **Show All Languages** restores every column. The choice is remembered per project and per scheme, never changes a language file, and keeps the widths of the other columns. The analysis **Exclude naming formats** menu now uses the same keep-open popup, so several formats can be toggled without reopening it.
- Add a right-click context menu to the translation table ([#22](https://github.com/creamgod45/LanguageManage/issues/22)) with the same actions as **Actions ▾**. The pointed cell is selected first, so row actions always target the row under the pointer; right-clicking inside an existing multi-row selection keeps it for bulk actions.
- Fix **Add Translation** discarding everything typed when the key already exists ([#18](https://github.com/creamgod45/LanguageManage/issues/18)). The dialog now checks the key against the files of the selected namespace before closing and shows `Key "…" already exists in …` on the key field, so the key can be corrected without re-entering values. If the backend still rejects a save (for example, the key was added by another change in the meantime), the dialog reopens with the same namespace, key, and per-locale values.
- Keep translation keys exactly as typed in **Add Translation**, **Edit Selected**, **Rename Key**, and **Create Translation from Editor Selection**. Surrounding spaces may be intentional, so they are no longer removed silently; instead a warning below the key field appears while the key starts or ends with spaces (including full-width U+3000 spaces), explaining that `" app.name"` is saved as a different key from `app.name`. Blank keys are still rejected.
- Fix YAML and Properties round trips for whitespace and escape-like text: YAML now escapes tabs and carriage returns and decodes double-quoted escapes in one pass, so a value such as `C:\new` is no longer read back with a newline; Properties escapes every whitespace character in keys and at the start of values (for example U+3000) so it is not treated as a separator or dropped.

---

### 繁體中文

- 翻譯表新增快速直接編輯（[#17](https://github.com/creamgod45/LanguageManage/issues/17)）。雙擊語言值儲存格（或按 F2）即可在表格內直接編輯，不需開啟對話框；編輯器會自動換行並暫時加高該列（最多八行），過長與多行的值都能直接編輯；按 Enter 或移開焦點即儲存，Shift+Enter 換行，按 Esc 取消。F2 直接註冊在表格上，因為預設 keymap 將 F2 綁定為「下一個醒目提示錯誤」。只會透過既有儲存 RPC 寫入該儲存格所屬語言檔；值未變更時不寫入，缺少的語言值會建立在該語言相同 Namespace 的檔案中。只有合併多筆同語言值的儲存格不會直接編輯（無法判斷要覆寫哪一筆），雙擊時只會在狀態列提示改用「操作 ▾ → 編輯所選」，不會開啟任何視窗。此功能可在「Settings → Tools → LanguageManager → 翻譯表 → 快速直接編輯」關閉（預設開啟，變更會立即套用到已開啟的工具視窗）。編輯中的內容在背景重新整理表格時會保留。快速編輯開啟時，翻譯表會關閉 IDE 原生的儲存格展開預覽（其浮層會蓋住過長的值並吃掉雙擊），改以顯示在該列下方的 tooltip 呈現被截斷的完整文字；只有超過 IDE 視窗或螢幕一半寬度時才自動換行。雙擊改以「同一儲存格、兩次按下間隔在系統雙擊時間內」判斷，因為 AWT 以視窗計算點擊次數，第二下若落在儲存格上方的 IDE 浮層再轉送回表格，會被當成單擊。
- 翻譯表工具列新增「**顯示欄位（n/m）▾**」（[#21](https://github.com/creamgod45/LanguageManage/issues/21)）。可逐一開關各語系欄位，勾選時選單不會關閉，能連續切換多個語系；「全部顯示」可還原所有欄位。設定依專案與方案分別記憶，不會修改語言檔，也不影響其他欄位的寬度。分析頁的「**排除命名格式**」選單也改用相同的不關閉選單，可連續切換多個格式。
- 翻譯表新增右鍵內容選單（[#22](https://github.com/creamgod45/LanguageManage/issues/22)），功能與「**操作 ▾**」相同。會先選取游標所指的儲存格，row action 一定作用在該列；若在既有的多列選取範圍內按右鍵，則保留選取以進行批量操作。
- 修正「**新增翻譯**」在 key 已存在時會丟棄所有已輸入內容的問題（[#18](https://github.com/creamgod45/LanguageManage/issues/18)）。對話框關閉前會以 key 比對所選 Namespace 的檔案，並在 key 欄位顯示「Key「…」已存在於 …」，可直接修正 key 而不必重新輸入翻譯。若 backend 仍拒絕儲存（例如期間 key 已被其他變更新增），對話框會以相同 Namespace、key 與各語言值重新開啟。
- 「**新增翻譯**」、「**編輯所選**」、「**Key 改名**」與「**以編輯器選取範圍建立翻譯**」改為依輸入原樣保留 key。前後空白可能是刻意輸入，因此不再自動移除；key 開頭或結尾含空白（包含全形 U+3000 空白）時，欄位下方會即時顯示警告，說明 `" app.name"` 會以不同於 `app.name` 的 key 儲存。空白 key 仍會被拒絕。
- 修正 YAML 與 Properties 對空白及類跳脫文字的讀寫：YAML 會跳脫 Tab 與 CR `\r`，並以單次解析還原雙引號跳脫，`C:\new` 之類的值不再被讀回成換行；Properties 會跳脫 key 中所有空白字元及值開頭的空白（例如 U+3000），避免被當成分隔符號或遺失。

## 1.7.1

### English

- Stop dynamic-source document refresh work when no localization scheme is active, clear stale gutter icons and inlays when the active scheme is removed, and ignore IntelliJ intention/completion preview documents before scheduling UI work. This prevents `Side effect not allowed: INVOKE_LATER` errors while preserving updates for physical files opened in the current project.
- Keep the Kotlin JVM and serialization Gradle plugins aligned on 2.3.20 so the Fleet RPC compiler plugin loads with a compatible Kotlin compiler API during tests and packaging.

---

### 繁體中文

- 沒有作用中語言方案時停止 Dynamic Source 文件更新，移除作用中方案時清除舊的裝訂區圖示與 Inlay，並在排程 UI 工作前排除 IntelliJ intention／completion 預覽文件。此修正可避免 `Side effect not allowed: INVOKE_LATER` 例外，同時保留目前專案已開啟實體檔案的更新。
- 將 Kotlin JVM 與 serialization Gradle plugin 統一為 2.3.20，確保測試與打包時 Fleet RPC compiler plugin 會使用相容的 Kotlin compiler API。

## 1.7.0

### English

- Add **Operations → Add Namespace Files** for PHP and Java Properties schemes. Choose one tracked file as the structure reference, enter a dot-separated namespace, and preview the empty file that will be created for every locale in the same directory family. Apply uses SHA-256 preview verification, refuses existing targets, writes atomically, reloads the IDE files, and tracks every new file in the active scheme.
- Add **Operations → Delete Namespace Files**. Select one tracked PHP/Properties file as the namespace-family reference, review every locale file as a deletion Diff, then remove the unchanged files from disk and scheme tracking as one rollback-capable transaction. A scheme's final tracked file set cannot be deleted through this action.
- Add **Add Tracked Files** to the scheme dropdown. A path-selection dialog accumulates any number of file and folder choices before inspection, so separately selected locale roots such as `en` and `zh_TW` are all scanned and merged. Existing schemes can review parser format, locale, namespace, entry count, and errors, then add selected recognized files without recreating the scheme or changing its ID and settings.
- Make the Analysis header action/filter group responsive. Controls now wrap onto additional rows as the Tool Window narrows instead of being clipped beyond the visible area.
- Add an independent **PHP / Blade variable** analysis display exclusion for values such as `$name`, `${name}`, `{{ $name }}`, `{{ $id }}-hint`, expressions containing property/index access, and `{!! $html !!}`. It composes with the other naming filters and applies equally to the table and filtered CSV export.
- Add **Operations → Merge Translations** for consolidating two similar `namespace + key` rows. The target keeps existing locale values and receives only missing/blank values from the source; the source row is then removed. Recorded source usages can be redirected through an editable multi-file Diff, with Laravel-aware defaults such as `admin/customer.key` and an editable vendor/custom namespace reference.

---

### 繁體中文

- 新增「**操作 → 新增 Namespace 檔案**」，支援 PHP 與 Java Properties 方案。選擇一個列管檔案作為結構參考並輸入點分隔 Namespace 後，會預覽同一目錄家族中每個語言將建立的空白檔案。套用時會驗證 SHA-256、拒絕覆寫既有目標、原子寫入、重新載入 IDE 檔案，並將所有新檔加入目前方案追蹤。
- 新增「**操作 → 刪除 Namespace 檔案**」。選擇一個列管 PHP／Properties 檔作為 Namespace 家族參考，先以 Diff 檢查各語言的完整刪除內容，再將未變更檔案從硬碟及方案追蹤清單以可回復交易一起移除；方案最後一組追蹤檔不能由此操作刪除。
- 在方案下拉選單新增「**增加追蹤檔案**」。路徑選擇視窗可在檢查前持續累積任意數量的檔案與資料夾，因此分別選取 `en`、`zh_TW` 等語言根目錄時會完整掃描並合併。既有方案可檢視 parser 的格式、語言、Namespace、筆數及錯誤，再勾選可識別檔案加入追蹤；不必刪除重建方案，也不會改變方案 ID 與設定。
- 分析頁上方的操作／篩選按鈕群組改為自適應換行。Tool Window 縮窄時控制項會排列到下一列，不再超出可視區而消失。
- 分析顯示排除新增獨立「**PHP／Blade 變數**」條件，可排除 `$name`、`${name}`、`{{ $name }}`、`{{ $id }}-hint`、包含屬性／索引存取的運算式及 `{!! $html !!}`；可與其他命名格式聯集使用，並同步套用於表格與篩選後 CSV 匯出。
- 新增「**操作 → 合併翻譯**」，可將兩筆相近的 `namespace + key` 統一至同一來源。既有目標語系值優先保留，只有缺少／空白值由來源補上，之後移除來源列；已記錄的程式碼使用位置可透過可編輯多檔 Diff 導向目標，並預設理解 Laravel `admin/customer.key` 路徑格式，也允許調整 vendor／自訂 namespace 引用。

## 1.6.0

### English

- Add an **Analysis** Tool Window content tab at the same level as **Language Schemes**. Expensive analysis remains completely lazy: it starts only when the user manually switches to Analysis or requests **Analyze Again**, runs as a cancellable JetBrains background task, and never runs merely because a scheme reloads.
- Add incremental detection of likely untranslated hardcoded quoted text under the active scheme base path. The scan honors file and folder exclusions, skips managed language files, does not restrict candidates by filename extension, excludes ranges already covered by the scheme usage Regex, and reuses unchanged per-file results during later runs.
- Present every candidate location as `Value`, `File path`, `Line`, and `Col`, preserving separate rows for repeated values at different locations. Add search, confidence filtering, double-click navigation, 100-row pagination, progress counters, and separate statistics for scanned, cached, skipped, matched, candidate, unique, and high/medium/low-confidence totals.
- Add **Export Results** to save every location matching the current search text, confidence, and naming-format exclusions as UTF-8 CSV. Export includes all matching pages and safely quotes commas, quotation marks, and multiline values.
- Add independent multi-select display exclusions for plain English words, `camelCase`, `PascalCase / UpperCamelCase`, `snake_case`, `MACRO_CASE`, `kebab-case`, and `dot.case`. Checked naming conventions are combined as a union and update both the result table and export count immediately without rescanning.
- Bound the high-cost scan to 200,000 discovered files, 5 MB per source file, 32,768 characters per line, and 100,000 candidate locations. Binary, unreadable, oversized, and abnormally long-line files are skipped independently without failing the whole analysis.

---

### 繁體中文

- 新增與「語言方案」同級的 Tool Window「分析」頁籤。高成本分析採完整 lazy 流程：只有使用者手動切換到分析或按下「重新分析」才會啟動，並註冊為可取消的 JetBrains 背景任務；方案重新載入本身不會觸發分析。
- 新增作用中方案 base path 內的疑似未翻譯硬編碼引號文字增量分析。掃描會遵守檔案與資料夾排除規則、略過列管語言檔、不以副檔名限制候選檔案、排除已被方案使用率 Regex 覆蓋的範圍，並在後續分析重用未變更檔案的結果。
- 每個候選位置以 `Value`、`File path`、`Line`、`Col` 獨立列出；相同文字出現在不同位置時不會合併。支援搜尋、可信度篩選、雙擊導航、每頁 100 列、進度計數，以及掃描、快取、略過、命中、候選、唯一文字與高／中／低可信度等分項統計。
- 新增「匯出結果」，可將符合目前搜尋文字、可信度及命名格式排除條件的所有頁面位置儲存為 UTF-8 CSV，並安全處理逗號、雙引號與多行 Value。
- 新增可獨立多選的顯示排除條件：純英文單字、`camelCase`、`PascalCase / UpperCamelCase`、`snake_case`、`MACRO_CASE`、`kebab-case` 與 `dot.case`。勾選規則採聯集立即更新表格與匯出筆數，不需重新掃描。
- 高成本掃描限制為最多尋找 200,000 個檔案、單一來源檔 5 MB、單行 32,768 字元與 100,000 個候選位置。二進位、無法讀取、過大或異常長單行檔案只會個別略過，不會中斷整體分析。

## 1.5.7

### English

- Preserve the current translation-table page across manual reloads, background reloads, and state refreshes after key rename, add/edit/delete, AI translation, repair, normalization, and other mutations. Changing the search text, search mode, locale, or row filter still resets to page 1; a reduced result set safely clamps to its last valid page.
- Extend usage-scan exclusions from directories to both files and directories without breaking existing scheme settings. A bare name excludes matching files or directories at any depth, while a relative path excludes one exact file or an entire directory subtree.
- Add a JetBrains multi-selection file/folder picker to Scheme Settings and allow the Project view shortcut to accept mixed file and folder selections. Selected paths are stored relative to the active scheme scan base path; outside, unsafe, duplicate, and over-limit entries remain rejected or reported.

---

### 繁體中文

- 手動重新讀取、背景重新讀取，以及 Key 改名、新增／編輯／刪除翻譯、AI 翻譯、修復、正規化等 mutation 更新狀態後，翻譯表會保留使用者目前頁碼。搜尋文字、搜尋模式、語言或列篩選條件改變時仍會回到第 1 頁；若結果數量縮減，則安全調整至最後一個有效頁面。
- 使用率掃描排除清單由僅支援資料夾擴充為同時支援檔案及資料夾，且既有方案設定保持相容。單一名稱可排除任意層級的同名檔案／資料夾，相對路徑則可精準排除單一檔案或整個資料夾子樹。
- 方案設定新增 JetBrains 原生檔案／資料夾混合多選器，Project 檔案樹快捷操作也能同時接受檔案與資料夾。選取項目會轉成目前方案掃描基準路徑下的相對路徑；根目錄外、不安全、重複或超量項目仍會拒絕或回報。

## 1.5.6

### English

- Split non-invasive rule-card metadata and actions into two rows, preventing long source paths from forcing navigation and removal buttons beyond narrow Tool Window bounds.
- Add **Go to Marker Location** to every non-invasive dynamic-source rule card. It navigates with the form's current file, line, and column values, including edits that have not been saved yet.
- Fix `Write-unsafe context` after dynamic-source conversion and other file mutations. Cached IDE documents are now reloaded on the EDT with a write-safe non-modal transaction context instead of `ModalityState.any()`.
- Add safe two-way conversion between invasive `@languageManager` comment markers and non-invasive scheme rules. Conversion applies current form edits, verifies stale marker content, updates the source file and scheme state as one rollback-capable transaction, reloads the IDE document, invalidates usage cache, and recounts the active scheme.
- Add Language Manager gutter icons for both dynamic-source types in open editors. Invasive icons navigate to the marker; non-invasive icons open the Dynamic Sources Tool Window tab and scroll to the registered rule card.
- Add bulk key entry to both invasive marker and non-invasive dynamic-source forms. Users can paste newline-, comma-, semicolon-, or custom literal-delimited keys; order is preserved, duplicates are removed, and per-group safety limits are validated before save.
- Make both repeatable dynamic-source editors scrollable so large nested group/key forms remain usable without compressing or hiding input rows.
- Add IDE hover documentation for `@languageManager` markers and an **Edit Localization Dynamic Usage Marker** action in both the editor context menu and JetBrains floating code toolbar. The action recognizes copied markers under the caret, reopens the repeatable form, and replaces only the marker body while preserving its surrounding comment syntax.

- Add **Localization Manager → Create Translation from Selection** to the editor context menu. It is enabled only when text is selected and an active scheme exists, then opens one modal for the key, all locale values, and optional similar-text replacement assistance.
- Add ordered placeholder replacement conditions such as `__('%key%')` for `.php` and `@lang('%key%')` for `.blade.php`, plus framework suggestions. Conditions remain in insertion order and the first matching suffix wins; templates are treated only as data and never as Regex or executable code.
- Scan only the active scheme working directory, honor its exclusion list, skip managed language files, binary/invalid UTF-8 files and oversized source files, and cap candidate discovery. The match list is lazy: double-clicking a file generates its Diff only then.
- Add a final multi-file confirmation Diff that lists every affected path and its state. Generated language-file changes are read-only, source-code results are editable, and apply regenerates the preview, verifies the exact file set and SHA-256 hashes, then writes atomically with rollback.
- Run similar-text discovery as a cancellable JetBrains background task and show live modal/IDE progress for directory walking, suffix-matched file reads, match counts, and the current relative path. The scanner uses the active scheme base path and exclusions, stops after 100,000 visited files, and optimizes up to 1,000 exclusion entries with set/ancestor lookups.
- Add an explicit **Stop Scan** button beside **Preview Matches**. It cancels both the IDE progress task and RPC coroutine, reports the stopping/cancelled state, and never presents a partial candidate list as a completed result.
- Split scanning into one directory-planning pass and one content-search pass. After planning determines the exact suffix-matched file total, both progress bars switch to determinate `searched / total` and percentage display without walking the project twice.
- Keep scan progress, completion, cancellation, errors, and lazy Diff previews on the active modal's UI context. Background work can now update the open dialog immediately instead of waiting for the modal to close after the backend has already completed.
- Reload every successfully written language or source-code file through JetBrains VFS at the end of the mutation transaction. Target files are synchronously marked dirty and refreshed, and any cached IDE document is reloaded from its final disk content; scheme/cache metadata files are excluded.
- Add privacy-conscious lifecycle diagnostics for selection scans. Start, throttled progress, completion, cancellation, and failure logs include scheme/root, counts, suffixes, limits, relative position, duration, and truncation state without recording selected translation text or replacement templates.
- Add scheme renaming to **Scheme Settings**. The name and usage-scan settings are validated and saved together while the scheme ID, managed files, cache ownership, and isolation remain unchanged.
- Make the folder-based creation dialog's scheme-name field prominent and fully editable before creation. Shared validation trims the name and rejects blank, over-80-character, or control-character input in both file- and folder-based creation and settings.
- Split GitHub Issue Forms into dedicated English and Traditional Chinese versions for bug reports, feature requests, and format compatibility reports. The New Issue page now presents six clearly labeled templates plus separate English and Traditional Chinese user-manual links.
- Add editor shortcuts to search selected text in the active translation table, create a localization dynamic usage comment marker, or open the non-modal **Localization Dynamic Usage Sources** Tool Window tab. Creating either source no longer requires a text selection: the caret supplies line and column, while an optional selection still prefills keys.
- Add repeatable dynamic source rules and nested key groups with translation-key suggestions. Invasive comment markers and non-invasive scheme rules augment the normal Regex usage count/location results; saving rules invalidates cache and reloads the active scheme, and scheme import/export preserves the definitions.
- Fix final replacement applying only the last previewed candidate: checked inclusion is now independent from the highlighted lazy-preview row, so double-clicking one file cannot silently collapse a multi-file operation. Add preview/apply/write and VFS/document reload count logs, and resolve updated files through `VirtualFileManager` for UNC/WSL paths.
- Show a parameter-hint-style block inlay on the line above every valid non-invasive dynamic source in open editors, aligned with its registered code position. The label reports the distinct key count, hover details show method, location, groups, and keys, and clicking focuses the exact Dynamic Sources rule. Stale positions keep their gutter navigation but do not force an inlay into unrelated code.

---

### 繁體中文

- 在編輯器右鍵選單加入「**在地化管理器 → 以選取範圍建立翻譯文字**」。只有選取文字且目前方案已啟用時才能操作；同一個 Modal 可填寫 key、全部 locale 翻譯值，以及選填的類似文字替換輔助。
- 新增依加入順序執行的 placeholder 替換條件，例如 `.php` 使用 `__('%key%')`、`.blade.php` 使用 `@lang('%key%')`，並提供框架建議樣板。條件不會自動排序，第一個符合副檔名的條件優先；樣板只當作字串資料，不會被當成 Regex 或程式碼執行。
- 掃描範圍只限目前方案工作目錄，遵守排除清單並略過列管語言檔、二進位／無效 UTF-8 與過大程式碼檔案，同時限制候選數量。檔案清單採 lazy 流程，只有雙擊項目時才建立該檔案 Diff。
- 新增最終多檔再次確認 Diff，列出所有變更檔案位置與狀態。產生的語言檔維持唯讀，程式碼替換結果可編輯；套用時後端會重新計算預覽、核對完整檔案集合與 SHA-256，再以具回復機制的原子寫入完成。
- 類似文字搜尋改為可取消的 JetBrains 背景任務，Modal 與 IDE 背景進度會即時顯示資料夾走訪、符合副檔名檔案讀取、命中數與目前相對路徑。掃描沿用目前方案 base path 與排除清單，最多走訪 100,000 個檔案，且以集合／祖先路徑查找優化最多 1,000 筆排除條件。
- 在「預覽符合項目」旁新增明確的「**停止掃描**」按鈕，同時取消 IDE 背景任務與 RPC coroutine，顯示停止中／已取消狀態，且不會把未完成的候選清單當成完整結果。
- 將掃描拆成一次目錄規劃與一次內容搜尋。規劃取得符合副檔名的精確檔案總數後，Modal 與 IDE 進度條會切換為 determinate，顯示「已搜尋／總數」及百分比，且不需重複走訪專案。
- 掃描進度、完成、取消、錯誤及 lazy Diff 預覽會沿用目前 Modal 的 UI context。後端完成後可立即更新仍開啟的對話框，不再因等待 Modal 關閉才執行 UI 更新而停留在初始載入狀態。
- 所有成功寫入的語言檔或程式碼檔，會在 mutation 交易最後透過 JetBrains VFS 重新載入：精確標記目標檔案為 dirty、同步 refresh，並將 IDE 已快取的 document 從最終硬碟內容重載；方案與 cache 中繼檔不會納入。
- 新增兼顧隱私的掃描生命週期診斷 log。開始、節流後的進度、完成、取消與失敗會記錄方案／根目錄、統計、副檔名、安全上限、相對位置、耗時及截斷狀態，但不記錄選取原文或替換樣板。
- 在「**方案設定**」加入方案改名。方案名稱與使用率掃描設定會一起驗證並儲存，方案 ID、列管檔案、快取歸屬及隔離狀態皆維持不變。
- 將資料夾建立方案視窗的名稱欄位改為醒目且可完整編輯的獨立欄位。依檔案／資料夾建立及方案設定共用相同驗證：名稱會自動去除前後空白，並拒絕空白、超過 80 個字元或包含控制字元的輸入。
- 將 GitHub Issue Forms 的錯誤回報、功能需求與格式相容性拆分為獨立英文及繁體中文版本。New Issue 頁面會清楚顯示六份模板，並分別提供英文與繁中使用者手冊連結。
- 編輯器右鍵選單新增以選取文字精準／模糊搜尋翻譯表，以及建立在地化動態使用備註標記或開啟非 Modal「在地化動態使用來源」Tool Window 頁籤。建立來源不再要求選取文字，行／欄改由游標提供；若有選取內容仍會預填 key。
- 新增可重複的動態來源規則及巢狀 key 群組，並提供翻譯 key 建議。侵入式備註標記與非侵入式方案規則會併入原有 Regex 使用次數／位置；儲存規則會清除快取並重讀目前方案，方案匯入／匯出也會保留設定。
- 修正最終取代只套用最後預覽候選檔案：核取狀態與 lazy 預覽的反白 row 已分離，雙擊單檔不會再無聲縮減多檔操作。另新增預覽／套用／寫入及 VFS／Document 重載數量 log，並透過 `VirtualFileManager` 解析 UNC／WSL 更新檔案。

### 繁體中文（本次補充）

- 已開啟編輯器會在每個有效的非侵入式動態來源上一行顯示類似參數名稱提示的 block inlay，並與登錄的程式碼位置對齊。標籤顯示去重後 key 數量，懸停可查看方法、位置、群組及 key，點擊會定位到確切的「動態來源」規則；失效座標保留裝訂區導航，但不會把提示強行插入無關程式碼。
- 將非侵入式規則卡片的來源欄位與操作按鈕拆成兩排，避免長檔案路徑在較窄的 Tool Window 中把導航與移除按鈕擠出可視範圍。
- 每張非侵入式動態來源規則卡片新增「**前往標記位置**」，依表單當下的檔案、行、欄導航，尚未儲存的欄位調整也能先行確認。
- 修正動態來源轉換及其他寫檔操作完成後可能出現的 `Write-unsafe context`。IDE 快取文件現在會在 EDT 使用 write-safe 的非 Modal transaction context 重新載入，不再使用 `ModalityState.any()`。
- 侵入式 `@languageManager` 備註標記與非侵入式方案規則新增安全雙向轉換。轉換會套用目前表單內容、檢查 marker 是否已變更，以可回復交易同時更新來源檔與方案狀態，接著重新載入 IDE 文件、清除使用率快取並重算目前方案。
- 已開啟編輯器中的兩種動態來源都會顯示在地化管理器裝訂區圖示。侵入式圖示會前往 marker；非侵入式圖示會開啟「動態來源」Tool Window 頁籤並捲動定位已註冊的規則卡片。
- 侵入式備註標記與非侵入式動態來源表單皆新增批次加入 Key；可貼上以換行、逗號、分號或自訂純文字分隔符切割的內容，維持輸入順序、移除重複值，並於儲存前檢查每群組安全上限。
- 兩種可重複新增的動態來源編輯器都加入捲動面板，群組或 Key 較多時不再壓縮或遮蔽輸入欄位。
- `@languageManager` 標記新增 IDE 懸停說明，並在編輯器右鍵選單與 JetBrains 浮動式代碼工具欄提供「編輯在地化動態使用標記」。游標位於複製而來的有效標記時也能重新開啟表單；確認後只替換標記本體並保留外層備註語法。

## 1.5.5

### English

- Fix a serious logic error in the Project view **Exclude Folders from Current Scheme Scan** action: when the selection contained a folder that could not be excluded (the scan root itself or a folder outside the scan root), the backend threw and aborted the whole batch, so none of the other valid folders were excluded. Each folder is now classified independently—valid folders below the scan root are added while unexcludable ones are skipped and reported. Additions that fail validation (over-long or unsafe) or that would push the list past the 1,000-entry cap are likewise skipped instead of aborting: the folders that still fit are added and the rest are reported. The notification distinguishes added, partially-added (with a skipped count), skipped-only, and already-excluded outcomes. Directly editing the exclusion list in Settings keeps its strict over-limit validation, so the two paths stay separate.
- Surface per-file editability directly in the Rename Key preview dropdown. Each entry now shows an icon plus an "editable"/"read-only" tag—editable source-code files are highlighted and read-only language files are grayed—so the currently selected file's state is visible in the dropdown itself instead of only in the hint line below it. The hint line is retained and revalidated on selection so its longer read-only text no longer truncates.
- Extend **Rename Key** with an optional source-usage synchronization checkbox. When enabled, the backend validates cached Regex offsets against `oldKey` or `namespace.oldKey`, prepares language-file and source-code changes without writing, and shows one Diff before apply.
- Make the right side of matched source-code Diff entries editable while keeping generated language-file changes read-only. User-edited results are applied only after the backend regenerates the preview, verifies the exact file set and SHA-256 hashes, enforces size/control-character limits, and performs atomic writes with rollback.
- Show a dynamic Diff hint for the currently selected file: language-file changes are identified as read-only, while matched source-code changes explicitly indicate that the proposed content on the right can be edited.
- Keep cached usage-location records only in the backend and fetch them on demand after the user double-clicks a Usage cell. The RPC returns at most 100 deduplicated locations per page, so normal state updates and lazy line/column resolution no longer serialize and copy up to 250,000 location records into the frontend.
- Add a reproducible 12-locale memory regression test that uses the production JSON parser, production Regex usage scanner, and JOL retained-size measurement. The 96,000-entry reference run remains within default scheme limits and records both frontend retained memory and serialized RPC payload savings in `docs/performance_memory.md`.

---

### 繁體中文

- 修正 Project 檢視中「**從目前方案掃描排除資料夾**」的嚴重邏輯錯誤。批量選取包含掃描根目錄或根目錄外的資料夾時，現在會逐項處理：有效資料夾仍會加入排除清單，無法排除、不安全、過長或超出 1,000 筆上限的項目則會略過並回報，不再讓整批操作中止。通知會區分新增成功、部分新增、全部略過及已存在等結果；設定頁直接編輯排除清單時仍維持嚴格的上限驗證。
- 在 Key 改名預覽的檔案下拉選單中直接顯示每個檔案的可編輯狀態。可編輯的程式碼檔案與唯讀語言檔案會以圖示、文字標籤及不同樣式辨識，切換檔案時下方提示也會同步更新。
- **Key 改名**新增「同步程式碼使用位置」選項。啟用後，後端會依快取的 Regex 位置驗證 `oldKey` 或 `namespace.oldKey`，先產生語言檔與程式碼變更，再以單一 Diff 預覽確認。
- 符合的程式碼檔案可直接編輯 Diff 右側結果，產生的語言檔變更仍維持唯讀。套用前後端會重新建立預覽、核對完整檔案集合與 SHA-256、驗證內容大小及控制字元，並以具備回復機制的原子寫入完成變更。
- Diff 會依目前選取的檔案動態提示：語言檔案明確標示為唯讀，程式碼檔案則提示右側修改內容可以編輯。
- 使用位置紀錄只保留在後端快取；使用者雙擊「使用次數」欄位後才按需讀取。RPC 每頁最多回傳 100 筆去重後的位置，避免一般狀態更新與延遲計算行列位置時，將最多 250,000 筆紀錄序列化並複製到前端。
- 新增可重現的 12 種 locale 記憶體回歸測試，使用正式 JSON parser、Regex 使用率掃描器與 JOL retained-size 測量。96,000 筆翻譯的參考案例符合方案預設限制，並在 `docs/performance_memory.zh.md` 記錄前端保留記憶體與 RPC 序列化資料量的改善。

## 1.5.4

- Replace the internal/experimental `reportRawProgress` integration with the stable `Task.Backgroundable` and `ProgressIndicator` APIs. Cancellable stage text, detail text, exact fractions, and superseded-task cancellation are preserved without `RawProgressReporterHandle` or `RawProgressReporter` bytecode references.
- Raise each scheme's exclusion capacity from 100 to 1,000 entries and add comma/newline bulk entry. The Project file-tree context menu now contains **Localization Manager → Exclude Folders from Current Scheme Scan**, stores precise paths relative to the active scheme base path, disables itself without an active scheme, invalidates cache, and recounts safely.
- Add determinate load progress to the JetBrains background task and Tool Window status. The backend first counts eligible source files, then reports `preparation + language files + table build + source files + analysis + cache` as an exact step total through a dedicated lightweight RPC Flow.
- Add an on-demand **Usage Locations** table. Double-click a translation row's Usage cell to enable the tab and show only that key's cached source file, match offset, and occurrence records with 100-row pagination. Line and column are calculated only when a location is opened, cached afterward, and rejected if the source file changed after scanning.
- Show scheme switching and manual reloads as cancellable JetBrains background tasks. Starting a newer scheme load cancels the obsolete request, parser and usage-scan checkpoints stop work cooperatively, and a generation guard prevents stale rows, issues, or cache data from replacing the latest scheme. Tool Window status text now derives from backend busy state plus tracked UI operations, so completed or superseded jobs cannot leave a false loading indicator.
- Fix valid PHP language files being incorrectly reported as “missing a comma between PHP array items” when a translation uses static string concatenation such as `'first'."\n\n".'second'`; all string segments are now combined into one editable translation value.
- Add multiline PHP heredoc and nowdoc translation support. Delimiters are not limited to `TEXT`: any matching valid PHP identifier such as `EOT`, `HTML`, `MESSAGE_2026`, `<<<LABEL`, or `<<<'LABEL'` is supported and the content is treated as an ordinary translation value.
- Keep PHP parsing static and safe: variables, heredoc interpolation, function calls, non-string concatenation, and executable expressions remain rejected and PHP is never evaluated or included.
- Add an opt-in Laravel “Key only” recommended usage Regex that ignores uncertain package namespace and group prefixes. It captures `messages.uploading_file` from `__('filament::components/button.messages.uploading_file')` without changing table namespaces or existing exact-match behavior; projects should use it only when the increased recall is worth possible same-key false positives.

## 1.5.3

- Expand every JSON array scalar into an ordinary translation row (for example, `sections.0.items.3.title`) so table JOIN, search, editing, deletion, missing-value analysis, usage counts, and AI translation behave the same as scalar dictionary entries.
- Preserve and rebuild nested JSON array shapes on write, including empty arrays and arrays missing items in another locale; creating a locale now clears each expanded array translation independently.
- Add round-trip coverage for three 10-level examples with 100 objects each, plus a 10,000-object asymmetric-locale stress test to prevent crashes when one large language file is mostly missing from another locale.
- Support PHP language files organized in category subdirectories, such as `en/components/pagination.php`; locale detection identifies the parent language-code directory, namespaces retain the relative category path, and new locales preserve the same subdirectory structure.
- Align usage scanning with scheme Regex scope by removing hidden extension/file-type, 2,000-file, 512 KB, and 4,096-character line filters; custom and multiline patterns now run against complete regular-file content while managed language files and configured exclusions remain skipped.

## 1.5.2

- 插件顯示語言新增西班牙文（`es`）與泰文（`th`）明確選項及自動 IDE locale 識別，並補齊插件中繼資料、frontend UI、backend 診斷與七語言字典一致性測試。
- 「新增語言版本」改用一般文字欄位搭配明確開啟的語言代碼建議 Popup；輸入或刪除文字時不再重建 ComboBox model、搶選第一筆候選或自動回填，只有使用者選取候選才套用代碼。
- 修正「新增語言版本」在 Darcula／Dark Theme 開啟時，editable locale ComboBox 尚未安裝 UI editor，導致 `BasicComboBoxUI.getDisplaySize()` 於 EDT 拋出 NullPointerException。
- 「新增語言版本」的目標 locale 改為可自由輸入的自動完成欄位，列出 ISO 639 與常用 BCP 47 語言／地區／文字系代碼；使用者仍可輸入專案自訂代碼。
- 新增每個 locale 的選填語言備註，例如「墨西哥西班牙文、正式語氣」；備註保存於方案、支援匯入／匯出，並以受限 JSON 欄位帶入 AI 翻譯 Prompt 作為語言、地區、術語與語氣背景。
- Properties bundle locale 推導支援 `zh-Hant`、`sr-Latn`、`es-419` 等 BCP 47 script／numeric region tag，確保推薦代碼建立後仍能正確重新載入。
- 擴充中英文使用者手冊的 AI Provider、批量翻譯、Diff、多輪意見、語言代碼、安全限制與疑難排解說明。

## 1.5.1

- 修正部分 OpenAI-compatible 與 Anthropic 模型因固定傳送 `temperature=0.1` 而回傳 HTTP 400；Temperature 改為選填設定，預設留空時完全省略參數並使用 Provider／模型預設值，需要時才依 Provider 有效範圍送出。
- 重整 AI 翻譯 Modal：來源可選 Key 或任一語言（優先預設 `en`，沒有時使用 Key），逐列原文可在送出前編輯；目標語言支援多選，產生結果以每個目標語言一欄合併檢視，最後以同一份檔案 Diff 套用。
- 修正 AI 翻譯表格欄名引用不存在的字典 key 而顯示 `!column.namespace!`／`!column.key!`；「提出其他意見」按返回時會回到原 Diff 預覽，不再結束整個 AI 翻譯流程。
- 依 JetBrains 官方規範重製 Marketplace 與 Tool Window 圖示：Marketplace Logo 使用 40×40 SVG、36 px 圓形可視區與 2 px 透明安全邊界，並以小型原生向量取代過大的自動描圖 SVG。

## 1.5.0

- 主插件 descriptor 明確宣告 `com.intellij.modules.platform`，讓 Marketplace 依通用平台模組推導 IntelliJ IDEA、PhpStorm、WebStorm、PyCharm、DataGrip 等相容產品，不綁定單一語言 IDE。
- 新增 OpenAI-compatible 與 Anthropic Claude AI Provider 批量翻譯：API Token 使用 JetBrains PasswordSafe，最多一次處理 100 個 row，結果必須先檢視、編輯及確認檔案 Diff；Diff 可 Apply、取消或「提出其他意見 AI」，後者會帶入上一輪來源與翻譯上下文建立新一輪請求。單筆操作會以 Toast 提醒多選可節省 token。
- 「操作」新增「複製 key 到指定語言數值」，可對多個所選 row 一次套用。
- 使用率 Regex 新增 PHP、Spring／Java／Kotlin、ResourceBundle 與 JetBrains Plugin 推薦格式選單；Slim／Pixie 使用通用自訂 translator 格式，不假設框架內建 API。
- 修正多個使用率 Regex 與同一行重複呼叫只計為一次的問題；現在依實際 match 累加，並以捕獲位置與 key 去除不同 Regex 對同一段文字的重複命中。
- Marketplace、Plugin Manager 與 Tool Window Sidebar 圖示改用 LanguageManager 多語言圓形品牌標誌；提供 Light／Dark Theme 的 40×40 Marketplace 版本，以及 16×16、20×20 的 Light／Dark JetBrains Sidebar 完整變體。
- 新增與編輯翻譯改為同頁列出目前 namespace 的全部語言；外層使用可捲動面板，每個語言 textarea 固定保留三行／72 px 高度，不再被底部按鈕壓縮。
- 多語言表單改走單一批量 RPC：一次解析、先驗證全部 mutation、依序原子寫入並只 reload 一次；後續寫檔失敗時會嘗試還原已寫入檔案。

## 1.4.1

- 新增方案級語言內容載入預算：解析前限制單檔與方案總容量、解析過程限制單檔與方案總翻譯筆數，並在快取命中時重新驗證，降低未分類大型語言檔造成 OOM 的風險。
- IDE 新方案預設與 Tool Window 方案設定可分別調整四項載入上限；超限檔案會安全略過並顯示問題。
- JSON／YAML／PHP／Properties parser 在建立翻譯 map 時即停止超額筆數，JSON／PHP 另限制 128 層巢狀結構；過大結果不寫入磁碟 cache，避免序列化造成額外記憶體尖峰。

- 使用率 Regex 清單新增固定顯示的完整 placeholder 說明，新增／編輯視窗提供可直接修改的函式限定範例，並解釋 `(?<key>…)`、quote backreference 與非重疊 match 可能漏算的情況。
- 插件最低相容版本設為 JetBrains Platform build `253.5`（IntelliJ IDEA 2025.3.5），移除最高版本限制；記錄 Marketplace 對 2025.3.5～2026.2 RC 的相容性驗證結果。
- 顯示語言的明確選擇改由標準 ResourceBundle 依 locale 載入，修正 2025.3.5 平台忽略指定語言而回退英文的差異。
- IDE 全文搜尋改為所有格式只帶入實際 key，不再加入 PHP 檔名或 ResourceBundle bundle namespace。
- 翻譯操作新增「帶入計算次數格式於全文搜尋」：以目前 key 取代方案使用率 Regex 的 `(?<key>…)` 群組、移除最外層 `^`／`$`，並自動開啟 IDE Regex 搜尋模式。
- 修正使用率 Regex 帶入 Find in Files 時 `\Q...\E` 與反斜線可能被 IDE 二次跳脫而無法命中的問題；Regex 模式會先啟用，key 改為逐字元跳脫。
- Tool Window「新增方案」下拉選單新增「匯入方案設定」與「匯出方案設定」，使用有版本的可攜式 JSON。
- 匯出包含方案名稱、列管檔案、base path、Regex 與排除清單；專案內路徑自動轉為相對路徑，不匯出 cache、entries 或 issues。
- 匯入前顯示方案／檔案／解析路徑／識別結果預覽；缺失、超出專案根目錄或不安全路徑會禁止匯入。
- `Settings → Tools → LanguageManager` 保留穩定的插件顯示語言選項；方案設定改由 Tool Window 目前選取方案直接開啟。
- 每個方案可指定獨立的使用率掃描 base path；留白時仍使用目前 IDE 專案根目錄。
- 使用率判斷改為可編輯的 Regex 清單，支援 `(?<key>…)` 命名群組、第一個 capture group 或完整 match。
- 排除資料夾改為可編輯清單，保留 `.git`、`.idea`、`vendor`、`node_modules` 等預設項目，也可加入相對路徑。
- 儲存方案掃描設定後會淘汰該方案 cache 並在背景重新計算；舊 `schemes.json` 自動套用預設值。
- 移除 `SimpleListCellRenderer.create(...)`，避免 Plugin Verifier 的 scheduled-for-removal API 警告。
- Tool Window 原生「更多選項」保留單一「在地化管理器設定」入口，直接跳轉插件顯示語言設定頁。
- 設定快捷入口改為直接依 `Configurable` 類別定位，不再把 extension ID 當作顯示名稱搜尋；不同 IDE 顯示語言都能精準開啟插件頁面。
- Tool Window 新增「方案設定」按鈕，使用既有即時方案 state 顯示列管檔案、base path、Regex 與排除清單，不再由 Settings configurable 動態載入專案資料。
- 插件設定新增「新方案預設值」：可選目前專案或向上 1–10 層作為 base path，並持久化預設 Regex 與排除清單；檔案／資料夾兩種建立方案流程都會套用。
- 預設 Regex 改為辨識括號內引號包覆的 Unicode key；預設排除清單包含 Git、文件、依賴、Laravel storage/database、Gradle、建置產物、IDE 與 AI 設定目錄。
- 排除清單新增 `database`、`gradle`、`.gradle`、`build`、`out`、`dist`、`target`、`node_modules`、`.idea`、`.fleet`、`.vs`、`.settings`、`.metadata`、`nbproject`；舊版原廠預設自動遷移，不覆蓋自訂清單。
- 翻譯 key 不再限制為識別字格式，可使用含空格、Unicode 與標點的句子（例如 `Not powered on or not detected`）；仍禁止空白、控制字元與超過 256 字元。
- 預設使用率 Regex 同步支援含空格與標點的句子型 key。
- 翻譯表新增狀態篩選：全部顯示、缺少任一語言翻譯、使用次數為 0（可能未使用），並與搜尋、語言篩選及分頁共同作用。
- 進階設定新增隱藏「重複值」與「可能未使用」建議；隱藏後同步從問題表、狀態數量與全部批量處理中排除。

## 1.3.4

- 新增 JetBrains／Java ResourceBundle `.properties` 語言檔支援，可安全解析、編輯、正規化寫回及資料夾探索。
- 支援 base bundle 與 locale 後綴命名，例如 `LanguageManagerBundle.properties` 對應英文，`LanguageManagerBundle_zh_TW.properties` 對應繁體中文。
- 支援註解、`=`／`:`／空白分隔、續行、跳脫字元及 `\\uXXXX`；重複 key、空 key 與錯誤 Unicode escape 會回報 `PARSE_ERROR`。
- 「新增語言版本」可由 base bundle 產生例如 `LanguageManagerBundle_es.properties`，並保留相同 namespace 與 key 結構。

## 1.3.3

- 新增 `Settings → Tools → LanguageManager` 全域進階設定，可保留自動跟隨 IDE，或指定英文、繁中、簡中、日文、韓文；套用後會立即重建已開啟的插件工具視窗。
- 將所有模組的 JVM toolchain 與 bytecode target 從 Java 25 降為 IntelliJ Platform 261 要求的 Java 21，並使用 Gradle 官方 Foojay resolver 自動供應缺少的 JDK，避免 2026.1 最低執行環境無法載入插件 class。
- 移除 Kotlin 為 `ToolWindowFactory` 產生的相容橋接，排除 Plugin Verifier 回報的 4 次 deprecated API 與 6 次 experimental API 使用；並加入位元碼回歸測試。

## 1.3.2

- 修正 Marketplace 描述檔驗證：插件名稱改用合法的拉丁字元，並讓說明以前 40 字元以上的英文內容起首；IDE 內的多國語言名稱與操作介面不受影響。
- 修正翻譯表直接修改共用 renderer 顏色，造成滑鼠移動重繪時 Hover Row 誤沿用選取反色的問題。
- 整列高亮改由 JTable 原生 selection 狀態與 IDE Look & Feel 繪製，保留單一儲存格複製／貼上及 Light/Dark 主題支援。
- 翻譯編輯 Form 的 Value TextArea 起始高度調整為三行／72 px，超出內容仍可使用 ScrollPane 捲動。
- Sidebar Header 從固定 FlowLayout 改為回應式 Grid；Tool Window 變窄時控制項會自動換列並重新計算高度，避免水平擠壓或裁切。

## 1.3.1

- PHP 安全 parser 支援 Laravel 語言檔在 `return` 前使用 `declare(strict_types=1);`，修正官方簡中／繁中範例被誤判為「預期：return」。
- 仍只接受靜態 `return` array；其他 `declare` 指令、變數、函式呼叫與可執行 PHP 會繼續拒絕。

## 1.3.0

- 建立方案時可一次多選多個語言資料夾，例如 `en`、`zh_CN`、`zh_TW`，並合併識別結果。
- 資料夾識別 Popup 新增「增加資料夾」，重新掃描全部所選目錄並保留既有勾選狀態。
- 多資料夾掃描會以正規化完整路徑去重，整批最多識別 500 個支援檔案；重疊選取父目錄與子目錄不會產生重複資料。
- Laravel 目錄結構會以資料夾名稱作 locale、PHP 檔名作 namespace，讓不同語言的同名檔案可在翻譯表對照。
- 「新增語言版本」可從既有 locale 建立另一個完整語言版本，例如從 `en` 建立 `es`；一般翻譯值清空，JSON 陣列保留合法結構。
- 新語言建立前提供逐檔 Diff 預覽，確認目標檔不存在且內容未衝突後才安全建立檔案並加入目前方案。
- 編輯翻譯會直接使用目前點擊的 locale 儲存格，不再額外顯示重複的語言選擇 Popup。
- 翻譯編輯 Form 改為「標題｜輸入框」雙欄對齊版面，value 欄位可垂直延展並保留檔案切換功能。

## 1.2.1

- 修正編輯翻譯時切換目標檔案後，locale、namespace、key、value 與 entry ID 未同步更新的問題。
- 目標檔案沒有相同 key 時會顯示空白 value，確認後以新增翻譯處理，不會誤用原檔案 entry ID。
- 修正批量刪除以各語言 entry 數量取代所選 JOIN 列數，導致確認數量被放大的問題。
- 翻譯表選取任一儲存格時會高亮整列，並沿用 IDE 主題的 selection 顏色支援亮色與暗色模式。

## 1.2.0

- 「新增方案」改為下拉選單，可依單一／多個檔案或整個資料夾建立方案。
- 資料夾模式會在 backend 安全遞迴掃描 JSON、YAML/YML、PHP，並實際嘗試解析每個檔案。
- 新增識別確認視窗，顯示格式、語言、namespace、翻譯筆數與解析錯誤；只有成功識別且由使用者勾選的檔案會被納管。
- 資料夾掃描限制深度 16、最多 500 個支援格式檔案，並略過常見依賴、建置與快取目錄。

## 1.1.1

- 新增工具視窗「回報問題」外部連結，可直接開啟 GitHub Issue 建立頁面。
- 新增錯誤回報、功能需求與格式相容性三種 GitHub Issue Forms。
- 新增專案級 `AGENTS.md`，保存架構、安全、UI、多國語言、測試與 Git 工作原則。
- 新增使用者操作手冊與完整開發／需求文件導覽。

## 1.1.0

- 新增 JetBrains 標準日文（`ja`）、韓文（`ko`）與簡體中文（`zh_CN`）語言字典。
- 插件中繼資料、完整前端介面與後端診斷現在支援英文、繁體中文、簡體中文、日文及韓文。
- 多語言測試會比對所有字典與英文基準的資源鍵，避免任何按鈕、頁籤或錯誤訊息漏翻。

## 1.0.15

- 插件完整介面支援英文與繁體中文，包括工具視窗、按鈕、操作選單、頁籤、搜尋模式、表格欄位、分頁、狀態與對話框。
- Diff 預覽、剪貼簿提示、檔案選擇及問題處理流程皆改用在地化資源鍵。
- 後端解析錯誤、輸入驗證與翻譯品質建議加入英文／繁中資源包，並更新快取格式以重新產生在地化診斷。
- 新增前後端語言資源鍵一致性測試，避免翻譯漏鍵。

## 1.0.14

- 「修復/正規化」與問題處理在寫檔前顯示 IDE 雙欄 Diff 預覽，逐檔比較目前內容與修改後內容。
- 使用者可在預覽視窗選擇套用或取消；批量處理可切換檢視所有受影響檔案。
- 套用前再次驗證原檔 SHA-256，偵測預覽後的外部修改並拒絕覆蓋衝突。

## 1.0.13

- 插件名稱更新為「在地化管理器 (LanguageManager)」。
- 插件描述加入獨立的中文說明與 English Description 區段。
- 使用 JetBrains resource bundle 提供基礎英文與繁體中文插件中繼資料。

## 1.0.12

- 修正「問題與建議」表格的「處理」欄只有按鈕外觀、無法點擊互動的問題。
- 僅開放操作欄使用按鈕 editor，其餘診斷資料欄維持唯讀。

## 1.0.11

- 將翻譯表的新增、編輯、批量刪除、Key 改名與 IDE 全文搜尋收進「操作」下拉選單，縮短工具列寬度。

## 1.0.10

- 翻譯表選取任一儲存格後，可按「IDE 全文搜尋」開啟 PhpStorm 原生「在檔案中尋找」。
- 搜尋視窗會自動帶入 `namespace.key` 完整翻譯鍵，並以一般文字而非正規表示式搜尋。

## 1.0.9

- 翻譯表與問題表支援單一儲存格選取，同時保留 row 操作對象。
- `Ctrl+C` 僅複製選取儲存格；單欄多列會輸出逐行資料。
- `Ctrl+V` 可將文字貼入單一語言 value 儲存格，並拒絕貼入 Namespace、Key 或診斷欄位。

## 1.0.8

- 修正 JSON 使用完整句子作為 key 時，句點被誤判成巢狀路徑而造成的 key 階層衝突。
- JSON 寫回會保留原始 key path；字面句點與真正巢狀物件可正確區分。

## 1.0.7

- 問題與建議表加入每列「處理」按鈕。
- 支援多選批量處理與一鍵處理全部可安全修復項目。
- 空值可精準修復指定列，未使用鍵可確認後單筆或批量刪除。
- 格式錯誤可直接開啟來源檔案，其他建議可定位至 JOIN 翻譯表。

## 1.0.6

- 依據 PhpStorm client log 修正：不再於 project service constructor 同步載入方案或走訪 WSL 檔案系統。
- 既有方案改由可取消的背景 IO coroutine 載入，RPC 與工具視窗可立即完成初始化。

## 1.0.5

- 修正大型 WSL 專案建立方案時，使用率分析造成長時間無畫面回應的問題。
- 使用率分析改為單次 token 掃描，跳過 vendor、node_modules、storage、build 等目錄。
- 加入 parser cache format version，升級後會自動淘汰舊解析錯誤快取。
- 使用者操作開始時立即顯示處理中狀態，並將載入進度與錯誤寫入 IDE log。

## 1.0.4

- 翻譯表改為依 `namespace + key` JOIN，每種語言各自顯示為 value 欄位。
- 搜尋語言時仍保留相同翻譯鍵的其他語言欄位，便於並排比較。
- 加入翻頁控制，每頁最多顯示 100 個翻譯鍵。

## 1.0.3

- 支援 JSON array value；表格中以 JSON 顯示，寫回時保持 array 型別與巢狀內容。
- JSON array 可包含字串、數字、布林值、null、物件與其他陣列。

## 1.0.2

- 修正 split-mode content modules 載入不同 `kotlinx.serialization` runtime 所造成的 `KSerializer` class cast 錯誤。
- 插件不再打包 Kotlin serialization runtime，統一使用 IntelliJ Platform 提供的版本。

## 1.0.1

- 修正 IDE 未安裝 PHP、YAML 或 Properties 插件時，backend RPC provider 無法載入的問題。
- 語言格式解析器維持獨立實作，不再要求不必要的 IDE 語言插件。

## 1.0.0

- 支援 JSON、YAML 與 Laravel PHP 語言檔。
- 加入獨立方案、記憶體/磁碟快取與 split-mode RPC。
- 加入表格 CRUD、批量刪除、搜尋、語言篩選與 key 改名。
- 加入安全 parser、格式診斷、正規化修復及翻譯品質建議。
