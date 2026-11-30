# Carpathians

Kotlin Multiplatform (Compose Multiplatform) клієнт для туристичних походів Карпатами.
Цілі: **Android**, **Desktop (JVM)**, **Web (Wasm / JS)**.

REST API: другий варіант — відкритий тестовий API [DummyJSON](https://dummyjson.com/docs/auth) (авторизація `/auth/login`, `/auth/refresh`, `/auth/me`).

## Лабораторна робота №4

| Завдання | Де реалізовано |
|---|---|
| 1. Новий KMP проєкт | `androidApp`, `desktopApp`, `webApp`, `shared` |
| 2. Дизайн додатка | прототип у [`project/`](./project) (HTML/CSS/JS) — з нього взято палітру, шрифти, компоненти |
| 3. Кастомна тема (кольори, шрифти) | [`shared/.../theme`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/theme) — `CarpathiansTheme`, `Color.kt`, `Type.kt`, `Shape.kt`; шрифти в `composeResources/font` |
| 4. Kermit + multiplatform-settings | [`logging/AppLogger.kt`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/logging/AppLogger.kt), [`settings/AppSettings.kt`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/settings/AppSettings.kt) |
| 5. Екран знайомства з Pager (5 слайдів) | [`ui/onboarding`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/ui/onboarding) — `HorizontalPager` |
| 6. Локалізація UA / EN | `composeResources/values` (EN), `composeResources/values-uk` (UA), перемикач мови [`locale/`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/locale) |

### Тема
* Кольори з `project/style.css`: зелений primary `#4CAF50` / `#2E7D32`, темний «гірський» градієнт `#1B2E2B → #050A09`, напівпрозорі «скляні» поверхні.
* Шрифти:
  * **DM Serif Text** — фірмовий шрифт дизайну (логотип, «ADVENTURE»);
  * **Playfair Display** — заголовки (DM Serif Text не має кирилиці, тому для українського тексту використано близький serif);
  * **Arimo** — основний текст (метрично сумісний з Arial з дизайну).
* Компоненти: `RouteButton` (.route-button), `GradientButton` (.btn-login-custom), `GlassChip`, `PagerIndicator`, `BrandLogo`.

### Налаштування (multiplatform-settings)
`AppSettings` зберігає: чи пройдено онбординг, останню сторінку онбордингу, обрану мову, кількість запусків.
Сховище: SharedPreferences (Android), `java.util.prefs` (Desktop), `localStorage` (Web).

### Логування (Kermit)
Логи запуску, навігації, перегортання слайдів, зміни мови та налаштувань. Тег `Carpathians`.

### Онбординг
5 слайдів, що повторюють секції дизайну: Hero → Маршрути → Галерея → Спорядження → Запис у похід.
Паралакс фото, анімований індикатор, кнопки «Пропустити» / «Далі» / «Почати». Після завершення відкривається екран входу, а результат зберігається в налаштуваннях.

## Лабораторна робота №5

| Завдання | Де реалізовано |
|---|---|
| 1. Navigation 3 | `navigation3-ui` + `lifecycle-viewmodel-navigation3`; маршрути [`navigation/Route.kt`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/navigation/Route.kt), граф [`navigation/AppNavigation.kt`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/navigation/AppNavigation.kt) |
| 2. Koin | модулі та `initKoin()` у [`di/AppModule.kt`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/di/AppModule.kt); запуск у `CarpathiansApplication` (Android) і `main()` (Desktop, Web) |
| 3. multiplatform-settings | [`settings/AppSettings.kt`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/settings/AppSettings.kt) |
| 4. MVI онбордингу + use case | [`ui/onboarding`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/ui/onboarding) (`OnboardingContract`, `OnboardingViewModel`); [`domain/onboarding`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/domain/onboarding) (`CompleteOnboardingUseCase` …) → `OnboardingRepository` → [`data/onboarding/OnboardingRepositoryImpl`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/data/onboarding/OnboardingRepositoryImpl.kt) → `AppSettings` |
| 5–6. Екран авторизації, перехід з онбордингу | [`ui/auth/AuthScreen.kt`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/ui/auth/AuthScreen.kt); «Почати» / «Пропустити» → `Route.Auth` |
| 7–8. ViewModel головного екрана, вибір стартового екрана | [`ui/main/MainViewModel.kt`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/ui/main/MainViewModel.kt) + `IsOnboardingCompletedUseCase`: онбординг не пройдено → `Onboarding`, інакше → `Auth` |
| 9. Дизайн і MVI екрана авторизації | `AuthContract` / `AuthViewModel` |
| 9a. Валідація | [`domain/auth/validation`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/domain/auth/validation/CredentialsValidation.kt): імʼя — ≥ 3 символи, латиниця/цифри/`._-`; пароль — ≥ 6 символів, без пробілів |
| 9b. Дії клавіатури | імʼя: `ImeAction.Next` → фокус на пароль; пароль: `ImeAction.Done` → `AuthIntent.Submit` (та сама дія, що й кнопка «Увійти»). У формі реєстрації так само: «Далі» веде по полях, «Готово» на останньому = «Зареєструватися» |

### Архітектура
```
UI (Screen) ──Intent──▶ ViewModel ──▶ UseCase ──▶ Repository (interface) ──▶ RepositoryImpl ──▶ AppSettings
     ▲                     │
     └──── State / Effect ─┘
```
* `MviViewModel<State, Intent, Effect>` ([`core/mvi`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/core/mvi/MviViewModel.kt)) — стан у `StateFlow`, одноразові події (навігація, фокус поля, снекбар) через `Channel`.
* Кожен екран має `XxxRoute` (бере ViewModel з Koin, обробляє події) і stateless `XxxScreen`.
* Кожен запис Navigation 3 має власний `ViewModelStore` (`rememberViewModelStoreNavEntryDecorator`).
* Помилки валідації показуються після першої спроби входу, а далі оновлюються під час введення. Фокус переходить на перше поле з помилкою.
* Hero-екран з лабораторної №4 став основою екрана авторизації: той самий фон, ADVENTURE і хедер, плюс «скляна» форма входу (`.glass-login-modal` з дизайну).
* Back stack і сховище ViewModel створюються поза `AppEnvironment`, тому зміна мови не скидає ні поточний екран, ні введені дані.

## Лабораторна робота №6

| Завдання | Де реалізовано |
|---|---|
| 1. Ktor | `ktor-client-core`, `content-negotiation`, `auth`, `logging`; рушії: OkHttp (Android, Desktop), JS/fetch (Web) |
| 2. KSafe | `eu.anifantakis:ksafe`; екземпляр у `platformModule` (Android — з `Context`, Desktop/Web — з `appNamespace`) |
| 3. Мережевий стек авторизації | DTO — [`data/auth/remote/AuthDtos.kt`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/data/auth/remote/AuthDtos.kt); запити — [`AuthApi`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/data/auth/remote/AuthApi.kt); репозиторій — [`AuthRepositoryImpl`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/data/auth/AuthRepositoryImpl.kt); use case — [`domain/auth/AuthUseCases.kt`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/domain/auth/AuthUseCases.kt) (`LoginUseCase`, `GetCurrentUserUseCase`, `IsUserLoggedInUseCase`, `LogoutUseCase`, `ObserveSessionExpiredUseCase`) |
| 4. Безпечне збереження токенів | [`KSafeTokenStorage`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/data/auth/local/KSafeTokenStorage.kt) — AES-256-GCM; ключ в Android Keystore / сховищі ОС / WebCrypto |
| 5. Автоматичне оновлення токенів | [`HttpClientFactory.kt`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/data/auth/remote/HttpClientFactory.kt): Ktor `Auth { bearer { refreshTokens { … } } }` |
| 6. MVI екрана авторизації + use case | `AuthViewModel` викликає `LoginUseCase`; стан завантаження показується на кнопці «Увійти» |
| 7. Обробка помилок, снекбар через події | `AuthError` (`InvalidCredentials`, `Network`, `Server`, `SessionExpired`, `Unknown`) → `AuthEffect.ShowError` → `AppSnackbarHost` |
| 8. Домашня сторінка, перехід після входу | [`ui/home`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/ui/home) — привітання, дані з `/auth/me`, «ОБРАТИ МАРШРУТ», «Оновити профіль», «Вийти» |
| 9. Навігація з урахуванням авторизації | `MainViewModel`: онбординг не пройдено → `Onboarding`; є токени → `Home`; інакше → `Auth`. Якщо сесія закінчилась — повернення на `Auth` |

### Як працює оновлення токенів
1. Після входу (`POST /auth/login`) пара `accessToken` / `refreshToken` зашифровано зберігається через KSafe.
2. Ktor додає `Authorization: Bearer <accessToken>` до захищених запитів (`/auth/me`).
3. Access-токен живе **1 хвилину** (`expiresInMins = 1`), щоб оновлення було видно в логах.
4. На відповідь `401` Ktor викликає `POST /auth/refresh`, зберігає нову пару токенів і **повторює** початковий запит. Для користувача це непомітно.
5. Якщо refresh-токен недійсний, токени видаляються, `SessionEvents` надсилає подію, і застосунок повертає користувача на екран входу зі снекбаром «Сесія закінчилась».

Демо-акаунт DummyJSON: **`emilys` / `emilyspass`**.

## Лабораторна робота №7

Адаптивна розмітка екранів онбордингу та логіну за допомогою **WindowSizeClass**.

| Завдання | Де реалізовано |
|---|---|
| WindowSizeClass | бібліотека `material3-adaptive`: `currentWindowAdaptiveInfo().windowSizeClass`; визначення розмітки — [`ui/adaptive/ScreenLayout.kt`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/ui/adaptive/ScreenLayout.kt) |
| a. Онбординг | [`ui/onboarding/OnboardingScreen.kt`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/ui/onboarding/OnboardingScreen.kt): `OnboardingStacked` і `OnboardingTwoPane` |
| b. Логін | [`ui/auth/AuthScreen.kt`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/ui/auth/AuthScreen.kt): `when (layout)` з трьома варіантами |

### Як обирається розмітка
`WindowSizeClass` ділить вікно на класи за шириною (межі 600 і 840 dp) і висотою (межа 480 dp).
Функція `toScreenLayout()` перетворює його на один з трьох варіантів:

| Розмітка | Коли | Онбординг | Логін |
|---|---|---|---|
| `Compact` | ширина < 600 dp (телефон вертикально) | фото на весь екран, текст знизу | одна колонка: заголовок, форма, цитата |
| `Medium` | ширина 600–839 dp (планшет вертикально) | те саме, але більші шрифти й відступи | одна колонка, більший заголовок, ширша форма |
| `Expanded` | ширина ≥ 840 dp **або** ширина ≥ 600 dp при висоті < 480 dp (телефон горизонтально) | дві панелі: фото зліва, текст і кнопки справа | дві панелі: заголовок зліва, форма справа |

* Екрани не читають розмір вікна самі: `XxxRoute` викликає `currentScreenLayout()` і передає результат у stateless `XxxScreen(layout = …)`. Логіка (ViewModel, State, Intent) для всіх розміток одна.
* Частини екрана винесені в окремі функції (`OnboardingPageText`, `OnboardingControls`, `AuthFormPanel`, `AuthHero`), тому різні розмітки лише по-різному їх розставляють і код не дублюється.
* Телефон у горизонтальній орієнтації теж отримує дві панелі: інакше форма не вміщується по висоті.
* Тести: `ScreenLayoutTest` перевіряє межі класів, `AppFlowUiTest` проходить застосунок на розмірах 320×640, 360×760, 700×1000, 800×400 і 1000×720.

## Лабораторна робота №8

Домашня сторінка — пагінований список **вершин Карпат** (Говерла, Петрос, Піп Іван, Шпиці…), що відкривається одразу після входу. Пагінація на **Paging 3**, адаптивна розмітка **список-деталі**. Дані — власний набір застосунку (`PeaksDataSource`), що видається сторінками по `limit`/`offset`, тож демо працює й без інтернету.

| Завдання | Де реалізовано |
|---|---|
| 1. Залежності Paging | `androidx.paging:paging-common` + `paging-compose` (3.6.0-alpha01) у `commonMain` |
| 2. Джерело: одна сторінка | [`PeaksDataSource.page(limit, offset)`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/data/peaks/PeaksDataSource.kt); повертає `PeaksPage(items, total)` |
| 3. Репозиторій (без типів пагінації) | [`PeaksRepository.getPeaks`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/domain/peaks/PeaksRepository.kt) → `AuthResult<PeaksPage>`; реалізація [`PeaksRepositoryImpl`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/data/peaks/PeaksRepositoryImpl.kt). Домен і дані не знають про Paging |
| 4. Use case + DI | [`GetPeaksPageUseCase`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/domain/peaks/PeaksUseCases.kt), зареєстрований у `AppModule` |
| 5. PagingSource | [`PeaksPagingSource`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/ui/peaks/PeaksPagingSource.kt): `params.key` як offset, обчислює `nextKey` (null у кінці), помилку → `LoadResult.Error`, має `getRefreshKey` |
| 6. ViewModel | [`PeaksViewModel`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/ui/peaks/PeaksViewModel.kt): `Pager(PagingConfig(…))` з фабрикою PagingSource, назовні `pager.flow.cachedIn(viewModelScope)` |
| 7. UI | [`PeakListDetail`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/ui/peaks/PeakListDetail.kt): `collectAsLazyPagingItems()`, `LazyColumn` з `itemKey { it.id }`; стани `refresh`/`append` (індикатор, помилка + «Повторити» = `retry()`); оновлення = `refresh()` |
| 8–9. Адаптив + список-деталі | розмітка через `ScreenLayout` (лаба 7): на телефоні список на весь екран → тап відкриває деталі; на широкому вікні список і деталі у двох панелях |

Плюс на прохання: кнопка **«Онбординг»** у верхній панелі головного екрана показує онбординг знову (`Route.Onboarding` поверх `Home`, після завершення повертає на `Home`).

### Як працює пагінація
1. `PeaksViewModel` віддає `Flow<PagingData<Peak>>` з `Pager`, кешований у `viewModelScope`.
2. `LazyColumn` просить елементи; коли користувач доходить до кінця сторінки, Paging сам викликає `PeaksPagingSource.load` з наступним `key` (offset).
3. `PeaksPagingSource` викликає use case → репозиторій → `PeaksDataSource`, яке видає сторінку `limit` елементів від `offset`.
4. `nextKey` стає `null`, коли `offset + отримані >= total`, і підвантаження зупиняється.
5. Помилка завантаження → `LoadResult.Error` → у списку зʼявляється повідомлення з кнопкою «Повторити» (`retry()`).

**Типи Paging живуть лише у шарі представлення** (`ui/peaks`). Домен і дані оперують звичайними `Peak`, `PeaksPage` і `suspend`-функцією — як вимагає завдання.

## Що вміє застосунок

Шлях користувача: **онбординг → вхід / реєстрація → головна → маршрути → деталі маршруту → запис у похід**.

| Екран | Що працює |
|---|---|
| Онбординг | 5 слайдів (Pager), «Далі», «Пропустити», «Почати», перемикач мови |
| Вхід / Реєстрація | вкладки як у дизайні (`.glass-login-modal`); вхід через `POST /auth/login`, реєстрація через `POST /users/add`; валідація всіх полів |
| Головна | пагінований список вершин Карпат (Paging 3), список-деталі; привітання з `/auth/me`, кнопки «Онбординг», «Маршрути», «Вийти» |
| Маршрути | 8 маршрутів з дизайну, фільтр за складністю ([`ui/routes`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/ui/routes)) |
| Деталі маршруту | складність, довжина, тривалість, найвища точка, ключові точки з фото; «ВІДКРИТИ КАРТУ» відкриває mapy.cz |
| Запис у похід | форма з дизайну (імʼя, телефон, кількість осіб) з валідацією та підтвердженням |

* **Реєстрація.** DummyJSON — тестовий API: `/users/add` повертає створеного користувача, але не зберігає його, тому увійти новим акаунтом не можна. Після реєстрації застосунок повертає на вкладку входу й чесно про це повідомляє.
* **Маршрути** зберігаються локально ([`RoutesRepositoryImpl`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/data/routes/RoutesRepositoryImpl.kt)), бо в DummyJSON таких даних немає. Вони йдуть через той самий ланцюжок `Repository → UseCase → ViewModel (MVI)`.
* **Адаптивність.** [`FitText`](./shared/src/commonMain/kotlin/com/bodnar/carpathians/ui/components/FitText.kt) тримає заголовки, кнопки й логотип в одному рядку: на вузькому екрані шрифт зменшується, а не переноситься. Контент обмежено по ширині, тож на широкому вікні він не розтягується.

### Тести
`./gradlew :shared:jvmTest` (51 тест):
* use case'и, ViewModel'и всіх екранів, валідація, граф Koin;
* мережевий стек на `MockEngine`: успішний вхід, неправильний пароль, помилка сервера, відсутність мережі,
  автоматичне оновлення простроченого токена, завершення сесії, коли оновити не вдалося;
* збереження токенів у справжньому KSafe на JVM;
* [`PeaksPagingSourceTest`](./shared/src/commonTest/kotlin/com/bodnar/carpathians/PeaksPagingSourceTest.kt) — Paging: перша сторінка з `nextKey`, порожній `nextKey` у кінці, помилка → `LoadResult.Error`;
* [`AppFlowUiTest`](./shared/src/jvmTest/kotlin/com/bodnar/carpathians/AppFlowUiTest.kt) — наскрізний UI-тест: проходить увесь застосунок кліками
  на п'яти розмірах екрана (телефон, планшет, горизонтальний телефон, широке вікно) та зберігає знімки кожного кроку в `shared/build/screenshots`.

## Запуск

- Android: `./gradlew :androidApp:assembleDebug`
- Desktop: `./gradlew :desktopApp:run`
- Web (Wasm): `./gradlew :webApp:wasmJsBrowserDevelopmentRun`
- Web (JS): `./gradlew :webApp:jsBrowserDevelopmentRun`
- Тести: `./gradlew :shared:jvmTest`

Шрифти розповсюджуються за ліцензією SIL OFL 1.1 — див. [`licenses/`](./licenses).
