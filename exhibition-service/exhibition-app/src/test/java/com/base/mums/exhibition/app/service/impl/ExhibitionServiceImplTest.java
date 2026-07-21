package com.base.mums.exhibition.app.service.impl;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.exhibition.app.assembler.ExhibitionAssembler;
import com.base.mums.exhibition.app.dto.ExhibitionDTO;
import com.base.mums.exhibition.app.dto.ExhibitionUpdateCommand;
import com.base.mums.exhibition.domain.exhibition.Exhibition;
import com.base.mums.exhibition.domain.exhibition.ExhibitionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExhibitionServiceImplTest {

    @Mock
    private ExhibitionRepository exhibitionRepository;
    @Mock
    private ExhibitionAssembler exhibitionAssembler;
    @InjectMocks
    private ExhibitionServiceImpl exhibitionService;

    @Test
    void updateRejectsInvalidFinalDateRange() {
        Exhibition existing = exhibition(0, LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 31));
        when(exhibitionRepository.findById(1L)).thenReturn(Optional.of(existing));
        ExhibitionUpdateCommand command = new ExhibitionUpdateCommand();
        command.setId(1L);
        command.setStartDate(LocalDate.of(2026, 8, 1));

        assertThatThrownBy(() -> exhibitionService.update(command))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("结束日期不能早于开始日期");
        verify(exhibitionRepository, never()).updateById(any());
    }

    @Test
    void updateAllowsClosedExhibitionButKeepsItClosed() {
        Exhibition existing = exhibition(2, LocalDate.now().plusDays(1), LocalDate.now().plusDays(30));
        when(exhibitionRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(exhibitionAssembler.toDTO(existing)).thenReturn(ExhibitionDTO.builder().id(1L).status(2).build());
        ExhibitionUpdateCommand command = new ExhibitionUpdateCommand();
        command.setId(1L);
        command.setExhibitionName("修订后的展览名称");

        ExhibitionDTO result = exhibitionService.update(command);

        assertThat(existing.getExhibitionName()).isEqualTo("修订后的展览名称");
        assertThat(existing.getStatus()).isEqualTo(2);
        assertThat(result.getStatus()).isEqualTo(2);
        verify(exhibitionRepository).updateById(existing);
    }

    @Test
    void updateCommandDoesNotExposeLifecycleStatus() {
        assertThatThrownBy(() -> ExhibitionUpdateCommand.class.getDeclaredField("status"))
                .isInstanceOf(NoSuchFieldException.class);
    }

    @Test
    void closeRejectsDraftExhibition() {
        Exhibition existing = exhibition(0, LocalDate.now(), LocalDate.now().plusDays(30));
        when(exhibitionRepository.findById(1L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> exhibitionService.close(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("只有展出中的展览可以闭展");
        verify(exhibitionRepository, never()).updateById(any());
    }

    @Test
    void publishRejectsExpiredExhibition() {
        Exhibition existing = exhibition(0, LocalDate.now().minusDays(20), LocalDate.now().minusDays(1));
        when(exhibitionRepository.findById(1L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> exhibitionService.publish(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("展览已超过结束日期");
        verify(exhibitionRepository, never()).updateById(any());
    }

    @Test
    void reopenRejectsExpiredExhibition() {
        Exhibition existing = exhibition(2, LocalDate.now().minusDays(20), LocalDate.now().minusDays(1));
        when(exhibitionRepository.findById(1L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> exhibitionService.reopen(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("请先调整展览结束日期");
        verify(exhibitionRepository, never()).updateById(any());
    }

    private Exhibition exhibition(int status, LocalDate startDate, LocalDate endDate) {
        return Exhibition.builder()
                .id(1L)
                .exhibitionCode("EX-001")
                .exhibitionName("测试展览")
                .status(status)
                .startDate(startDate)
                .endDate(endDate)
                .build();
    }
}
