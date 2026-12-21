# is-lab3

Веб-приложение для управления лабораторными работами (`LabWork`) и связанными сущностями. Расширение функциональности ЛР2.

## Реализовано

- Пул соединений Apache Commons DBCP2.
- L2-кеширование Hibernate через Ehcache.
- Управляемое логирование статистики кеша через Spring AOP.
- Хранение и скачивание файлов импорта через MinIO.
- Распределённая транзакция с механизмом восстановления после сбоев.

## Стек

- **Backend:** Java 17, Spring 7, Spring Security + JWT, Spring Data JPA, Hibernate, Tomcat 11
- **Frontend:** Angular, PrimeNG
- **Инфраструктура:** PostgreSQL, MinIO, Ehcache, Apache Commons DBCP2
