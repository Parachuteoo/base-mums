package com.base.mums.reservation.app.service.impl;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.reservation.app.assembler.TicketPriceConfigAssembler;
import com.base.mums.reservation.app.dto.TicketPriceConfigCreateCommand;
import com.base.mums.reservation.app.dto.TicketPriceConfigUpdateCommand;
import com.base.mums.reservation.domain.ticket.TicketPriceConfig;
import com.base.mums.reservation.domain.ticket.TicketPriceConfigRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TicketPriceConfigServiceImplTest {

    private TicketPriceConfigRepository repository;
    private TicketPriceConfigAssembler assembler;
    private TicketPriceConfigServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(TicketPriceConfigRepository.class);
        assembler = mock(TicketPriceConfigAssembler.class);
        service = new TicketPriceConfigServiceImpl(repository, assembler);
        when(assembler.toDomain(any())).thenAnswer(invocation -> {
            TicketPriceConfigCreateCommand command = invocation.getArgument(0);
            return TicketPriceConfig.builder()
                    .exhibitionId(command.getExhibitionId())
                    .ticketType(command.getTicketType())
                    .price(command.getPrice())
                    .description(command.getDescription())
                    .build();
        });
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void createRejectsDuplicateTicketTypeForSameExhibition() {
        TicketPriceConfigCreateCommand command = command(10L, "ADULT", "60.00");
        when(repository.findByExhibitionId(10L)).thenReturn(List.of(config(1L, 10L, "ADULT", "60.00")));

        assertThatThrownBy(() -> service.create(command))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("已配置");
        verify(repository, never()).save(any());
    }

    @Test
    void createRequiresFreeTicketToHaveZeroPrice() {
        TicketPriceConfigCreateCommand command = command(10L, "FREE", "1.00");
        when(repository.findByExhibitionId(10L)).thenReturn(List.of());

        assertThatThrownBy(() -> service.create(command))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("免费票");
        verify(repository, never()).save(any());
    }

    @Test
    void updateCannotMoveConfigOrChangeItsTicketType() {
        TicketPriceConfig existing = config(1L, 10L, "ADULT", "60.00");
        TicketPriceConfigUpdateCommand command = new TicketPriceConfigUpdateCommand();
        command.setPrice(new BigDecimal("80.00"));
        when(repository.findById(1L)).thenReturn(java.util.Optional.of(existing));

        service.update(1L, command);

        assertThat(existing.getExhibitionId()).isEqualTo(10L);
        assertThat(existing.getTicketType()).isEqualTo("ADULT");
        assertThat(existing.getPrice()).isEqualByComparingTo("80.00");
    }

    @Test
    void publicListExcludesDisabledPricesButAdminListIncludesThem() {
        TicketPriceConfig enabled = config(1L, 10L, "ADULT", "60.00");
        TicketPriceConfig disabled = config(2L, 10L, "STUDENT", "30.00");
        disabled.setStatus(0);
        when(repository.findByExhibitionId(10L)).thenReturn(List.of(enabled, disabled));
        when(assembler.toDTOList(any())).thenAnswer(invocation -> {
            List<TicketPriceConfig> configs = invocation.getArgument(0);
            return configs.stream().map(item -> com.base.mums.reservation.app.dto.TicketPriceConfigDTO.builder()
                    .id(item.getId()).status(item.getStatus()).ticketType(item.getTicketType()).build()).toList();
        });

        assertThat(service.findByExhibition(10L, false)).extracting("ticketType").containsExactly("ADULT");
        assertThat(service.findByExhibition(10L, true)).extracting("ticketType").containsExactly("ADULT", "STUDENT");
    }

    @Test
    void updateStatusRejectsUnsupportedValue() {
        assertThatThrownBy(() -> service.updateStatus(1L, 2))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("0或1");
        verify(repository, never()).updateById(any());
    }

    private static TicketPriceConfigCreateCommand command(Long exhibitionId, String type, String price) {
        TicketPriceConfigCreateCommand command = new TicketPriceConfigCreateCommand();
        command.setExhibitionId(exhibitionId);
        command.setTicketType(type);
        command.setPrice(new BigDecimal(price));
        return command;
    }

    private static TicketPriceConfig config(Long id, Long exhibitionId, String type, String price) {
        return TicketPriceConfig.builder()
                .id(id)
                .exhibitionId(exhibitionId)
                .ticketType(type)
                .price(new BigDecimal(price))
                .status(1)
                .build();
    }
}
