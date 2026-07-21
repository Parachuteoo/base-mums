package com.base.mums.exhibition.adapter.controller;

import com.base.mums.exhibition.app.dto.ExhibitionDTO;
import com.base.mums.exhibition.app.dto.ExhibitionUpdateCommand;
import com.base.mums.exhibition.app.service.ExhibitionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ExhibitionControllerTest {

    @Mock
    private ExhibitionService exhibitionService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ExhibitionController(exhibitionService))
                .setValidator(validator)
                .build();
    }

    @Test
    void updateUsesPathIdWhenRequestBodyDoesNotContainId() throws Exception {
        when(exhibitionService.update(any())).thenReturn(ExhibitionDTO.builder().id(42L).build());

        mockMvc.perform(put("/api/exhibition/42")
                        .contentType("application/json")
                        .content("{\"exhibitionName\":\"新展览名称\"}"))
                .andExpect(status().isOk());

        ArgumentCaptor<ExhibitionUpdateCommand> command = ArgumentCaptor.forClass(ExhibitionUpdateCommand.class);
        verify(exhibitionService).update(command.capture());
        assertThat(command.getValue().getId()).isEqualTo(42L);
    }
}
