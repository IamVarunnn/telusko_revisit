
package com.telusko;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.responses.Response;
import com.openai.models.responses.ResponseCreateParams;
import com.openai.models.responses.ResponseInputItem;
import com.openai.models.responses.EasyInputMessage;
import com.openai.models.responses.ResponseTextConfig;
import com.openai.models.responses.ResponseFormatTextJsonSchemaConfig;
import com.openai.core.JsonValue;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Arrays;
import java.util.ArrayList;

public class App {
    public static void main(String[] args) {

        String model = "gpt-6-sol";
        String model2 = "gemma4:latest";

        OpenAIClient client = OpenAIOkHttpClient.fromEnv();

        // For local Ollama, use this instead:
        // OpenAIClient client = OpenAIOkHttpClient.builder()
        //         .baseUrl("http://localhost:11434/v1")
        //         .apiKey("ollama")
        //         .build();

        // JSON Schema
        Map<String, Object> schema = new HashMap<String, Object>();

        schema.put("type", "object");

        Map<String, Object> properties = new HashMap<String, Object>();

        Map<String, Object> name = new HashMap<String, Object>();
        name.put("type", "string");
        properties.put("name", name);

        Map<String, Object> date = new HashMap<String, Object>();
        date.put("type", "string");
        properties.put("date", date);

        Map<String, Object> participants = new HashMap<String, Object>();
        participants.put("type", "array");

        Map<String, Object> items = new HashMap<String, Object>();
        items.put("type", "string");

        participants.put("items", items);
        properties.put("participants", participants);

        schema.put("properties", properties);

        schema.put("required", Arrays.asList(
                "name", "date", "participants"
        ));

        schema.put("additionalProperties", false);

        // Input messages
        List<ResponseInputItem> inputItems = new ArrayList<ResponseInputItem>();

        inputItems.add(
                ResponseInputItem.ofEasyInputMessage(
                        EasyInputMessage.builder()
                                .role(EasyInputMessage.Role.SYSTEM)
                                .content("Extract the event information.")
                                .build()
                )
        );

        inputItems.add(
                ResponseInputItem.ofEasyInputMessage(
                        EasyInputMessage.builder()
                                .role(EasyInputMessage.Role.USER)
                                .content("Alice and Bob are going to a science fair on Friday.")
                                .build()
                )
        );

        ResponseCreateParams params = ResponseCreateParams.builder()
                .model(model)
                .inputOfResponse(inputItems)
                .text(
                        ResponseTextConfig.builder()
                                .format(
                                        ResponseFormatTextJsonSchemaConfig.builder()
                                                .name("event")
                                                .strict(true)
                                                .schema(
                                                        JsonValue.from(schema)
                                                                .convert(ResponseFormatTextJsonSchemaConfig.Schema.class)
                                                )
                                                .build()
                                )
                                .build()
                )
                .maxOutputTokens(1000)
                .build();

        Response response = client.responses().create(params);

        System.out.println(
                response.output()
                        .stream()
                        .filter(item -> item.isMessage())
                        .map(item -> item.asMessage())
                        .flatMap(message -> message.content().stream())
                        .filter(content -> content.isOutputText())
                        .map(content -> content.asOutputText().text())
                        .collect(java.util.stream.Collectors.joining())
        );
    }
}
