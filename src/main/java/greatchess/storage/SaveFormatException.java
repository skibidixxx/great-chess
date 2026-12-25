package greatchess.storage;

import java.io.IOException;

/** Файл сохранения повреждён или имеет неверный формат. */
public class SaveFormatException extends IOException {

    /**
     * Создаёт исключение.
     *
     * @param message что не так
     */
    public SaveFormatException(String message) {
        super(message);
    }

    /**
     * Создаёт исключение с причиной.
     *
     * @param message что не так
     * @param cause   исходная ошибка
     */
    public SaveFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}
