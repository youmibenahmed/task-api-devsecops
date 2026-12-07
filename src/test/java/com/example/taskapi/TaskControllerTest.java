package com.example.taskapi;

import java.nio.charset.StandardCharsets;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private long createTask(String title) throws Exception {
        String body = mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"" + title + "\",\"done\":false}"))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readValue(body, Task.class).id();
    }

    @Test
    void createAndListTask() throws Exception {
        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Reviser DevSecOps\",\"done\":false}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.title").value("Reviser DevSecOps"));

        mockMvc.perform(get("/api/tasks"))
            .andExpect(status().isOk());
    }

    @Test
    void createTaskWithBlankTitleReturns400() throws Exception {
        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"\",\"done\":false}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void createTaskWithNullTitleReturns400() throws Exception {
        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"done\":false}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void getExistingTask() throws Exception {
        long id = createTask("Lire");
        mockMvc.perform(get("/api/tasks/" + id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Lire"));
    }

    @Test
    void unknownTaskReturns404() throws Exception {
        mockMvc.perform(get("/api/tasks/999"))
            .andExpect(status().isNotFound());
    }

    @Test
    void updateTask() throws Exception {
        long id = createTask("Avant");
        mockMvc.perform(put("/api/tasks/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Apres\",\"done\":true}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Apres"))
            .andExpect(jsonPath("$.done").value(true));
    }

    @Test
    void updateUnknownTaskReturns404() throws Exception {
        mockMvc.perform(put("/api/tasks/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"X\",\"done\":false}"))
            .andExpect(status().isNotFound());
    }

    @Test
    void updateWithBlankTitleReturns400() throws Exception {
        long id = createTask("Valide");
        mockMvc.perform(put("/api/tasks/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"\",\"done\":false}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void deleteTask() throws Exception {
        long id = createTask("A supprimer");
        mockMvc.perform(delete("/api/tasks/" + id))
            .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/tasks/" + id))
            .andExpect(status().isNotFound());
    }

    @Test
    void deleteUnknownTaskReturns404() throws Exception {
        mockMvc.perform(delete("/api/tasks/999"))
            .andExpect(status().isNotFound());
    }
}