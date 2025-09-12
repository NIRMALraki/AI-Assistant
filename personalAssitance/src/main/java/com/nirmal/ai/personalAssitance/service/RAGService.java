package com.nirmal.ai.personalAssitance.service;



import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RAGService {


    @Autowired
    private VectorStore vectorStore;

    private ChatClient chatClient;

    private final SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate("""
            You are a helpful assistant.
            Answer the user's question based ONLY on the context provided.
            If the context is empty or does not contain the answer, state that you do not have enough information.
            
            CONTEXT:
            {context}
            """);



    public RAGService(VectorStore vectorStore, ChatClient.Builder chatClientBuilder) {
        this.vectorStore = vectorStore;
        this.chatClient = chatClientBuilder.build();
    }
    public void store(String text, String userId) {
        Document document = new Document(text, Map.of("userId", userId));
        vectorStore.add(List.of(document));

    }

    public String retrive(String query, String userId){
         SearchRequest searchRequest = SearchRequest.builder()
                .query(query)
                .topK(2)
                .filterExpression("userId == '" + userId + "'")
                .build();

        List<Document> similarDocuments = vectorStore.similaritySearch(searchRequest);

        String context = similarDocuments.stream()
        .map(Document::getText)
        .collect(Collectors.joining("\n"));

                Map<String, Object> params = Map.of("context", context, "question", query);
        
                Prompt prompt = systemPromptTemplate.create(Map.of("context", context));
                // 
                // return chatClient.prompt(prompt).call().chatClientResponse().chatResponse().getResult().getOutput().getText();

                return chatClient.prompt()
                .system(spec -> spec
                        .text(systemPromptTemplate.getTemplate())
                        .params(params)
                )
                .user(query)
                .call()
                .content();
        
      
        
    }

        
}
