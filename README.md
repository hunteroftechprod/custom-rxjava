# Custom RxJava

Собственная упрощённая реализация библиотеки RxJava на Java 17.

## Описание проекта

Данный проект демонстрирует основные принципы реактивного программирования с использованием паттерна Observer.

В рамках проекта реализованы:

- Observable-потоки
- Observer-интерфейс
- Операторы преобразования данных
- Управление потоками выполнения (Schedulers)
- Асинхронное выполнение задач
- Обработка ошибок
- Управление подписками
- Unit-тестирование

Цель проекта — реализовать базовую архитектуру RxJava и показать работу реактивных потоков данных в многопоточной среде.

---

# Архитектура проекта

Проект разделён на несколько основных модулей.

## core

Содержит основные компоненты реактивной системы:

- `Observable`
- `Observer`

### Observable

Представляет поток данных и поддерживает:

- подписку (`subscribe`)
- преобразование данных
- настройку Scheduler
- обработку событий

### Observer

Получает события потока через методы:

```java
onNext(T item)
onError(Throwable t)
onComplete()
```

---

## disposable

Содержит механизм управления подписками.

### Disposable

Позволяет отменять подписку.

Методы:

```java
dispose()
isDisposed()
```

### SimpleDisposable

Базовая реализация интерфейса `Disposable`.

---

## schedulers

Содержит реализации управления потоками выполнения.

### Scheduler

Интерфейс для выполнения задач.

```java
void execute(Runnable task);
```

---

# Реализации Scheduler

## IOThreadScheduler

Использует `CachedThreadPool`.

Подходит для:

- IO-операций
- сетевых запросов
- работы с файлами
- работы с базами данных

---

## ComputationScheduler

Использует `FixedThreadPool`.

Подходит для:

- вычислений
- CPU-intensive задач
- параллельной обработки данных

---

## SingleThreadScheduler

Использует один поток выполнения.

Подходит для:

- последовательной обработки
- сохранения порядка событий
- single-thread execution

---

# Реализованные операторы

## map()

Преобразует элементы потока.

Пример:

```java
.map(x -> x * 10)
```

---

## filter()

Фильтрует элементы по условию.

Пример:

```java
.filter(x -> x > 5)
```

---

## flatMap()

Преобразует каждый элемент в новый Observable.

Пример:

```java
.flatMap(x ->
    Observable.create((observer, disposable) -> {
        observer.onNext(x * 100);
        observer.onComplete();
    })
)
```

---

# Управление потоками

## subscribeOn()

Определяет поток, в котором выполняется подписка.

Пример:

```java
.subscribeOn(new IOThreadScheduler())
```

---

## observeOn()

Определяет поток, в котором Observer получает события.

Пример:

```java
.observeOn(new ComputationScheduler())
```

---

# Обработка ошибок

Ошибки передаются через:

```java
onError(Throwable t)
```

Реализация поддерживает:
- forwarding exceptions
- обработку ошибок операторов
- обработку ошибок внутри stream execution

---

# Unit-тестирование

В проекте реализованы тесты для:

- map()
- filter()
- flatMap()

Проверяется:

- корректность преобразования данных
- корректность фильтрации
- работа вложенных Observable
- корректность работы stream pipeline

Используемый framework:

- JUnit 5

---

# Используемые технологии

- Java 17
- Maven
- JUnit 5

---

# Структура проекта

```text
src
├── main
│   └── java
│       └── com
│           └── rx
│               ├── core
│               ├── disposable
│               └── schedulers
└── test
    └── java
        └── com
            └── rx
```

---

# Сборка проекта

Компиляция:

```bash
mvn compile
```

Запуск тестов:

```bash
mvn test
```

Полная пересборка:

```bash
mvn clean test
```

---

# Демонстрация работы

Запуск Demo:

```bash
java -cp target/classes com.rx.Demo
```

Пример вывода:

```text
Received: 20 | Thread: pool-2-thread-1
Received: 30 | Thread: pool-2-thread-2
Received: 40 | Thread: pool-2-thread-3
Received: 50 | Thread: pool-2-thread-4
Stream completed
```

Данный вывод демонстрирует:
- асинхронное выполнение
- работу Scheduler
- переключение потоков
- реактивную обработку событий

---

# Основные возможности

- Reactive Streams
- Observer Pattern
- Functional Operators
- Multithreading Support
- Scheduler abstraction
- Disposable subscriptions
- Error propagation
- Unit testing

---

# Автор

Проект разработан как учебная реализация основных концепций реактивного программирования и архитектуры RxJava.
