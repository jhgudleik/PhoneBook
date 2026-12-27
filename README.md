<div align="center">

# <img src="pic/telephone.png" alt="PhoneBook" width="38"> PhoneBook

**Телефонная книга для Android: Room + RecyclerView**

![Android](https://img.shields.io/badge/Android-24%2B-3DDC84?logo=android&logoColor=white)
![Java](https://img.shields.io/badge/Java-11-ED8B00?logo=openjdk&logoColor=white)
![Room](https://img.shields.io/badge/Jetpack-Room-4285F4?logo=android&logoColor=white)
![RecyclerView](https://img.shields.io/badge/UI-RecyclerView-green)
![Material 3](https://img.shields.io/badge/Material-3-6750A4)

<img src="pic/phonebook.gif" alt="Телефонная книга для Android" width="30%">
</div>

---

## О проекте

Простая и аккуратная телефонная книга: контакты хранятся в локальной базе **Room**, список отображается через **RecyclerView**, каждая карточка показывает **аватар, имя, телефон, email и telegram**.

## Возможности

- 📇 **Список контактов** — аватар (или цветной круг с инициалами), имя, телефон, email, telegram
- 🔍 **Поиск** — по имени, телефону, email и telegram прямо на главном экране
- ➕ **Добавление и редактирование** — отдельный экран с полями ввода
- 🖼 **Выбор аватара** — фото из галереи копируется во внутреннюю память приложения (разрешения на чтение галереи не нужны), автоматически уменьшается до 512 px
- 🗑 **Удаление** — с подтверждением; файл аватара удаляется вместе с контактом
- 📞 **Звонок** — по кнопке «Позвонить» вызов выполняется стандартными средствами телефона (`ACTION_CALL` с разрешением `CALL_PHONE`, при отказе — `ACTION_DIAL`)
- 💾 **Хранение данных** — Room/SQLite, при первом запуске база заполняется демо-контактами
- 🔄 **Автообновление** — список реагирует на изменения через `LiveData`, без ручного обновления
- 🎨 **Material 3** — светлая/тёмная тема, edge-to-edge

## Технологии

| Слой | Технология |
|---|---|
| Язык | Java 11 |
| Архитектура | MVVM-подход: `Repository`-слой отсутствует, UI подключён к DAO через `LiveData` |
| БД | Room 2.8.5 (`@Entity`, `@Dao`, `@Database`, `annotationProcessor`) |
| Список | RecyclerView 1.4.0 + собственный `Adapter` |
| UI | Material Components 1.14, ConstraintLayout |
| Фото | `ActivityResultContracts.GetContent` + собственный `ImageStore` |
| Минимальная версия | Android 7.0 (API 24) |

## Структура проекта

```
app/src/main/java/com/example/phonebook/
├── MainActivity.java          # Список контактов, поиск, диалог действий
├── ContactActivity.java       # Добавление / редактирование контакта
├── ContactAdapter.java        # Адаптер RecyclerView
└── data/
    ├── Contact.java           # Сущность Room (@Entity)
    ├── ContactDao.java        # DAO: запросы + LiveData
    ├── AppDatabase.java       # База данных (singleton) + демо-данные
    └── ImageStore.java        # Сохранение/загрузка/удаление аватаров
```

```
app/src/main/res/
├── layout/
│   ├── activity_main.xml      # Поиск + RecyclerView + FAB
│   ├── item_contact.xml       # Карточка контакта
│   └── activity_contact.xml   # Форма ввода
├── drawable/                  # Иконки и фоновые формы
└── values/                    # Строки (RU), цвета, темы
```

## Сборка и запуск

Через Android Studio:

1. Открыть проект в **Android Studio** (Ladybug/новее).
2. Дождаться Gradle Sync.
3. Выбрать эмулятор или устройство (API 24+).
4. Нажать **Run ▶**.

Через командную строку:

```powershell
.\gradlew.bat assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

## Просмотр базы данных

1. Запустите приложение в режиме **Debug**.
2. В Android Studio: **View → Tool Windows → App Inspection** → выберите процесс `phonebook`.
3. Откройте вкладку **Database Inspector** → `phonebook.db` → таблица `contacts`.

Или через Device File Explorer: `data/data/com.example.phonebook/databases/phonebook.db`.

> Аватары хранятся отдельными файлами: `data/data/com.example.phonebook/files/avatars/*.jpg`

---

<div align="center">
<sub>Сделано на Java + Room + RecyclerView</sub>
</div>
