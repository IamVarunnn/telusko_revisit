package com.telusko;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.ChatModel;
import com.openai.models.Reasoning;
import com.openai.models.ReasoningEffort;
import com.openai.models.responses.Response;
import com.openai.models.responses.ResponseCreateParams;

public class App 
{
    public static void main( String[] args )
    {

        String model = "gpt-6-sol";
        String model2 = "gemma4:latest";

        OpenAIClient client = OpenAIOkHttpClient.fromEnv();
//        OpenAIClient client = OpenAIOkHttpClient.builder()
//                .baseUrl("http://localhost:11434/v1")
//                .apiKey("ollama")
//                .build();

        String code = "public class Main {\n" +
                      "    public static void main(String[] args) {\n" +
                      "        int num = \"10\";\n" +
                      "        String name = null;\n" +
                      "\n" +
                      "        if (num = 10) {\n" +
                      "            System.out.println(name.length());\n" +
                      "        }\n" +
                      "\n" +
                      "        System.out.println(\"Result: \" + (10 / 0));\n" +
                      "    }\n" +
                      "}\n";


        ResponseCreateParams params = ResponseCreateParams.builder()
                .instructions("find the error in the following code " + code)
                .input("You are a senior software engineer, please find the error in the code and give a corrected one")
                .model(model)
                .reasoning(Reasoning.builder().effort(ReasoningEffort.HIGH).build())
                .maxOutputTokens(1000)
                .build();
//

        Response response = client.responses().create(params);

        System.out.println(response.output()
                .stream()
                .filter(item -> item.isMessage())
                .map(item -> item.asMessage())
                .flatMap(message -> message.content().stream())
                .filter(content -> content.isOutputText())
                .map(content -> content.asOutputText().text())
                .collect(java.util.stream.Collectors.joining()));
    }
}
