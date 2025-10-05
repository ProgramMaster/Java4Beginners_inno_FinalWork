package pro.programmaster.DBdemo.exception;

import lombok.experimental.StandardException;

/**
 * Ошибка "сущность не найдена" для операций поиска
 */
@StandardException
public class EntityNotFoundException extends RuntimeException {
}