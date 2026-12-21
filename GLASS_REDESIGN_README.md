# Cinnamon: редизайн в стиле Liquid Glass

> **v2 (как в CZero / ZeroUI):** на страницах — настоящее жидкое стекло Kyant0 `backdrop`
> (линза с преломлением и хроматической аберрацией, желейный отклик на нажатие):
> нижняя панель `LiquidBottomTabs` с перетаскиваемым индикатором, FAB, кнопки верхней панели,
> поиск, тулбары, панель выделения, панель набора номера. Диалоги и шторки — miuix GlassDialog /
> GlassBottomSheet. Код стекла адаптирован из ZeroUI (Apache-2.0), см. THIRD_PARTY_NOTICES_GLASS.md.

Новый интерфейс собран **только из стеклянных компонентов** `miuix-glass`
(https://compose-miuix-ui.github.io/miuix/components/glass/). Обычные, нестеклянные
компоненты miuix не используются.

Библиотека: `top.yukonga.miuix.kmp:*-android:0.9.5-rc01`. Это последняя версия на Maven Central,
где есть модуль glass. Сам модуль пока экспериментальный.

---

## 1. Установка (около 2 минут)

```bash
# 1) распаковать архив в корень репозитория Cinnamon (с заменой файлов)
unzip -o cinnamon-liquid-glass.zip -d /path/to/Cinnamon

# 2) один раз запустить скрипт интеграции (можно запускать повторно, ничего не сломается)
cd /path/to/Cinnamon
python3 scripts/apply_glass_redesign.py --dry-run   # показать изменения
python3 scripts/apply_glass_redesign.py             # применить

# 3) Sync Gradle → ./gradlew assembleDebug
```

Что делает скрипт:

| Файл | Изменение |
|---|---|
| `gradle/libs.versions.toml` | `miuix = "0.9.5-rc01"` и библиотеки ui / material / blur / glass |
| `app/build.gradle.kts` | 4 строки `implementation(libs.miuix.*)` |
| `AndroidManifest.xml` | `tools:overrideLibrary="top.yukonga.miuix.kmp.blur"`: у приложения minSdk 26, а у miuix-blur 33 |
| Activity с `setContent` | `CinnamonTheme {` меняется на `CinnamonGlassApp {` (тема и корневой хост стекла) |
| **Все остальные экраны** | `import androidx.compose.material3.Scaffold` и `AlertDialog` заменяются псевдонимами стеклянных drop-in-аналогов |

Без Python: те же правки можно сделать руками по таблице.

---

## 2. Архитектура стекла

```
MainActivity
└─ CinnamonGlassApp
   ├─ CinnamonTheme ─ Material3 (контент) + MiuixTheme (стекло), обе от одного seed-цвета
   └─ GlassRoot ─ корневой Miuix Scaffold (хост для GlassDialog / GlassBottomSheet)
      └─ [запись LocalOverlayBackdrop: всё приложение, включая панели]
         └─ NavDisplay
            └─ Экран: GlassScaffold
               ├─ topBar / bottomBar / FAB  ← стекло читает LocalPageBackdrop
               ├─ [запись LocalPageBackdrop: только контент страницы + непрозрачный фон]
               └─ GlassOverlayLayer         ← GlassPopup-меню поверх всей страницы
```

Принцип из документации miuix соблюдён: стекло никогда не сэмплирует само себя.
Панели лежат вне записи страницы, диалоги и их scrim лежат вне корневой записи.

Новые файлы находятся в `core/ui/glass/`:

| Файл | Содержимое |
|---|---|
| `GlassLocals.kt` | `LocalPageBackdrop`, `LocalOverlayBackdrop`, `GlassIcon`, `isGlassDark()` |
| `GlassScaffold.kt` | Замена Material3 `Scaffold` с той же сигнатурой: запись фона и хост оверлеев |
| `GlassRoot.kt` | Корневой хост и `CinnamonGlassApp` |
| `GlassOverlayHost.kt` | `GlassOverlay { }`: выносит поп-апы в полноэкранный слой, как требует GlassPopup |
| `GlassDialogs.kt` | `CinnamonGlassDialog` (сам анимирует вход и выход даже при вызове через `if (show)`), `GlassAlertDialog` (замена AlertDialog), `CinnamonGlassSheet` (GlassBottomSheet) |
| `GlassControls.kt` | `MainGlassTopBar`, `GlassSearchCapsule`, `GlassMenuButton`/`GlassSortingMenu` (GlassPopup), `GlassPillButton` (GlassCard), `GlassToolbarAction` |

---

## 3. Что поменялось на экранах

### Сообщения, Контакты, Звонки
- **Сверху:** `GlassTopAppBar` с большим заголовком, который сворачивается при прокрутке.
  Кнопки `GlassIconButton`: сортировка/фильтры и настройки.
- **Сортировка и фильтры** (направление, аккаунты контактов, тип звонков) открываются
  в `GlassPopup` с галочками `GlassPopupItem`. Раньше это было Material-меню.
- **Снизу:**
  - капсула поиска: `GlassFloatingToolbar` + `GlassTextField`, по-прежнему привязана
    к `TextFieldState` из ViewModel;
  - `GlassNavigationBar` с 4 вкладками. Индикатор можно тянуть пальцем.
  - Справа от капсулы вкладок стоит `GlassFloatingActionButton` («+»). Когда кнопка
    недоступна, ширина капсулы анимируется.
- **Режим выделения:** панель превращается в два стеклянных тулбара
  `( ✕ 3 )  ( 📌 🗄 🗑 )`, у кнопок есть стеклянный отклик на нажатие (`glassPress`).
- **«Архив» / «Голосовая почта»:** пилюли на `GlassCard`.

### Набор номера
- Плавающая стеклянная панель (`Modifier.glassPanel`) поверх списка контактов.
- Клавиши — `GlassCard`, долгое нажатие на «0» вводит «+».
- Номер набирается в `GlassTextField`, назад и backspace — `GlassIconButton`,
  вызов — `GlassFloatingActionButton`.

### Диалоги
- Выбор SIM, выбор номера, удаление одной или нескольких переписок →
  `GlassDialog`, строки на `GlassCard`, кнопки `GlassDialogButton` (удаление с ролью
  Destructive).
- **Все остальные `AlertDialog` приложения** после работы скрипта рендерятся
  на поверхности GlassDialog.

### Общие компоненты (их подхватывают все экраны, где они используются)
`ToolbarSkeleton` → `GlassFloatingToolbar`; `CuteSearchbar2` / `SimpleSearchbar` → стеклянная
капсула; `ScreenSelection` → `GlassNavigationBar`; `SortingDropdownMenu` → `GlassPopup`;
`SelectedBarSurface` / `SelectedBarActions` → стеклянные тулбары.
Публичные сигнатуры сохранены, поэтому неизменённые экраны продолжают компилироваться.

### Тема
К Material3 добавлена `MiuixTheme` (Monet, Spec2025). Она строится от того же seed-цвета,
поэтому цвет конкретного чата (`ChatColor`) окрашивает и стекло.

---

## 4. Ограничения и что проверить

1. **Сборка не запускалась.** Код писался по документации miuix 0.9.5-rc01 и исходникам
   Cinnamon с GitHub. Проверены только баланс скобок, импорты и вызовы (статическая проверка).
   Если какое-то имя в rc-версии отличается (например, пакет `ThemeColorSpec` или параметр
   `ThemeController`), Android Studio подскажет исправление через Alt+Enter.
2. **Типы-дженерики восстановлены по смыслу**, потому что при выгрузке исходников с GitHub
   они терялись: `LazyPagingItems<CuteConversation>`, `SweetSelectState<CuteContact>` и т.п.
   Если где-то тип называется иначе, ошибку покажет компилятор.
3. **Эффект стекла работает на Android 13+** (нужен `RuntimeShader`). На Android 8–12
   стекло автоматически заменяется непрозрачной заливкой, интерфейс остаётся рабочим.
4. **Режим AMOLED:** у Monet в miuix нет AMOLED-варианта. Контент остаётся чёрным,
   стекло берёт тёмную палитру.
5. **Производительность:** две записи фона (страница и корень). На флагманах это незаметно,
   на слабых устройствах стоит проверить экран чата.
6. **Что осталось перевести вручную (код был мне недоступен):**
   - экран переписки: поле ввода сообщения. Если оно построено на `ToolbarSkeleton`,
     стекло уже применится; иначе стоит обернуть его в `GlassFloatingToolbar` + `GlassTextField`;
   - `ModalBottomSheet` → `CinnamonGlassSheet`;
   - Material `DropdownMenu` на внутренних экранах → `GlassMenuButton`;
   - кнопки внутри `confirmButton`/`dismissButton` у старых AlertDialog остаются Material.
     Для полного стекла их стоит заменить на `GlassDialogButton`, как в `DeleteConversationsDialog.kt`.
7. **Не размещайте стеклянные тулбары внутри `content` GlassScaffold:** там они начнут
   сэмплировать сами себя. Им место в `topBar` / `bottomBar` / `floatingActionButton`.
