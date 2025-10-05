package pro.programmaster.DBdemo.config;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Конфигурация подключения к БД
 * @RequiredArgsConstructor генерирует конструктор для final полей
 * @Getter генерирует геттеры для всех полей
 */
@Getter
@RequiredArgsConstructor
public class DatabaseConfig {
    private final String url;
    private final String username;
    private final String password;

}