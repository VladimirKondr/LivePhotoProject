package com.example.livephoto;

/**
 * Класс, отвечающий за обработку сырых данных, полученных из QR-кода.
 */
public class QrDataProcessor {

    /**
     * Обрабатывает сырое значение из QR-кода.
     * В текущей реализации просто удаляет пробелы по краям.
     * В будущем здесь может быть более сложная логика (валидация, расшифровка и т.д.).
     * @param rawValue Сырое строковое значение из QR-кода.
     * @return Обработанный путь к файлу или null, если данные некорректны.
     */
    public String process(String rawValue) {
        if (rawValue == null || rawValue.trim().isEmpty()) {
            return null;
        }
        // Пока что просто возвращаем очищенную от пробелов строку.
        return rawValue.trim();
    }
}