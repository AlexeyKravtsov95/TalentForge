# W1.10.3 · Organic Launch

TalentForge Android **1.2.0 (7)** · Google Play · Mythweld Discord

## 1. Выложить карточку Google Play

1. Согласуйте с владельцем **вариант A** для обеих локалей и комплекты графики. Тексты и изображения проходят проверку, предусмотренную в исходных материалах. Запишите согласование в журнал. [Требования к материалам и согласованию](../release/google-play/assets-checklist.md#5-checklist)
2. Откройте в Play Console приложение `io.github.alexeykravtsov95.talentforge`. В **Production** сверьте `1.2.0 (7)` и доступность релиза. Владелец уже подтвердил rollout 100%. Для обновления карточки используйте **Grow users → Store presence → Main store listing**. [Подтверждение в базовом замере](w1-10-acquisition-baseline.md#публичный-срез-до-изменения-карточки)
3. Для каждой локали выберите её в редакторе карточки. Если локали ещё нет, добавьте её через **Manage translations → Select languages**. Скопируйте из раздела варианта A название, краткое и полное описание целиком, сохраняя абзацы. [Справка Play Console по локализации](https://support.google.com/googleplay/android-developer/answer/9844778)

   | Локаль | Ожидаемое название | Все три поля для копирования |
   | --- | --- | --- |
   | `en-US` | TalentForge: Talent Planner | [Variant A · App name, Short description, Full description](../release/google-play/store-listing-en.md#2-variant-a--trademark-free) |
   | `ru-RU` | TalentForge: Билды талантов | [Вариант A · Название, краткое и полное описание](../release/google-play/store-listing-ru.md#2-вариант-a--без-сторонних-товарных-знаков) |

4. В **Graphics** загрузите Feature Graphic и замените набор **Phone screenshots** восемью кадрами выбранной локали в порядке 01–08. Внесите alt text из таблицы для каждого файла. Сверьте язык, порядок и тексты в редакторе и сохраните обе локали. [Справка Play Console по графике](https://support.google.com/googleplay/android-developer/answer/9866151)
5. В **Publishing overview** проверьте, что к отправке подготовлены изменения основной карточки для обеих локалей, и нажмите **Send for review**. При включённом **Managed publishing** дождитесь одобрения и опубликуйте готовые изменения через **Publish changes**. При стандартной публикации изменения появятся автоматически после одобрения. [Справка Play Console по публикации](https://support.google.com/googleplay/android-developer/answer/9859654)
6. После публикации откройте публичные страницы [en-US](https://play.google.com/store/apps/details?id=io.github.alexeykravtsov95.talentforge&hl=en_US) и [ru-RU](https://play.google.com/store/apps/details?id=io.github.alexeykravtsov95.talentforge&hl=ru) вне Console. Сверьте три текстовых поля с вариантом A и восемь кадров с таблицей, включая язык и порядок. Если веб-страница не показывает Feature Graphic, проверьте поверхность Google Play, где он отображается. При необходимости повторите проверку на Android с соответствующим языком устройства. Убедитесь, что ru-RU показывает внесённый вручную текст и русские изображения. Запишите ссылки на доказательства и время первого публичного подтверждения по каждому набору. Если элемент нельзя подтвердить, отметьте его `NOT AVAILABLE` и повторите проверку перед анонсом.
7. Зафиксируйте **T0**, когда текст A стал публичным в обеих локалях. Если локали обновились в разное время, берите более позднюю дату появления текста. Для текстов и графики предусмотрены отдельные строки по каждой локали. Внесите фактические даты появления обоих наборов, даже если они разошлись. Если точный момент появления неизвестен, укажите первое публичное наблюдение и подпишите его в журнале. После проверки обеих локалей владелец публикует анонсы и добавляет ссылки на сообщения в журнал.

### Графика en-US

| Порядок | Файл | Alt text |
| --- | --- | --- |
| Feature Graphic | [feature-graphic.png](../release/google-play/assets/w1-10-2/en-US/feature-graphic.png) | TalentForge banner with a branching gold talent tree on a dark background and the text Talent build planner. |
| 01 | [01-talent-tree.png](../release/google-play/assets/w1-10-2/en-US/01-talent-tree.png) | Frost mage talent tree with 14 points spent and rank controls visible |
| 02 | [02-saved-builds.png](../release/google-play/assets/w1-10-2/en-US/02-saved-builds.png) | Saved mage builds filtered by class, with search, sorting and a starred build |
| 03 | [03-choose-class.png](../release/google-play/assets/w1-10-2/en-US/03-choose-class.png) | All nine classes available when creating a build |
| 04 | [04-locked-talent.png](../release/google-play/assets/w1-10-2/en-US/04-locked-talent.png) | Locked Arcane Meditation talent with its description, prerequisite and Show action |
| 05 | [05-patch-copy-preview.png](../release/google-play/assets/w1-10-2/en-US/05-patch-copy-preview.png) | Patch copy preview showing Elemental Precision reduced from rank five to three |
| 06 | [06-patch-copy-created.png](../release/google-play/assets/w1-10-2/en-US/06-patch-copy-created.png) | Original Frost Control build and its 71139 copy in the same library |
| 07 | [07-share-code.png](../release/google-play/assets/w1-10-2/en-US/07-share-code.png) | Frost Control share sheet with its text code and a Copy code button |
| 08 | [08-talent-data-update.png](../release/google-play/assets/w1-10-2/en-US/08-talent-data-update.png) | About screen showing downloaded talent data 1.60.1.71139 and an up-to-date status |

### Графика ru-RU

| Порядок | Файл | Alt text |
| --- | --- | --- |
| Feature Graphic | [feature-graphic.png](../release/google-play/assets/w1-10-2/ru-RU/feature-graphic.png) | Тёмный баннер TalentForge с золотым деревом талантов и подписью «Калькулятор талантов». |
| 01 | [01-talent-tree.png](../release/google-play/assets/w1-10-2/ru-RU/01-talent-tree.png) | Дерево талантов ледяного мага с 14 очками и кнопками изменения ранга |
| 02 | [02-saved-builds.png](../release/google-play/assets/w1-10-2/ru-RU/02-saved-builds.png) | Сохранённые билды мага с поиском, сортировкой и отметкой избранного |
| 03 | [03-choose-class.png](../release/google-play/assets/w1-10-2/ru-RU/03-choose-class.png) | Все девять классов на экране создания билда |
| 04 | [04-locked-talent.png](../release/google-play/assets/w1-10-2/ru-RU/04-locked-talent.png) | Недоступная Чародейская медитация с описанием, требованиями и кнопкой Показать |
| 05 | [05-patch-copy-preview.png](../release/google-play/assets/w1-10-2/ru-RU/05-patch-copy-preview.png) | Предпросмотр копии на новый патч со снижением ранга Точности стихий с пяти до трёх |
| 06 | [06-patch-copy-created.png](../release/google-play/assets/w1-10-2/ru-RU/06-patch-copy-created.png) | Исходный Frost Control и его копия для патча 71139 в одной библиотеке |
| 07 | [07-share-code.png](../release/google-play/assets/w1-10-2/ru-RU/07-share-code.png) | Экран отправки Frost Control с текстовым кодом и кнопкой Копировать код |
| 08 | [08-talent-data-update.png](../release/google-play/assets/w1-10-2/ru-RU/08-talent-data-update.png) | Экран О приложении с актуальными данными талантов версии 1.60.1.71139 |

## 2. Анонсы для Mythweld Discord

Скопируйте каждый блок целиком в `#announcements` после проверки обновлённой карточки на обоих языках. Пример с Frost Control взят из [скриншотов релиза](../release/google-play/assets/w1-10-2/README.md#галерея-скриншотов).

### EN

```text
TalentForge 1.2.0 is live on Google Play!

Taking a build into a new patch? Open its menu in your build library and preview which ranks will carry over. Our Frost Control mage build carried over 12 of 14 points. Confirm the copy and the original stays in your library.

https://play.google.com/store/apps/details?id=io.github.alexeykravtsov95.talentforge&hl=en_US

Tried it? Tell us how it went in #talentforge-support.
```

### RU

```text
TalentForge 1.2.0 уже в Google Play!

Переносите билд на новый патч? Откройте его меню в библиотеке и посмотрите, какие ранги перенесутся. Например, в билде мага Frost Control перенеслось 12 из 14 очков. Подтвердите создание копии, и исходный билд останется в библиотеке.

https://play.google.com/store/apps/details?id=io.github.alexeykravtsov95.talentforge&hl=ru

Попробовали? Расскажите, как прошло, в #talentforge-support.
```

## 3. Журнал запуска и данные для W1.10.4

Владелец заполняет журнал по факту. Используйте дату и время `ГГГГ-ММ-ДД ЧЧ:ММ` и указывайте часовой пояс с UTC-смещением. Для Discord скопируйте ссылку на каждое сообщение. Расходы указывайте суммой с валютой, включая `0` после подтверждения отсутствия расходов. Неподтверждённые или недоступные значения оставляйте `NOT AVAILABLE`.

| Событие | Дата и время | Часовой пояс | Ссылка или подтверждение | Расходы и валюта |
| --- | --- | --- | --- | --- |
| Выбранный вариант текста | — | — | Вариант B, с упоминанием WoW Forever. Подтверждён по публичным карточкам en-US и ru-RU | — |
| Production 1.2.0 (7), подтверждение владельцем | 2026-12-03, время NOT AVAILABLE | NOT AVAILABLE | [Baseline, rollout 100%](w1-10-acquisition-baseline.md#публичный-срез-до-изменения-карточки) | — |
| Первое публичное подтверждение текстов B en-US | 2026-12-04 15:49 | UTC+07:00 | [Публичная карточка en-US](https://play.google.com/store/apps/details?id=io.github.alexeykravtsov95.talentforge&hl=en_US) | — |
| Первое публичное подтверждение текстов B ru-RU | 2026-12-04 15:49 | UTC+07:00 | [Публичная карточка ru-RU](https://play.google.com/store/apps/details?id=io.github.alexeykravtsov95.talentforge&hl=ru) | — |
| Графика en-US появилась публично | NOT AVAILABLE | NOT AVAILABLE | NOT AVAILABLE | — |
| Графика ru-RU появилась публично | NOT AVAILABLE | NOT AVAILABLE | NOT AVAILABLE | — |
| T0 карточки | 2026-12-04 15:49 | UTC+07:00 | Первое публичное подтверждение новых текстов в обеих локалях. Точное время появления неизвестно | — |
| Анонс EN/RU в Mythweld Discord | 2026-12-04 15:58 | UTC+07:00 | [Один пост на английском и русском](https://discord.com/channels/1566057491232718901/1566060986522402856/1578334587778768988) | NOT AVAILABLE |
| Всего расходов на запуск | — | — | NOT AVAILABLE | NOT AVAILABLE |

Владелец подтвердил, что английский и русский анонсы опубликованы одним сообщением. Время публикации определено по идентификатору сообщения Discord.

### Сопоставимые периоды Play Console

Исторический ориентир W1.10.1 за **2026-11-03…2026-11-30** — 84 посетителя, 27 уникальных кликов по установке, CTR 32%, 82 посетителя основной карточки и конверсия основной карточки 29,3%. 32 установки относятся к отдельному интервалу **2026-11-05…2026-12-02**. Выгрузите оба отчёта заново за сопоставимые окна вокруг T0. [Базовый замер W1.10.1](w1-10-acquisition-baseline.md)

Переведите T0 в часовой пояс отчётов Play Console. Для обоих отчётов используйте 28 полных календарных дней до T0 (`D−28…D−1`) и 28 после (`D+1…D+28`), где D — календарный день T0 в часовом поясе отчёта. Границы включительные. Сохраните настройки обоих отчётов и повторите их без изменений в следующем окне. Срезы по языку устройства и стране задаются отдельно. Если сопоставимый показатель недоступен, запишите `NOT AVAILABLE`.

| Поле | 28 дней до T0 | 28 дней после T0 |
| --- | --- | --- |
| Даты начала и конца включительно | NOT AVAILABLE | NOT AVAILABLE |
| Часовой пояс отчётов | NOT AVAILABLE | NOT AVAILABLE |
| Отчёт по карточке и фильтры (карточка, язык устройства, страны, источники, состояние установки, новые и вернувшиеся пользователи) | NOT AVAILABLE | NOT AVAILABLE |
| Общая статистика и фильтры (страны, источники и прочие применённые срезы) | NOT AVAILABLE | NOT AVAILABLE |
| Ссылки на выгрузку карточки и общей статистики | NOT AVAILABLE | NOT AVAILABLE |

| Показатель | 28 дней до T0 | 28 дней после T0 | Цель за 28 дней |
| --- | --- | --- | ---: |
| Посетители карточки (`Visitors`) | NOT AVAILABLE | NOT AVAILABLE | 200 |
| Уникальные клики по кнопке установки (`Unique install button clicks`) | NOT AVAILABLE | NOT AVAILABLE | — |
| CTR кнопки установки (`CTR` для Install) | NOT AVAILABLE | NOT AVAILABLE | — |
| Посетители основной карточки (`Default store listing visitors`) | NOT AVAILABLE | NOT AVAILABLE | — |
| Конверсия основной карточки (`Default store listing conversion rate`) | NOT AVAILABLE | NOT AVAILABLE | 35% |
| Установки (`Installs` из общей статистики) | NOT AVAILABLE | NOT AVAILABLE | 50 |

Переносите CTR установки и конверсию основной карточки из соответствующих срезов. Если Console показывает только общий CTR по Install, Open и Pre-register или убрала сопоставимую метрику конверсии, в соответствующей строке оставьте `NOT AVAILABLE`. Для `Installs` используйте тот же диапазон дат из общей статистики. [Определения метрик Play Console](https://support.google.com/googleplay/android-developer/answer/9859173)

Для W1.10.4 отметьте события, попавшие в окна замера, включая релиз 1.2.0, смену графики, оба анонса и изменения доступности по странам. Если доступны одинаковые срезы по Play search и explore, приложите их к выгрузкам. Сравнение покажет общую динамику за запуск.
