package com.epg.solution.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EpgApiIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createsAndReadsChannel() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/channels/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"News","category":"General","position":1}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("News"))
                .andExpect(jsonPath("$.category").value("General"))
                .andExpect(jsonPath("$.position").value(1))
                .andReturn();

        long channelId = ((Number) JsonPath.read(createResult.getResponse().getContentAsString(), "$.id")).longValue();

        mockMvc.perform(get("/channels"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == %d)]".formatted(channelId)).isNotEmpty());
    }

    @Test
    void createsAndReadsProgramByChannelAndId() throws Exception {
        MvcResult channelResult = mockMvc.perform(post("/channels/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Sports","category":"Sport","position":2}
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        long channelId = ((Number) JsonPath.read(channelResult.getResponse().getContentAsString(), "$.id")).longValue();
        String startTime = "2026-11-28T10:00:00Z";
        String endTime = "2026-11-28T11:00:00Z";

        MvcResult programResult = mockMvc.perform(post("/programs/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"imagemUrl":"https://example.com/poster.jpg","channelId":%d,
                                 "tittle":"Match","description":"Live match",
                                 "startTime":"%s","endTime":"%s"}
                                """.formatted(channelId, startTime, endTime)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.channelId").value(channelId))
                .andExpect(jsonPath("$.tittle").value("Match"))
                .andReturn();

        long programId = ((Number) JsonPath.read(programResult.getResponse().getContentAsString(), "$.id")).longValue();

        mockMvc.perform(get("/programs/channel/{id}", channelId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == %d)]".formatted(programId)).isNotEmpty());

        mockMvc.perform(get("/programs/{id}", programId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(programId))
                .andExpect(jsonPath("$.channelId").value(channelId))
                .andExpect(jsonPath("$.tittle").value("Match"))
                .andExpect(jsonPath("$.description").value("Live match"))
                .andExpect(jsonPath("$.startTime").value(startTime))
                .andExpect(jsonPath("$.endTime").value(endTime));
    }
}
