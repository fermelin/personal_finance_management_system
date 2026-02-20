# Personal Finance CLI (Java 17, Maven)

Консольное приложение для управления личными финансами:
- несколько пользователей (регистрация/вход по логину и паролю);
- доходы/расходы по категориям;
- бюджеты на категории расходов;
- статистика (общая и по категориям/набору категорий);
- оповещения (перерасход бюджета по категории, расходы > доходов);
- вывод в терминал или в файл;
- переводы между пользователями;
- хранение данных в памяти, сохранение кошелька в файл при выходе, загрузка при входе.

## Запуск
```bash
mvn -q -DskipTests package
java -jar target/personal-finance-cli-1.0.0.jar
```

Данные хранятся в папке `data/` рядом с jar:
- `data/users.json` — реестр пользователей (логин + хэш пароля)
- `data/wallet_<login>.json` — кошелёк пользователя

## Команды (все аргументы можно брать в кавычки)
- `help`
- `register <login> <password>`
- `login <login> <password>`
- `logout`
- `add-category <category>`
- `set-budget <category> <amount>`
- `income <category> <amount> [comment]`
- `expense <category> <amount> [comment]`
- `stats` — общие суммы + бюджеты/остатки
- `stats-categories <cat1> <cat2> ...` — суммы по выбранным категориям
- `output console`
- `output file <path>`
- `transfer <toLogin> <amount> [comment]`
- `exit`

## Пример
```
register ivan 123
login ivan 123
add-category "Коммунальные услуги"
set-budget "Коммунальные услуги" 2500
expense "Коммунальные услуги" 3000
stats
exit
```
