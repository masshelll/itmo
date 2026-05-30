package ru.proga.managers;

import ru.proga.common.network.Request;
import ru.proga.common.network.Response;

import java.io.IOException;

/**
 * Отправка предварительного запроса update на сервер.
 */
@FunctionalInterface
public interface UpdateProbeSender {
    Response sendProbe(Request request) throws IOException, ClassNotFoundException;
}
