# Калькулятор доходности вклада — Android App

## Сборка

```bash
JAVA_HOME=/opt/homebrew/opt/openjdk@17 ./gradlew assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

## Стек

- Kotlin, Jetpack Compose, Material 3
- AGP 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01, Gradle 8.9
- SDK: `/opt/homebrew/share/android-commandlinetools` (local.properties)
- Single-activity, без ViewModel, без навигации

## Структура

```
app/src/main/java/com/profitcalc/app/
├── MainActivity.kt          — точка входа, setContent
├── DepositCalculator.kt     — чистая логика расчёта (без Android-зависимостей)
└── ui/
    ├── DepositScreen.kt     — единственный экран: форма + итоги + таблица
    └── theme/
        ├── Color.kt
        ├── Type.kt
        └── Theme.kt         — Material 3, dynamic colors на Android 12+
```

## Логика расчёта (DepositCalculator.kt)

- `calculateDeposit(initialAmount, annualRatePercent, months, refinancing, monthlyAddition)`
- Без рефинансирования: процент всегда на первоначальную сумму
- С рефинансированием: процент на текущий баланс (капитализация)
- Пополнение добавляется со 2-го месяца перед начислением процентов

## Conventions

- Все UI-тексты на русском языке
- Состояние через `remember`/`mutableStateOf` прямо в composable
- Форматирование чисел: `String.format("%,.2f", value)`
