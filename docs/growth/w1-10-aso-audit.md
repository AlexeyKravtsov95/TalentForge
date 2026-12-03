# W1.10.1 · Аудит ASO для Google Play

**Дата проверки: 3 декабря 2026 года.** TalentForge 1.2.0 (7) позиционируется как мобильный калькулятор талантов WoW Forever. Основной сценарий карточки — выбрать класс, распределить очки и вернуться к сохранённому билду. Второй сценарий — найти старый билд и перенести совместимые ранги в копию для нового патча. Это позиционирование опирается на функции приложения и открытые материалы конкурентов. Эффект на органический трафик предстоит измерить. [Ключевые запросы](w1-10-keywords.md) · [Baseline](w1-10-acquisition-baseline.md)

## 1. Что подтверждено в 1.2.0

Цель сверена с исходниками `main` на `8a47413f` и записанными QA-проверками релизных функций. Это аудит исходников и имеющихся свидетельств для RC. Подтверждение подписанного артефакта, обновления на физическом устройстве и публикации ведётся в W1.09. Тексты рассчитаны на production OTA ON. [Версия в Gradle](../../mobile/composeApp/build.gradle.kts#L692) · [Состояние W1.09](../release/w1-09-android-1.2.0-rc.md)

| Утверждение | Фактическое поведение и источник |
| --- | --- |
| Девять классов | Выбор одного из девяти классов сразу открывает редактор. Для класса доступны три вкладки специализаций. [Проверка первого билда на Android](../qa/w1-02-first-user-journey.md#маршрут-и-результаты) · [Выбор класса][class-picker] |
| Мобильное редактирование | Перемещение и масштабирование дерева, выбор таланта и просмотр рангов и требований, отдельные кнопки расхода и возврата очков. Show переводит к одному непосредственному требованию, сохраняя число потраченных очков. [Проверка первого билда](../qa/w1-02-first-user-journey.md#маршрут-и-результаты) · [Редактор][editor] |
| Локальная библиотека и автосохранение | Редактор передаёт изменения координатору автосохранения. Запись хранится на устройстве. Именованный билд можно снова открыть с Home или из All Builds после перезапуска. [Автосохранение][autosave] · [Репозиторий][storage] · [Проверка перезапуска](../qa/w1-02-first-user-journey.md#маршрут-и-результаты) |
| Поиск, сортировка, фильтры и избранное | Поиск работает по названиям билдов и классов. Доступны сортировка по последнему изменению, имени или классу, фильтр класса и режим «Только избранные». Избранное отмечается на карточке. [All Builds][all-builds] · [Поиск][search] · [Сортировка][sort] |
| Копирование билда на новый патч с сохранением оригинала | Действие доступно для билда со старого патча, когда на устройстве активна более новая версия и есть нужные данные. Предпросмотр показывает результат для совместимых рангов, а подтверждение создаёт отдельную запись. Исходная запись сохраняется. [Сценарии полного, частичного и заблокированного переноса](../qa/w1-04-build-migration.md) · [Диалог][migration] |
| Обмен билдами | Из редактора и библиотеки можно скопировать или отправить текстовый код TalentForge. При импорте по коду доступен предпросмотр перед добавлением. Для предпросмотра нужна версия данных билда. [Реализация обмена](../build-sharing.md#9-ui-integration-m5share2) · [Экран импорта][import] |
| OTA-обновления талантов | Production-сборка скачивает проверяемые обновления данных в приложении через интернет. Для обновления данных установка новой версии приложения не требуется. Появление каждого патча в OTA зависит от доступности данных и релиза каталога. [W1.09 RC](../release/w1-09-android-1.2.0-rc.md) · [Включение OTA](../ota/android-production-enablement.md) · [Android OTA runtime][ota] |
| Офлайн-доступ | Редактор и библиотека используют встроенные и уже загруженные данные. Для открытия или предпросмотра билда с отсутствующей версией может требоваться загрузка через интернет. [Разрешение версии][historical] · [Политика OTA](../legal/ota-on/README.md) |
| EN/RU | Локализованы интерфейс и основные сценарии редактора и библиотеки. В карточке обещаны языки интерфейса. Полнота переводов текстов талантов зависит от версии данных. [QA EN/RU](../qa/w1-02-first-user-journey.md#матрица-проверок) · [Русские ресурсы][russian] · [Пример покрытия текстов](../research/forever-1.60.1.70938-ruRU-coverage.md) |
| Без рекламы и обязательной регистрации | Редактор, библиотека и получение данных доступны без аккаунта. Рекламный SDK и экран входа отсутствуют в проверенной реализации. [Production OTA privacy, §1–2](../legal/ota-on/README.md) · [Текст About][about-copy] · [Каталог зависимостей](../../mobile/gradle/libs.versions.toml) |

## 2. Мобильные конкуренты

Срез от 2026-12-03. Функции ниже заявлены разработчиками в карточках или на официальных сайтах продуктов. Установка и инструментальное тестирование чужих приложений не проводились.

| Продукт и платформа | Что заявлено | Вывод для карточки TalentForge | Источник, проверенный 2026-12-03 |
| --- | --- | --- | --- |
| Companion for WoW Forever · Android | Калькулятор классов, сохранение билдов и обмен ссылками. Также маршруты прокачки, задания, экипировка и подземелья. После начальной загрузки данных заявлена работа офлайн. Карточка указывает рекламу и покупки. | Показать редактор и сохранённые билды в первых двух кадрах. Эти задачи у конкурента входят в более широкую карточку справочника. | [Google Play](https://play.google.com/store/apps/details?id=com.phoenix.forevercompanion&hl=en-US) |
| WOW Forever Companion · Metaforge Gaming, Android | База предметов, заданий и NPC, карта и калькулятор девяти классов. Запоминает последний билд каждого класса и делится ссылкой на веб-дерево Metaforge. Заявлены офлайн-доступ к ранее открытым данным и реклама. | Показать библиотеку нескольких билдов, избранное и перенос в копию. Поддержка девяти классов сама по себе встречается у нескольких продуктов. | [Google Play](https://play.google.com/store/apps/details?id=app.metaforge.wowforever&gl=us) |
| WoW Forever Codex · Android | Офлайн-справочник предметов, рецептов и талантов с локальными билдами девяти классов. Карточка описывает рекламу и лимит в один билд на класс в базовой версии. Codex+ снимает эти ограничения. Аккаунт не нужен. | Подтвердить ценность локальной библиотеки кадром с несколькими билдами и честно сообщить об отсутствии рекламы. | [Google Play](https://play.google.com/store/apps/details?id=com.xerxz.forevercodex) |
| Ragetusk · Android и iOS | Сохраняет планы на устройстве, включает классовые и Legacy-деревья, планы экипировки и справочники. Для сохранённых планов и встроенных гайдов заявлен офлайн-доступ. Рыночные данные требуют сети. | Локальные планы и офлайн-доступ уже есть в сегменте. Для TalentForge показать предпросмотр переноса рангов и две отдельные записи. | [Сайт приложения](https://www.ragetusk.com/app) · [Google Play](https://play.google.com/store/apps/details?id=com.edgecase.ragetusk) · [App Store](https://apps.apple.com/pl/app/ragetusk-wow-forever-guide/id6819124144) |

## 3. Веб-продукты

| Продукт | Что показывает веб-страница | Вывод для карточки TalentForge | Источник, проверенный 2026-12-03 |
| --- | --- | --- | --- |
| Wowhead Forever Talent Calculator | Калькулятор классовых талантов. Wowhead отдельно сообщал об обновлении деревьев к запуску с изменениями Rogue и Warrior. | Использовать понятное название задачи «talent calculator» в описании и показать мобильные кнопки управления очками. | [Калькулятор](https://www.wowhead.com/forever/talent-calc) · [Сообщение об обновлении](https://www.wowhead.com/forever/news/wowheads-talent-calculator-for-wow-forever-updated-for-launch-class-changes-383714) |
| ForeverSpec | Калькулятор девяти классов со шкалой уровня и ссылками на билды. Сайт публикует готовые билды, гайды по классам и прокачке. | Подчеркнуть редактирование собственных билдов и повторное открытие из библиотеки. | [Калькулятор](https://foreverspec.com/talent-calculator/) · [Главная страница](https://foreverspec.com/) |
| ForeverMeta | Калькулятор с выбором расы и уровня. Сборку можно передать ссылкой, кодом или списком талантов. Есть новости и гайды. | Уточнить формат «текстовый код TalentForge» и использовать кадр обмена внутри приложения. Кодовый обмен встречается и в веб-инструментах. | [Калькулятор](https://forevermeta.me/en/builder) · [О проекте](https://forevermeta.me/en/about) |
| Ragetusk · веб-версия | Калькуляторы классов входят в сайт с гайдами, экипировкой, заданиями, аукционом и планированием персонажа. | Сравнивать веб-версию по задаче планирования, а мобильную карточку Ragetusk учитывать отдельно. | [Сайт](https://www.ragetusk.com/) |

Общие функции сегмента — классовые деревья, сохранение или обмен билдом, иногда офлайн-доступ. Для TalentForge приоритетны первые кадры с редактором, локальной библиотекой и выбором класса. Предпросмотр переноса и сохранённый оригинал показывают конкретную пользу при смене патча. Это вывод о выборе содержания карточки на основе перечисленных материалов.

## 4. Карточка к согласованию

- **Вариант A** — название и описания без сторонних товарных знаков, с оговоркой о независимости. Это базовый вариант по правилам репозитория.
- **Вариант B** — называет WoW Forever в описаниях, сохраняет нейтральное название приложения и добавляет именную оговорку. Использование зависит от одобрения по LR-2 и решения владельца.
- LR-1 и связанные требования к игровым материалам и скриншотам действуют для обоих вариантов. Статусы сверяются с действующей [юридической записью](../release/google-play/readiness.md#6-legal-constraints-m5legal1).

Оба варианта готовы для ревью с подсчитанными длинами 30/80/4000. Продолжение W1.10.2 описано в чек-листе из восьми кадров для каждой локали. [EN](../release/google-play/store-listing-en.md) · [RU](../release/google-play/store-listing-ru.md) · [Порядок кадров](../release/google-play/assets-checklist.md#4-w1102-phone-screenshot-sequence)

[class-picker]: ../../mobile/composeApp/src/commonMain/kotlin/io/github/alexeykravtsov95/talentforge/ui/newbuild/NewBuildScreen.kt
[editor]: ../../mobile/composeApp/src/commonMain/kotlin/io/github/alexeykravtsov95/talentforge/ui/tree/TalentTreeBuildScreen.kt
[autosave]: ../../mobile/composeApp/src/commonMain/kotlin/io/github/alexeykravtsov95/talentforge/ui/library/BuildAutosaveCoordinator.kt
[storage]: ../../mobile/shared/src/commonMain/kotlin/io/github/alexeykravtsov95/talentforge/data/builds/LocalBuildRepository.kt
[all-builds]: ../../mobile/composeApp/src/commonMain/kotlin/io/github/alexeykravtsov95/talentforge/ui/builds/AllBuildsScreen.kt
[search]: ../../mobile/composeApp/src/commonMain/kotlin/io/github/alexeykravtsov95/talentforge/ui/builds/BuildLibrarySearch.kt
[sort]: ../../mobile/composeApp/src/commonMain/kotlin/io/github/alexeykravtsov95/talentforge/ui/builds/BuildLibrarySorting.kt
[migration]: ../../mobile/composeApp/src/commonMain/kotlin/io/github/alexeykravtsov95/talentforge/ui/builds/BuildMigrationDialog.kt
[import]: ../../mobile/composeApp/src/commonMain/kotlin/io/github/alexeykravtsov95/talentforge/ui/share/ImportBuildScreen.kt
[ota]: ../../mobile/composeApp/src/androidMain/kotlin/io/github/alexeykravtsov95/talentforge/ui/ota/OtaRuntime.android.kt
[historical]: ../../mobile/composeApp/src/commonMain/kotlin/io/github/alexeykravtsov95/talentforge/ui/ota/HistoricalDatasetResolver.kt
[russian]: ../../mobile/composeApp/src/commonMain/composeResources/values-ru/strings.xml
[about-copy]: ../../mobile/composeApp/src/commonMain/composeResources/values/strings.xml#L325
