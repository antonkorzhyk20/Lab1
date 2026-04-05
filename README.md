# Лабораторна робота №1 — Java Reflection

Проєкт містить реалізацію завдань 1–5:
- аналіз структури класу через Reflection API;
- аналіз стану об'єкта та виклик відкритих методів без параметрів;
- динамічний виклик методу за назвою і параметрами;
- створення та зміна розміру масивів і матриць;
- динамічні проксі для профілювання і трасування.

## Запуск

### Консольна перевірка
```bash
mvn compile
mvn exec:java -Dexec.mainClass="ua.karazin.reflectionlab.Main"
```

### GUI для завдання 1
Запусти клас:
```bash
ua.karazin.reflectionlab.task1.ReflectionViewerFrame
```

### Proxy demo
Запусти клас:
```bash
ua.karazin.reflectionlab.demo.ProxyDemo
```
