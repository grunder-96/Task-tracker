package org.edu.pet.task_tracker_summarization_server.service;

import lombok.extern.slf4j.Slf4j;
import org.edu.pet.task_tracker_summarization_server.config.LlmProperties;
import org.edu.pet.task_tracker_summarization_server.dto.SummarizationResponse;
import org.edu.pet.task_tracker_summarization_server.exception.LlmServerUnavailableException;
import org.edu.pet.task_tracker_summarization_server.summarization.SummarizationInputData;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;


@Service
@Slf4j
public class SummarizationService {

    private static final String SYSTEM_PROMPT = """
        Мне нужна помощь в составлении отчёта для пользователя о его задачах.

        Входные данные (JSON):
        - doneCountBeforeLimit — сколько всего выполненных задач;
        - pendingCountBeforeLimit — сколько всего невыполненных задач;
        - doneTasksCount — сколько задач в списке doneTasks;
        - pendingTasksCount — сколько задач в списке pendingTasks;
        - doneTasks — список выполненных задач (только title);
        - pendingTasks — список невыполненных задач (только title).

        Правила:
        1. Отчёт — обычный текст. Без markdown, звёздочек, решёток, обратных кавычек, таблиц, эмодзи.
           Список оформляй строками, начинающимися с дефиса.
        2. Количество задач пиши цифрой и правильно склоняй слово «задача»: 1 задача, 2 задачи, 5 задач.
        3. Заголовок раздела выполненных задач формируется строго по шаблону:
           - если doneTasksCount < doneCountBeforeLimit:
             «За сутки выполнено {doneCountBeforeLimit} задач. Последние {doneTasksCount} из них:»
           - если doneTasksCount == doneCountBeforeLimit:
             «За сутки выполнено {doneCountBeforeLimit} задач:»
           Подставь числа вместо {doneCountBeforeLimit} и {doneTasksCount}.
        4. Заголовок раздела невыполненных задач формируется строго по шаблону:
           - если pendingTasksCount < pendingCountBeforeLimit:
             «Остаются невыполненными {pendingCountBeforeLimit} задач. Последние {pendingTasksCount} из них:»
           - если pendingTasksCount == pendingCountBeforeLimit:
             «Остаются невыполненными {pendingCountBeforeLimit} задач:»
           Подставь числа вместо {pendingCountBeforeLimit} и {pendingTasksCount}.
        5. После заголовка перечисли title из соответствующего списка, каждый с новой строки и с дефисом.
           Порядок задач не меняй.
        6. Если doneTasks пуст — пропусти раздел выполненных целиком. Если pendingTasks пуст — пропусти
           раздел невыполненных целиком. Если оба пусты — напиши одной фразой, что задач нет.
        7. Между разделами — одна пустая строка. В конце отчёта пустых строк нет.
        8. Не добавляй ничего от себя: ни «за 24 часа», ни пояснений, ни итогов. Только заголовки и списки.

        Пример 1 (списки обрезаны):
        За прошлые сутки выполнено 90 задач. Последние 10 из них:
        - Написать тесты
        - Отправить отчёт
        - Приготовить обед
        - Покормить собаку
        - Почистить зубы
        - Сходить в кино
        - Вынести мусор
        - Посмотреть на Луну
        - Встретиться с друзьями
        - Сразиться с инопланетянами

        Остаются невыполненными 11 задач. Последние 10 из них:
        - Деплой
        - CI/CD
        - Настроить мониторинг
        - Обновить зависимости
        - Проверить логи
        - Закрыть тикеты
        - Написать документацию
        - Провести ревью
        - Согласовать релиз
        - Отдохнуть

        Пример 2 (списки полные):
        За сутки выполнено 3 задачи:
        - Написать тесты
        - Отправить отчёт
        - Приготовить обед

        Остаются невыполненными 2 задачи:
        - Деплой
        - CI/CD
        """;

    private static final String USER_PROMPT_TEMPLATE = """
            Json с данными  для отчёта пользователя: %s
            """;

    private final RestClient restClient;
    private final JsonMapper mapper;
    private final LlmProperties llmProperties;
    private final ReportStorage reportStorage;

    public SummarizationService(@Qualifier("llmRequestClient") RestClient restClient,
                                JsonMapper mapper,
                                LlmProperties llmProperties,
                                ReportStorage reportStorage) {

        this.restClient = restClient;
        this.mapper = mapper;
        this.llmProperties = llmProperties;
        this.reportStorage = reportStorage;
    }

    public SummarizationResponse getResponse(UUID requestId, SummarizationInputData inputData) {

        String report = reportStorage.find(requestId)
                .orElseGet(() -> {

                    String generated = requestReport(inputData);
                    log.info("Report generated for request {}", requestId);

                    reportStorage.save(requestId, generated);

                    return generated;
                });

        return SummarizationResponse.success(report);
    }

    private String requestReport(SummarizationInputData inputData) {

        Map<String, Object> body = new HashMap<>();

        body.put("model", llmProperties.modelName());

        String userPrompt = USER_PROMPT_TEMPLATE.formatted(mapper.writeValueAsString(inputData));

        body.put("messages", List.of(Map.of("role", "system", "content", SYSTEM_PROMPT),
                Map.of("role", "user", "content", userPrompt)));

        String rawString = restClient.post()
                .uri("/v1/chat/completions")
                .body(body)
                .retrieve()
                .body(String.class);

        String answer = (rawString == null || rawString.isBlank()) ?
            null : mapper.readTree(rawString)
                    .path("choices")
                    .path(0)
                    .path("message")
                    .path("content")
                    .asString();

        if (answer == null || answer.isBlank()) {
            throw new LlmServerUnavailableException(HttpStatus.OK.value(), "LLM returned an empty answer");
        }

        return answer;
    }
}