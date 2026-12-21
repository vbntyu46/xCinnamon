# Cinnamon × Miuix (HyperOS) — редизайн

Весь интерфейс переведён на дизайн-систему **Miuix** (`top.yukonga.miuix.kmp`, v0.9.4) —
https://compose-miuix-ui.github.io/miuix/

## Зависимости
* `gradle/libs.versions.toml`: `miuix = "0.9.4"`, `miuix-ui`, `miuix-preference` (артефакты `*-android`).
* `app/build.gradle.kts`: `implementation(libs.miuix.ui)`, `implementation(libs.miuix.preference)`.

## Что сделано
| Область | Было (Material 3 Expressive / NekoBites) | Стало (Miuix) |
|---|---|---|
| Тема | `DynamicMaterialExpressiveTheme` | `MiuixTheme` + `ThemeController` (Light/Dark, Monet от цвета чата). Material-токены выводятся из цветов Miuix (`core/ui/Theme.kt`) |
| Типографика | Google Sans Flex 750 | Шкала Miuix (17sp основной, 14sp подписи), нормальные веса |
| Главные вкладки | плавающая панель поиска + «таблетки» | `TopAppBar` с большим сворачивающимся заголовком, поиск Miuix `TextField` под заголовком, нижний `NavigationBar` |
| Настройки | NekoBites Settings* | `Scaffold` + `TopAppBar` + `SmallTitle` + `Card` + `SwitchPreference` / `ArrowPreference` / `BasicComponent` |
| Диалоги | `AlertDialog` | `WindowDialog` (выезжает снизу, кнопки HyperOS на всю ширину) |
| Меню | `DropdownMenuPopup`/`DropdownMenuGroup` | `WindowListPopup` + `ListPopupColumn` + `DropdownImpl` |
| Нижний лист | `ModalBottomSheet` | `WindowBottomSheet` |
| Кнопки | M3 Button/IconButton с морфингом форм | Miuix `Button` (16dp), серые вторичные, синие основные, `MiuixIndication` |
| FAB | NekoBites `AnimatedFab` | Miuix `FloatingActionButton` |
| Прогресс | волнистые индикаторы | `LinearProgressIndicator`, `CircularProgressIndicator`, `InfiniteProgressIndicator` |
| Чекбоксы | M3 Checkbox / RadioButton | Miuix `Checkbox` |
| Формы | `MaterialShapes` (cookie, clover…) | круги / скруглённые прямоугольники |
| Списки | «пружинящие» карточки с масштабом | строки HyperOS, сгруппированные карточки 16dp |
| Звонок | ButtonGroup / ToggleButton | круглые кнопки с подписями, красная кнопка сброса |
| Номеронабиратель | | прозрачные клавиши, крупный номер, зелёная кнопка вызова |
| Сплэш / окно | коричневый фон | `#F7F7F7` / `#000000` (как Miuix `surface`) |

## Где лежит слой Miuix
`app/src/main/java/com/sosauce/cinnamon/core/ui/miuix/`
* `MiuixCompat.kt` — кнопки, `AlertDialog` → `WindowDialog`, FAB, `LoadingBox`, `NoXFound`.
* `MiuixSettings.kt` — `MiuixPage`, `SettingsGroup`, `SettingsSwitch`, `SettingsClickable`, `SettingsPicker`, `SelectableTile`…
* `MiuixMenus.kt` — `MiuixDropdownPopup`, `MiuixMenuItem`.
* `MiuixTextField.kt` — поле ввода с хромом Miuix и слотами placeholder/label/иконок.

Экранам достаточно импортов из этого пакета, логика (ViewModel, телефония, БД, DataStore) не менялась.

## Сборка
```
./gradlew assembleDebug
```
Проект редактировался без запуска Gradle (не было JDK и доступа к Maven). Если компилятор
укажет на мелкие расхождения API Miuix, они будут в файлах из `core/ui/miuix/`.
