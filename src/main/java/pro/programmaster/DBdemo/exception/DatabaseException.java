package pro.programmaster.DBdemo.exception;

import lombok.experimental.StandardException;

/**
 * Обработка ошибок БД (соединение, SQL-запросы)
 * @StandardException генерирует конструкторы с сообщением и причиной
 */
@StandardException
public class DatabaseException extends RuntimeException {
}